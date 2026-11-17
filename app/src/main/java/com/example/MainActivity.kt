package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engine.XiaomiCompatibilityHelper
import com.example.ui.HyperRoutinesViewModel
import com.example.ui.MainNavTab
import com.example.ui.screens.CompatibilityCenterModal
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ModesScreen
import com.example.ui.screens.RoutinesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.HyperRoutinesTheme

class MainActivity : ComponentActivity() {

    private val viewModel: HyperRoutinesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleIncomingShortcutIntent(intent?.action)

        setContent {
            val themeOption by viewModel.themeOption.collectAsStateWithLifecycle()
            val dynamicColor by viewModel.dynamicColor.collectAsStateWithLifecycle()
            val language by viewModel.language.collectAsStateWithLifecycle()

            HyperRoutinesTheme(
                themeOption = themeOption,
                dynamicColor = dynamicColor,
                language = language
            ) {
                HyperRoutinesAppShell(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HyperRoutinesAppShell(viewModel: HyperRoutinesViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val routineGroups by viewModel.routineGroups.collectAsStateWithLifecycle()
    val modes by viewModel.modes.collectAsStateWithLifecycle()
    val logs by viewModel.executionLogs.collectAsStateWithLifecycle()
    val variables by viewModel.variables.collectAsStateWithLifecycle()
    val savedLocations by viewModel.savedLocations.collectAsStateWithLifecycle()
    val editingRoutine by viewModel.editingRoutine.collectAsStateWithLifecycle()
    val editingMode by viewModel.editingMode.collectAsStateWithLifecycle()
    val showCompatibility by viewModel.showCompatibilityCenter.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val engineActive by viewModel.engineActive.collectAsStateWithLifecycle()
    val fgsEnabled by viewModel.foregroundServiceEnabled.collectAsStateWithLifecycle()
    val themeOption by viewModel.themeOption.collectAsStateWithLifecycle()
    val dynamicColor by viewModel.dynamicColor.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()
    val exportedJson by viewModel.exportedJsonPreview.collectAsStateWithLifecycle()

    val isPersian = language == AppLanguage.PERSIAN

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshTelemetryAndPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshTelemetryAndPermissions()
        viewModel.showBanner(
            if (granted) "Notification permission granted."
            else "Notification permission denied."
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshTelemetryAndPermissions()
    }

    if (selectedTab != MainNavTab.HOME && editingRoutine == null && editingMode == null && !showCompatibility) {
        BackHandler {
            viewModel.selectTab(MainNavTab.HOME)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isPersian) "هایپر روتین" else "HyperRoutines",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (engineActive) Color(0xFF10B981).copy(alpha = 0.16f)
                                        else Color(0xFF64748B).copy(alpha = 0.20f)
                                    )
                                    .padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (engineActive) Color(0xFF10B981) else Color(0xFF94A3B8))
                                )
                                Text(
                                    text = if (isPersian) {
                                        if (engineActive) "فعال" else "متوقف"
                                    } else {
                                        if (engineActive) "Active" else "Paused"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (engineActive) Color(0xFF34D399) else Color(0xFFCBD5E1)
                                )
                            }
                        }
                    },
                    actions = {
                        Text(
                            text = if (isPersian) "EN" else "فا",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                .clickable {
                                    viewModel.setLanguage(
                                        if (isPersian) AppLanguage.ENGLISH else AppLanguage.PERSIAN
                                    )
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("topbar_lang_toggle")
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavigationRail && !showCompatibility) {
                    NavigationBar(
                        modifier = Modifier.testTag("main_bottom_nav")
                    ) {
                        MainNavTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    viewModel.closeRoutineEditor()
                                    viewModel.closeModeEditor()
                                    viewModel.selectTab(tab)
                                },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (isPersian) tab.labelFa else tab.labelEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail && !showCompatibility) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainNavTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    viewModel.closeRoutineEditor()
                                    viewModel.closeModeEditor()
                                    viewModel.selectTab(tab)
                                },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.labelEn
                                    )
                                },
                                label = {
                                    Text(if (isPersian) tab.labelFa else tab.labelEn)
                                }
                            )
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    AnimatedVisibility(visible = bannerMessage != null) {
                        val msg = bannerMessage.orEmpty()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0C4A6E))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { viewModel.dismissBanner() },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Dismiss Banner",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    if (showCompatibility) {
                        CompatibilityCenterModal(
                            telemetry = telemetry,
                            permissions = permissions,
                            isPersian = isPersian,
                            onRequestPermissionAction = { perm ->
                                when (perm.actionType) {
                                    "RUNTIME_NOTIF" -> {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    }
                                    "RUNTIME_LOCATION" -> {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                                Manifest.permission.ACCESS_FINE_LOCATION
                                            )
                                        )
                                    }
                                    else -> {
                                        XiaomiCompatibilityHelper.openPermissionSettings(context, perm.actionType)
                                    }
                                }
                            },
                            onRefreshPermissions = { viewModel.refreshTelemetryAndPermissions() },
                            onClose = { viewModel.openCompatibilityCenter(false) }
                        )
                    } else if (editingRoutine != null) {
                        RoutinesScreen(
                            routines = routines,
                            routineGroups = routineGroups,
                            templates = viewModel.discoverTemplates,
                            editingRoutine = editingRoutine,
                            isPersian = isPersian,
                            onCreateRoutine = { viewModel.startNewRoutineEditor() },
                            onEditRoutine = { viewModel.editExistingRoutine(it) },
                            onSaveRoutine = { viewModel.saveRoutineFromEditor(it) },
                            onCloseEditor = { viewModel.closeRoutineEditor() },
                            onToggleEnabled = { r, en -> viewModel.toggleRoutineEnabled(r, en) },
                            onRunNow = { viewModel.runRoutineNow(it) },
                            onDuplicate = { viewModel.duplicateRoutine(it) },
                            onDelete = { viewModel.deleteRoutine(it) },
                            onUpdateTags = { r, newTags -> viewModel.updateRoutineTags(r, newTags) },
                            onAssignGroup = { r, grp -> viewModel.assignRoutineToGroup(r, grp) },
                            onCreateGroup = { name, desc, icon, color -> viewModel.createRoutineGroup(name, desc, icon, color) },
                            onDeleteGroup = { grp -> viewModel.deleteCustomRoutineGroup(grp) },
                            onExportAndShareJson = { viewModel.exportAndShareRoutinesJsonFile(context) },
                            onImportTemplate = { tpl -> viewModel.importTemplateToActive(tpl) },
                            onUpdateRecurringSchedule = { r, recType, time, days, dates ->
                                viewModel.updateRoutineRecurringSchedule(r, recType, time, days, dates)
                            },
                            onToggleFavorite = { viewModel.toggleRoutineFavorite(it) }
                        )
                    } else {
                        when (selectedTab) {
                            MainNavTab.HOME -> {
                                val chargeLimitPct = variables
                                    .find { it.key == "battery_charge_limit_pct" }
                                    ?.value?.toIntOrNull() ?: 80
                                HomeScreen(
                                    telemetry = telemetry,
                                    engineActive = engineActive,
                                    modes = modes,
                                    routines = routines,
                                    recentLogs = logs,
                                    permissions = permissions,
                                    isPersian = isPersian,
                                    onToggleEngine = { viewModel.toggleEngineActive(it) },
                                    onToggleMode = { viewModel.toggleModeActive(it) },
                                    onRunRoutine = { viewModel.runRoutineNow(it, "Home Screen Quick Play") },
                                    onCreateRoutine = {
                                        viewModel.selectTab(MainNavTab.ROUTINES)
                                        viewModel.startNewRoutineEditor()
                                    },
                                    onOpenCompatibilityCenter = { viewModel.openCompatibilityCenter(true) },
                                    onNavigateTab = { viewModel.selectTab(it) },
                                    onSimulateEvent = { viewModel.triggerSimulatedSystemBroadcastForTest(it) },
                                    onEmergencyStop = { viewModel.emergencyDisableAll() },
                                    onEditRoutine = { viewModel.editExistingRoutine(it) },
                                    onToggleRoutineEnabled = { r, en -> viewModel.toggleRoutineEnabled(r, en) },
                                    currentChargeLimitPct = chargeLimitPct,
                                    onUpdateChargeLimitPct = { newLimit ->
                                        viewModel.saveVariable("battery_charge_limit_pct", newLimit.toString())
                                    },
                                    onScheduleWifiCellularDateTime = { date, time, wifiOn, cellularOn, simSlot, repeat, executeNow ->
                                        viewModel.scheduleWifiAndCellularAtDateTime(
                                            date = date,
                                            time = time,
                                            wifiOn = wifiOn,
                                            cellularOn = cellularOn,
                                            simSlot = simSlot,
                                            repeat = repeat,
                                            executeNow = executeNow
                                        )
                                    },
                                    templates = viewModel.discoverTemplates,
                                    onImportTemplate = { tpl -> viewModel.importTemplateToActive(tpl) },
                                    onToggleRoutineFavorite = { viewModel.toggleRoutineFavorite(it) },
                                    onToggleModeFavorite = { viewModel.toggleModeFavorite(it) },
                                    onConfigureScheduledRestart = { enabled, time, recurrenceType, daysOfWeek, restartMode, countdownSec, requireIdle, executeNow ->
                                        viewModel.configureScheduledRestart(
                                            enabled = enabled,
                                            time = time,
                                            recurrenceType = recurrenceType,
                                            daysOfWeek = daysOfWeek,
                                            restartMode = restartMode,
                                            countdownSec = countdownSec,
                                            requireIdle = requireIdle,
                                            executeNow = executeNow
                                        )
                                    }
                                )
                            }

                            MainNavTab.MODES -> ModesScreen(
                                modes = modes,
                                editingMode = editingMode,
                                isPersian = isPersian,
                                onToggleMode = { viewModel.toggleModeActive(it) },
                                onEditMode = { viewModel.openModeEditor(it) },
                                onCreateCustomMode = { viewModel.startNewCustomModeEditor() },
                                onSaveMode = { viewModel.saveModeFromEditor(it) },
                                onDeleteCustomMode = { viewModel.deleteCustomMode(it) },
                                onCloseEditor = { viewModel.closeModeEditor() },
                                onToggleFavorite = { viewModel.toggleModeFavorite(it) }
                            )

                            MainNavTab.ROUTINES -> RoutinesScreen(
                                routines = routines,
                                routineGroups = routineGroups,
                                templates = viewModel.discoverTemplates,
                                editingRoutine = editingRoutine,
                                isPersian = isPersian,
                                onCreateRoutine = { viewModel.startNewRoutineEditor() },
                                onEditRoutine = { viewModel.editExistingRoutine(it) },
                                onSaveRoutine = { viewModel.saveRoutineFromEditor(it) },
                                onCloseEditor = { viewModel.closeRoutineEditor() },
                                onToggleEnabled = { r, en -> viewModel.toggleRoutineEnabled(r, en) },
                                onRunNow = { viewModel.runRoutineNow(it) },
                                onDuplicate = { viewModel.duplicateRoutine(it) },
                                onDelete = { viewModel.deleteRoutine(it) },
                                onUpdateTags = { r, newTags -> viewModel.updateRoutineTags(r, newTags) },
                                onAssignGroup = { r, grp -> viewModel.assignRoutineToGroup(r, grp) },
                                onCreateGroup = { name, desc, icon, color -> viewModel.createRoutineGroup(name, desc, icon, color) },
                                onDeleteGroup = { grp -> viewModel.deleteCustomRoutineGroup(grp) },
                                onExportAndShareJson = { viewModel.exportAndShareRoutinesJsonFile(context) },
                                onImportTemplate = { tpl -> viewModel.importTemplateToActive(tpl) },
                                onUpdateRecurringSchedule = { r, recType, time, days, dates ->
                                    viewModel.updateRoutineRecurringSchedule(r, recType, time, days, dates)
                                },
                                onToggleFavorite = { viewModel.toggleRoutineFavorite(it) }
                            )

                            MainNavTab.DISCOVER -> DiscoverScreen(
                                templates = viewModel.discoverTemplates,
                                activeRoutines = routines,
                                isPersian = isPersian,
                                onCustomizeBeforeSaving = { tpl ->
                                    viewModel.selectTab(MainNavTab.ROUTINES)
                                    viewModel.editTemplateBeforeSaving(tpl)
                                },
                                onAddDirectly = { routine ->
                                    viewModel.saveRoutineFromEditor(routine)
                                    viewModel.selectTab(MainNavTab.ROUTINES)
                                },
                                onImportTemplate = { tpl ->
                                    viewModel.importTemplateToActive(tpl)
                                },
                                onTestRunTemplate = { routine ->
                                    viewModel.runRoutineNow(routine, "Discover Template Test")
                                }
                            )

                            MainNavTab.HISTORY -> HistoryScreen(
                                logs = logs,
                                isPersian = isPersian,
                                onClearHistory = { viewModel.clearHistory() }
                            )

                            MainNavTab.SETTINGS -> SettingsScreen(
                                telemetry = telemetry,
                                permissions = permissions,
                                variables = variables,
                                savedLocations = savedLocations,
                                themeOption = themeOption,
                                dynamicColor = dynamicColor,
                                language = language,
                                engineActive = engineActive,
                                foregroundServiceEnabled = fgsEnabled,
                                exportedJsonPreview = exportedJson,
                                onSetTheme = { viewModel.setThemeOption(it) },
                                onSetDynamicColor = { viewModel.setDynamicColor(it) },
                                onSetLanguage = { viewModel.setLanguage(it) },
                                onToggleEngine = { viewModel.toggleEngineActive(it) },
                                onToggleForegroundService = { viewModel.toggleForegroundMonitoringService(it) },
                                onOpenCompatibilityCenter = { viewModel.openCompatibilityCenter(true) },
                                onAddVariable = { k, v -> viewModel.saveVariable(k, v) },
                                onAddLocation = { lbl, lat, lng, rad ->
                                    viewModel.addSavedLocation(lbl, lat, lng, rad)
                                },
                                onDeleteLocation = { viewModel.deleteSavedLocation(it) },
                                onExportJson = { viewModel.generateBackupJson() },
                                onShareExportJson = { viewModel.exportAndShareRoutinesJsonFile(context) },
                                onCloseJsonPreview = { viewModel.closeBackupPreview() },
                                onImportJson = { viewModel.importBackupJson(it) },
                                onEmergencyDisableAll = { viewModel.emergencyDisableAll() }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: MainNavTab, selected: Boolean): ImageVector {
    return when (tab) {
        MainNavTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        MainNavTab.MODES -> if (selected) Icons.Filled.Tune else Icons.Outlined.Tune
        MainNavTab.ROUTINES -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
        MainNavTab.DISCOVER -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
        MainNavTab.HISTORY -> if (selected) Icons.Filled.History else Icons.Outlined.History
        MainNavTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
    }
}
