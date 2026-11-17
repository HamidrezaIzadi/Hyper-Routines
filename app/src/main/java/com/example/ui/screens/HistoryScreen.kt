package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExecutionLogEntity
import com.example.data.ExecutionStatus
import com.example.ui.components.IconOrb
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DailyExecutionBucket(
    val dayIndex: Int,
    val dayShortLabel: String,
    val dateFormatted: String,
    val completedCount: Int,
    val skippedCount: Int,
    val failedCount: Int,
    val topRoutineName: String
) {
    val totalCount: Int get() = completedCount + skippedCount + failedCount
}

fun computeLast7DaysExecutionBuckets(
    logs: List<ExecutionLogEntity>,
    nowMillis: Long = System.currentTimeMillis()
): List<DailyExecutionBucket> {
    val dayFormat = SimpleDateFormat("EEE", Locale.US)
    val dateFormat = SimpleDateFormat("MMM dd", Locale.US)
    val cal = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }
    val endOfToday = cal.timeInMillis
    val dayMs = 24L * 60L * 60L * 1000L

    return (6 downTo 0).mapIndexed { idx, daysAgo ->
        val dayEnd = endOfToday - (daysAgo * dayMs)
        val dayStart = dayEnd - dayMs + 1L
        val dayLogs = logs.filter { it.startedAt in dayStart..dayEnd }
        val completed = dayLogs.count { it.status == "COMPLETED" }
        val skipped = dayLogs.count { it.status == "SKIPPED" }
        val failed = dayLogs.count { it.status != "COMPLETED" && it.status != "SKIPPED" }
        val topRoutine = dayLogs
            .groupingBy { it.routineName }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: "—"
        val midPointDate = Date(dayStart + dayMs / 2)
        DailyExecutionBucket(
            dayIndex = idx,
            dayShortLabel = if (daysAgo == 0) "Today" else dayFormat.format(midPointDate),
            dateFormatted = dateFormat.format(midPointDate),
            completedCount = completed,
            skippedCount = skipped,
            failedCount = failed,
            topRoutineName = topRoutine
        )
    }
}

@Composable
fun HistoryScreen(
    logs: List<ExecutionLogEntity>,
    isPersian: Boolean,
    onClearHistory: () -> Unit
) {
    var selectedStatusFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var debugModeEnabled by remember { mutableStateOf(true) }

    val statusFilters = listOf("ALL") + ExecutionStatus.entries.map { it.name }
    val filteredLogs = remember(logs, selectedStatusFilter, searchQuery) {
        logs.filter { log ->
            val matchesStatus = selectedStatusFilter == "ALL" || log.status == selectedStatusFilter
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                log.routineName.contains(q, ignoreCase = true) ||
                log.triggerSource.contains(q, ignoreCase = true) ||
                log.debugExplanation.contains(q, ignoreCase = true) ||
                (log.errorDetails?.contains(q, ignoreCase = true) == true) ||
                log.actionResults.any {
                    it.actionTitle.contains(q, ignoreCase = true) ||
                        it.detailMessage.contains(q, ignoreCase = true)
                }
            matchesStatus && matchesSearch
        }
    }

    val completedCount = remember(logs) { logs.count { it.status == "COMPLETED" } }
    val failedCount = remember(logs) { logs.count { it.status == "FAILED" } }
    val skippedCount = remember(logs) { logs.count { it.status == "SKIPPED" } }
    val weeklyBuckets = remember(logs) { computeLast7DaysExecutionBuckets(logs) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("history_screen_list"),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header
        item {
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
                    IconOrb("BarChart", "#38BDF8", size = 40.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isPersian) "آنالیتیکس و گزارش اجرای روتین‌ها" else "Execution Analytics & Logs",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isPersian) "نمودار فراوانی ۷ روز گذشته، زمان دقیق اجرا و عیب‌یابی گام‌به‌گام"
                            else "7-day execution frequency bar chart & timestamped diagnostics",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (logs.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onClearHistory,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("clear_history_btn")
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isPersian) "پاک‌سازی" else "Clear",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        // 2. Summary Transparency Metrics Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_summary_strip"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LogMetricPill(
                    label = if (isPersian) "کل اجراها" else "Total Runs",
                    value = logs.size.toString(),
                    color = Color(0xFF38BDF8),
                    modifier = Modifier.weight(1f)
                )
                LogMetricPill(
                    label = if (isPersian) "موفق" else "Completed",
                    value = completedCount.toString(),
                    color = Color(0xFF10B981),
                    modifier = Modifier.weight(1f)
                )
                LogMetricPill(
                    label = if (isPersian) "رد شده" else "Skipped",
                    value = skippedCount.toString(),
                    color = Color(0xFFF59E0B),
                    modifier = Modifier.weight(1f)
                )
                LogMetricPill(
                    label = if (isPersian) "خطا" else "Failed",
                    value = failedCount.toString(),
                    color = Color(0xFFF43F5E),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Recharts-Style Weekly Routine Execution Frequency Bar Chart
        item {
            WeeklyExecutionRechartsBarChart(
                buckets = weeklyBuckets,
                isPersian = isPersian
            )
        }

        // 4. Search, Debug Mode Toggle & Status Filters
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                if (isPersian) "جستجو در تاریخچه (نام روتین، رویداد یا پیام خطا)..."
                                else "Search log entries by routine, trigger, or output...",
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = "Search Logs", modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("clear_history_search_btn")
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear Search", modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_search_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BugReport,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = if (isPersian) "جزئیات عیب‌یابی (Troubleshooting)" else "Troubleshooting Trace",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isPersian) "نمایش دلیل دقیق اجرا یا رد شدن شرط‌ها"
                                    else "Show condition evaluation & step diagnostics",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = debugModeEnabled,
                            onCheckedChange = { debugModeEnabled = it },
                            modifier = Modifier.testTag("history_debug_switch")
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(statusFilters) { status ->
                            FilterChip(
                                selected = selectedStatusFilter == status,
                                onClick = { selectedStatusFilter = status },
                                label = { Text(status, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("history_filter_$status")
                            )
                        }
                    }
                }
            }
        }

        if (filteredLogs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isPersian) "هیچ لاگ اجرایی با این فیلتر یافت نشد." else "No execution logs match the current filter.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isPersian) "یک روتین یا حالت را از صفحه اصلی اجرا کنید تا جزئیات کامل آن ثبت شود."
                            else "Run any routine or mode from Home or Routines to record timestamped troubleshooting logs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredLogs, key = { it.id }) { log ->
                val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                val dateStr = dateFmt.format(Date(log.startedAt))
                val timeStr = timeFmt.format(Date(log.startedAt))
                val relativeStr = formatRelativeTimestamp(log.startedAt, isPersian)
                val durationMs = (log.completedAt - log.startedAt).coerceAtLeast(5L)
                val statusColor = when (log.status) {
                    "COMPLETED" -> Color(0xFF10B981)
                    "SKIPPED" -> Color(0xFFF59E0B)
                    else -> Color(0xFFF43F5E)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("execution_log_card_${log.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .border(
                                1.dp,
                                statusColor.copy(alpha = 0.35f),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Top Row: Routine Title + Status Pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (log.status == "COMPLETED") Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = log.routineName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(statusColor.copy(alpha = 0.18f))
                                    .border(1.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = log.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Timestamp & Trigger Source Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccessTime,
                                    contentDescription = "Timestamp",
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "$dateStr • $timeStr ($relativeStr)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("log_timestamp_${log.id}")
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${durationMs}ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF38BDF8),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = if (isPersian) "منبع رویداد: ${log.triggerSource}" else "Trigger Source: ${log.triggerSource}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (debugModeEnabled && log.debugExplanation.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF0F172A))
                                    .padding(9.dp)
                            ) {
                                Text(
                                    text = "DIAGNOSTIC TRACE: ${log.debugExplanation}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF38BDF8)
                                )
                            }
                        }

                        if (log.errorDetails != null) {
                            Text(
                                text = "Troubleshooting Notice: ${log.errorDetails}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFBBF24),
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        log.actionResults.forEach { res ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (res.success) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (res.success) Color(0xFF10B981) else Color(0xFFF59E0B),
                                    modifier = Modifier.size(16.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${res.actionTitle} (${res.durationMs}ms)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = res.detailMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

/**
 * Recharts-inspired interactive 7-Day Routine Execution Frequency Bar Chart
 * with Cartesian dashed grid lines, Y-axis frequency ticks, stacked status bars,
 * and an interactive floating tooltip card.
 */
@Composable
fun WeeklyExecutionRechartsBarChart(
    buckets: List<DailyExecutionBucket>,
    isPersian: Boolean
) {
    var selectedDayIndex by remember(buckets) {
        mutableIntStateOf((buckets.size - 1).coerceAtLeast(0))
    }
    val maxTotal = remember(buckets) {
        (buckets.maxOfOrNull { it.totalCount } ?: 1).coerceAtLeast(4)
    }
    val totalWeeklyRuns = remember(buckets) { buckets.sumOf { it.totalCount } }
    val selectedBucket = buckets.getOrNull(selectedDayIndex) ?: buckets.lastOrNull()

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 550),
        label = "recharts_bar_anim"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_execution_bar_chart_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF0F172A).copy(alpha = 0.92f)
        )
    ) {
        Column(
            modifier = Modifier
                .border(
                    1.dp,
                    Color(0xFF38BDF8).copy(alpha = 0.35f),
                    RoundedCornerShape(18.dp)
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header & Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = if (isPersian) "فراوانی اجرای روتین‌ها در ۷ روز گذشته"
                            else "Weekly Routine Execution Frequency",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (isPersian) "مجموع هفته: $totalWeeklyRuns اجرا (برای جزئیات روی ستون ضربه بزنید)"
                            else "Last 7 Days ($totalWeeklyRuns total runs) • Tap any bar to inspect",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }

            // Recharts Legend Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendItem(label = if (isPersian) "موفق" else "Completed", color = Color(0xFF10B981))
                ChartLegendItem(label = if (isPersian) "رد شده" else "Skipped", color = Color(0xFFF59E0B))
                ChartLegendItem(label = if (isPersian) "خطا" else "Failed", color = Color(0xFFF43F5E))
            }

            // Cartesian Grid + Y-Axis + Interactive Bars
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Y-Axis Ticks Column
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(end = 6.dp, bottom = 22.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = maxTotal.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = (maxTotal / 2).toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF64748B)
                    )
                }

                // Plot Area + X-Axis Labels
                Column(modifier = Modifier.weight(1f)) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("weekly_execution_bar_chart_canvas")
                            .pointerInput(buckets) {
                                detectTapGestures { offset ->
                                    if (buckets.isNotEmpty() && size.width > 0) {
                                        val slotWidth = size.width.toFloat() / buckets.size
                                        val tappedIdx = (offset.x / slotWidth).toInt().coerceIn(0, buckets.lastIndex)
                                        selectedDayIndex = tappedIdx
                                    }
                                }
                            }
                    ) {
                        val chartWidth = size.width
                        val chartHeight = size.height
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                        // Draw 3 horizontal Cartesian grid lines (top, mid, baseline)
                        listOf(0f, chartHeight * 0.5f, chartHeight).forEach { yPos ->
                            drawLine(
                                color = Color(0xFF334155).copy(alpha = 0.7f),
                                start = Offset(0f, yPos),
                                end = Offset(chartWidth, yPos),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = if (yPos < chartHeight) dashEffect else null
                            )
                        }

                        if (buckets.isNotEmpty()) {
                            val slotWidth = chartWidth / buckets.size
                            val barWidth = (slotWidth * 0.52f).coerceAtMost(28.dp.toPx())

                            buckets.forEachIndexed { idx, bucket ->
                                val slotCenter = slotWidth * idx + slotWidth / 2f
                                val barLeft = slotCenter - barWidth / 2f

                                // Highlight active column cursor (Recharts activeBar cursor)
                                if (idx == selectedDayIndex) {
                                    drawRoundRect(
                                        color = Color(0xFF38BDF8).copy(alpha = 0.10f),
                                        topLeft = Offset(slotWidth * idx + 2.dp.toPx(), 0f),
                                        size = Size(slotWidth - 4.dp.toPx(), chartHeight),
                                        cornerRadius = CornerRadius(6.dp.toPx())
                                    )
                                }

                                val totalRatio = (bucket.totalCount.toFloat() / maxTotal.toFloat()).coerceIn(0f, 1f) * animProgress
                                val totalBarHeight = (chartHeight * totalRatio).coerceAtLeast(if (bucket.totalCount > 0) 6.dp.toPx() else 2.dp.toPx())

                                if (bucket.totalCount == 0) {
                                    // Subtle baseline stub for zero-execution days
                                    drawRoundRect(
                                        color = Color(0xFF334155),
                                        topLeft = Offset(barLeft, chartHeight - 3.dp.toPx()),
                                        size = Size(barWidth, 3.dp.toPx()),
                                        cornerRadius = CornerRadius(2.dp.toPx())
                                    )
                                } else {
                                    val completedFrac = bucket.completedCount.toFloat() / bucket.totalCount.toFloat()
                                    val skippedFrac = bucket.skippedCount.toFloat() / bucket.totalCount.toFloat()
                                    val failedFrac = bucket.failedCount.toFloat() / bucket.totalCount.toFloat()

                                    var currentBottom = chartHeight

                                    // 1. Completed Segment (Emerald Gradient)
                                    if (bucket.completedCount > 0) {
                                        val segH = totalBarHeight * completedFrac
                                        drawRoundRect(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(Color(0xFF34D399), Color(0xFF059669))
                                            ),
                                            topLeft = Offset(barLeft, currentBottom - segH),
                                            size = Size(barWidth, segH),
                                            cornerRadius = CornerRadius(5.dp.toPx())
                                        )
                                        currentBottom -= segH
                                    }

                                    // 2. Skipped Segment (Amber)
                                    if (bucket.skippedCount > 0) {
                                        val segH = totalBarHeight * skippedFrac
                                        drawRoundRect(
                                            color = Color(0xFFF59E0B),
                                            topLeft = Offset(barLeft, currentBottom - segH),
                                            size = Size(barWidth, segH),
                                            cornerRadius = CornerRadius(5.dp.toPx())
                                        )
                                        currentBottom -= segH
                                    }

                                    // 3. Failed Segment (Rose)
                                    if (bucket.failedCount > 0) {
                                        val segH = totalBarHeight * failedFrac
                                        drawRoundRect(
                                            color = Color(0xFFF43F5E),
                                            topLeft = Offset(barLeft, currentBottom - segH),
                                            size = Size(barWidth, segH),
                                            cornerRadius = CornerRadius(5.dp.toPx())
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    // X-Axis Day Labels Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        buckets.forEachIndexed { idx, bucket ->
                            val isSelected = idx == selectedDayIndex
                            Text(
                                text = bucket.dayShortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color(0xFF38BDF8) else Color(0xFF94A3B8),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { selectedDayIndex = idx }
                                    .padding(vertical = 2.dp)
                                    .testTag("chart_day_label_${bucket.dayShortLabel}")
                            )
                        }
                    }
                }
            }

            // Recharts Interactive Tooltip Card for Selected Day
            if (selectedBucket != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("chart_tooltip_card"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedBucket.dayShortLabel} (${selectedBucket.dateFormatted}) — ${selectedBucket.totalCount} execution(s)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Top Routine: ${selectedBucket.topRoutineName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFBAE6FD),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "✓ ${selectedBucket.completedCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF34D399),
                            fontWeight = FontWeight.Bold
                        )
                        if (selectedBucket.skippedCount > 0) {
                            Text(
                                text = "↷ ${selectedBucket.skippedCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFBBF24),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (selectedBucket.failedCount > 0) {
                            Text(
                                text = "! ${selectedBucket.failedCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFB7185),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartLegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFCBD5E1)
        )
    }
}

@Composable
private fun LogMetricPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun formatRelativeTimestamp(timestampMs: Long, isPersian: Boolean): String {
    val diffSec = ((System.currentTimeMillis() - timestampMs) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60L -> if (isPersian) "همین الان" else "Just now"
        diffSec < 3600L -> {
            val mins = diffSec / 60L
            if (isPersian) "$mins دقیقه پیش" else "${mins}m ago"
        }
        diffSec < 86400L -> {
            val hrs = diffSec / 3600L
            if (isPersian) "$hrs ساعت پیش" else "${hrs}h ago"
        }
        else -> {
            val days = diffSec / 86400L
            if (isPersian) "$days روز پیش" else "${days}d ago"
        }
    }
}
