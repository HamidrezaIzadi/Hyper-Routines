package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DefaultCatalogSeed
import com.example.data.ExecutionLogEntity
import com.example.data.ModeEntity
import com.example.data.RoutineEntity
import com.example.data.RoutineTemplate
import com.example.engine.DeviceTelemetry
import com.example.engine.PermissionCapabilityStatus
import com.example.ui.MainNavTab
import com.example.ui.components.HyperOsControlTile
import com.example.ui.components.HyperOsFavoriteButton
import com.example.ui.components.HyperOsGlassCard
import com.example.ui.components.HyperOsScheduleBadge
import com.example.ui.components.HyperOsSectionHeader
import com.example.ui.components.IconOrb
import com.example.ui.components.UnifiedToolbarIconButton
import com.example.ui.components.extractRoutineScheduleBadgeText
import com.example.ui.components.parseHexColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    telemetry: DeviceTelemetry,
    engineActive: Boolean,
    modes: List<ModeEntity>,
    routines: List<RoutineEntity>,
    recentLogs: List<ExecutionLogEntity>,
    permissions: List<PermissionCapabilityStatus>,
    isPersian: Boolean,
    onToggleEngine: (Boolean) -> Unit,
    onToggleMode: (ModeEntity) -> Unit,
    onRunRoutine: (RoutineEntity) -> Unit,
    onCreateRoutine: () -> Unit,
    onOpenCompatibilityCenter: () -> Unit,
    onNavigateTab: (MainNavTab) -> Unit,
    onSimulateEvent: (String) -> Unit,
    onEmergencyStop: () -> Unit,
    onEditRoutine: (RoutineEntity) -> Unit = {},
    onToggleRoutineEnabled: (RoutineEntity, Boolean) -> Unit = { _, _ -> },
    onToggleRoutineFavorite: (RoutineEntity) -> Unit = {},
    onToggleModeFavorite: (ModeEntity) -> Unit = {},
    currentChargeLimitPct: Int = 80,
    onUpdateChargeLimitPct: (Int) -> Unit = {},
    onScheduleWifiCellularDateTime: (date: String, time: String, wifiOn: Boolean, cellularOn: Boolean, simSlot: String, repeat: String, executeNow: Boolean) -> Unit = { _, _, _, _, _, _, _ -> },
    onConfigureScheduledRestart: (enabled: Boolean, time: String, recurrenceType: String, daysOfWeek: String, restartMode: String, countdownSec: Int, requireIdle: Boolean, executeNow: Boolean) -> Unit = { _, _, _, _, _, _, _, _ -> },
    templates: List<RoutineTemplate> = DefaultCatalogSeed.discoverTemplates(),
    onImportTemplate: (RoutineTemplate) -> Unit = {}
) {
    val activeModes = modes.filter { it.isActive }
    val enabledRoutines = routines.filter { it.enabled }
    val favoriteRoutines = routines.filter { it.isFavorite }
    val favoriteModes = modes.filter { it.isFavorite }
    val totalFavoritesCount = favoriteRoutines.size + favoriteModes.size
    val scheduledRestartRoutine = routines.find {
        it.id == "routine_scheduled_restart" || it.actions.any { ac -> ac.type == "SYS_SCHEDULED_RESTART" }
    }
    val scheduledRestartTimeLabel = scheduledRestartRoutine
        ?.triggers
        ?.firstOrNull()
        ?.configuration
        ?.get("time") ?: "04:00"
    val isScheduledRestartEnabled = scheduledRestartRoutine?.enabled ?: true

    var homeRoutineSearchQuery by remember { mutableStateOf("") }
    var favoritesFilterTab by remember { mutableStateOf("ALL") } // ALL, ROUTINES, MODES

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Clean Hero Automation Overview Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = if (engineActive) {
                                listOf(Color(0xFF0C4A6E), Color(0xFF1E1B4B))
                            } else {
                                listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                            }
                        )
                    )
                    .border(
                        1.dp,
                        if (engineActive) Color(0xFF38BDF8).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.12f),
                        RoundedCornerShape(26.dp)
                    )
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(
                                        if (engineActive) Color(0xFF38BDF8).copy(alpha = 0.22f)
                                        else Color.White.copy(alpha = 0.08f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = "Engine Status",
                                    tint = if (engineActive) Color(0xFF38BDF8) else Color.LightGray,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPersian) {
                                        if (engineActive) "موتور خودکارسازی فعال" else "موتور متوقف شده"
                                    } else {
                                        if (engineActive) "Automation Engine Active" else "Engine Paused"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isPersian) {
                                        "${enabledRoutines.size} روتین فعال • ${activeModes.size} حالت روشن"
                                    } else {
                                        "${enabledRoutines.size} Active Routines • ${activeModes.size} Running Modes"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFBAE6FD),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Switch(
                            checked = engineActive,
                            onCheckedChange = onToggleEngine,
                            modifier = Modifier.testTag("engine_master_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatPill(
                            label = if (isPersian) "روتین‌ها" else "Routines",
                            value = "${enabledRoutines.size}/${routines.size}",
                            color = Color(0xFF10B981),
                            modifier = Modifier.weight(1f)
                        )
                        StatPill(
                            label = if (isPersian) "حالت‌ها" else "Modes",
                            value = "${activeModes.size}/${modes.size}",
                            color = Color(0xFF38BDF8),
                            modifier = Modifier.weight(1f)
                        )
                        StatPill(
                            label = if (isPersian) "برگزیده‌ها" else "Favorites",
                            value = "$totalFavoritesCount",
                            color = Color(0xFFFBBF24),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onCreateRoutine,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF38BDF8),
                                contentColor = Color(0xFF041E30)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_create_routine_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "ساخت روتین جدید" else "New Routine",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = onEmergencyStop,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFB7185)),
                            modifier = Modifier.testTag("emergency_stop_btn")
                        ) {
                            Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "توقف همه" else "Stop All",
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 2. Quick Control Center Bento Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hyperos_control_center_grid"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HyperOsSectionHeader(
                    title = if (isPersian) "مرکز کنترل سریع" else "Quick Control Center",
                    badgeText = if (engineActive) "Online" else "Paused",
                    accentColor = Color(0xFF38BDF8)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HyperOsControlTile(
                        title = if (isPersian) "موتور خودکارسازی" else "Automation",
                        subtitle = if (engineActive) {
                            if (isPersian) "فعال • ${enabledRoutines.size} روتین" else "On • ${enabledRoutines.size} Active"
                        } else {
                            if (isPersian) "متوقف" else "Paused"
                        },
                        icon = Icons.Filled.Bolt,
                        active = engineActive,
                        accentColor = Color(0xFF2563EB),
                        onClick = { onToggleEngine(!engineActive) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hyperos_tile_engine")
                    )
                    HyperOsControlTile(
                        title = if (isPersian) "ری‌استارت خودکار" else "Scheduled Restart",
                        subtitle = if (isScheduledRestartEnabled) {
                            if (isPersian) "فعال • $scheduledRestartTimeLabel" else "Armed • $scheduledRestartTimeLabel"
                        } else {
                            if (isPersian) "غیرفعال" else "Off"
                        },
                        icon = Icons.Filled.RestartAlt,
                        active = isScheduledRestartEnabled,
                        accentColor = Color(0xFF00E5FF),
                        onClick = {
                            onConfigureScheduledRestart(
                                !isScheduledRestartEnabled,
                                scheduledRestartTimeLabel,
                                "WEEKLY",
                                "Sun,Wed",
                                "FULL_REBOOT",
                                30,
                                true,
                                false
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hyperos_tile_scheduled_restart")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HyperOsControlTile(
                        title = if (isPersian) "محافظ شارژ" else "Charge Guard",
                        subtitle = "Limit $currentChargeLimitPct% • ${telemetry.batteryLevel}%",
                        icon = Icons.Filled.BatteryChargingFull,
                        active = currentChargeLimitPct <= 85,
                        accentColor = Color(0xFF10B981),
                        onClick = {
                            val next = if (currentChargeLimitPct == 80) 85 else 80
                            onUpdateChargeLimitPct(next)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hyperos_tile_charge_guard")
                    )
                    HyperOsControlTile(
                        title = if (isPersian) "برگزیده‌ها" else "Favorites",
                        subtitle = "${favoriteRoutines.size} Routines • ${favoriteModes.size} Modes",
                        icon = Icons.Filled.Star,
                        active = totalFavoritesCount > 0,
                        accentColor = Color(0xFFF59E0B),
                        onClick = { onNavigateTab(MainNavTab.ROUTINES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hyperos_tile_favorites")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HyperOsControlTile(
                        title = if (isPersian) "وای‌فای و شبکه" else "Wi-Fi & Radio",
                        subtitle = if (telemetry.wifiEnabled) "Connected" else "Off • Tap to Schedule",
                        icon = Icons.Filled.Wifi,
                        active = telemetry.wifiEnabled,
                        accentColor = Color(0xFF0284C7),
                        onClick = { onNavigateTab(MainNavTab.ROUTINES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hyperos_tile_wifi")
                    )
                    HyperOsControlTile(
                        title = if (isPersian) "حالت تمرکز و صدا" else "Focus & Sound",
                        subtitle = "${telemetry.ringerModeLabel} • ${activeModes.size} Mode(s)",
                        icon = Icons.Filled.VolumeUp,
                        active = telemetry.isDndActive || activeModes.isNotEmpty(),
                        accentColor = Color(0xFF6366F1),
                        onClick = { onNavigateTab(MainNavTab.MODES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hyperos_tile_focus_dnd")
                    )
                }
            }
        }

        // 3. Favorite Items Dock (Routines & Modes)
        item {
            HyperOsGlassCard(
                accentColor = Color(0xFFF59E0B),
                cornerRadius = 24.dp,
                highlighted = totalFavoritesCount > 0,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hyperos4_favorites_dock")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HyperOsSectionHeader(
                        title = if (isPersian) "موارد برگزیده" else "Favorite Items",
                        badgeText = "★ $totalFavoritesCount",
                        actionLabel = if (isPersian) "مدیریت ←" else "Manage →",
                        accentColor = Color(0xFFFBBF24),
                        onActionClick = { onNavigateTab(MainNavTab.ROUTINES) }
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "ALL" to (if (isPersian) "همه ($totalFavoritesCount)" else "All ($totalFavoritesCount)"),
                            "ROUTINES" to (if (isPersian) "روتین‌ها (${favoriteRoutines.size})" else "Routines (${favoriteRoutines.size})"),
                            "MODES" to (if (isPersian) "حالت‌ها (${favoriteModes.size})" else "Modes (${favoriteModes.size})")
                        ).forEach { (tabKey, tabLabel) ->
                            val selected = favoritesFilterTab == tabKey
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) Color(0xFFF59E0B)
                                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                                    )
                                    .clickable { favoritesFilterTab = tabKey }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("favorites_tab_$tabKey")
                            ) {
                                Text(
                                    text = tabLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color(0xFF09101D) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (totalFavoritesCount == 0) {
                        Text(
                            text = if (isPersian) "با زدن آیکون ستاره (★) روی هر روتین یا حالت، آن را به لیست برگزیده‌ها اضافه کنید."
                            else "Tap the star (★) icon on any routine or mode to pin it here for quick access.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("favorites_horizontal_row")
                        ) {
                            if (favoritesFilterTab == "ALL" || favoritesFilterTab == "ROUTINES") {
                                items(favoriteRoutines, key = { "fav_routine_${it.id}" }) { favRoutine ->
                                    val accent = parseHexColor(favRoutine.colorHex)
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.90f))
                                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                            .clickable { onRunRoutine(favRoutine) }
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                            .testTag("favorite_item_routine_${favRoutine.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        IconOrb(favRoutine.iconName, favRoutine.colorHex, size = 34.dp)
                                        Column {
                                            Text(
                                                text = favRoutine.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = if (isPersian) "▶ اجرای سریع" else "▶ Tap to Run",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        HyperOsFavoriteButton(
                                            isFavorite = favRoutine.isFavorite,
                                            onToggle = { onToggleRoutineFavorite(favRoutine) },
                                            modifier = Modifier.testTag("unpin_fav_routine_${favRoutine.id}")
                                        )
                                    }
                                }
                            }
                            if (favoritesFilterTab == "ALL" || favoritesFilterTab == "MODES") {
                                items(favoriteModes, key = { "fav_mode_${it.id}" }) { favMode ->
                                    val accent = parseHexColor(favMode.colorHex)
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.90f))
                                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                            .clickable { onToggleMode(favMode) }
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                            .testTag("favorite_item_mode_${favMode.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        IconOrb(favMode.iconName, favMode.colorHex, size = 34.dp)
                                        Column {
                                            Text(
                                                text = if (isPersian) favMode.nameFa else favMode.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = if (favMode.isActive) "● Active" else "○ Tap to Activate",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (favMode.isActive) Color(0xFF10B981) else accent,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        HyperOsFavoriteButton(
                                            isFavorite = favMode.isFavorite,
                                            onToggle = { onToggleModeFavorite(favMode) },
                                            modifier = Modifier.testTag("unpin_fav_mode_${favMode.id}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Scheduled System Restart Card
        item {
            var restartEnabled by remember(isScheduledRestartEnabled) { mutableStateOf(isScheduledRestartEnabled) }
            var restartTime by remember(scheduledRestartTimeLabel) { mutableStateOf(scheduledRestartTimeLabel) }
            var restartRecurrence by remember { mutableStateOf("WEEKLY") }
            var restartDays by remember { mutableStateOf(setOf("Sun", "Wed")) }
            var restartMode by remember { mutableStateOf("FULL_REBOOT") }
            var restartRequireIdle by remember { mutableStateOf(true) }

            HyperOsGlassCard(
                accentColor = Color(0xFF00E5FF),
                cornerRadius = 24.dp,
                highlighted = restartEnabled,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_scheduled_restart_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IconOrb("RestartAlt", "#00E5FF", size = 38.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPersian) "ری‌استارت زمان‌بندی‌شده" else "Scheduled System Restart",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isPersian) "ری‌استارت خودکار سیستم در ساعات کم‌مصرف با محافظ عدم فعالیت"
                                    else "Automated system reboot schedule with idle screen guard",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Switch(
                            checked = restartEnabled,
                            onCheckedChange = { enabled ->
                                restartEnabled = enabled
                                onConfigureScheduledRestart(
                                    enabled,
                                    restartTime,
                                    restartRecurrence,
                                    restartDays.joinToString(","),
                                    restartMode,
                                    30,
                                    restartRequireIdle,
                                    false
                                )
                            },
                            modifier = Modifier.testTag("scheduled_restart_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = restartTime,
                            onValueChange = { restartTime = it },
                            label = { Text(if (isPersian) "ساعت (HH:mm)" else "Time (HH:mm)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("scheduled_restart_time_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("03:00", "04:00", "05:00").forEach { preset ->
                                val selected = restartTime == preset
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (selected) Color(0xFF00E5FF)
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable { restartTime = preset }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                        .testTag("restart_time_preset_$preset")
                                ) {
                                    Text(
                                        text = preset,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color(0xFF050811) else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("DAILY" to "Daily", "WEEKLY" to "Weekly").forEach { (recCode, recLbl) ->
                                val selected = restartRecurrence == recCode
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selected) Color(0xFF2563EB)
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable { restartRecurrence = recCode }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .testTag("restart_recurrence_$recCode")
                                ) {
                                    Text(
                                        text = recLbl,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                "FULL_REBOOT" to "Full Reboot",
                                "FAST_REBOOT" to "Fast UI",
                                "POWER_OFF_ON_TIMER" to "Power Timer"
                            ).forEach { (mCode, mLbl) ->
                                val selected = restartMode == mCode
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selected) Color(0xFFA855F7)
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable { restartMode = mCode }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                        .testTag("restart_mode_$mCode")
                                ) {
                                    Text(
                                        text = mLbl,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    if (restartRecurrence == "WEEKLY") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val allWeekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                            items(allWeekdays) { day ->
                                val isDaySelected = restartDays.contains(day)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isDaySelected) Color(0xFF00E5FF).copy(alpha = 0.22f)
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isDaySelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            restartDays = if (isDaySelected && restartDays.size > 1) {
                                                restartDays - day
                                            } else {
                                                restartDays + day
                                            }
                                        }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                        .testTag("restart_day_chip_$day")
                                ) {
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDaySelected) Color(0xFF00E5FF) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                restartEnabled = true
                                onConfigureScheduledRestart(
                                    true,
                                    restartTime,
                                    restartRecurrence,
                                    if (restartRecurrence == "DAILY") "Mon,Tue,Wed,Thu,Fri,Sat,Sun" else restartDays.joinToString(","),
                                    restartMode,
                                    30,
                                    restartRequireIdle,
                                    false
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00E5FF),
                                contentColor = Color(0xFF050811)
                            ),
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("home_save_scheduled_restart_btn")
                        ) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPersian) "ذخیره ری‌استارت" else "Save Restart",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                onConfigureScheduledRestart(
                                    true,
                                    restartTime,
                                    restartRecurrence,
                                    if (restartRecurrence == "DAILY") "Mon,Tue,Wed,Thu,Fri,Sat,Sun" else restartDays.joinToString(","),
                                    restartMode,
                                    30,
                                    restartRequireIdle,
                                    true
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("home_test_scheduled_restart_btn")
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "تست فوری" else "Test Now",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // 5. Network & Battery Quick Schedulers (Unified Glass Style)
        item {
            var scheduledDate by remember {
                mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
            }
            var scheduledTime by remember { mutableStateOf("23:00") }
            var scheduleWifiOn by remember { mutableStateOf(false) }
            var scheduleCellularOn by remember { mutableStateOf(false) }
            var scheduleSimSlot by remember { mutableStateOf("SIM 1") }
            var scheduleRepeat by remember { mutableStateOf("ONCE") }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HyperOsGlassCard(
                    accentColor = Color(0xFF10B981),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_charge_limit_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPersian) "سقف مجاز شارژ باتری: $currentChargeLimitPct%"
                                else "Battery Charge Limit: $currentChargeLimitPct%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF34D399)
                            )
                            Text(
                                text = if (isPersian) "تنظیمات بیشتر ←" else "Advanced →",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable { onNavigateTab(MainNavTab.SETTINGS) }
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(70, 75, 80, 85, 90, 95, 100)) { pct ->
                                val selected = pct == currentChargeLimitPct
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (selected) Color(0xFF10B981)
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable { onUpdateChargeLimitPct(pct) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .testTag("home_charge_limit_chip_$pct")
                                ) {
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.Black else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                HyperOsGlassCard(
                    accentColor = Color(0xFF38BDF8),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_scheduled_wifi_cellular_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isPersian) "زمان‌بندی وای‌فای و اینترنت همراه"
                                else "Schedule Wi-Fi & Cellular Data",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = scheduledDate,
                                onValueChange = { scheduledDate = it },
                                label = { Text(if (isPersian) "تاریخ (YYYY-MM-DD)" else "Date (YYYY-MM-DD)") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .testTag("home_schedule_date_input")
                            )
                            OutlinedTextField(
                                value = scheduledTime,
                                onValueChange = { scheduledTime = it },
                                label = { Text(if (isPersian) "ساعت (HH:mm)" else "Time (HH:mm)") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(0.95f)
                                    .testTag("home_schedule_time_input")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.75f))
                                    .clickable { scheduleWifiOn = !scheduleWifiOn }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("home_schedule_wifi_toggle"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Wifi,
                                        contentDescription = null,
                                        tint = if (scheduleWifiOn) Color(0xFF10B981) else Color(0xFFFB7185),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (scheduleWifiOn) "Wi-Fi ON" else "Wi-Fi OFF",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Switch(
                                    checked = scheduleWifiOn,
                                    onCheckedChange = { scheduleWifiOn = it }
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.75f))
                                    .clickable { scheduleCellularOn = !scheduleCellularOn }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("home_schedule_cellular_toggle"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CellTower,
                                        contentDescription = null,
                                        tint = if (scheduleCellularOn) Color(0xFF10B981) else Color(0xFFFB7185),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (scheduleCellularOn) "Data ON" else "Data OFF",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Switch(
                                    checked = scheduleCellularOn,
                                    onCheckedChange = { scheduleCellularOn = it }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onScheduleWifiCellularDateTime(
                                        scheduledDate,
                                        scheduledTime,
                                        scheduleWifiOn,
                                        scheduleCellularOn,
                                        scheduleSimSlot,
                                        scheduleRepeat,
                                        false
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF38BDF8),
                                    contentColor = Color(0xFF041E30)
                                ),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("home_schedule_wifi_cellular_btn")
                            ) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isPersian) "ذخیره زمان‌بندی" else "Save Schedule",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            FilledTonalButton(
                                onClick = {
                                    onScheduleWifiCellularDateTime(
                                        scheduledDate,
                                        scheduledTime,
                                        scheduleWifiOn,
                                        scheduleCellularOn,
                                        scheduleSimSlot,
                                        scheduleRepeat,
                                        true
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .testTag("home_test_wifi_cellular_now_btn")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "اجرای فوری" else "Apply Now",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Pre-Configured Templates Strip
        item {
            HyperOsGlassCard(
                accentColor = Color(0xFF2997FF),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_template_library_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HyperOsSectionHeader(
                        title = if (isPersian) "الگوهای آماده" else "Routine Templates",
                        badgeText = "${templates.size}",
                        actionLabel = if (isPersian) "همه الگوها ←" else "Browse All →",
                        accentColor = Color(0xFF38BDF8),
                        onActionClick = { onNavigateTab(MainNavTab.DISCOVER) }
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("home_template_quick_row")
                    ) {
                        items(templates.take(5), key = { "home_tpl_${it.id}" }) { tpl ->
                            val accent = parseHexColor(tpl.colorHex)
                            val isAlreadyActive = routines.any { r ->
                                (r.id == tpl.routine.id || r.name.equals(tpl.routine.name, ignoreCase = true)) && r.enabled
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                    .clickable { onImportTemplate(tpl) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("home_import_template_${tpl.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconOrb(tpl.iconName, tpl.colorHex, size = 32.dp)
                                Column {
                                    Text(
                                        text = if (isPersian) tpl.titleFa else tpl.titleEn,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (isAlreadyActive) {
                                            if (isPersian) "● فعال" else "● Active"
                                        } else {
                                            if (isPersian) "+ افزودن" else "+ Import"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isAlreadyActive) Color(0xFF10B981) else accent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Active Routines Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HyperOsSectionHeader(
                    title = if (isPersian) "روتین‌های فعال" else "Active Routines",
                    badgeText = "${enabledRoutines.size}",
                    actionLabel = if (isPersian) "مشاهده همه ←" else "See All →",
                    accentColor = Color(0xFF10B981),
                    onActionClick = { onNavigateTab(MainNavTab.ROUTINES) }
                )
                OutlinedTextField(
                    value = homeRoutineSearchQuery,
                    onValueChange = { homeRoutineSearchQuery = it },
                    placeholder = {
                        Text(
                            if (isPersian) "جستجوی روتین بر اساس نام یا گروه..."
                            else "Search routines by name or category..."
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_routine_search_input")
                )
            }
        }

        val displayedHomeRoutines = routines.filter {
            matchesRoutineSearchQuery(it, homeRoutineSearchQuery)
        }.take(5)

        items(displayedHomeRoutines, key = { it.id }) { routine ->
            val accent = parseHexColor(routine.colorHex)
            HyperOsGlassCard(
                accentColor = accent,
                cornerRadius = 20.dp,
                highlighted = routine.enabled,
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onNavigateTab(MainNavTab.ROUTINES)
                        onEditRoutine(routine)
                    }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconOrb(routine.iconName, routine.colorHex, size = 40.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = routine.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                RoutineStatusIndicatorPill(
                                    enabled = routine.enabled,
                                    isPersian = isPersian,
                                    onToggle = { onToggleRoutineEnabled(routine, !routine.enabled) },
                                    modifier = Modifier.testTag("home_routine_status_badge_${routine.id}")
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val grpColor = categoryTagColor(routine.groupName)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(grpColor.copy(alpha = 0.20f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = routine.groupName.ifBlank { "Productivity" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = grpColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                val scheduleSummary = extractRoutineScheduleBadgeText(routine, isPersian)
                                if (scheduleSummary != null) {
                                    HyperOsScheduleBadge(
                                        scheduleText = scheduleSummary,
                                        modifier = Modifier.testTag("home_routine_schedule_badge_${routine.id}")
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HyperOsFavoriteButton(
                            isFavorite = routine.isFavorite,
                            onToggle = { onToggleRoutineFavorite(routine) },
                            modifier = Modifier.testTag("home_fav_routine_${routine.id}")
                        )
                        Switch(
                            checked = routine.enabled,
                            onCheckedChange = { onToggleRoutineEnabled(routine, it) },
                            modifier = Modifier.testTag("home_switch_routine_${routine.id}")
                        )
                        UnifiedToolbarIconButton(
                            icon = Icons.Filled.PlayArrow,
                            contentDescription = "Run Routine Now",
                            tint = Color(0xFF10B981),
                            containerColor = Color(0xFF10B981).copy(alpha = 0.16f),
                            onClick = { onRunRoutine(routine) },
                            modifier = Modifier.testTag("home_run_routine_${routine.id}")
                        )
                    }
                }
            }
        }

        // 8. Recent Execution Logs (Unified Glass Card)
        if (recentLogs.isNotEmpty()) {
            item {
                HyperOsGlassCard(
                    accentColor = Color(0xFF38BDF8),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HyperOsSectionHeader(
                            title = if (isPersian) "آخرین اجراها" else "Recent Activity",
                            badgeText = "${recentLogs.size}",
                            actionLabel = if (isPersian) "گزارش کامل ←" else "Open Logs →",
                            accentColor = Color(0xFF38BDF8),
                            onActionClick = { onNavigateTab(MainNavTab.HISTORY) },
                            modifier = Modifier.testTag("home_open_full_history_btn")
                        )

                        recentLogs.take(3).forEach { log ->
                            val fullTimestamp = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(log.startedAt))
                            val statusColor = when (log.status) {
                                "COMPLETED" -> Color(0xFF10B981)
                                "SKIPPED" -> Color(0xFFF59E0B)
                                else -> Color(0xFFFB7185)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
                                    .clickable { onNavigateTab(MainNavTab.HISTORY) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("home_recent_log_${log.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = statusColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = log.routineName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$fullTimestamp • ${log.triggerSource}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(statusColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = log.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFCBD5E1),
            maxLines = 1
        )
    }
}
