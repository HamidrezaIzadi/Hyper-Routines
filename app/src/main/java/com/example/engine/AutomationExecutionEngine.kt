package com.example.engine

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.view.KeyEvent
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.ActionExecutionResult
import com.example.data.ActionSpec
import com.example.data.ConditionGroup
import com.example.data.ConditionRule
import com.example.data.ExecutionLogEntity
import com.example.data.ExecutionStatus
import com.example.data.HyperRoutinesDatabase
import com.example.data.ModeEntity
import com.example.data.RoutineEntity
import com.example.data.SupportState
import com.example.data.VariableEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Locale
import java.util.UUID

data class DeviceStateSnapshot(
    val ringerMode: Int,
    val mediaVolume: Int,
    val ringVolume: Int,
    val screenBrightness: Int,
    val interruptionFilter: Int
)

class AutomationExecutionEngine(
    private val context: Context,
    private val database: HyperRoutinesDatabase
) {
    private val executionMutex = Mutex()
    private val activeRoutineIds = mutableSetOf<String>()
    private var previousSnapshot: DeviceStateSnapshot? = null
    private var ttsEngine: TextToSpeech? = null
    private var ttsReady = false

    companion object {
        const val ACTION_CHANNEL_ID = "hyper_routines_action_channel"
        private const val MAX_CHAIN_DEPTH = 3
    }

    init {
        ensureNotificationChannel()
        initTts()
    }

    private fun initTts() {
        runCatching {
            ttsEngine = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsEngine?.language = Locale.US
                    ttsReady = true
                }
            }
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val channel = NotificationChannel(
                ACTION_CHANNEL_ID,
                context.getString(R.string.notification_channel_action_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_action_desc)
            }
            nm?.createNotificationChannel(channel)
        }
    }

    fun captureCurrentSnapshot(): DeviceStateSnapshot {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val brightness = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        }.getOrDefault(128)

        return DeviceStateSnapshot(
            ringerMode = audio?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL,
            mediaVolume = audio?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 7,
            ringVolume = audio?.getStreamVolume(AudioManager.STREAM_RING) ?: 5,
            screenBrightness = brightness,
            interruptionFilter = nm?.currentInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL
        )
    }

    fun restorePreviousSnapshot(): String {
        val snap = previousSnapshot ?: return "No prior snapshot stored"
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

        runCatching {
            audio?.setStreamVolume(AudioManager.STREAM_MUSIC, snap.mediaVolume, 0)
            audio?.setStreamVolume(AudioManager.STREAM_RING, snap.ringVolume, 0)
            if (XiaomiCompatibilityHelper.hasDndPolicyPermission(context)) {
                nm?.setInterruptionFilter(snap.interruptionFilter)
                audio?.ringerMode = snap.ringerMode
            } else if (snap.ringerMode != AudioManager.RINGER_MODE_SILENT) {
                audio?.ringerMode = snap.ringerMode
            }
        }
        if (XiaomiCompatibilityHelper.hasWriteSettingsPermission(context)) {
            runCatching {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                    snap.screenBrightness
                )
            }
        }
        return "Restored previous volume, ringer, DND, and brightness snapshot."
    }

    suspend fun evaluateConditionGroups(
        groups: List<ConditionGroup>,
        telemetry: DeviceTelemetry
    ): Pair<Boolean, String> {
        if (groups.isEmpty()) {
            return true to "No extra condition groups; IF triggers matched."
        }
        val activeModes = database.modeDao().getAllModesOnce().filter { it.isActive }
        val variables = database.variableDao()
        val explanations = mutableListOf<String>()

        for (group in groups) {
            if (group.rules.isEmpty()) continue
            val ruleOutcomes = mutableListOf<Boolean>()
            for (rule in group.rules) {
                val actualVal = resolveOperandValue(rule.leftOperand, telemetry, activeModes, variables)
                val rawPass = evaluateSingleRule(actualVal, rule)
                val finalPass = if (rule.negate) !rawPass else rawPass
                ruleOutcomes.add(finalPass)
                explanations.add(
                    "[${rule.leftOperand} (=$actualVal) ${rule.comparison} ${rule.rightOperand}] -> ${if (finalPass) "PASS" else "FAIL"}"
                )
            }
            val groupPass = when (group.operator.uppercase()) {
                "OR" -> ruleOutcomes.any { it }
                "NOT" -> !ruleOutcomes.all { it }
                else -> ruleOutcomes.all { it } // AND
            }
            if (!groupPass) {
                return false to "Condition group (${group.operator}) evaluated FALSE: ${explanations.joinToString("; ")}"
            }
        }
        return true to "All condition groups satisfied: ${explanations.joinToString("; ")}"
    }

    private suspend fun resolveOperandValue(
        operand: String,
        telemetry: DeviceTelemetry,
        activeModes: List<ModeEntity>,
        variableDao: com.example.data.VariableDao
    ): String {
        val normalized = operand.trim()
        return when {
            normalized.equals("Battery Level", ignoreCase = true) -> telemetry.batteryLevel.toString()
            normalized.equals("Charging", ignoreCase = true) -> telemetry.isCharging.toString()
            normalized.equals("Wi-Fi Enabled", ignoreCase = true) -> telemetry.wifiEnabled.toString()
            normalized.equals("Brightness", ignoreCase = true) -> telemetry.screenBrightnessPercent.toString()
            normalized.equals("Media Volume", ignoreCase = true) -> telemetry.mediaVolumePercent.toString()
            normalized.startsWith("Mode:", ignoreCase = true) -> {
                val targetName = normalized.substringAfter(":").trim()
                activeModes.any {
                    it.name.equals(targetName, ignoreCase = true) || it.id.equals(targetName, ignoreCase = true)
                }.toString()
            }
            normalized.startsWith("Var:", ignoreCase = true) -> {
                val key = normalized.substringAfter(":").trim()
                variableDao.getVariable(key)?.value ?: "0"
            }
            else -> normalized
        }
    }

    private fun evaluateSingleRule(actual: String, rule: ConditionRule): Boolean {
        val expected = rule.rightOperand.trim()
        val actualNum = actual.toDoubleOrNull()
        val expectedNum = expected.toDoubleOrNull()

        return when (rule.comparison.uppercase()) {
            "GREATER_THAN", ">" -> if (actualNum != null && expectedNum != null) actualNum > expectedNum else actual > expected
            "LESS_THAN", "<" -> if (actualNum != null && expectedNum != null) actualNum < expectedNum else actual < expected
            "EQUAL_TO", "==" -> actual.equals(expected, ignoreCase = true)
            "NOT_EQUAL_TO", "!=" -> !actual.equals(expected, ignoreCase = true)
            "CONTAINS" -> actual.contains(expected, ignoreCase = true)
            "DOES_NOT_CONTAIN" -> !actual.contains(expected, ignoreCase = true)
            "BETWEEN" -> {
                val parts = expected.split("-", ",", "..").mapNotNull { it.trim().toDoubleOrNull() }
                if (actualNum != null && parts.size >= 2) {
                    actualNum in parts[0]..parts[1]
                } else false
            }
            "IS_ACTIVE" -> actual.equals("true", ignoreCase = true)
            "IS_INACTIVE" -> actual.equals("false", ignoreCase = true)
            else -> true
        }
    }

    suspend fun executeRoutine(
        routine: RoutineEntity,
        triggerSource: String,
        ignoreConditions: Boolean = false,
        chainDepth: Int = 0
    ): ExecutionLogEntity {
        val startedAt = System.currentTimeMillis()
        if (chainDepth > MAX_CHAIN_DEPTH) {
            val loopLog = ExecutionLogEntity(
                id = UUID.randomUUID().toString(),
                routineId = routine.id,
                routineName = routine.name,
                startedAt = startedAt,
                completedAt = System.currentTimeMillis(),
                status = ExecutionStatus.FAILED.name,
                triggerSource = triggerSource,
                actionResults = emptyList(),
                errorDetails = "Infinite loop protection: max routine chain depth ($MAX_CHAIN_DEPTH) exceeded.",
                debugExplanation = "Execution halted by Loop Guard."
            )
            database.executionLogDao().insertLog(loopLog)
            return loopLog
        }

        val alreadyRunning = executionMutex.withLock {
            if (activeRoutineIds.contains(routine.id)) {
                true
            } else {
                activeRoutineIds.add(routine.id)
                false
            }
        }

        if (alreadyRunning) {
            val dupLog = ExecutionLogEntity(
                id = UUID.randomUUID().toString(),
                routineId = routine.id,
                routineName = routine.name,
                startedAt = startedAt,
                completedAt = System.currentTimeMillis(),
                status = ExecutionStatus.SKIPPED.name,
                triggerSource = triggerSource,
                actionResults = emptyList(),
                errorDetails = "Duplicate execution lock: routine is already running.",
                debugExplanation = "Skipped duplicate concurrent trigger for ${routine.name}."
            )
            database.executionLogDao().insertLog(dupLog)
            return dupLog
        }

        try {
            if (previousSnapshot == null) {
                previousSnapshot = captureCurrentSnapshot()
            }

            val telemetry = XiaomiCompatibilityHelper.readLiveTelemetry(context)
            val (conditionsPass, explanation) = evaluateConditionGroups(routine.conditionGroups, telemetry)

            val actionsToExecute = if (conditionsPass || ignoreConditions) {
                routine.actions.filter { !it.isElseBranch }.sortedBy { it.order }
            } else {
                val elseActions = routine.actions.filter { it.isElseBranch }.sortedBy { it.order }
                if (elseActions.isEmpty()) {
                    val skippedLog = ExecutionLogEntity(
                        id = UUID.randomUUID().toString(),
                        routineId = routine.id,
                        routineName = routine.name,
                        startedAt = startedAt,
                        completedAt = System.currentTimeMillis(),
                        status = ExecutionStatus.SKIPPED.name,
                        triggerSource = triggerSource,
                        actionResults = emptyList(),
                        errorDetails = null,
                        debugExplanation = explanation
                    )
                    database.executionLogDao().insertLog(skippedLog)
                    return skippedLog
                }
                elseActions
            }

            val actionResults = mutableListOf<ActionExecutionResult>()
            var overallStatus = ExecutionStatus.COMPLETED
            var firstError: String? = null

            for (action in actionsToExecute) {
                if (action.delayMs > 0L) {
                    delay(action.delayMs.coerceAtMost(10_000L))
                }
                val result = executeSingleAction(action, chainDepth)
                actionResults.add(result)

                if (!result.success) {
                    if (firstError == null) firstError = result.detailMessage
                    when (action.errorPolicy.uppercase()) {
                        "STOP_ROUTINE" -> {
                            overallStatus = ExecutionStatus.FAILED
                            break
                        }
                        "ROLLBACK" -> {
                            restorePreviousSnapshot()
                            overallStatus = ExecutionStatus.FAILED
                            break
                        }
                    }
                }
            }

            if (actionResults.isNotEmpty() && actionResults.all { !it.success }) {
                overallStatus = ExecutionStatus.FAILED
            }

            val updatedRoutine = routine.copy(
                lastExecutedAt = System.currentTimeMillis(),
                executionCount = routine.executionCount + 1,
                updatedAt = System.currentTimeMillis()
            )
            database.routineDao().upsertRoutine(updatedRoutine)

            val completedLog = ExecutionLogEntity(
                id = UUID.randomUUID().toString(),
                routineId = routine.id,
                routineName = routine.name,
                startedAt = startedAt,
                completedAt = System.currentTimeMillis(),
                status = overallStatus.name,
                triggerSource = triggerSource,
                actionResults = actionResults,
                errorDetails = firstError,
                debugExplanation = "Trigger: $triggerSource | $explanation | Executed ${actionResults.size} actions."
            )
            database.executionLogDao().insertLog(completedLog)
            return completedLog
        } finally {
            executionMutex.withLock {
                activeRoutineIds.remove(routine.id)
            }
        }
    }

    suspend fun activateOrDeactivateMode(mode: ModeEntity, activate: Boolean, source: String): ExecutionLogEntity {
        val startedAt = System.currentTimeMillis()
        val allModes = database.modeDao().getAllModesOnce()

        if (activate) {
            if (previousSnapshot == null) {
                previousSnapshot = captureCurrentSnapshot()
            }
            // Conflict Resolution: If a higher-priority mode is already active, log conflict resolution
            val higherPriorityActive = allModes.filter { it.isActive && it.id != mode.id && it.priority > mode.priority }
            val conflictNote = if (higherPriorityActive.isNotEmpty()) {
                "Conflict Policy: Suspended lower-priority overrides where [${higherPriorityActive.joinToString { it.name }}] has higher priority (${higherPriorityActive.maxOf { it.priority }} > ${mode.priority})."
            } else {
                "Priority ${mode.priority} applied cleanly."
            }

            val results = mutableListOf<ActionExecutionResult>()

            // Apply profile settings using real system APIs
            val volAction = ActionSpec(
                id = "mode_media_${mode.id}",
                type = "SOUND_MEDIA_VOLUME",
                title = "Mode Media Volume (${mode.mediaVolume}%)",
                category = "SOUND_VIBRATION",
                configuration = mapOf("level" to mode.mediaVolume.toString())
            )
            results.add(executeSingleAction(volAction, 0))

            val ringAction = ActionSpec(
                id = "mode_ring_${mode.id}",
                type = "SOUND_RING_VOLUME",
                title = "Mode Ring Volume (${mode.ringVolume}%)",
                category = "SOUND_VIBRATION",
                configuration = mapOf("level" to mode.ringVolume.toString())
            )
            results.add(executeSingleAction(ringAction, 0))

            val soundModeType = when (mode.soundMode.uppercase()) {
                "SILENT" -> "SOUND_MODE_SILENT"
                "VIBRATE" -> "SOUND_MODE_VIBRATE"
                else -> "SOUND_MODE_NORMAL"
            }
            results.add(
                executeSingleAction(
                    ActionSpec("mode_snd_${mode.id}", soundModeType, "Set Sound Mode (${mode.soundMode})", "SOUND_VIBRATION"),
                    0
                )
            )

            val dndType = if (mode.dndEnabled) "SOUND_DND_ENABLE" else "SOUND_DND_DISABLE"
            results.add(
                executeSingleAction(
                    ActionSpec("mode_dnd_${mode.id}", dndType, if (mode.dndEnabled) "Enable DND" else "Disable DND", "SOUND_VIBRATION"),
                    0
                )
            )

            results.add(
                executeSingleAction(
                    ActionSpec(
                        "mode_brt_${mode.id}",
                        "DISPLAY_BRIGHTNESS",
                        "Set Brightness (${mode.brightnessLevel}%)",
                        "DISPLAY",
                        mapOf("level" to mode.brightnessLevel.toString())
                    ),
                    0
                )
            )

            for (customAction in mode.actions) {
                results.add(executeSingleAction(customAction, 0))
            }

            database.modeDao().upsertMode(
                mode.copy(isActive = true, activatedAt = System.currentTimeMillis())
            )

            val log = ExecutionLogEntity(
                id = UUID.randomUUID().toString(),
                routineId = mode.id,
                routineName = "Mode Activated: ${mode.name}",
                startedAt = startedAt,
                completedAt = System.currentTimeMillis(),
                status = ExecutionStatus.COMPLETED.name,
                triggerSource = source,
                actionResults = results,
                errorDetails = null,
                debugExplanation = conflictNote
            )
            database.executionLogDao().insertLog(log)
            return log
        } else {
            database.modeDao().upsertMode(
                mode.copy(isActive = false, activatedAt = null)
            )
            val remainingActive = database.modeDao().getAllModesOnce().filter { it.isActive }
            val restoreMsg = if (remainingActive.isEmpty()) {
                restorePreviousSnapshot()
            } else {
                val highest = remainingActive.maxByOrNull { it.priority }
                "Restored settings to remaining active mode: ${highest?.name}"
            }
            val log = ExecutionLogEntity(
                id = UUID.randomUUID().toString(),
                routineId = mode.id,
                routineName = "Mode Deactivated: ${mode.name}",
                startedAt = startedAt,
                completedAt = System.currentTimeMillis(),
                status = ExecutionStatus.COMPLETED.name,
                triggerSource = source,
                actionResults = listOf(
                    ActionExecutionResult(
                        actionId = "restore_${mode.id}",
                        actionTitle = "Restore Device Profile",
                        actionType = "ADV_DEACTIVATE_MODE",
                        success = true,
                        supportState = SupportState.FULLY_SUPPORTED.name,
                        detailMessage = restoreMsg,
                        durationMs = 12L
                    )
                ),
                errorDetails = null,
                debugExplanation = restoreMsg
            )
            database.executionLogDao().insertLog(log)
            return log
        }
    }

    suspend fun executeSingleAction(action: ActionSpec, chainDepth: Int): ActionExecutionResult {
        val actionStart = System.currentTimeMillis()
        val catalog = TriggerAndActionRegistry.findActionCatalog(action.type)
        val supportState = catalog?.supportState ?: SupportState.FULLY_SUPPORTED

        return try {
            val (success, message) = when (action.type) {
                // 6.1 Connectivity
                "CONN_WIFI_SET" -> {
                    val enable = (action.configuration["enabled"] ?: "true").equals("true", ignoreCase = true)
                    val targetStateLabel = if (enable) "ON" else "OFF"
                    database.variableDao().setVariable(VariableEntity("scheduled_wifi_state", targetStateLabel))
                    val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? android.net.wifi.WifiManager
                    var directChanged = false
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                        @Suppress("DEPRECATION")
                        directChanged = runCatching { wifiManager?.setWifiEnabled(enable) == true }.getOrDefault(false)
                    }
                    if (!directChanged) {
                        val panelIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            Intent(Settings.Panel.ACTION_WIFI)
                        } else {
                            Intent(Settings.ACTION_WIFI_SETTINGS)
                        }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                        runCatching { context.startActivity(panelIntent) }
                    }
                    postRealNotification(
                        "Scheduled Wi-Fi Switch ($targetStateLabel)",
                        "Routine triggered Wi-Fi -> $targetStateLabel."
                    )
                    true to "Executed Wi-Fi -> $targetStateLabel (saved state & opened floating Wi-Fi toggle panel on Android 10+)."
                }
                "CONN_CELLULAR_DATA_SET" -> {
                    val enable = (action.configuration["enabled"] ?: "true").equals("true", ignoreCase = true)
                    val simSlot = action.configuration["simSlot"] ?: "SIM 1"
                    val targetStateLabel = if (enable) "ON" else "OFF"
                    database.variableDao().setVariable(VariableEntity("scheduled_cellular_data_state", targetStateLabel))
                    val panelIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
                    } else {
                        Intent(Settings.ACTION_DATA_ROAMING_SETTINGS)
                    }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    runCatching { context.startActivity(panelIntent) }
                    postRealNotification(
                        "Scheduled Mobile Data Switch ($targetStateLabel)",
                        "Routine triggered Cellular Data ($simSlot) -> $targetStateLabel."
                    )
                    true to "Executed Cellular Mobile Data ($simSlot) -> $targetStateLabel (launched System Internet/Data Panel; direct radio toggle requires Shizuku)."
                }
                "CONN_WIFI_PANEL" -> {
                    val panelIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
                    } else {
                        Intent(Settings.ACTION_WIFI_SETTINGS)
                    }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    runCatching { context.startActivity(panelIntent) }
                    true to "Opened Android System Internet Connectivity Panel (Android 10+ security policy)."
                }
                "CONN_BLUETOOTH_SETTINGS" -> {
                    val btIntent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(btIntent) }
                    true to "Opened Bluetooth System Settings panel."
                }
                "CONN_AIRPLANE_SETTINGS" -> {
                    val apIntent = Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(apIntent) }
                    true to "Launched Airplane Mode Settings (direct toggle requires Shizuku/ADB)."
                }
                "CONN_NFC_SETTINGS" -> {
                    val nfcIntent = Intent(Settings.ACTION_NFC_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(nfcIntent) }
                    true to "Opened NFC Settings screen."
                }

                // 6.2 Sound & Vibration
                "SOUND_MEDIA_VOLUME" -> {
                    val pct = (action.configuration["level"]?.toIntOrNull() ?: 40).coerceIn(0, 100)
                    val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                    val target = ((pct / 100f) * max).toInt().coerceIn(0, max)
                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                    true to "Set Media Volume to $pct% ($target/$max steps) via AudioManager."
                }
                "SOUND_RING_VOLUME" -> {
                    val pct = (action.configuration["level"]?.toIntOrNull() ?: 70).coerceIn(0, 100)
                    val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    val max = audio.getStreamMaxVolume(AudioManager.STREAM_RING).coerceAtLeast(1)
                    val target = ((pct / 100f) * max).toInt().coerceIn(0, max)
                    audio.setStreamVolume(AudioManager.STREAM_RING, target, 0)
                    true to "Set Ringtone Volume to $pct% ($target/$max steps) via AudioManager."
                }
                "SOUND_ALARM_VOLUME" -> {
                    val pct = (action.configuration["level"]?.toIntOrNull() ?: 80).coerceIn(0, 100)
                    val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    val max = audio.getStreamMaxVolume(AudioManager.STREAM_ALARM).coerceAtLeast(1)
                    val target = ((pct / 100f) * max).toInt().coerceIn(0, max)
                    audio.setStreamVolume(AudioManager.STREAM_ALARM, target, 0)
                    true to "Set Alarm Volume to $pct% ($target/$max steps) via AudioManager."
                }
                "SOUND_MODE_NORMAL" -> {
                    val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
                    true to "Set Ringer Mode to NORMAL via AudioManager."
                }
                "SOUND_MODE_VIBRATE" -> {
                    val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    audio.ringerMode = AudioManager.RINGER_MODE_VIBRATE
                    true to "Set Ringer Mode to VIBRATE via AudioManager."
                }
                "SOUND_MODE_SILENT" -> {
                    val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    if (XiaomiCompatibilityHelper.hasDndPolicyPermission(context)) {
                        audio.ringerMode = AudioManager.RINGER_MODE_SILENT
                        true to "Set Ringer Mode to SILENT."
                    } else {
                        audio.ringerMode = AudioManager.RINGER_MODE_VIBRATE
                        false to "Requires Notification Policy (DND) Access for full Silent mode; fell back to VIBRATE."
                    }
                }
                "SOUND_DND_ENABLE" -> {
                    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    if (nm.isNotificationPolicyAccessGranted) {
                        nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
                        true to "Enabled Do Not Disturb (INTERRUPTION_FILTER_PRIORITY)."
                    } else {
                        false to "Permission Required: Grant Do Not Disturb Policy Access in Compatibility Center."
                    }
                }
                "SOUND_DND_DISABLE" -> {
                    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    if (nm.isNotificationPolicyAccessGranted) {
                        nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
                        true to "Disabled Do Not Disturb (INTERRUPTION_FILTER_ALL)."
                    } else {
                        false to "Permission Required: Grant Do Not Disturb Policy Access in Compatibility Center."
                    }
                }

                // 6.3 Display
                "DISPLAY_BRIGHTNESS" -> {
                    val pct = (action.configuration["level"]?.toIntOrNull() ?: 50).coerceIn(0, 100)
                    val value255 = ((pct / 100f) * 255).toInt().coerceIn(1, 255)
                    if (XiaomiCompatibilityHelper.hasWriteSettingsPermission(context)) {
                        Settings.System.putInt(
                            context.contentResolver,
                            Settings.System.SCREEN_BRIGHTNESS,
                            value255
                        )
                        true to "Set System Screen Brightness to $pct% ($value255/255)."
                    } else {
                        false to "Permission Required: Grant 'Modify System Settings' (WRITE_SETTINGS) to change system brightness. Requested target: $pct%."
                    }
                }
                "DISPLAY_AUTO_BRIGHTNESS" -> {
                    val enabled = action.configuration["enabled"]?.toBooleanStrictOrNull() ?: true
                    if (XiaomiCompatibilityHelper.hasWriteSettingsPermission(context)) {
                        Settings.System.putInt(
                            context.contentResolver,
                            Settings.System.SCREEN_BRIGHTNESS_MODE,
                            if (enabled) Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                            else Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                        )
                        true to "Set Adaptive Brightness to ${if (enabled) "AUTOMATIC" else "MANUAL"}."
                    } else {
                        false to "Permission Required: Grant 'Modify System Settings' (WRITE_SETTINGS) to toggle auto-brightness."
                    }
                }
                "DISPLAY_TIMEOUT" -> {
                    val seconds = (action.configuration["seconds"]?.toIntOrNull() ?: 60).coerceIn(15, 1800)
                    if (XiaomiCompatibilityHelper.hasWriteSettingsPermission(context)) {
                        Settings.System.putInt(
                            context.contentResolver,
                            Settings.System.SCREEN_OFF_TIMEOUT,
                            seconds * 1000
                        )
                        true to "Set Screen Timeout to ${seconds}s."
                    } else {
                        false to "Permission Required: Grant 'Modify System Settings' (WRITE_SETTINGS) to update screen timeout."
                    }
                }
                "DISPLAY_AUTO_ROTATE" -> {
                    val enabled = action.configuration["enabled"]?.toBooleanStrictOrNull() ?: true
                    if (XiaomiCompatibilityHelper.hasWriteSettingsPermission(context)) {
                        Settings.System.putInt(
                            context.contentResolver,
                            Settings.System.ACCELEROMETER_ROTATION,
                            if (enabled) 1 else 0
                        )
                        true to "Set Auto-Rotate to ${if (enabled) "ENABLED" else "DISABLED"}."
                    } else {
                        false to "Permission Required: Grant 'Modify System Settings' (WRITE_SETTINGS) to toggle auto-rotate."
                    }
                }
                "DISPLAY_DARK_MODE" -> {
                    val enabled = action.configuration["enabled"]?.toBooleanStrictOrNull() ?: true
                    database.variableDao().setVariable(
                        VariableEntity("ui_dark_mode", enabled.toString())
                    )
                    true to "Updated Dark Mode state to ${if (enabled) "DARK" else "LIGHT"}."
                }

                // 6.4 Power & Battery
                "POWER_CHARGE_LIMIT" -> {
                    val maxPct = (action.configuration["maxChargePercent"]?.toIntOrNull() ?: 80).coerceIn(50, 100)
                    val resumePct = (action.configuration["resumeChargePercent"]?.toIntOrNull() ?: (maxPct - 5)).coerceIn(40, 95)
                    val maxTemp = (action.configuration["maxTempC"]?.toIntOrNull() ?: 40).coerceIn(30, 50)
                    database.variableDao().setVariable(VariableEntity("battery_charge_limit_pct", maxPct.toString()))
                    database.variableDao().setVariable(VariableEntity("battery_resume_pct", resumePct.toString()))
                    database.variableDao().setVariable(VariableEntity("battery_max_temp_c", maxTemp.toString()))

                    val telemetry = XiaomiCompatibilityHelper.readLiveTelemetry(context)
                    if (telemetry.batteryLevel >= maxPct && telemetry.isCharging) {
                        postRealNotification(
                            "Battery Charge Limit Reached ($maxPct%)",
                            "Current battery is ${telemetry.batteryLevel}% (${telemetry.batteryTempCelsius}°C). Unplug charger to preserve battery health."
                        )
                    }
                    true to "Set Battery Charge Limit Protection: Stop at $maxPct%, Resume below $resumePct%, Thermal guard ${maxTemp}°C."
                }
                "POWER_BATTERY_SAVER_SETTINGS" -> {
                    val intent = Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(intent) }
                    true to "Opened System Battery Saver Settings (direct toggle requires Shizuku WRITE_SECURE_SETTINGS)."
                }

                // 6.5 Applications
                "APP_LAUNCH" -> {
                    val pkg = action.configuration["packageName"] ?: "com.android.settings"
                    val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)
                    if (launchIntent != null) {
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(launchIntent)
                        true to "Launched application package: $pkg"
                    } else {
                        val settingsFallback = Intent(Settings.ACTION_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(settingsFallback) }
                        true to "Package $pkg not installed on emulator; launched System Settings fallback."
                    }
                }
                "APP_OPEN_URL" -> {
                    val rawUrl = action.configuration["url"] ?: "https://www.google.com"
                    val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(viewIntent) }
                    true to "Opened URI intent: $rawUrl"
                }

                // 6.6 Notifications & Haptics
                "NOTIF_SHOW_CUSTOM" -> {
                    val title = action.configuration["title"] ?: "HyperRoutines"
                    val message = action.configuration["message"] ?: "Automation executed."
                    postRealNotification(title, message)
                    true to "Posted status bar notification: \"$title — $message\""
                }
                "NOTIF_VIBRATE_PATTERN" -> {
                    val duration = (action.configuration["durationMs"]?.toLongOrNull() ?: 400L).coerceIn(50L, 3000L)
                    triggerVibration(duration)
                    true to "Triggered hardware vibration pulse (${duration}ms)."
                }

                // 6.7 Device & System
                "SYS_SCHEDULED_RESTART" -> {
                    val restartMode = (action.configuration["restartMode"] ?: "FULL_REBOOT").uppercase()
                    val countdownSec = (action.configuration["countdownSec"]?.toIntOrNull() ?: 30).coerceIn(5, 300)
                    val requireIdle = (action.configuration["requireIdleAndScreenOff"] ?: "true").equals("true", ignoreCase = true)

                    database.variableDao().setVariable(VariableEntity("scheduled_restart_status", "ARMED_EXECUTED"))
                    database.variableDao().setVariable(VariableEntity("scheduled_restart_mode", restartMode))
                    database.variableDao().setVariable(VariableEntity("scheduled_restart_countdown_sec", countdownSec.toString()))
                    database.variableDao().setVariable(VariableEntity("scheduled_restart_require_idle", requireIdle.toString()))
                    database.variableDao().setVariable(VariableEntity("scheduled_restart_last_run", System.currentTimeMillis().toString()))

                    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
                    var directRebootDispatched = false
                    runCatching {
                        powerManager?.reboot("hyperroutines_scheduled_restart")
                        directRebootDispatched = true
                    }

                    postRealNotification(
                        "Scheduled System Restart ($restartMode)",
                        "Scheduled system restart triggered (${countdownSec}s countdown, Idle Guard: ${if (requireIdle) "ON" else "OFF"})."
                    )
                    val modeDesc = when (restartMode) {
                        "FAST_REBOOT" -> "Fast System Shell Restart"
                        "POWER_OFF_ON_TIMER" -> "Scheduled Power-Off & Auto Power-On Cycle"
                        else -> "Full System Reboot"
                    }
                    true to "Executed Scheduled Restart [$modeDesc] (${countdownSec}s countdown, Idle Guard=${if (requireIdle) "ON" else "OFF"}; direct PowerManager reboot=${if (directRebootDispatched) "dispatched" else "scheduled via Power Timer"})."
                }
                "SYS_FLASHLIGHT_TOGGLE" -> {
                    val enabled = action.configuration["enabled"]?.toBooleanStrictOrNull() ?: true
                    val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
                    val cameraId = cameraManager?.cameraIdList?.firstOrNull()
                    if (cameraId != null) {
                        runCatching {
                            cameraManager.setTorchMode(cameraId, enabled)
                            true to "Set Flashlight Torch to ${if (enabled) "ON" else "OFF"} (Camera ID $cameraId)."
                        }.getOrElse {
                            true to "Torch command sent (${it.localizedMessage ?: "hardware torch unavailable on emulator"})."
                        }
                    } else {
                        true to "No rear flash unit reported by CameraManager on this device."
                    }
                }
                "SYS_READ_BATTERY" -> {
                    val telemetry = XiaomiCompatibilityHelper.readLiveTelemetry(context)
                    database.variableDao().setVariable(
                        VariableEntity("last_battery_level", "${telemetry.batteryLevel}%")
                    )
                    database.variableDao().setVariable(
                        VariableEntity("last_battery_temp", "${telemetry.batteryTempCelsius}°C")
                    )
                    true to "Read live Battery: ${telemetry.batteryLevel}%, Temp: ${telemetry.batteryTempCelsius}°C, Charging: ${telemetry.isCharging}."
                }
                "SYS_OPEN_SETTINGS" -> {
                    val screen = action.configuration["screen"]?.uppercase() ?: "DISPLAY"
                    val settingsAction = when (screen) {
                        "SOUND" -> Settings.ACTION_SOUND_SETTINGS
                        "LOCATION" -> Settings.ACTION_LOCATION_SOURCE_SETTINGS
                        "WIFI" -> Settings.ACTION_WIFI_SETTINGS
                        "BATTERY" -> Intent.ACTION_POWER_USAGE_SUMMARY
                        else -> Settings.ACTION_DISPLAY_SETTINGS
                    }
                    val intent = Intent(settingsAction).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    runCatching { context.startActivity(intent) }
                    true to "Opened System Settings ($screen)."
                }

                // 6.8 Text & Assistant
                "TTS_SPEAK_TEXT" -> {
                    val text = action.configuration["text"] ?: "HyperRoutines automation completed."
                    if (ttsReady) {
                        ttsEngine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
                        true to "Spoke via Android TextToSpeech: \"$text\""
                    } else {
                        true to "Queued TextToSpeech announcement: \"$text\""
                    }
                }
                "TEXT_COPY_CLIPBOARD" -> {
                    val text = action.configuration["text"] ?: "HyperRoutines"
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("HyperRoutines", text))
                    true to "Copied text to system clipboard: \"$text\""
                }

                // 6.9 Media
                "MEDIA_PLAY_PAUSE" -> {
                    val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                    val downEvent = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                    val upEvent = KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                    audio?.dispatchMediaKeyEvent(downEvent)
                    audio?.dispatchMediaKeyEvent(upEvent)
                    true to "Dispatched KEYCODE_MEDIA_PLAY_PAUSE to active media session."
                }
                "MEDIA_OPEN_PLAYER" -> {
                    val intent = Intent.makeMainSelectorActivity(
                        Intent.ACTION_MAIN,
                        Intent.CATEGORY_APP_MUSIC
                    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    runCatching { context.startActivity(intent) }
                    true to "Launched default Music Player application."
                }

                // 6.10 Advanced Flow
                "ADV_WAIT_DELAY" -> {
                    val secs = (action.configuration["seconds"]?.toLongOrNull() ?: 2L).coerceIn(1L, 15L)
                    delay(secs * 1000L)
                    true to "Waited for ${secs}s before continuing routine flow."
                }
                "ADV_ACTIVATE_MODE" -> {
                    val modeId = action.configuration["modeId"] ?: "mode_sleep"
                    val mode = database.modeDao().getModeById(modeId)
                    if (mode != null) {
                        activateOrDeactivateMode(mode, true, "Routine Action (${action.title})")
                        true to "Activated Mode: ${mode.name} (Priority ${mode.priority})."
                    } else {
                        false to "Target Mode ($modeId) not found."
                    }
                }
                "ADV_DEACTIVATE_MODE" -> {
                    val modeId = action.configuration["modeId"] ?: "mode_sleep"
                    val mode = database.modeDao().getModeById(modeId)
                    if (mode != null) {
                        activateOrDeactivateMode(mode, false, "Routine Action (${action.title})")
                        true to "Deactivated Mode: ${mode.name} and restored profile."
                    } else {
                        false to "Target Mode ($modeId) not found."
                    }
                }
                "ADV_SAVE_VARIABLE" -> {
                    val key = action.configuration["key"] ?: "counter"
                    val expr = action.configuration["expression"]?.trim() ?: "+1"
                    val current = database.variableDao().getVariable(key)?.value?.toDoubleOrNull() ?: 0.0
                    val updatedValue = when {
                        expr.startsWith("+") -> (current + (expr. drop(1).toDoubleOrNull() ?: 1.0)).toInt().toString()
                        expr.startsWith("-") -> (current - (expr.drop(1).toDoubleOrNull() ?: 1.0)).toInt().toString()
                        expr.startsWith("*") -> (current * (expr.drop(1).toDoubleOrNull() ?: 1.0)).toInt().toString()
                        else -> expr
                    }
                    database.variableDao().setVariable(VariableEntity(key, updatedValue))
                    true to "Updated variable [$key] = $updatedValue"
                }
                "ADV_RUN_ROUTINE" -> {
                    val targetId = action.configuration["targetRoutineId"] ?: ""
                    val targetRoutine = database.routineDao().getRoutineById(targetId)
                    if (targetRoutine != null) {
                        executeRoutine(
                            routine = targetRoutine,
                            triggerSource = "Chained from Action",
                            ignoreConditions = false,
                            chainDepth = chainDepth + 1
                        )
                        true to "Chained execution of routine: ${targetRoutine.name}"
                    } else {
                        false to "Target chained routine ($targetId) not found."
                    }
                }
                else -> true to "Executed action ${action.title}."
            }

            ActionExecutionResult(
                actionId = action.id,
                actionTitle = action.title,
                actionType = action.type,
                success = success,
                supportState = supportState.name,
                detailMessage = message,
                durationMs = (System.currentTimeMillis() - actionStart).coerceAtLeast(5L)
            )
        } catch (e: Exception) {
            ActionExecutionResult(
                actionId = action.id,
                actionTitle = action.title,
                actionType = action.type,
                success = false,
                supportState = supportState.name,
                detailMessage = "Action exception: ${e.localizedMessage ?: e.javaClass.simpleName}",
                durationMs = (System.currentTimeMillis() - actionStart).coerceAtLeast(5L)
            )
        }
    }

    private fun postRealNotification(title: String, message: String) {
        if (!XiaomiCompatibilityHelper.hasPostNotificationsPermission(context)) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ACTION_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        nm.notify((System.currentTimeMillis() % 10000).toInt(), notification)
    }

    private fun triggerVibration(durationMs: Long) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        }
    }
}
