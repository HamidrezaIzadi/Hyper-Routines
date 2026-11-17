package com.example.ui

import android.app.Application
import android.content.Intent
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActionSpec
import com.example.data.AutomationRepository
import com.example.data.ConditionGroup
import com.example.data.ConditionRule
import com.example.data.DefaultCatalogSeed
import com.example.data.ExecutionLogEntity
import com.example.data.HyperRoutinesDatabase
import com.example.data.ModeEntity
import com.example.data.RoutineEntity
import com.example.data.RoutineGroupEntity
import com.example.data.RoutineTemplate
import com.example.data.SavedLocationEntity
import com.example.data.TriggerSpec
import com.example.data.VariableEntity
import com.example.engine.AutomationExecutionEngine
import com.example.engine.DeviceTelemetry
import com.example.engine.PermissionCapabilityStatus
import com.example.engine.XiaomiCompatibilityHelper
import com.example.service.AutomationForegroundService
import com.example.service.HyperRoutineWidgetProvider
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppThemeOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class MainNavTab(val route: String, val labelEn: String, val labelFa: String) {
    HOME("home", "Home", "خانه"),
    MODES("modes", "Modes", "حالت‌ها"),
    ROUTINES("routines", "Routines", "روتین‌ها"),
    DISCOVER("discover", "Discover", "کاوش"),
    HISTORY("history", "History", "تاریخچه"),
    SETTINGS("settings", "Settings", "تنظیمات")
}

class HyperRoutinesViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val database = HyperRoutinesDatabase.getInstance(appContext)
    private val engine = AutomationExecutionEngine(appContext, database)
    val repository = AutomationRepository(appContext, database, engine)

    val routines: StateFlow<List<RoutineEntity>> = repository.routinesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val routineGroups: StateFlow<List<RoutineGroupEntity>> = repository.routineGroupsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        DefaultCatalogSeed.builtInRoutineGroups()
    )

    val modes: StateFlow<List<ModeEntity>> = repository.modesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val executionLogs: StateFlow<List<ExecutionLogEntity>> = repository.logsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val variables: StateFlow<List<VariableEntity>> = repository.variablesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val savedLocations: StateFlow<List<SavedLocationEntity>> = repository.locationsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _selectedTab = MutableStateFlow(MainNavTab.HOME)
    val selectedTab: StateFlow<MainNavTab> = _selectedTab.asStateFlow()

    private val _editingRoutine = MutableStateFlow<RoutineEntity?>(null)
    val editingRoutine: StateFlow<RoutineEntity?> = _editingRoutine.asStateFlow()

    private val _editingMode = MutableStateFlow<ModeEntity?>(null)
    val editingMode: StateFlow<ModeEntity?> = _editingMode.asStateFlow()

    private val _showCompatibilityCenter = MutableStateFlow(false)
    val showCompatibilityCenter: StateFlow<Boolean> = _showCompatibilityCenter.asStateFlow()

    private val _telemetry = MutableStateFlow(XiaomiCompatibilityHelper.readLiveTelemetry(appContext))
    val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()

    private val _permissions = MutableStateFlow(XiaomiCompatibilityHelper.evaluateAllPermissions(appContext))
    val permissions: StateFlow<List<PermissionCapabilityStatus>> = _permissions.asStateFlow()

    private val _engineActive = MutableStateFlow(true)
    val engineActive: StateFlow<Boolean> = _engineActive.asStateFlow()

    private val _foregroundServiceEnabled = MutableStateFlow(false)
    val foregroundServiceEnabled: StateFlow<Boolean> = _foregroundServiceEnabled.asStateFlow()

    private val _themeOption = MutableStateFlow(AppThemeOption.DARK)
    val themeOption: StateFlow<AppThemeOption> = _themeOption.asStateFlow()

    private val _dynamicColor = MutableStateFlow(false)
    val dynamicColor: StateFlow<Boolean> = _dynamicColor.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.ENGLISH)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _exportedJsonPreview = MutableStateFlow<String?>(null)
    val exportedJsonPreview: StateFlow<String?> = _exportedJsonPreview.asStateFlow()

    val discoverTemplates: List<RoutineTemplate> = DefaultCatalogSeed.discoverTemplates()

    init {
        viewModelScope.launch {
            repository.ensureInitialDataSeeded()
            repository.rescheduleAllRoutineAlarms()
            refreshTelemetryAndPermissions()
        }
        viewModelScope.launch {
            while (true) {
                delay(4000L)
                refreshTelemetryAndPermissions()
            }
        }
    }

    fun refreshTelemetryAndPermissions() {
        _telemetry.value = XiaomiCompatibilityHelper.readLiveTelemetry(appContext)
        _permissions.value = XiaomiCompatibilityHelper.evaluateAllPermissions(appContext)
    }

    fun selectTab(tab: MainNavTab) {
        _selectedTab.value = tab
    }

    fun openCompatibilityCenter(open: Boolean) {
        refreshTelemetryAndPermissions()
        _showCompatibilityCenter.value = open
    }

    fun setThemeOption(option: AppThemeOption) {
        _themeOption.value = option
    }

    fun setDynamicColor(enabled: Boolean) {
        _dynamicColor.value = enabled
    }

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
    }

    fun dismissBanner() {
        _statusBannerMessage.value = null
    }

    fun showBanner(message: String) {
        _statusBannerMessage.value = message
    }

    fun toggleEngineActive(active: Boolean) {
        _engineActive.value = active
        viewModelScope.launch {
            database.variableDao().setVariable(VariableEntity("automation_engine_active", active.toString()))
            HyperRoutineWidgetProvider.refreshAllWidgets(appContext)
            showBanner(
                if (active) "HyperRoutines Automation Engine is now ACTIVE."
                else "Automation Engine PAUSED. Scheduled and event triggers are suspended."
            )
        }
    }

    fun toggleForegroundMonitoringService(enable: Boolean) {
        _foregroundServiceEnabled.value = enable
        val serviceIntent = Intent(appContext, AutomationForegroundService::class.java)
        runCatching {
            if (enable) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appContext.startForegroundService(serviceIntent)
                } else {
                    appContext.startService(serviceIntent)
                }
                showBanner("Persistent Foreground Monitoring Service started.")
            } else {
                appContext.stopService(serviceIntent)
                showBanner("Persistent Foreground Monitoring Service stopped.")
            }
        }
    }

    fun startNewRoutineEditor() {
        val blank = RoutineEntity(
            id = "routine_${UUID.randomUUID().toString().take(8)}",
            name = "Custom HyperRoutine",
            description = "IF trigger & condition rules match THEN execute system actions",
            iconName = "AutoAwesome",
            colorHex = "#38BDF8",
            enabled = true,
            triggerOperator = "AND",
            triggers = listOf(
                TriggerSpec(
                    id = "tr_${UUID.randomUUID().toString().take(6)}",
                    type = "CHARGING_STARTS",
                    title = "Charging Starts (AC / USB / Wireless)",
                    category = "BATTERY_POWER",
                    configuration = mapOf("source" to "ANY")
                )
            ),
            conditionGroups = listOf(
                ConditionGroup(
                    id = "cg_${UUID.randomUUID().toString().take(6)}",
                    operator = "AND",
                    rules = listOf(
                        ConditionRule(
                            id = "cr_${UUID.randomUUID().toString().take(6)}",
                            leftOperand = "Battery Level",
                            comparison = "LESS_THAN",
                            rightOperand = "90"
                        )
                    )
                )
            ),
            actions = listOf(
                ActionSpec(
                    id = "ac_${UUID.randomUUID().toString().take(6)}",
                    type = "NOTIF_SHOW_CUSTOM",
                    title = "Show Custom Notification",
                    category = "NOTIFICATIONS",
                    configuration = mapOf("title" to "HyperRoutine Active", "message" to "Charger connected & verified."),
                    order = 0
                )
            ),
            groupId = "group_productivity",
            groupName = "Productivity",
            tags = listOf("Productivity", "Battery", "Home"),
            priority = 6
        )
        _editingRoutine.value = blank
    }

    fun editExistingRoutine(routine: RoutineEntity) {
        _editingRoutine.value = routine
    }

    fun editTemplateBeforeSaving(template: RoutineTemplate) {
        val cloned = template.routine.copy(
            id = "routine_${UUID.randomUUID().toString().take(8)}",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        _editingRoutine.value = cloned
    }

    fun closeRoutineEditor() {
        _editingRoutine.value = null
    }

    fun saveRoutineFromEditor(routine: RoutineEntity) {
        viewModelScope.launch {
            repository.saveRoutine(routine)
            _editingRoutine.value = null
            showBanner("Saved routine \"${routine.name}\" & scheduled triggers.")
        }
    }

    fun updateRoutineTags(routine: RoutineEntity, updatedTags: List<String>) {
        viewModelScope.launch {
            val normalized = updatedTags.map { it.trim() }.filter { it.isNotEmpty() }.distinct().ifEmpty { listOf("Productivity") }
            val updated = routine.copy(tags = normalized, updatedAt = System.currentTimeMillis())
            repository.saveRoutine(updated)
            showBanner("Updated categories for \"${routine.name}\": ${normalized.joinToString(", ")}")
        }
    }

    fun assignRoutineToGroup(routine: RoutineEntity, group: RoutineGroupEntity) {
        viewModelScope.launch {
            repository.assignRoutineToGroup(routine, group)
            showBanner("Moved \"${routine.name}\" to group \"${group.name}\".")
        }
    }

    fun createRoutineGroup(name: String, description: String, iconName: String = "Work", colorHex: String = "#38BDF8") {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            val slug = cleanName.lowercase().replace("[^a-z0-9]+".toRegex(), "_").trim('_')
            val group = RoutineGroupEntity(
                id = "group_custom_${slug}_${UUID.randomUUID().toString().take(4)}",
                name = cleanName,
                nameFa = cleanName,
                description = description.ifBlank { "Custom user routine group" },
                iconName = iconName,
                colorHex = colorHex,
                isBuiltIn = false,
                displayOrder = 50
            )
            repository.saveRoutineGroup(group)
            showBanner("Created routine group \"$cleanName\" in Room database.")
        }
    }

    fun deleteCustomRoutineGroup(group: RoutineGroupEntity) {
        if (group.isBuiltIn) return
        viewModelScope.launch {
            repository.deleteCustomRoutineGroup(group.id)
            showBanner("Deleted custom group \"${group.name}\".")
        }
    }

    fun toggleRoutineEnabled(routine: RoutineEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleRoutineEnabled(routine.id, enabled)
        }
    }

    fun toggleRoutineFavorite(routine: RoutineEntity) {
        val nextFav = !routine.isFavorite
        viewModelScope.launch {
            repository.toggleRoutineFavorite(routine.id, nextFav)
            showBanner(
                if (nextFav) "Pinned \"${routine.name}\" to Favorites."
                else "Removed \"${routine.name}\" from Favorites."
            )
        }
    }

    fun toggleModeFavorite(mode: ModeEntity) {
        val nextFav = !mode.isFavorite
        viewModelScope.launch {
            repository.toggleModeFavorite(mode.id, nextFav)
            showBanner(
                if (nextFav) "Pinned mode \"${mode.name}\" to Favorites."
                else "Removed mode \"${mode.name}\" from Favorites."
            )
        }
    }

    fun configureScheduledRestart(
        enabled: Boolean,
        time: String,
        recurrenceType: String,
        daysOfWeek: String,
        restartMode: String,
        countdownSec: Int = 30,
        requireIdle: Boolean = true,
        executeNow: Boolean = false
    ) {
        viewModelScope.launch {
            val routine = repository.configureScheduledRestart(
                enabled = enabled,
                time = time,
                recurrenceType = recurrenceType,
                daysOfWeek = daysOfWeek,
                restartMode = restartMode,
                countdownSec = countdownSec,
                requireIdle = requireIdle,
                executeNow = executeNow
            )
            refreshTelemetryAndPermissions()
            showBanner(
                if (executeNow) "Executed & scheduled System Restart ($restartMode) for $time ($recurrenceType)."
                else if (enabled) "Armed Scheduled Restart ($restartMode) at $time ($recurrenceType: $daysOfWeek)."
                else "Paused Scheduled System Restart (${routine.name})."
            )
        }
    }

    fun importTemplateToActive(template: RoutineTemplate) {
        viewModelScope.launch {
            val imported = repository.importTemplateToActiveRoutines(template, enableImmediately = true)
            showBanner("Imported \"${template.titleEn}\" into Active Routines (${imported.name}).")
        }
    }

    fun updateRoutineRecurringSchedule(
        routine: RoutineEntity,
        recurrenceType: String,
        time: String,
        daysOfWeek: String,
        calendarDates: String
    ) {
        viewModelScope.launch {
            val updated = repository.updateRoutineRecurringSchedule(
                routine = routine,
                recurrenceType = recurrenceType,
                time = time,
                daysOfWeek = daysOfWeek,
                calendarDates = calendarDates
            )
            showBanner("Updated recurring schedule for \"${updated.name}\" ($recurrenceType at $time).")
        }
    }

    fun scheduleWifiAndCellularAtDateTime(
        date: String,
        time: String,
        wifiOn: Boolean,
        cellularOn: Boolean,
        simSlot: String = "SIM 1",
        repeat: String = "ONCE",
        executeNow: Boolean = false
    ) {
        viewModelScope.launch {
            val wifiLabel = if (wifiOn) "ON" else "OFF"
            val cellLabel = if (cellularOn) "ON" else "OFF"
            val routine = RoutineEntity(
                id = "routine_scheduled_net_${date.replace("-", "")}_${time.replace(":", "")}",
                name = "Wi-Fi $wifiLabel & Cellular $cellLabel ($date $time)",
                description = "IF Special Date $date at $time ($repeat) → Turn Wi-Fi $wifiLabel & Cellular Data $cellLabel ($simSlot)",
                iconName = "Wifi",
                colorHex = "#38BDF8",
                enabled = true,
                triggerOperator = "AND",
                triggers = listOf(
                    TriggerSpec(
                        id = "tr_net_dt_${UUID.randomUUID().toString().take(5)}",
                        type = "TIME_SPECIFIC_DATETIME",
                        title = "Special Date & Exact Time",
                        category = "TIME_SCHEDULE",
                        configuration = mapOf(
                            "date" to date,
                            "time" to time,
                            "repeat" to repeat
                        )
                    )
                ),
                conditionGroups = emptyList(),
                actions = listOf(
                    ActionSpec(
                        id = "ac_wifi_${UUID.randomUUID().toString().take(5)}",
                        type = "CONN_WIFI_SET",
                        title = "Turn Wi-Fi ON / OFF",
                        category = "CONNECTIVITY",
                        configuration = mapOf(
                            "enabled" to wifiOn.toString(),
                            "ssid" to "ANY"
                        ),
                        order = 0
                    ),
                    ActionSpec(
                        id = "ac_cell_${UUID.randomUUID().toString().take(5)}",
                        type = "CONN_CELLULAR_DATA_SET",
                        title = "Turn Cellular / Mobile Data ON / OFF",
                        category = "CONNECTIVITY",
                        configuration = mapOf(
                            "enabled" to cellularOn.toString(),
                            "simSlot" to simSlot
                        ),
                        order = 1
                    ),
                    ActionSpec(
                        id = "ac_notif_${UUID.randomUUID().toString().take(5)}",
                        type = "NOTIF_SHOW_CUSTOM",
                        title = "Show Custom Notification",
                        category = "NOTIFICATIONS",
                        configuration = mapOf(
                            "title" to "Scheduled Connectivity Switch",
                            "message" to "Applied Wi-Fi $wifiLabel & Cellular Data $cellLabel ($simSlot) for $date $time."
                        ),
                        order = 2
                    )
                ),
                tags = listOf("Connectivity", "Home"),
                priority = 9
            )
            repository.saveRoutine(routine)
            database.variableDao().setVariable(VariableEntity("scheduled_net_date", date))
            database.variableDao().setVariable(VariableEntity("scheduled_net_time", time))
            database.variableDao().setVariable(VariableEntity("scheduled_wifi_target", wifiLabel))
            database.variableDao().setVariable(VariableEntity("scheduled_cellular_target", "$cellLabel ($simSlot)"))
            if (executeNow) {
                repository.runRoutineNow(routine, "Special Date & Time Quick Test ($date $time)")
                refreshTelemetryAndPermissions()
                showBanner("Executed & scheduled Wi-Fi $wifiLabel + Cellular $cellLabel ($simSlot) for $date at $time.")
            } else {
                showBanner("Scheduled Wi-Fi $wifiLabel + Cellular $cellLabel ($simSlot) on $date at $time ($repeat).")
            }
        }
    }

    fun runRoutineNow(routine: RoutineEntity, source: String = "Manual Run Button") {
        viewModelScope.launch {
            val log = repository.runRoutineNow(routine, source)
            refreshTelemetryAndPermissions()
            HyperRoutineWidgetProvider.refreshAllWidgets(appContext)
            val failedCount = log.actionResults.count { !it.success }
            if (failedCount == 0) {
                showBanner("Executed \"${routine.name}\" (${log.actionResults.size} actions completed).")
            } else {
                showBanner("Executed \"${routine.name}\" with $failedCount permission notice(s). Check History.")
            }
        }
    }

    fun duplicateRoutine(routine: RoutineEntity) {
        viewModelScope.launch {
            repository.duplicateRoutine(routine)
            showBanner("Duplicated \"${routine.name}\".")
        }
    }

    fun deleteRoutine(routine: RoutineEntity) {
        viewModelScope.launch {
            repository.deleteRoutine(routine.id)
            showBanner("Deleted \"${routine.name}\".")
        }
    }

    fun startNewCustomModeEditor() {
        _editingMode.value = ModeEntity(
            id = "mode_${UUID.randomUUID().toString().take(8)}",
            name = "Custom Focus Mode",
            nameFa = "حالت تمرکز سفارشی",
            description = "Custom device profile with priority conflict management and automatic state restoration.",
            iconName = "Tune",
            colorHex = "#38BDF8",
            isActive = false,
            isBuiltIn = false,
            priority = 7,
            expirationMinutes = 60,
            dndEnabled = true,
            soundMode = "VIBRATE",
            brightnessLevel = 50,
            mediaVolume = 25,
            ringVolume = 0
        )
    }

    fun openModeEditor(mode: ModeEntity) {
        _editingMode.value = mode
    }

    fun closeModeEditor() {
        _editingMode.value = null
    }

    fun saveModeFromEditor(mode: ModeEntity) {
        viewModelScope.launch {
            repository.saveMode(mode)
            _editingMode.value = null
            showBanner("Saved Mode profile \"${mode.name}\".")
        }
    }

    fun deleteCustomMode(mode: ModeEntity) {
        viewModelScope.launch {
            repository.deleteCustomMode(mode.id)
            showBanner("Deleted custom mode \"${mode.name}\".")
        }
    }

    fun toggleModeActive(mode: ModeEntity) {
        viewModelScope.launch {
            val nextState = !mode.isActive
            repository.toggleModeActive(mode, nextState, "Manual Mode Toggle")
            refreshTelemetryAndPermissions()
            HyperRoutineWidgetProvider.refreshAllWidgets(appContext)
            showBanner(
                if (nextState) "Activated ${mode.name} (Priority ${mode.priority})."
                else "Deactivated ${mode.name} & restored previous system settings."
            )
        }
    }

    fun emergencyDisableAll() {
        viewModelScope.launch {
            repository.emergencyDisableAllAutomations()
            _engineActive.value = false
            refreshTelemetryAndPermissions()
            HyperRoutineWidgetProvider.refreshAllWidgets(appContext)
            showBanner("Emergency Stop: Disabled all routines, deactivated all modes, and restored system snapshot.")
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearExecutionHistory()
            showBanner("Execution history cleared.")
        }
    }

    fun triggerSimulatedSystemBroadcastForTest(eventType: String) {
        viewModelScope.launch {
            repository.evaluateEventBroadcast(eventType)
            refreshTelemetryAndPermissions()
            showBanner("Dispatched event [$eventType] to Automation Engine.")
        }
    }

    fun saveVariable(key: String, value: String) {
        viewModelScope.launch {
            database.variableDao().setVariable(VariableEntity(key, value))
            showBanner("Saved variable [$key] = $value")
        }
    }

    fun addSavedLocation(label: String, lat: Double, lng: Double, radius: Float) {
        viewModelScope.launch {
            repository.saveLocation(
                SavedLocationEntity(
                    id = "loc_${UUID.randomUUID().toString().take(6)}",
                    label = label,
                    latitude = lat,
                    longitude = lng,
                    radiusMeters = radius
                )
            )
            showBanner("Saved Geofence Location \"$label\" (${radius.toInt()}m).")
        }
    }

    fun deleteSavedLocation(id: String) {
        viewModelScope.launch {
            repository.deleteLocation(id)
        }
    }

    fun generateBackupJson() {
        viewModelScope.launch {
            val file = repository.exportRoutinesToJsonFile()
            _exportedJsonPreview.value = file.readText(Charsets.UTF_8)
            showBanner("Exported Room routines to ${file.name} (${file.length()} bytes).")
        }
    }

    fun exportAndShareRoutinesJsonFile(activityContext: android.content.Context = appContext) {
        viewModelScope.launch {
            val jsonFile = repository.exportRoutinesToJsonFile()
            val jsonContent = jsonFile.readText(Charsets.UTF_8)
            _exportedJsonPreview.value = jsonContent
            val chooserIntent = repository.createShareJsonIntent(jsonFile, jsonContent)
            runCatching {
                activityContext.startActivity(chooserIntent)
            }
            showBanner("Serialized ${routines.value.size} routines to ${jsonFile.name} & opened Share sheet.")
        }
    }

    fun closeBackupPreview() {
        _exportedJsonPreview.value = null
    }

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val ok = repository.importBackupJson(json)
            showBanner(
                if (ok) "Successfully imported routines and modes from JSON backup."
                else "Invalid JSON backup format."
            )
        }
    }

    fun handleIncomingShortcutIntent(action: String?) {
        when (action) {
            "com.example.ACTION_SHORTCUT_CREATE_ROUTINE" -> {
                _selectedTab.value = MainNavTab.ROUTINES
                startNewRoutineEditor()
            }
            "com.example.ACTION_SHORTCUT_SLEEP_MODE" -> {
                _selectedTab.value = MainNavTab.MODES
                viewModelScope.launch {
                    val sleep = database.modeDao().getModeById("mode_sleep")
                    if (sleep != null) {
                        toggleModeActive(sleep)
                    }
                }
            }
            "com.example.ACTION_SHORTCUT_PAUSE_ALL" -> {
                emergencyDisableAll()
            }
        }
    }
}
