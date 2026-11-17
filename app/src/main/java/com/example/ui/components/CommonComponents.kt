package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.CapabilityLevel
import com.example.data.RoutineEntity
import com.example.data.SupportState
import com.example.data.TriggerSpec
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun parseHexColor(hex: String, fallback: Color = Color(0xFF00E5FF)): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(fallback)
}

fun resolveIconByName(name: String): ImageVector {
    return when (name.trim()) {
        "Bedtime", "Sleep", "Sleep Mode" -> Icons.Filled.Bedtime
        "Work", "Productivity", "Focus", "Focus Mode" -> Icons.Filled.Work
        "School", "Study" -> Icons.Filled.School
        "DirectionsCar", "Driving" -> Icons.Filled.DirectionsCar
        "FitnessCenter", "Exercise" -> Icons.Filled.FitnessCenter
        "SelfImprovement", "Relax" -> Icons.Filled.SelfImprovement
        "SportsEsports", "Gaming" -> Icons.Filled.SportsEsports
        "Movie", "Cinema" -> Icons.Filled.Movie
        "Groups", "Social", "Meeting" -> Icons.Filled.Groups
        "MenuBook", "Reading" -> Icons.Filled.MenuBook
        "FlightTakeoff", "Travel" -> Icons.Filled.FlightTakeoff
        "BatterySaver", "Battery Saver" -> Icons.Filled.BatterySaver
        "BatteryAlert" -> Icons.Filled.BatteryAlert
        "BatteryChargingFull", "Battery" -> Icons.Filled.BatteryChargingFull
        "Bolt" -> Icons.Filled.Bolt
        "RestartAlt", "Restart", "Reboot" -> Icons.Filled.RestartAlt
        "Star", "Favorite" -> Icons.Filled.Star
        "Home", "Smart Home" -> Icons.Filled.Home
        "DirectionsWalk" -> Icons.Filled.DirectionsWalk
        "Headphones", "Media" -> Icons.Filled.Headphones
        "BluetoothDisabled" -> Icons.Filled.BluetoothDisabled
        "Bluetooth" -> Icons.Filled.Bluetooth
        "Wifi", "Connectivity" -> Icons.Filled.Wifi
        "CellTower", "Cellular" -> Icons.Filled.CellTower
        "Folder", "Group" -> Icons.Filled.Folder
        "Schedule", "AccessTime", "Time", "Recurring" -> Icons.Filled.Schedule
        "CalendarMonth", "Calendar" -> Icons.Filled.CalendarMonth
        "EventRepeat" -> Icons.Filled.EventRepeat
        "LocationOn", "Location" -> Icons.Filled.LocationOn
        "Notifications" -> Icons.Filled.Notifications
        "VolumeUp", "Sound" -> Icons.Filled.VolumeUp
        "WbSunny", "Display" -> Icons.Filled.WbSunny
        "Security" -> Icons.Filled.Security
        "Share" -> Icons.Filled.Share
        "BarChart" -> Icons.Filled.BarChart
        "AccessTimeIcon" -> Icons.Filled.AccessTime
        "Tune" -> Icons.Filled.Tune
        else -> Icons.Filled.AutoAwesome
    }
}

val AvailableIcons = listOf(
    "AutoAwesome",
    "Work",
    "Home",
    "Groups",
    "Wifi",
    "Bolt",
    "RestartAlt",
    "Star",
    "Bedtime",
    "School",
    "DirectionsCar",
    "FitnessCenter",
    "SportsEsports",
    "Headphones",
    "Schedule",
    "Folder",
    "BatterySaver",
    "Tune"
)

val AvailableColors = listOf(
    "#00E5FF",
    "#38BDF8",
    "#10B981",
    "#6366F1",
    "#F59E0B",
    "#EC4899",
    "#A855F7",
    "#F43F5E",
    "#14B8A6",
    "#0284C7"
)

/**
 * Unified HyperOS 4.0 squircle icon container with luminous radial glass gradient and specular rim border.
 */
@Composable
fun IconOrb(
    iconName: String,
    colorHex: String,
    size: Dp = 42.dp
) {
    val accent = parseHexColor(colorHex)
    val cornerRadius = (size.value * 0.36f).dp
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.32f),
                        accent.copy(alpha = 0.10f)
                    )
                )
            )
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = resolveIconByName(iconName),
            contentDescription = iconName,
            tint = accent,
            modifier = Modifier.size(size * 0.50f)
        )
    }
}

/**
 * Clean, uniform 34.dp squircle icon button for card toolbars so secondary icon actions
 * (Favorite, Duplicate, Delete, Edit, Share, Schedule) align with primary pills without visual chaos.
 */
@Composable
fun UnifiedToolbarIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    containerColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(1.dp, tint.copy(alpha = 0.30f), RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}

/**
 * HyperOS 4.0 Favorite Star Button for pinning/unpinning routines and modes.
 */
@Composable
fun HyperOsFavoriteButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val starColor = if (isFavorite) Color(0xFFFBBF24) else MaterialTheme.colorScheme.onSurfaceVariant
    val bgColor = if (isFavorite) Color(0xFFF59E0B).copy(alpha = 0.20f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                width = 1.dp,
                color = if (isFavorite) Color(0xFFFBBF24).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onToggle() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
            contentDescription = if (isFavorite) "Remove from Favorites" else "Add to Favorites",
            tint = starColor,
            modifier = Modifier.size(17.dp)
        )
    }
}

/**
 * Xiaomi HyperOS 4.0 Super Island Status Capsule — dynamic pill bar displaying live engine,
 * favorite count, and scheduled restart status at the top of the workspace.
 */
@Composable
fun HyperOs4SuperIslandCapsule(
    engineActive: Boolean,
    favoritesCount: Int,
    scheduledRestartText: String,
    isPersian: Boolean = false,
    onClickFavorites: () -> Unit = {},
    onClickScheduledRestart: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF0A1224),
                        Color(0xFF131D38),
                        Color(0xFF0A1224)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF00E5FF).copy(alpha = 0.55f),
                        Color(0xFFA855F7).copy(alpha = 0.45f),
                        Color(0xFFFBBF24).copy(alpha = 0.50f)
                    )
                ),
                shape = RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (engineActive) Color(0xFF00E5FF) else Color(0xFFF43F5E))
            )
            Text(
                text = if (isPersian) {
                    if (engineActive) "موتور فعال" else "موتور متوقف"
                } else {
                    if (engineActive) "Engine Active" else "Engine Paused"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFF59E0B).copy(alpha = 0.18f))
                    .clickable { onClickFavorites() }
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = if (isPersian) "$favoritesCount برگزیده" else "$favoritesCount Fav",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFBBF24),
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFF00E5FF).copy(alpha = 0.16f))
                    .clickable { onClickScheduledRestart() }
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.RestartAlt,
                    contentDescription = null,
                    tint = Color(0xFF00E5FF),
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = scheduledRestartText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF00E5FF),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Xiaomi HyperOS 4.0 Luminous Fluid Glass Card with 26.dp continuous squircle corners and aurora specular border.
 */
@Composable
fun HyperOsGlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFF00E5FF),
    cornerRadius: Dp = 26.dp,
    highlighted: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = if (highlighted) {
                        listOf(
                            accentColor.copy(alpha = 0.24f),
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        )
                    } else {
                        listOf(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.70f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
                        )
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (highlighted) {
                        listOf(
                            accentColor.copy(alpha = 0.65f),
                            accentColor.copy(alpha = 0.22f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.16f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    }
                ),
                shape = shape
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Authentic Xiaomi HyperOS 4.0 Control Center capsule tile (like Wi-Fi / Cellular / HyperEngine / Scheduled Restart pills).
 */
@Composable
fun HyperOsControlTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    accentColor: Color = Color(0xFF2563EB),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(
                if (active) {
                    Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.90f),
                            accentColor.copy(alpha = 0.58f)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.76f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        )
                    )
                }
            )
            .border(
                width = 1.dp,
                color = if (active) Color.White.copy(alpha = 0.40f) else Color.White.copy(alpha = 0.10f),
                shape = shape
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (active) Color.White.copy(alpha = 0.24f)
                    else accentColor.copy(alpha = 0.18f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active) Color.White else accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * HyperOS Section Header with glowing accent bar, title, and optional right action label.
 */
@Composable
fun HyperOsSectionHeader(
    title: String,
    badgeText: String? = null,
    actionLabel: String? = null,
    accentColor: Color = Color(0xFF38BDF8),
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(accentColor)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!badgeText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                        .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onActionClick() }
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }
    }
}

/**
 * Formats a human-readable recurring schedule summary for a Routine or TriggerSpec.
 * Supports DAILY, WEEKLY (days of week), and CALENDAR_DAYS (specific calendar dates or month days).
 */
fun formatTriggerRecurringSummary(trigger: TriggerSpec, isPersian: Boolean = false): String? {
    val cfg = trigger.configuration
    return when (trigger.type) {
        "TIME_RECURRING_SCHEDULE" -> {
            val recType = (cfg["recurrenceType"] ?: "DAILY").uppercase()
            val time = cfg["time"] ?: "08:00"
            when (recType) {
                "WEEKLY" -> {
                    val days = cfg["daysOfWeek"] ?: cfg["days"] ?: "Mon,Tue,Wed,Thu,Fri"
                    if (isPersian) "هفتگی ($days) • $time" else "Weekly ($days) • $time"
                }
                "CALENDAR_DAYS", "CALENDAR" -> {
                    val dates = cfg["calendarDates"] ?: cfg["date"] ?: "2026-11-15"
                    if (isPersian) "تقویم ($dates) • $time" else "Calendar ($dates) • $time"
                }
                else -> {
                    if (isPersian) "روزانه • هر روز ساعت $time" else "Daily • Every day at $time"
                }
            }
        }
        "TIME_SPECIFIC" -> {
            val time = cfg["time"] ?: "23:00"
            val days = cfg["days"].orEmpty()
            if (days.isBlank() || days.split(",").size >= 7) {
                if (isPersian) "روزانه • ساعت $time" else "Daily • $time"
            } else {
                if (isPersian) "هفتگی ($days) • $time" else "Weekly ($days) • $time"
            }
        }
        "TIME_WEEKDAYS" -> {
            val days = cfg["days"] ?: "Mon,Tue,Wed,Thu,Fri"
            val time = cfg["time"] ?: "08:00"
            if (isPersian) "هفتگی ($days) • $time" else "Weekly ($days) • $time"
        }
        "TIME_DAILY_SCHEDULE" -> {
            val start = cfg["startTime"] ?: "09:00"
            val end = cfg["endTime"] ?: "17:00"
            if (isPersian) "روزانه • $start تا $end" else "Daily Window • $start–$end"
        }
        "TIME_SPECIFIC_DATETIME" -> {
            val date = cfg["date"] ?: "2026-11-15"
            val time = cfg["time"] ?: "08:00"
            val rep = cfg["repeat"] ?: "ONCE"
            if (rep.equals("DAILY", ignoreCase = true)) {
                if (isPersian) "روزانه از $date • $time" else "Daily ($date) • $time"
            } else if (rep.equals("WEEKLY", ignoreCase = true)) {
                val days = cfg["daysOfWeek"] ?: "Mon,Wed,Fri"
                if (isPersian) "هفتگی ($days) • $time" else "Weekly ($days) • $time"
            } else {
                if (isPersian) "تقویم ($date) • $time" else "Calendar ($date) • $time"
            }
        }
        else -> null
    }
}

fun extractRoutineScheduleBadgeText(routine: RoutineEntity, isPersian: Boolean = false): String? {
    for (tr in routine.triggers) {
        val summary = formatTriggerRecurringSummary(tr, isPersian)
        if (summary != null) return summary
    }
    return null
}

/**
 * Evaluates whether a recurring schedule TriggerSpec matches the given epoch timestamp.
 * Supports DAILY, WEEKLY (days of week like Mon,Tue,Wed), and CALENDAR_DAYS (YYYY-MM-DD or day-of-month 1..31).
 */
fun matchesRecurringSchedule(trigger: TriggerSpec, timestampMillis: Long): Boolean {
    val cal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
    val dayShort = SimpleDateFormat("EEE", Locale.US).format(Date(timestampMillis)) // Mon, Tue...
    val isoDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestampMillis))
    val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH).toString()
    val hhMm = SimpleDateFormat("HH:mm", Locale.US).format(Date(timestampMillis))

    val cfg = trigger.configuration
    val targetTime = cfg["time"]
    val timeMatches = targetTime.isNullOrBlank() || targetTime == hhMm

    return when (trigger.type) {
        "TIME_RECURRING_SCHEDULE" -> {
            val recType = (cfg["recurrenceType"] ?: "DAILY").uppercase()
            when (recType) {
                "DAILY" -> timeMatches
                "WEEKLY" -> {
                    val daysRaw = cfg["daysOfWeek"] ?: cfg["days"] ?: "Mon,Tue,Wed,Thu,Fri,Sat,Sun"
                    val allowedDays = daysRaw.split(",").map { it.trim().take(3).lowercase(Locale.US) }
                    timeMatches && allowedDays.contains(dayShort.take(3).lowercase(Locale.US))
                }
                "CALENDAR_DAYS", "CALENDAR" -> {
                    val rawDates = cfg["calendarDates"] ?: cfg["date"] ?: ""
                    val tokens = rawDates.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val dateMatch = tokens.any { token ->
                        token.equals(isoDate, ignoreCase = true) ||
                            token == dayOfMonth ||
                            token.removeSuffix("st").removeSuffix("nd").removeSuffix("rd").removeSuffix("th") == dayOfMonth
                    }
                    timeMatches && dateMatch
                }
                else -> timeMatches
            }
        }
        "TIME_SPECIFIC", "TIME_WEEKDAYS" -> {
            val daysRaw = cfg["days"] ?: "Mon,Tue,Wed,Thu,Fri,Sat,Sun"
            val allowedDays = daysRaw.split(",").map { it.trim().take(3).lowercase(Locale.US) }
            timeMatches && allowedDays.contains(dayShort.take(3).lowercase(Locale.US))
        }
        "TIME_SPECIFIC_DATETIME" -> {
            val rep = (cfg["repeat"] ?: "ONCE").uppercase()
            when (rep) {
                "DAILY" -> timeMatches
                "WEEKLY" -> {
                    val daysRaw = cfg["daysOfWeek"] ?: cfg["days"] ?: dayShort
                    val allowedDays = daysRaw.split(",").map { it.trim().take(3).lowercase(Locale.US) }
                    timeMatches && allowedDays.contains(dayShort.take(3).lowercase(Locale.US))
                }
                else -> {
                    val targetDate = cfg["date"] ?: isoDate
                    val tokens = targetDate.split(",").map { it.trim() }
                    timeMatches && tokens.contains(isoDate)
                }
            }
        }
        else -> true
    }
}

@Composable
fun HyperOsScheduleBadge(
    scheduleText: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = Color(0xFF38BDF8)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(accent.copy(alpha = 0.15f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
            .let { m -> if (onClick != null) m.clickable { onClick() } else m }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.EventRepeat,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = scheduleText,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SupportStateBadge(
    state: SupportState,
    isPersian: Boolean = false
) {
    val (bgColor, textColor, icon) = when (state) {
        SupportState.FULLY_SUPPORTED -> Triple(
            Color(0xFF10B981).copy(alpha = 0.14f),
            Color(0xFF34D399),
            Icons.Filled.CheckCircle
        )
        SupportState.REQUIRES_PERMISSION -> Triple(
            Color(0xFFF59E0B).copy(alpha = 0.14f),
            Color(0xFFFBBF24),
            Icons.Filled.Warning
        )
        SupportState.REQUIRES_SHIZUKU -> Triple(
            Color(0xFFA855F7).copy(alpha = 0.14f),
            Color(0xFFC084FC),
            Icons.Filled.Security
        )
        SupportState.REQUIRES_ROOT -> Triple(
            Color(0xFFF43F5E).copy(alpha = 0.14f),
            Color(0xFFFB7185),
            Icons.Filled.Lock
        )
        SupportState.NOT_SUPPORTED -> Triple(
            Color(0xFF38BDF8).copy(alpha = 0.14f),
            Color(0xFF38BDF8),
            Icons.Filled.Info
        )
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.dp, textColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = if (isPersian) state.labelFa else state.labelEn,
            style = MaterialTheme.typography.labelSmall,
            color = textColor
        )
    }
}

@Composable
fun CapabilityLevelBadge(
    level: CapabilityLevel,
    isPersian: Boolean = false
) {
    val color = when (level) {
        CapabilityLevel.LEVEL_1_STANDARD -> Color(0xFF38BDF8)
        CapabilityLevel.LEVEL_2_ENHANCED -> Color(0xFFF59E0B)
        CapabilityLevel.LEVEL_3_ADVANCED -> Color(0xFFA855F7)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = if (isPersian) level.titleFa else "L${level.level}",
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}
