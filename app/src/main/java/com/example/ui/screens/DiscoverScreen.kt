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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.RoutineEntity
import com.example.data.RoutineTemplate
import com.example.ui.components.HyperOsGlassCard
import com.example.ui.components.HyperOsScheduleBadge
import com.example.ui.components.HyperOsSectionHeader
import com.example.ui.components.IconOrb
import com.example.ui.components.UnifiedToolbarIconButton
import com.example.ui.components.extractRoutineScheduleBadgeText
import com.example.ui.components.parseHexColor

@Composable
fun DiscoverScreen(
    templates: List<RoutineTemplate>,
    activeRoutines: List<RoutineEntity> = emptyList(),
    isPersian: Boolean,
    onCustomizeBeforeSaving: (RoutineTemplate) -> Unit,
    onAddDirectly: (RoutineEntity) -> Unit,
    onImportTemplate: (RoutineTemplate) -> Unit = { onAddDirectly(it.routine) },
    onTestRunTemplate: (RoutineEntity) -> Unit
) {
    val categories = remember(templates) {
        listOf("All") + templates.map { it.categoryTag }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val coreTemplates = remember(templates) {
        templates.filter {
            it.id in listOf("tpl_battery_saver", "tpl_sleep", "tpl_study", "tpl_scheduled_wifi_cellular")
        }
    }

    val filtered = remember(templates, selectedCategory, searchQuery) {
        templates.filter { tpl ->
            val matchesCategory = selectedCategory == "All" || tpl.categoryTag == selectedCategory
            val q = searchQuery.trim()
            val matchesKeyword = q.isEmpty() ||
                tpl.titleEn.contains(q, ignoreCase = true) ||
                tpl.titleFa.contains(q, ignoreCase = true) ||
                tpl.subtitleEn.contains(q, ignoreCase = true) ||
                tpl.subtitleFa.contains(q, ignoreCase = true) ||
                tpl.categoryTag.contains(q, ignoreCase = true) ||
                matchesRoutineSearchQuery(tpl.routine, q)
            matchesCategory && matchesKeyword
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("discover_screen_list"),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. HyperOS 2.0 Template Library Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0D84FF).copy(alpha = 0.28f),
                                Color(0xFF1E1B4B).copy(alpha = 0.85f)
                            )
                        )
                    )
                    .border(1.dp, Color(0xFF2997FF).copy(alpha = 0.45f), RoundedCornerShape(26.dp))
                    .padding(16.dp)
                    .testTag("discover_hyperos_hero_card")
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
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF2997FF).copy(alpha = 0.22f))
                                    .border(1.dp, Color(0xFF2997FF).copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPersian) "کتابخانه الگوهای آماده"
                                    else "Pre-Configured Template Library",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = if (isPersian) "الگوهای آماده (Battery Saver، Sleep Mode، Focus Mode) را با یک لمس به روتین‌های فعال اضافه کنید"
                                    else "Import 'Battery Saver', 'Sleep Mode', 'Focus Mode' & recurring schedules directly into your active routines",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFBAE6FD)
                                )
                            }
                        }
                    }

                    // Featured 1-Tap Core Templates Strip ('Battery Saver', 'Sleep Mode', 'Focus Mode')
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("core_templates_quick_row")
                    ) {
                        items(coreTemplates, key = { "core_${it.id}" }) { coreTpl ->
                            val isActive = activeRoutines.any { r ->
                                (r.id == coreTpl.routine.id || r.name.equals(coreTpl.routine.name, ignoreCase = true)) && r.enabled
                            }
                            val accent = parseHexColor(coreTpl.colorHex)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF0F172A).copy(alpha = 0.78f))
                                    .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                    .clickable { onImportTemplate(coreTpl) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("featured_template_pill_${coreTpl.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconOrb(coreTpl.iconName, coreTpl.colorHex, size = 30.dp)
                                Column {
                                    Text(
                                        text = if (isPersian) coreTpl.titleFa else coreTpl.titleEn,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (isActive) {
                                            if (isPersian) "● فعال در لیست" else "● Active in Routines"
                                        } else {
                                            if (isPersian) "+ درون‌ریزی سریع" else "+ Tap to Import"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isActive) Color(0xFF34D399) else accent
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            coreTemplates.forEach { onImportTemplate(it) }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0D84FF),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_core_templates_btn")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPersian) "درون‌ریزی همه الگوهای اصلی (Battery Saver، Sleep، Focus)"
                            else "Import Core Pack (Battery Saver, Sleep Mode, Focus Mode)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Search & Category Filter Card
        item {
            HyperOsGlassCard(
                accentColor = Color(0xFF2997FF),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = {
                        Text(
                            if (isPersian) "جستجوی الگو (Battery Saver، Sleep Mode، Focus Mode...)"
                            else "Search templates ('Battery Saver', 'Sleep Mode', 'Focus Mode'...)",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    placeholder = {
                        Text(
                            if (isPersian) "مثلاً: Battery Saver، Sleep Mode، Focus Mode..."
                            else "e.g., Battery Saver, Sleep Mode, Focus Mode, Weekly...",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "Search Templates", modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear Search", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discover_search_input")
                )

                Spacer(Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        item {
            HyperOsSectionHeader(
                title = if (isPersian) "همه الگوهای آماده (${filtered.size})" else "Pre-Configured Blueprints (${filtered.size})",
                badgeText = "1-Tap Import",
                accentColor = Color(0xFF38BDF8)
            )
        }

        // 3. Template Cards List
        items(filtered, key = { it.id }) { tpl ->
            val accent = parseHexColor(tpl.colorHex)
            val existingRoutine = activeRoutines.find {
                it.id == tpl.routine.id || it.name.equals(tpl.routine.name, ignoreCase = true)
            }
            val isImportedAndActive = existingRoutine?.enabled == true
            val scheduleBadge = extractRoutineScheduleBadgeText(tpl.routine, isPersian)

            HyperOsGlassCard(
                accentColor = accent,
                cornerRadius = 22.dp,
                highlighted = isImportedAndActive,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("template_card_${tpl.id}")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            IconOrb(tpl.iconName, tpl.colorHex, size = 44.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(accent.copy(alpha = 0.18f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = tpl.categoryTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (isImportedAndActive) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(Color(0xFF10B981).copy(alpha = 0.18f))
                                                .padding(horizontal = 7.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF10B981))
                                            )
                                            Text(
                                                text = if (isPersian) "فعال" else "ACTIVE",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF34D399),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (isPersian) tpl.titleFa else tpl.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        UnifiedToolbarIconButton(
                            icon = Icons.Filled.PlayArrow,
                            contentDescription = "Test Run Template",
                            tint = Color(0xFF10B981),
                            containerColor = Color(0xFF10B981).copy(alpha = 0.16f),
                            onClick = { onTestRunTemplate(tpl.routine) },
                            modifier = Modifier.testTag("test_run_template_${tpl.id}")
                        )
                    }

                    if (scheduleBadge != null) {
                        HyperOsScheduleBadge(
                            scheduleText = scheduleBadge,
                            modifier = Modifier.testTag("template_schedule_badge_${tpl.id}")
                        )
                    }

                    Text(
                        text = if (isPersian) tpl.subtitleFa else tpl.subtitleEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onImportTemplate(tpl) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isImportedAndActive) Color(0xFF10B981) else Color(0xFF0D84FF),
                                contentColor = if (isImportedAndActive) Color.Black else Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_add_template_${tpl.id}")
                        ) {
                            Icon(
                                imageVector = if (isImportedAndActive) Icons.Filled.CheckCircle else Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (isPersian) {
                                    if (isImportedAndActive) "به‌روزرسانی در روتین‌های فعال" else "درون‌ریزی به روتین‌های فعال"
                                } else {
                                    if (isImportedAndActive) "Active (Re-Import)" else "Import to Active"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { onCustomizeBeforeSaving(tpl) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("customize_template_${tpl.id}")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "سفارشی‌سازی" else "Customize",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
