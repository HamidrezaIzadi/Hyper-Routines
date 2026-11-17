package com.example.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.engine.AutomationExecutionEngine
import com.example.engine.DeviceTelemetry
import com.example.engine.XiaomiCompatibilityHelper
import com.example.service.AutomationBroadcastReceiver
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import java.io.File
import java.util.Calendar
import java.util.UUID

@JsonClass(generateAdapter = true)
data class BackupPayload(
    val version: Int = 2,
    val exportedAt: Long = System.currentTimeMillis(),
    val routines: List<RoutineEntity>,
    val routineGroups: List<RoutineGroupEntity> = emptyList(),
    val modes: List<ModeEntity>,
    val savedLocations: List<SavedLocationEntity>
)

class AutomationRepository(
    private val context: Context,
    val database: HyperRoutinesDatabase,
    val engine: AutomationExecutionEngine
) {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    val routinesFlow: Flow<List<RoutineEntity>> = database.routineDao().observeAllRoutines()
    val routineGroupsFlow: Flow<List<RoutineGroupEntity>> = database.routineGroupDao().observeAllGroups()
    val modesFlow: Flow<List<ModeEntity>> = database.modeDao().observeAllModes()
    val logsFlow: Flow<List<ExecutionLogEntity>> = database.executionLogDao().observeExecutionLogs()
    val variablesFlow: Flow<List<VariableEntity>> = database.variableDao().observeAllVariables()
    val locationsFlow: Flow<List<SavedLocationEntity>> = database.savedLocationDao().observeAllLocations()

    suspend fun ensureInitialDataSeeded() {
        val currentGroups = database.routineGroupDao().getAllGroupsOnce()
        if (currentGroups.isEmpty()) {
            database.routineGroupDao().upsertAllGroups(DefaultCatalogSeed.builtInRoutineGroups())
        }
        val currentModes = database.modeDao().getAllModesOnce()
        if (currentModes.isEmpty()) {
            database.modeDao().upsertAllModes(DefaultCatalogSeed.builtInModes())
        }
        val currentRoutines = database.routineDao().getAllRoutinesOnce()
        if (currentRoutines.isEmpty()) {
            val starterRoutines = DefaultCatalogSeed.discoverTemplates().take(6).map { it.routine }
            database.routineDao().upsertAllRoutines(starterRoutines)
            database.savedLocationDao().upsertLocation(
                SavedLocationEntity("loc_home", "Home", 35.6892, 51.3890, 150f)
            )
            database.savedLocationDao().upsertLocation(
                SavedLocationEntity("loc_work", "Work Office", 35.7219, 51.3347, 200f)
            )
            database.variableDao().setVariable(VariableEntity("automation_engine_active", "true"))
            database.variableDao().setVariable(VariableEntity("routines_executed_today", "2"))

            // Seed 7 days of realistic execution logs for the Weekly Frequency Bar Chart
            val now = System.currentTimeMillis()
            val dayMs = 24L * 60L * 60L * 1000L
            val weeklySeedSpecs = listOf(
                Triple(0, "Smart Battery Charge Limit (80%)", "Charger Connected (AC)"),
                Triple(0, "Study Focus Automation", "App Opened: Docs"),
                Triple(0, "Scheduled Wi-Fi & Mobile Data", "Special Date & Exact Time"),
                Triple(1, "Sleep Automation", "Specific Time: 23:00"),
                Triple(1, "Smart Battery Charge Limit (80%)", "Battery Rises Above 80%"),
                Triple(2, "Arrive Home Comfort", "Arrive at Home Geofence"),
                Triple(2, "Low Battery Shield (< 20%)", "Battery drops below 20%"),
                Triple(2, "Study Focus Automation", "App Opened: Study App"),
                Triple(2, "Headphones Music Launcher", "Headphones Connected"),
                Triple(3, "Work Office Arrival", "Arrive at Work Geofence"),
                Triple(3, "Sleep Automation", "Specific Time: 23:00"),
                Triple(4, "Smart Battery Charge Limit (80%)", "Charger Connected (USB-C)"),
                Triple(4, "Executive Meeting Silence", "Weekdays at 10:00 AM"),
                Triple(4, "Scheduled Wi-Fi & Mobile Data", "Calendar Schedule"),
                Triple(5, "Sleep Automation", "Specific Time: 23:00"),
                Triple(5, "Headphones Music Launcher", "Headphones Connected"),
                Triple(6, "Low Battery Shield (< 20%)", "Battery drops below 20%")
            )
            weeklySeedSpecs.forEachIndexed { index, (daysAgo, rName, trSource) ->
                val ts = now - (daysAgo * dayMs) - (index * 120_000L)
                val status = if (index == 7) ExecutionStatus.SKIPPED.name else ExecutionStatus.COMPLETED.name
                database.executionLogDao().insertLog(
                    ExecutionLogEntity(
                        id = "seed_log_$index",
                        routineId = "routine_seed_$index",
                        routineName = rName,
                        startedAt = ts,
                        completedAt = ts + 85L + (index * 12L),
                        status = status,
                        triggerSource = trSource,
                        actionResults = listOf(
                            ActionExecutionResult(
                                actionId = "act_seed_$index",
                                actionTitle = "Apply System Automation Profile",
                                actionType = "SYS_ACTION",
                                success = true,
                                supportState = SupportState.FULLY_SUPPORTED.name,
                                detailMessage = "Executed cleanly on ${XiaomiCompatibilityHelper.detectHyperOsOrMiuiVersion()}",
                                durationMs = 65L
                            )
                        ),
                        errorDetails = null,
                        debugExplanation = "IF trigger [$trSource] matched → THEN actions applied in ${65 + index}ms."
                    )
                )
            }
        }
    }

    suspend fun saveRoutine(routine: RoutineEntity) {
        database.routineDao().upsertRoutine(routine.copy(updatedAt = System.currentTimeMillis()))
        scheduleExactAlarmsForRoutine(routine)
    }

    suspend fun toggleRoutineEnabled(routineId: String, enabled: Boolean) {
        database.routineDao().setRoutineEnabled(routineId, enabled)
        val routine = database.routineDao().getRoutineById(routineId)
        if (routine != null) {
            scheduleExactAlarmsForRoutine(routine)
        }
    }

    suspend fun toggleRoutineFavorite(routineId: String, isFavorite: Boolean) {
        database.routineDao().setRoutineFavorite(routineId, isFavorite)
    }

    suspend fun toggleModeFavorite(modeId: String, isFavorite: Boolean) {
        database.modeDao().setModeFavorite(modeId, isFavorite)
    }

    suspend fun configureScheduledRestart(
        enabled: Boolean,
        time: String,
        recurrenceType: String = "WEEKLY",
        daysOfWeek: String = "Sun,Wed",
        restartMode: String = "FULL_REBOOT",
        countdownSec: Int = 30,
        requireIdle: Boolean = true,
        executeNow: Boolean = false
    ): RoutineEntity {
        val cleanTime = time.trim().ifBlank { "04:00" }
        val cleanRecurrence = recurrenceType.uppercase().let {
            if (it in listOf("DAILY", "WEEKLY", "CALENDAR_DAYS")) it else "WEEKLY"
        }
        val cleanDays = daysOfWeek.trim().ifBlank { "Sun,Wed" }
        val cleanMode = restartMode.uppercase().ifBlank { "FULL_REBOOT" }

        val scheduleTitle = when (cleanRecurrence) {
            "DAILY" -> "Daily at $cleanTime"
            "CALENDAR_DAYS" -> "Calendar Days ($cleanDays) at $cleanTime"
            else -> "Weekly ($cleanDays) at $cleanTime"
        }

        val existing = database.routineDao().getRoutineById("routine_scheduled_restart")
        val routine = RoutineEntity(
            id = "routine_scheduled_restart",
            name = "Scheduled System Restart ($cleanTime)",
            description = "Scheduled System Restart ($cleanMode) — $scheduleTitle with ${countdownSec}s countdown guard.",
            iconName = "Bolt",
            colorHex = "#00F0FF",
            enabled = enabled,
            isFavorite = existing?.isFavorite ?: true,
            triggerOperator = "AND",
            triggers = listOf(
                TriggerSpec(
                    id = "tr_restart_sched_1",
                    type = "TIME_RECURRING_SCHEDULE",
                    title = scheduleTitle,
                    category = "TIME_DATE",
                    configuration = mapOf(
                        "recurrenceType" to cleanRecurrence,
                        "time" to cleanTime,
                        "daysOfWeek" to cleanDays,
                        "calendarDates" to cleanDays
                    ),
                    enabled = true
                )
            ),
            conditionGroups = listOf(
                ConditionGroup(
                    id = "cg_restart_safe",
                    operator = "AND",
                    rules = listOf(
                        ConditionRule("cr_restart_bat", "Battery Level", "GREATER_THAN", "20")
                    )
                )
            ),
            actions = listOf(
                ActionSpec(
                    id = "ac_restart_sys_1",
                    type = "SYS_SCHEDULED_RESTART",
                    title = "Scheduled System Restart ($cleanMode)",
                    category = "DEVICE_SYSTEM",
                    configuration = mapOf(
                        "restartMode" to cleanMode,
                        "countdownSec" to countdownSec.coerceIn(5, 300).toString(),
                        "requireIdleAndScreenOff" to requireIdle.toString()
                    ),
                    order = 0
                ),
                ActionSpec(
                    id = "ac_restart_notif_2",
                    type = "NOTIF_SHOW_CUSTOM",
                    title = "Pre-Reboot Countdown Notification",
                    category = "NOTIFICATIONS",
                    configuration = mapOf(
                        "title" to "Scheduled System Restart",
                        "message" to "System restart ($cleanMode) scheduled for $cleanTime ($scheduleTitle, ${countdownSec}s countdown)."
                    ),
                    order = 1
                )
            ),
            groupId = "group_productivity",
            groupName = "Productivity",
            tags = listOf("Productivity", "Battery", "Smart Home"),
            priority = 9,
            updatedAt = System.currentTimeMillis()
        )

        database.routineDao().upsertRoutine(routine)
        database.variableDao().setVariable(VariableEntity("scheduled_restart_enabled", enabled.toString()))
        database.variableDao().setVariable(VariableEntity("scheduled_restart_time", cleanTime))
        database.variableDao().setVariable(VariableEntity("scheduled_restart_recurrence", cleanRecurrence))
        database.variableDao().setVariable(VariableEntity("scheduled_restart_days", cleanDays))
        database.variableDao().setVariable(VariableEntity("scheduled_restart_mode", cleanMode))
        database.variableDao().setVariable(VariableEntity("scheduled_restart_countdown_sec", countdownSec.toString()))
        scheduleExactAlarmsForRoutine(routine)

        if (executeNow) {
            runRoutineNow(routine, "Manual Scheduled Restart Test")
        }
        return routine
    }

    suspend fun deleteRoutine(routineId: String) {
        database.routineDao().deleteRoutineById(routineId)
    }

    suspend fun saveRoutineGroup(group: RoutineGroupEntity) {
        database.routineGroupDao().upsertGroup(group)
    }

    suspend fun deleteCustomRoutineGroup(groupId: String) {
        database.routineDao().reassignRoutinesFromDeletedGroup(
            deletedGroupId = groupId,
            fallbackGroupId = "group_productivity",
            fallbackGroupName = "Productivity"
        )
        database.routineGroupDao().deleteCustomGroupById(groupId)
    }

    suspend fun assignRoutineToGroup(routine: RoutineEntity, group: RoutineGroupEntity) {
        val updatedTags = (listOf(group.name) + routine.tags)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        val updatedRoutine = routine.copy(
            groupId = group.id,
            groupName = group.name,
            tags = updatedTags,
            updatedAt = System.currentTimeMillis()
        )
        database.routineDao().upsertRoutine(updatedRoutine)
    }

    suspend fun duplicateRoutine(routine: RoutineEntity) {
        val copy = routine.copy(
            id = "routine_${UUID.randomUUID().toString().take(8)}",
            name = "${routine.name} (Copy)",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            lastExecutedAt = null,
            executionCount = 0
        )
        database.routineDao().upsertRoutine(copy)
    }

    suspend fun importTemplateToActiveRoutines(
        template: RoutineTemplate,
        enableImmediately: Boolean = true
    ): RoutineEntity {
        val now = System.currentTimeMillis()
        val imported = template.routine.copy(
            enabled = enableImmediately,
            updatedAt = now
        )
        database.routineDao().upsertRoutine(imported)
        scheduleExactAlarmsForRoutine(imported)
        return imported
    }

    suspend fun updateRoutineRecurringSchedule(
        routine: RoutineEntity,
        recurrenceType: String,
        time: String,
        daysOfWeek: String = "Mon,Tue,Wed,Thu,Fri",
        calendarDates: String = "2026-11-15"
    ): RoutineEntity {
        val normalizedRecurrence = recurrenceType.uppercase().let {
            if (it in listOf("DAILY", "WEEKLY", "CALENDAR_DAYS")) it else "DAILY"
        }
        val cleanTime = time.trim().ifBlank { "08:00" }
        val cleanDays = daysOfWeek.trim().ifBlank { "Mon,Tue,Wed,Thu,Fri" }
        val cleanDates = calendarDates.trim().ifBlank { "2026-11-15" }

        val scheduleTitle = when (normalizedRecurrence) {
            "WEEKLY" -> "Weekly ($cleanDays) at $cleanTime"
            "CALENDAR_DAYS" -> "Calendar Days ($cleanDates) at $cleanTime"
            else -> "Daily at $cleanTime"
        }

        val newScheduleTrigger = TriggerSpec(
            id = "tr_sched_${routine.id.takeLast(6)}",
            type = "TIME_RECURRING_SCHEDULE",
            title = scheduleTitle,
            category = "TIME_DATE",
            configuration = mapOf(
                "recurrenceType" to normalizedRecurrence,
                "time" to cleanTime,
                "daysOfWeek" to cleanDays,
                "calendarDates" to cleanDates,
                "date" to cleanDates.split(",").firstOrNull()?.trim().orEmpty().ifBlank { "2026-11-15" }
            ),
            enabled = true
        )

        val nonScheduleTriggers = routine.triggers.filterNot {
            it.type in listOf("TIME_RECURRING_SCHEDULE", "TIME_SPECIFIC", "TIME_WEEKDAYS", "TIME_SPECIFIC_DATETIME")
        }
        val updatedRoutine = routine.copy(
            triggers = listOf(newScheduleTrigger) + nonScheduleTriggers,
            updatedAt = System.currentTimeMillis()
        )
        database.routineDao().upsertRoutine(updatedRoutine)
        scheduleExactAlarmsForRoutine(updatedRoutine)
        return updatedRoutine
    }

    suspend fun saveMode(mode: ModeEntity) {
        database.modeDao().upsertMode(mode)
    }

    suspend fun deleteCustomMode(modeId: String) {
        database.modeDao().deleteCustomModeById(modeId)
    }

    suspend fun toggleModeActive(mode: ModeEntity, activate: Boolean, source: String = "Manual Mode Switch"): ExecutionLogEntity {
        return engine.activateOrDeactivateMode(mode, activate, source)
    }

    suspend fun runRoutineNow(routine: RoutineEntity, source: String = "Manual Execution"): ExecutionLogEntity {
        return engine.executeRoutine(
            routine = routine,
            triggerSource = source,
            ignoreConditions = source.contains("Manual", ignoreCase = true)
        )
    }

    suspend fun emergencyDisableAllAutomations() {
        database.routineDao().disableAllRoutines()
        database.modeDao().deactivateAllModes()
        database.variableDao().setVariable(VariableEntity("automation_engine_active", "false"))
        engine.restorePreviousSnapshot()
    }

    suspend fun clearExecutionHistory() {
        database.executionLogDao().clearAllLogs()
    }

    suspend fun saveLocation(location: SavedLocationEntity) {
        database.savedLocationDao().upsertLocation(location)
    }

    suspend fun deleteLocation(id: String) {
        database.savedLocationDao().deleteLocation(id)
    }

    suspend fun exportBackupJson(): String {
        val payload = BackupPayload(
            routines = database.routineDao().getAllRoutinesOnce(),
            routineGroups = database.routineGroupDao().getAllGroupsOnce(),
            modes = database.modeDao().getAllModesOnce(),
            savedLocations = database.savedLocationDao().let { emptyList() }
        )
        return moshi.adapter(BackupPayload::class.java).indent("  ").toJson(payload)
    }

    suspend fun exportRoutinesToJsonFile(): File {
        val jsonContent = exportBackupJson()
        val exportDir = File(context.cacheDir, "exports").apply {
            if (!exists()) mkdirs()
        }
        val exportFile = File(exportDir, "hyperroutines_routines_export.json")
        exportFile.writeText(jsonContent, Charsets.UTF_8)
        return exportFile
    }

    fun createShareJsonIntent(jsonFile: File, jsonContent: String): Intent {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, "HyperRoutines Room Database Export (JSON)")
            putExtra(Intent.EXTRA_TEXT, jsonContent)
            runCatching {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    jsonFile
                )
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        return Intent.createChooser(shareIntent, "Share HyperRoutines JSON Export").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    suspend fun importBackupJson(json: String): Boolean {
        return runCatching {
            val payload = moshi.adapter(BackupPayload::class.java).fromJson(json) ?: return false
            if (payload.routineGroups.isNotEmpty()) {
                database.routineGroupDao().upsertAllGroups(payload.routineGroups)
            }
            if (payload.routines.isNotEmpty()) {
                database.routineDao().upsertAllRoutines(payload.routines)
            }
            if (payload.modes.isNotEmpty()) {
                database.modeDao().upsertAllModes(payload.modes)
            }
            true
        }.getOrDefault(false)
    }

    suspend fun rescheduleAllRoutineAlarms() {
        val allRoutines = database.routineDao().getAllRoutinesOnce().filter { it.enabled }
        allRoutines.forEach { scheduleExactAlarmsForRoutine(it) }
    }

    fun scheduleExactAlarmsForRoutine(routine: RoutineEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val timeTriggers = routine.triggers.filter {
            it.enabled && (
                it.type == "TIME_RECURRING_SCHEDULE" ||
                    it.type == "TIME_SPECIFIC_DATETIME" ||
                    it.type == "TIME_SPECIFIC" ||
                    it.type == "TIME_WEEKDAYS"
                )
        }
        if (!routine.enabled || timeTriggers.isEmpty()) return

        for ((idx, trigger) in timeTriggers.withIndex()) {
            val timeStr = trigger.configuration["time"] ?: "23:00"
            val parts = timeStr.split(":")
            val hour = (parts.getOrNull(0)?.toIntOrNull() ?: 23).coerceIn(0, 23)
            val minute = (parts.getOrNull(1)?.toIntOrNull() ?: 0).coerceIn(0, 59)

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)

                if (trigger.type == "TIME_SPECIFIC_DATETIME") {
                    val dateStr = trigger.configuration["date"].orEmpty()
                    val dateParts = dateStr.split("-")
                    val year = dateParts.getOrNull(0)?.toIntOrNull()
                    val monthOneBased = dateParts.getOrNull(1)?.toIntOrNull()
                    val dayOfMonth = dateParts.getOrNull(2)?.toIntOrNull()
                    if (year != null && monthOneBased != null && dayOfMonth != null) {
                        set(Calendar.YEAR, year)
                        set(Calendar.MONTH, (monthOneBased - 1).coerceIn(0, 11))
                        set(Calendar.DAY_OF_MONTH, dayOfMonth.coerceIn(1, 31))
                    }
                    val repeatMode = trigger.configuration["repeat"] ?: "ONCE"
                    if (timeInMillis <= System.currentTimeMillis() && repeatMode.equals("DAILY", ignoreCase = true)) {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                } else {
                    if (timeInMillis <= System.currentTimeMillis()) {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
            }

            if (calendar.timeInMillis <= System.currentTimeMillis() && trigger.type == "TIME_SPECIFIC_DATETIME") {
                continue
            }

            val intent = Intent(context, AutomationBroadcastReceiver::class.java).apply {
                action = "com.example.ACTION_SCHEDULED_ROUTINE"
                putExtra("routine_id", routine.id)
                putExtra("trigger_title", trigger.title)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                routine.id.hashCode() + idx,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            runCatching {
                if (XiaomiCompatibilityHelper.hasExactAlarmPermission(context)) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
            }
        }
    }

    suspend fun evaluateEventBroadcast(eventType: String, metadata: Map<String, String> = emptyMap()) {
        val engineEnabled = database.variableDao().getVariable("automation_engine_active")?.value != "false"
        if (!engineEnabled) return

        val enabledRoutines = database.routineDao().getAllRoutinesOnce()
            .filter { it.enabled }
            .sortedByDescending { it.priority }

        val telemetry: DeviceTelemetry = XiaomiCompatibilityHelper.readLiveTelemetry(context)

        for (routine in enabledRoutines) {
            val triggerMatches = routine.triggers.filter { it.enabled }.map { trigger ->
                matchesTriggerEvent(trigger, eventType, telemetry, metadata)
            }
            if (triggerMatches.isEmpty()) continue

            val shouldFire = when (routine.triggerOperator.uppercase()) {
                "OR" -> triggerMatches.any { it }
                "NOT" -> !triggerMatches.all { it }
                else -> triggerMatches.any { it } && evaluateAllOtherStateTriggers(routine.triggers, telemetry)
            }

            if (shouldFire) {
                engine.executeRoutine(
                    routine = routine,
                    triggerSource = "Event: $eventType"
                )
            }
        }
    }

    private fun matchesTriggerEvent(
        trigger: TriggerSpec,
        eventType: String,
        telemetry: DeviceTelemetry,
        metadata: Map<String, String>
    ): Boolean {
        return when (trigger.type) {
            "CHARGING_STARTS" -> eventType == "CHARGING_STARTS"
            "CHARGING_STOPS" -> eventType == "CHARGING_STOPS"
            "BATTERY_BELOW" -> {
                val threshold = trigger.configuration["threshold"]?.toIntOrNull() ?: 20
                eventType == "BATTERY_CHANGED" && telemetry.batteryLevel < threshold
            }
            "BATTERY_ABOVE" -> {
                val threshold = trigger.configuration["threshold"]?.toIntOrNull() ?: 85
                eventType == "BATTERY_CHANGED" && telemetry.batteryLevel > threshold
            }
            "DEVICE_SCREEN_ON" -> eventType == "DEVICE_SCREEN_ON"
            "DEVICE_SCREEN_OFF" -> eventType == "DEVICE_SCREEN_OFF"
            "DEVICE_HEADPHONES_CONNECTED" -> eventType == "DEVICE_HEADPHONES_CONNECTED"
            "BT_DEVICE_CONNECTED" -> eventType == "BT_DEVICE_CONNECTED"
            "BT_DEVICE_DISCONNECTED" -> eventType == "BT_DEVICE_DISCONNECTED"
            "NOTIF_RECEIVED" -> {
                if (eventType != "NOTIF_RECEIVED") false
                else {
                    val keyword = trigger.configuration["keyword"].orEmpty()
                    val text = metadata["text"].orEmpty()
                    keyword.isBlank() || text.contains(keyword, ignoreCase = true)
                }
            }
            else -> trigger.type == eventType
        }
    }

    private fun evaluateAllOtherStateTriggers(triggers: List<TriggerSpec>, telemetry: DeviceTelemetry): Boolean {
        for (trigger in triggers) {
            when (trigger.type) {
                "BATTERY_BELOW" -> {
                    val threshold = trigger.configuration["threshold"]?.toIntOrNull() ?: 20
                    if (telemetry.batteryLevel >= threshold) return false
                }
                "CHARGING_STOPS" -> {
                    if (telemetry.isCharging) return false
                }
                "CHARGING_STARTS" -> {
                    if (!telemetry.isCharging) return false
                }
            }
        }
        return true
    }
}
