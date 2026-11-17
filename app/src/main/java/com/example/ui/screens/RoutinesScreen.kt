package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ActionCategory
import com.example.data.ActionSpec
import com.example.data.ComparisonOperator
import com.example.data.ConditionGroup
import com.example.data.ConditionRule
import com.example.data.RoutineEntity
import com.example.data.TriggerCategory
import com.example.data.TriggerSpec
import com.example.engine.ActionCatalogItem
import com.example.engine.TriggerAndActionRegistry
import com.example.engine.TriggerCatalogItem
import com.example.ui.components.AvailableColors
import com.example.ui.components.AvailableIcons
import com.example.ui.components.CapabilityLevelBadge
import com.example.ui.components.HyperOsFavoriteButton
import com.example.ui.components.HyperOsGlassCard
import com.example.ui.components.HyperOsScheduleBadge
import com.example.ui.components.HyperOsSectionHeader
import com.example.ui.components.IconOrb
import com.example.ui.components.SupportStateBadge
import com.example.ui.components.UnifiedToolbarIconButton
import com.example.ui.components.extractRoutineScheduleBadgeText
import com.example.ui.components.parseHexColor
import com.example.ui.components.resolveIconByName
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.text.style.TextOverflow
import com.example.data.BuiltInRoutineTags
import com.example.data.DefaultCatalogSeed
import com.example.data.RoutineGroupEntity
import com.example.data.RoutineTemplate
import java.util.UUID

@Composable
fun RoutineStatusIndicatorPill(
    enabled: Boolean,
    isPersian: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColor = if (enabled) Color(0xFF10B981) else Color(0xFF94A3B8)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (enabled) Color(0xFF10B981).copy(alpha = 0.16f)
                else Color(0xFF64748B).copy(alpha = 0.18f)
            )
            .border(
                width = 1.dp,
                color = if (enabled) Color(0xFF10B981).copy(alpha = 0.55f)
                else Color(0xFF64748B).copy(alpha = 0.4f),
                shape = RoundedCornerShape(999.dp)
            )
            .clickable { onToggle() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(statusColor)
        )
        Text(
            text = if (isPersian) {
                if (enabled) "فعال" else "غیرفعال"
            } else {
                if (enabled) "ENABLED" else "DISABLED"
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) Color(0xFF34D399) else Color(0xFFCBD5E1),
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun RoutinesScreen(
    routines: List<RoutineEntity>,
    routineGroups: List<RoutineGroupEntity> = DefaultCatalogSeed.builtInRoutineGroups(),
    editingRoutine: RoutineEntity?,
    isPersian: Boolean,
    onCreateRoutine: () -> Unit,
    onEditRoutine: (RoutineEntity) -> Unit,
    onSaveRoutine: (RoutineEntity) -> Unit,
    onCloseEditor: () -> Unit,
    onToggleEnabled: (RoutineEntity, Boolean) -> Unit,
    onRunNow: (RoutineEntity) -> Unit,
    onDuplicate: (RoutineEntity) -> Unit,
    onDelete: (RoutineEntity) -> Unit,
    onUpdateTags: (RoutineEntity, List<String>) -> Unit = { _, _ -> },
    onAssignGroup: (RoutineEntity, RoutineGroupEntity) -> Unit = { _, _ -> },
    onCreateGroup: (name: String, description: String, iconName: String, colorHex: String) -> Unit = { _, _, _, _ -> },
    onDeleteGroup: (RoutineGroupEntity) -> Unit = {},
    onExportAndShareJson: () -> Unit = {},
    templates: List<RoutineTemplate> = DefaultCatalogSeed.discoverTemplates(),
    onImportTemplate: (RoutineTemplate) -> Unit = {},
    onUpdateRecurringSchedule: (
        routine: RoutineEntity,
        recurrenceType: String,
        time: String,
        daysOfWeek: String,
        calendarDates: String
    ) -> Unit = { _, _, _, _, _ -> },
    onToggleFavorite: (RoutineEntity) -> Unit = {}
) {
    if (editingRoutine != null) {
        VisualRoutineEditor(
            initialRoutine = editingRoutine,
            routineGroups = routineGroups,
            isPersian = isPersian,
            onSave = onSaveRoutine,
            onCancel = onCloseEditor
        )
        return
    }

    var selectedGroupId by remember { mutableStateOf("ALL") }
    var selectedCategoryTag by remember { mutableStateOf("All") }
    var selectedStatusFilter by remember { mutableStateOf("ALL") } // ALL, ENABLED, DISABLED
    var searchQuery by remember { mutableStateOf("") }
    var quickTaggingRoutine by remember { mutableStateOf<RoutineEntity?>(null) }
    var schedulingRoutine by remember { mutableStateOf<RoutineEntity?>(null) }
    var showGroupManagerDialog by remember { mutableStateOf(false) }
    var showTemplateLibraryDialog by remember { mutableStateOf(false) }

    val allAvailableTags = remember(routines, routineGroups) {
        val groupNames = routineGroups.map { it.name.trim() }.filter { it.isNotEmpty() }
        val dynamicTags = routines.flatMap { it.tags }.map { it.trim() }.filter { it.isNotEmpty() }
        (BuiltInRoutineTags + groupNames + dynamicTags).distinct()
    }

    val enabledCount = remember(routines) { routines.count { it.enabled } }
    val disabledCount = remember(routines) { routines.count { !it.enabled } }
    val favoritesCount = remember(routines) { routines.count { it.isFavorite } }

    val filteredRoutines = remember(routines, selectedGroupId, selectedCategoryTag, selectedStatusFilter, searchQuery) {
        routines.filter { routine ->
            val matchesGroup = selectedGroupId == "ALL" ||
                routine.groupId == selectedGroupId ||
                routineGroups.find { it.id == selectedGroupId }?.let { grp ->
                    routine.groupName.equals(grp.name, ignoreCase = true) ||
                        routine.tags.any { it.equals(grp.name, ignoreCase = true) }
                } == true

            val matchesTag = selectedCategoryTag == "All" ||
                routine.groupName.equals(selectedCategoryTag, ignoreCase = true) ||
                routine.tags.any { it.equals(selectedCategoryTag, ignoreCase = true) }

            val matchesStatus = when (selectedStatusFilter) {
                "FAVORITES" -> routine.isFavorite
                "ENABLED" -> routine.enabled
                "DISABLED" -> !routine.enabled
                else -> true
            }
            val matchesSearch = matchesRoutineSearchQuery(routine, searchQuery)
            matchesGroup && matchesTag && matchesStatus && matchesSearch
        }
    }

    if (showGroupManagerDialog) {
        RoutineGroupManagerDialog(
            groups = routineGroups,
            routines = routines,
            isPersian = isPersian,
            onCreateGroup = onCreateGroup,
            onDeleteGroup = { grp ->
                if (selectedGroupId == grp.id) selectedGroupId = "ALL"
                onDeleteGroup(grp)
            },
            onDismiss = { showGroupManagerDialog = false }
        )
    }

    val routineToTag = quickTaggingRoutine
    if (routineToTag != null) {
        QuickRoutineTagDialog(
            routine = routineToTag,
            routineGroups = routineGroups,
            allKnownTags = allAvailableTags,
            isPersian = isPersian,
            onAssignGroup = { grp ->
                onAssignGroup(routineToTag, grp)
            },
            onSaveTags = { newTags ->
                onUpdateTags(routineToTag, newTags)
                quickTaggingRoutine = null
            },
            onDismiss = { quickTaggingRoutine = null }
        )
    }

    val routineToSchedule = schedulingRoutine
    if (routineToSchedule != null) {
        RecurringScheduleDialog(
            routine = routineToSchedule,
            isPersian = isPersian,
            onSaveSchedule = { recType, time, daysOfWeek, calendarDates ->
                onUpdateRecurringSchedule(routineToSchedule, recType, time, daysOfWeek, calendarDates)
                schedulingRoutine = null
            },
            onDismiss = { schedulingRoutine = null }
        )
    }

    if (showTemplateLibraryDialog) {
        TemplateLibraryImportDialog(
            templates = templates,
            activeRoutines = routines,
            isPersian = isPersian,
            onImportTemplate = { tpl ->
                onImportTemplate(tpl)
            },
            onDismiss = { showTemplateLibraryDialog = false }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("routines_screen_list"),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header & Create Routine CTA
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPersian) "کتابخانه روتین‌ها و گروه‌ها (IF → THEN)" else "IF → THEN Routines & Groups",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isPersian) "سازمان‌دهی با گروه‌های Room (Productivity، Smart Home، Social) و جستجوی آنی"
                        else "Organize your prompt library by Room groups (Productivity, Smart Home, Social) & instant search",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onExportAndShareJson,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("export_share_routines_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Export and Share Routines JSON",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isPersian) "خروجی JSON" else "Share JSON",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF38BDF8),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onCreateRoutine,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("create_routine_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isPersian) "روتین جدید" else "New Routine",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // 1.5 Pre-Configured Routine Template Library Strip ('Battery Saver', 'Sleep Mode', 'Focus Mode')
        item {
            HyperOsGlassCard(
                accentColor = Color(0xFF0D84FF),
                cornerRadius = 22.dp,
                highlighted = true,
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("routines_template_library_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HyperOsSectionHeader(
                        title = if (isPersian) "الگوهای آماده (Battery Saver، Sleep Mode، Focus Mode)"
                        else "Pre-Configured Templates (1-Tap Import)",
                        badgeText = "${templates.size}",
                        actionLabel = if (isPersian) "کتابخانه کامل ←" else "Browse All →",
                        accentColor = Color(0xFF38BDF8),
                        onActionClick = { showTemplateLibraryDialog = true },
                        modifier = Modifier.testTag("open_template_library_btn")
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("routines_template_quick_import_row")
                    ) {
                        items(templates.take(6), key = { "quick_tpl_${it.id}" }) { tpl ->
                            val accent = parseHexColor(tpl.colorHex)
                            val isAlreadyActive = routines.any { r ->
                                (r.id == tpl.routine.id || r.name.equals(tpl.routine.name, ignoreCase = true)) && r.enabled
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                    .clickable { onImportTemplate(tpl) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("routine_import_tpl_${tpl.id}"),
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
                                            if (isPersian) "✓ فعال در لیست" else "✓ Active in List"
                                        } else {
                                            if (isPersian) "+ درون‌ریزی به لیست" else "+ Import to Active"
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

        // 2. Unified Search & Group/Status Filter Card
        item {
            HyperOsGlassCard(
                accentColor = Color(0xFF38BDF8),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("routine_category_filter_card")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = {
                            Text(
                                if (isPersian) "جستجوی روتین یا دسته‌بندی"
                                else "Search routines by name or category",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        placeholder = {
                            Text(
                                if (isPersian) "نام روتین، نام گروه یا کلیدواژه..."
                                else "Routine name, group, or keyword...",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = "Search Routines", modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("clear_routine_search_btn")
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear Search", modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("routine_search_input")
                    )

                    // Routine Groups Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Folder,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isPersian) "گروه‌ها:" else "Groups:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (isPersian) "+ مدیریت گروه‌ها" else "+ Manage Groups",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF38BDF8),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showGroupManagerDialog = true }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("manage_groups_btn")
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.testTag("routine_groups_row")
                    ) {
                        item {
                            FilterChip(
                                selected = selectedGroupId == "ALL",
                                onClick = { selectedGroupId = "ALL" },
                                label = {
                                    Text(
                                        text = if (isPersian) "همه گروه‌ها (${routines.size})" else "All Groups (${routines.size})",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("group_chip_ALL")
                            )
                        }
                        items(routineGroups, key = { it.id }) { grp ->
                            val grpCount = routines.count { r ->
                                r.groupId == grp.id ||
                                    r.groupName.equals(grp.name, ignoreCase = true) ||
                                    r.tags.any { it.equals(grp.name, ignoreCase = true) }
                            }
                            val isSelected = selectedGroupId == grp.id
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedGroupId = if (isSelected) "ALL" else grp.id
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = resolveIconByName(grp.iconName),
                                        contentDescription = null,
                                        tint = parseHexColor(grp.colorHex),
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = "${if (isPersian && grp.nameFa.isNotBlank()) grp.nameFa else grp.name} ($grpCount)",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("group_chip_${grp.id}")
                            )
                        }
                    }

                    // Enabled / Disabled Status Filter Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.testTag("routine_status_filter_row")
                    ) {
                        item {
                            FilterChip(
                                selected = selectedStatusFilter == "ALL",
                                onClick = { selectedStatusFilter = "ALL" },
                                label = {
                                    Text(
                                        text = if (isPersian) "همه وضعیت‌ها (${routines.size})" else "All Status (${routines.size})",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("status_filter_ALL")
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedStatusFilter == "FAVORITES",
                                onClick = {
                                    selectedStatusFilter = if (selectedStatusFilter == "FAVORITES") "ALL" else "FAVORITES"
                                },
                                label = {
                                    Text(
                                        text = if (isPersian) "★ محبوب‌ها ($favoritesCount)" else "★ Favorites ($favoritesCount)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selectedStatusFilter == "FAVORITES") Color(0xFFFBBF24) else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                modifier = Modifier.testTag("status_filter_FAVORITES")
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedStatusFilter == "ENABLED",
                                onClick = {
                                    selectedStatusFilter = if (selectedStatusFilter == "ENABLED") "ALL" else "ENABLED"
                                },
                                label = {
                                    Text(
                                        text = if (isPersian) "● فعال ($enabledCount)" else "● Enabled ($enabledCount)",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("status_filter_ENABLED")
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedStatusFilter == "DISABLED",
                                onClick = {
                                    selectedStatusFilter = if (selectedStatusFilter == "DISABLED") "ALL" else "DISABLED"
                                },
                                label = {
                                    Text(
                                        text = if (isPersian) "○ غیرفعال ($disabledCount)" else "○ Disabled ($disabledCount)",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("status_filter_DISABLED")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Label,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isPersian) "فیلتر برچسب‌ها:" else "Category Tags:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (selectedGroupId != "ALL" || selectedCategoryTag != "All" || selectedStatusFilter != "ALL" || searchQuery.isNotEmpty()) {
                            Text(
                                text = if (isPersian) "حذف فیلتر (${filteredRoutines.size}/${routines.size})"
                                else "Showing ${filteredRoutines.size}/${routines.size} • Reset",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF38BDF8),
                                modifier = Modifier
                                    .clickable {
                                        selectedGroupId = "ALL"
                                        selectedCategoryTag = "All"
                                        selectedStatusFilter = "ALL"
                                        searchQuery = ""
                                    }
                                    .testTag("reset_routine_filter_btn")
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.testTag("routine_category_filter_row")
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategoryTag == "All",
                                onClick = { selectedCategoryTag = "All" },
                                label = {
                                    Text(
                                        text = if (isPersian) "همه (${routines.size})"
                                        else "All (${routines.size})",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("filter_tag_chip_All")
                            )
                        }
                        items(allAvailableTags, key = { it }) { tag ->
                            val count = routines.count { r ->
                                r.groupName.equals(tag, ignoreCase = true) ||
                                    r.tags.any { it.equals(tag, ignoreCase = true) }
                            }
                            FilterChip(
                                selected = selectedCategoryTag.equals(tag, ignoreCase = true),
                                onClick = {
                                    selectedCategoryTag = if (selectedCategoryTag.equals(tag, ignoreCase = true)) {
                                        "All"
                                    } else {
                                        tag
                                    }
                                },
                                label = { Text("$tag ($count)", style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("filter_tag_chip_$tag")
                            )
                        }
                    }
                }
            }
        }

        if (filteredRoutines.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_filtered_routines_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isPersian) "روتینی با این گروه، دسته‌بندی یا عبارت یافت نشد."
                            else "No routines match the selected group/category or search query \"$searchQuery\".",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = {
                                selectedGroupId = "ALL"
                                selectedCategoryTag = "All"
                                selectedStatusFilter = "ALL"
                                searchQuery = ""
                            }
                        ) {
                            Text(if (isPersian) "نمایش همه روتین‌ها" else "Show All Routines")
                        }
                    }
                }
            }
        }

        items(filteredRoutines, key = { it.id }) { routine ->
            val accent = parseHexColor(routine.colorHex)
            HyperOsGlassCard(
                accentColor = accent,
                cornerRadius = 22.dp,
                highlighted = routine.enabled,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEditRoutine(routine) }
                    .testTag("routine_card_${routine.id}")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                            IconOrb(routine.iconName, routine.colorHex, size = 40.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = routine.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = routine.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(Modifier.width(6.dp))

                        // Visual Status Indicator + Toggle Switch Column/Row
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            RoutineStatusIndicatorPill(
                                enabled = routine.enabled,
                                isPersian = isPersian,
                                onToggle = { onToggleEnabled(routine, !routine.enabled) },
                                modifier = Modifier.testTag("routine_status_badge_${routine.id}")
                            )
                            Switch(
                                checked = routine.enabled,
                                onCheckedChange = { onToggleEnabled(routine, it) },
                                modifier = Modifier.testTag("switch_routine_${routine.id}")
                            )
                        }
                    }

                    // Room Group Badge + Category Tags Strip on Card
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            val grpColor = categoryTagColor(routine.groupName)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(grpColor.copy(alpha = 0.22f))
                                    .border(1.dp, grpColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                    .clickable { quickTaggingRoutine = routine }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("routine_group_badge_${routine.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Folder,
                                    contentDescription = null,
                                    tint = grpColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = routine.groupName.ifBlank { "Productivity" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = grpColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        val displayTags = routine.tags.ifEmpty { listOf("Productivity") }
                        items(displayTags) { tag ->
                            val tagColor = categoryTagColor(tag)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(tagColor.copy(alpha = 0.16f))
                                    .border(
                                        width = if (selectedCategoryTag.equals(tag, ignoreCase = true)) 1.dp else 0.dp,
                                        color = if (selectedCategoryTag.equals(tag, ignoreCase = true)) tagColor else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedCategoryTag = tag }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("routine_${routine.id}_tag_$tag")
                            ) {
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tagColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        item {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable { quickTaggingRoutine = routine }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("quick_tag_btn_${routine.id}")
                            ) {
                                Text(
                                    text = if (isPersian) "+ گروه/برچسب" else "+ Group / Tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        item {
                            val scheduleSummary = extractRoutineScheduleBadgeText(routine, isPersian)
                            if (scheduleSummary != null) {
                                HyperOsScheduleBadge(
                                    scheduleText = scheduleSummary,
                                    onClick = { schedulingRoutine = routine },
                                    modifier = Modifier.testTag("routine_schedule_badge_${routine.id}")
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF38BDF8).copy(alpha = 0.14f))
                                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .clickable { schedulingRoutine = routine }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("routine_add_schedule_chip_${routine.id}")
                                ) {
                                    Text(
                                        text = if (isPersian) "+ زمان‌بندی تکرارشونده" else "+ Recurring Schedule",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF38BDF8),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Visual IF -> THEN Flow Summary with Parameter Values
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BadgePill("IF (${routine.triggerOperator})", Color(0xFF38BDF8))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = routine.triggers.joinToString(" • ") { tr ->
                                    val params = if (tr.configuration.isNotEmpty()) {
                                        " (${tr.configuration.entries.joinToString { "${it.key}=${it.value}" }})"
                                    } else ""
                                    "${tr.title}$params"
                                }.ifBlank { "Manual Trigger" },
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (routine.conditionGroups.isNotEmpty() && routine.conditionGroups.first().rules.isNotEmpty()) {
                            val r = routine.conditionGroups.first().rules.first()
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BadgePill("COND", Color(0xFFF59E0B))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${r.leftOperand} ${r.comparison} ${r.rightOperand}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFBBF24),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BadgePill("THEN (${routine.actions.size})", Color(0xFF10B981))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = routine.actions.joinToString(" → ") { ac ->
                                    val params = if (ac.configuration.isNotEmpty()) {
                                        " [${ac.configuration.entries.joinToString { "${it.key}=${it.value}" }}]"
                                    } else ""
                                    "${ac.title}$params"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Action Bar (Mobile-Sized Compact Buttons)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalButton(
                                onClick = { onRunNow(routine) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("run_routine_btn_${routine.id}")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "اجرا" else "Run",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            OutlinedButton(
                                onClick = { onEditRoutine(routine) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("edit_values_btn_${routine.id}")
                            ) {
                                Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isPersian) "ویرایش مقادیر" else "Edit Values",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HyperOsFavoriteButton(
                                isFavorite = routine.isFavorite,
                                onToggle = { onToggleFavorite(routine) },
                                modifier = Modifier.testTag("routine_favorite_btn_${routine.id}")
                            )
                            UnifiedToolbarIconButton(
                                icon = Icons.Filled.EventRepeat,
                                contentDescription = "Configure Recurring Schedule",
                                tint = Color(0xFFA855F7),
                                containerColor = Color(0xFFA855F7).copy(alpha = 0.14f),
                                onClick = { schedulingRoutine = routine },
                                modifier = Modifier.testTag("routine_schedule_btn_${routine.id}")
                            )
                            UnifiedToolbarIconButton(
                                icon = Icons.Filled.ContentCopy,
                                contentDescription = "Duplicate Routine",
                                tint = Color(0xFF38BDF8),
                                containerColor = Color(0xFF38BDF8).copy(alpha = 0.14f),
                                onClick = { onDuplicate(routine) },
                                modifier = Modifier.testTag("duplicate_routine_btn_${routine.id}")
                            )
                            UnifiedToolbarIconButton(
                                icon = Icons.Filled.Delete,
                                contentDescription = "Delete Routine",
                                tint = MaterialTheme.colorScheme.error,
                                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                                onClick = { onDelete(routine) },
                                modifier = Modifier.testTag("delete_routine_btn_${routine.id}")
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

fun matchesRoutineSearchQuery(routine: RoutineEntity, rawQuery: String): Boolean {
    val cleaned = rawQuery.trim()
    if (cleaned.isEmpty()) return true
    if (routine.name.contains(cleaned, ignoreCase = true) ||
        routine.groupName.contains(cleaned, ignoreCase = true) ||
        routine.description.contains(cleaned, ignoreCase = true) ||
        routine.tags.any { it.contains(cleaned, ignoreCase = true) }
    ) {
        return true
    }
    val tokens = cleaned.split("\\s+".toRegex()).filter { it.isNotEmpty() }
    return tokens.all { token ->
        val normalizedToken = token.removePrefix("#")
        routine.name.contains(normalizedToken, ignoreCase = true) ||
            routine.groupName.contains(normalizedToken, ignoreCase = true) ||
            routine.groupId.contains(normalizedToken, ignoreCase = true) ||
            routine.description.contains(normalizedToken, ignoreCase = true) ||
            routine.tags.any { it.contains(normalizedToken, ignoreCase = true) } ||
            routine.triggers.any { tr ->
                tr.title.contains(normalizedToken, ignoreCase = true) ||
                    tr.type.contains(normalizedToken, ignoreCase = true) ||
                    tr.category.contains(normalizedToken, ignoreCase = true) ||
                    tr.configuration.any { (k, v) ->
                        k.contains(normalizedToken, ignoreCase = true) ||
                            v.contains(normalizedToken, ignoreCase = true) ||
                            "${v}%".contains(normalizedToken, ignoreCase = true)
                    }
            } ||
            routine.conditionGroups.any { grp ->
                grp.rules.any { r ->
                    r.leftOperand.contains(normalizedToken, ignoreCase = true) ||
                        r.comparison.contains(normalizedToken, ignoreCase = true) ||
                        r.rightOperand.contains(normalizedToken, ignoreCase = true)
                }
            } ||
            routine.actions.any { ac ->
                ac.title.contains(normalizedToken, ignoreCase = true) ||
                    ac.type.contains(normalizedToken, ignoreCase = true) ||
                    ac.category.contains(normalizedToken, ignoreCase = true) ||
                    ac.configuration.any { (k, v) ->
                        k.contains(normalizedToken, ignoreCase = true) ||
                            v.contains(normalizedToken, ignoreCase = true) ||
                            "${v}%".contains(normalizedToken, ignoreCase = true)
                    }
            }
    }
}

fun categoryTagColor(tag: String): Color {
    return when (tag.lowercase()) {
        "productivity", "work" -> Color(0xFF38BDF8)
        "smart home", "home" -> Color(0xFF10B981)
        "social" -> Color(0xFFEC4899)
        "battery", "battery & power" -> Color(0xFFF59E0B)
        "connectivity" -> Color(0xFFA855F7)
        "sleep", "sleep & lifestyle" -> Color(0xFF818CF8)
        "study" -> Color(0xFF34D399)
        "driving" -> Color(0xFFFB923C)
        "gaming" -> Color(0xFFF472B6)
        "media" -> Color(0xFFC084FC)
        else -> Color(0xFF94A3B8)
    }
}

@Composable
private fun RoutineGroupManagerDialog(
    groups: List<RoutineGroupEntity>,
    routines: List<RoutineEntity>,
    isPersian: Boolean,
    onCreateGroup: (name: String, description: String, iconName: String, colorHex: String) -> Unit,
    onDeleteGroup: (RoutineGroupEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var newGroupName by remember { mutableStateOf("") }
    var newGroupDesc by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableStateOf("#38BDF8") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isPersian) "مدیریت گروه‌های کتابخانه (Room DB)" else "Manage Routine Groups (Room Entity)",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isPersian) "گروه‌های ذخیره‌شده در دیتابیس Room برای دسته‌بندی روتین‌ها:"
                    else "Create or manage Room database groups (e.g., Productivity, Smart Home, Social) to organize your library:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    groups.forEach { grp ->
                        val count = routines.count {
                            it.groupId == grp.id || it.groupName.equals(grp.name, ignoreCase = true)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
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
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(parseHexColor(grp.colorHex))
                                )
                                Column {
                                    Text(
                                        text = "${grp.name} ($count)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (grp.description.isNotBlank()) {
                                        Text(
                                            text = grp.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (!grp.isBuiltIn) {
                                IconButton(
                                    onClick = { onDeleteGroup(grp) },
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("delete_group_btn_${grp.id}")
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Delete Group",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = newGroupName,
                    onValueChange = { newGroupName = it },
                    label = {
                        Text(if (isPersian) "نام گروه جدید (مثلاً AI Prompts)" else "New Group Name (e.g., AI Prompts, Office)")
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_group_name_input")
                )

                OutlinedTextField(
                    value = newGroupDesc,
                    onValueChange = { newGroupDesc = it },
                    label = {
                        Text(if (isPersian) "توضیح کوتاه گروه" else "Group Description")
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_group_desc_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AvailableColors) { hex ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(
                                    if (hex == selectedColorHex) 2.dp else 0.dp,
                                    Color.White,
                                    CircleShape
                                )
                                .clickable { selectedColorHex = hex }
                        )
                    }
                }

                Button(
                    onClick = {
                        if (newGroupName.isNotBlank()) {
                            onCreateGroup(newGroupName.trim(), newGroupDesc.trim(), "Folder", selectedColorHex)
                            newGroupName = ""
                            newGroupDesc = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_new_group_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isPersian) "افزودن گروه به دیتابیس Room" else "Save New Group to Room DB")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isPersian) "بستن" else "Done")
            }
        }
    )
}

@Composable
private fun QuickRoutineTagDialog(
    routine: RoutineEntity,
    routineGroups: List<RoutineGroupEntity>,
    allKnownTags: List<String>,
    isPersian: Boolean,
    onAssignGroup: (RoutineGroupEntity) -> Unit,
    onSaveTags: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedGroupId by remember { mutableStateOf(routine.groupId) }
    var selectedTags by remember { mutableStateOf(routine.tags.ifEmpty { listOf("Productivity") }) }
    var customTagInput by remember { mutableStateOf("") }
    val combinedOptions = remember(allKnownTags, selectedTags) {
        (BuiltInRoutineTags + allKnownTags + selectedTags).distinct()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isPersian) "گروه Room و برچسب‌های دسته‌بندی" else "Assign Room Group & Category Tags",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = routine.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (isPersian) "۱. انتخاب گروه اصلی (Room Group Entity):"
                    else "1. Primary Room Group (Productivity, Smart Home, Social, etc.):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(routineGroups, key = { it.id }) { grp ->
                        val isGrpSelected = selectedGroupId == grp.id || routine.groupName.equals(grp.name, ignoreCase = true)
                        FilterChip(
                            selected = isGrpSelected,
                            onClick = {
                                selectedGroupId = grp.id
                                onAssignGroup(grp)
                                if (selectedTags.none { it.equals(grp.name, ignoreCase = true) }) {
                                    selectedTags = listOf(grp.name) + selectedTags
                                }
                            },
                            label = { Text(grp.name) },
                            modifier = Modifier.testTag("dialog_group_option_${grp.id}")
                        )
                    }
                }

                Text(
                    text = if (isPersian) "۲. برچسب‌های دسته‌بندی (تگ‌های چندگانه):"
                    else "2. Category Tags (Select multiple or add custom):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(combinedOptions) { tag ->
                        val isSelected = selectedTags.any { it.equals(tag, ignoreCase = true) }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedTags = if (isSelected) {
                                    selectedTags.filterNot { it.equals(tag, ignoreCase = true) }
                                } else {
                                    selectedTags + tag
                                }
                            },
                            label = { Text(tag) },
                            modifier = Modifier.testTag("dialog_tag_option_$tag")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customTagInput,
                        onValueChange = { customTagInput = it },
                        label = { Text(if (isPersian) "برچسب سفارشی" else "New Custom Tag") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_dialog_custom_tag_input")
                    )
                    FilledTonalButton(
                        onClick = {
                            val trimmed = customTagInput.trim()
                            if (trimmed.isNotEmpty() && selectedTags.none { it.equals(trimmed, ignoreCase = true) }) {
                                selectedTags = selectedTags + trimmed
                                customTagInput = ""
                            }
                        },
                        modifier = Modifier.testTag("quick_dialog_add_tag_btn")
                    ) {
                        Text(if (isPersian) "افزودن" else "Add")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveTags(selectedTags.ifEmpty { listOf("Productivity") }) },
                modifier = Modifier.testTag("quick_dialog_save_tags_btn")
            ) {
                Text(if (isPersian) "ذخیره" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isPersian) "انصراف" else "Cancel")
            }
        }
    )
}

@Composable
private fun BadgePill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.18f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun VisualRoutineEditor(
    initialRoutine: RoutineEntity,
    routineGroups: List<RoutineGroupEntity> = DefaultCatalogSeed.builtInRoutineGroups(),
    isPersian: Boolean,
    onSave: (RoutineEntity) -> Unit,
    onCancel: () -> Unit
) {
    BackHandler { onCancel() }

    var name by remember { mutableStateOf(initialRoutine.name) }
    var description by remember { mutableStateOf(initialRoutine.description) }
    var iconName by remember { mutableStateOf(initialRoutine.iconName) }
    var colorHex by remember { mutableStateOf(initialRoutine.colorHex) }
    var groupId by remember { mutableStateOf(initialRoutine.groupId) }
    var groupName by remember { mutableStateOf(initialRoutine.groupName.ifBlank { "Productivity" }) }
    var tags by remember { mutableStateOf(initialRoutine.tags.ifEmpty { listOf("Productivity") }) }
    var customTagText by remember { mutableStateOf("") }
    var triggerOperator by remember { mutableStateOf(initialRoutine.triggerOperator) }
    var triggers by remember { mutableStateOf(initialRoutine.triggers) }
    var conditionGroups by remember { mutableStateOf(initialRoutine.conditionGroups) }
    var actions by remember { mutableStateOf(initialRoutine.actions) }
    var showAppearanceAndTags by remember { mutableStateOf(false) }

    var showTriggerPicker by remember { mutableStateOf(false) }
    var showActionPicker by remember { mutableStateOf(false) }
    var showConditionDialog by remember { mutableStateOf(false) }

    var configuringTrigger by remember { mutableStateOf<TriggerSpec?>(null) }
    var configuringConditionRule by remember { mutableStateOf<ConditionRule?>(null) }
    var configuringAction by remember { mutableStateOf<ActionSpec?>(null) }

    val saveCurrentRoutine = {
        onSave(
            initialRoutine.copy(
                name = name.ifBlank { "Untitled Routine" },
                description = description,
                iconName = iconName,
                colorHex = colorHex,
                triggerOperator = triggerOperator,
                triggers = triggers,
                conditionGroups = conditionGroups,
                actions = actions.mapIndexed { idx, ac -> ac.copy(order = idx) },
                groupId = groupId,
                groupName = groupName,
                tags = (listOf(groupName) + tags).map { it.trim() }.filter { it.isNotEmpty() }.distinct().ifEmpty { listOf("Productivity") },
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    if (showTriggerPicker) {
        TriggerCatalogDialog(
            isPersian = isPersian,
            onSelect = { catalogItem, customParams ->
                val newSpec = TriggerSpec(
                    id = "tr_${UUID.randomUUID().toString().take(6)}",
                    type = catalogItem.type,
                    title = formatTriggerTitleWithParams(
                        if (isPersian) catalogItem.titleFa else catalogItem.titleEn,
                        catalogItem.type,
                        customParams
                    ),
                    category = catalogItem.category.name,
                    configuration = customParams
                )
                triggers = triggers + newSpec
                showTriggerPicker = false
            },
            onDismiss = { showTriggerPicker = false }
        )
    }

    if (showActionPicker) {
        ActionCatalogDialog(
            isPersian = isPersian,
            onSelect = { catalogItem, customParams, delaySec, isElse ->
                val baseTitle = if (isPersian) catalogItem.titleFa else catalogItem.titleEn
                val newAction = ActionSpec(
                    id = "ac_${UUID.randomUUID().toString().take(6)}",
                    type = catalogItem.type,
                    title = formatActionTitleWithParams(baseTitle, catalogItem.type, customParams),
                    category = catalogItem.category.name,
                    configuration = customParams,
                    order = actions.size,
                    delayMs = delaySec * 1000L,
                    isElseBranch = isElse
                )
                actions = actions + newAction
                showActionPicker = false
            },
            onDismiss = { showActionPicker = false }
        )
    }

    if (showConditionDialog) {
        ConditionRuleDialog(
            initialRule = null,
            initialGroupOp = conditionGroups.firstOrNull()?.operator ?: "AND",
            onSaveRule = { left, comp, right, op ->
                val rule = ConditionRule(
                    id = "cr_${UUID.randomUUID().toString().take(6)}",
                    leftOperand = left,
                    comparison = comp,
                    rightOperand = right
                )
                val existingGroup = conditionGroups.firstOrNull()
                conditionGroups = if (existingGroup != null) {
                    listOf(existingGroup.copy(operator = op, rules = existingGroup.rules + rule))
                } else {
                    listOf(
                        ConditionGroup(
                            id = "cg_${UUID.randomUUID().toString().take(6)}",
                            operator = op,
                            rules = listOf(rule)
                        )
                    )
                }
                showConditionDialog = false
            },
            onDismiss = { showConditionDialog = false }
        )
    }

    val currentTriggerToEdit = configuringTrigger
    if (currentTriggerToEdit != null) {
        TriggerConfigEditDialog(
            trigger = currentTriggerToEdit,
            isPersian = isPersian,
            onSaveUpdated = { updated ->
                triggers = triggers.map { if (it.id == updated.id) updated else it }
                configuringTrigger = null
            },
            onDismiss = { configuringTrigger = null }
        )
    }

    val currentRuleToEdit = configuringConditionRule
    if (currentRuleToEdit != null) {
        ConditionRuleDialog(
            initialRule = currentRuleToEdit,
            initialGroupOp = conditionGroups.firstOrNull()?.operator ?: "AND",
            onSaveRule = { left, comp, right, op ->
                conditionGroups = conditionGroups.map { grp ->
                    grp.copy(
                        operator = op,
                        rules = grp.rules.map { r ->
                            if (r.id == currentRuleToEdit.id) {
                                r.copy(leftOperand = left, comparison = comp, rightOperand = right)
                            } else r
                        }
                    )
                }
                configuringConditionRule = null
            },
            onDismiss = { configuringConditionRule = null }
        )
    }

    val currentConfiguringAction = configuringAction
    if (currentConfiguringAction != null) {
        ActionConfigEditDialog(
            action = currentConfiguringAction,
            isPersian = isPersian,
            onSaveUpdated = { updated ->
                actions = actions.map { if (it.id == updated.id) updated else it }
                configuringAction = null
            },
            onDismiss = { configuringAction = null }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("visual_routine_editor"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header with Quick Save & Cancel
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPersian) "ویرایش آسان مقادیر روتین" else "Quick Routine & Value Editor",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isPersian) "مقادیر را مستقیماً با اسلایدر، کلید یا دکمه‌های آماده تغییر دهید."
                        else "Adjust sliders, switches, and presets directly below — no complex menus needed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onCancel,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(if (isPersian) "انصراف" else "Cancel")
                    }
                    Button(
                        onClick = saveCurrentRoutine,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981),
                            contentColor = Color.Black
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("top_save_routine_btn")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isPersian) "ذخیره" else "Save", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // SECTION 1: WHEN (IF TRIGGERS) — Direct Inline Sliders & Presets
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0C4A6E).copy(alpha = 0.22f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPersian) "۱. چه زمانی اجرا شود؟ (IF)" else "1. WHEN (Trigger Values)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF38BDF8)
                            )
                            Text(
                                text = if (isPersian) "درصد باتری، ساعت یا دما را مستقیماً در زیر تغییر دهید"
                                else "Slide or tap a preset chip to change trigger values instantly",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = { showTriggerPicker = true },
                            modifier = Modifier.testTag("add_trigger_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPersian) "افزودن" else "Add Trigger")
                        }
                    }

                    if (triggers.size > 1) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPersian) "ترکیب شرط‌ها:" else "Combine:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            listOf("AND" to "All (AND)", "OR" to "Any (OR)").forEach { (op, label) ->
                                FilterChip(
                                    selected = triggerOperator == op,
                                    onClick = { triggerOperator = op },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }

                    triggers.forEach { tr ->
                        val catItem = TriggerAndActionRegistry.findTriggerCatalog(tr.type)
                        val baseTitle = catItem?.let { if (isPersian) it.titleFa else it.titleEn } ?: tr.title
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(14.dp)
                                .testTag("trigger_row_${tr.id}"),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF38BDF8)
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = { configuringTrigger = tr },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .testTag("edit_trigger_${tr.id}")
                                    ) {
                                        Icon(
                                            Icons.Filled.Tune,
                                            contentDescription = "More Trigger Options",
                                            tint = Color(0xFF38BDF8),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { triggers = triggers.filterNot { it.id == tr.id } },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "Remove Trigger",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            // Direct Inline Trigger Value Controls!
                            InlineTriggerValueControls(
                                trigger = tr,
                                isPersian = isPersian,
                                onUpdateParams = { newParams ->
                                    val updatedSpec = tr.copy(
                                        title = formatTriggerTitleWithParams(baseTitle, tr.type, newParams),
                                        configuration = newParams
                                    )
                                    triggers = triggers.map { if (it.id == tr.id) updatedSpec else it }
                                }
                            )
                        }
                    }
                }
            }
        }

        // SECTION 2: DO (THEN ACTIONS) — Direct Inline Sliders, Switches & Presets
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF064E3B).copy(alpha = 0.22f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPersian) "۲. چه کاری انجام شود؟ (THEN)" else "2. DO (Action Values)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF34D399)
                            )
                            Text(
                                text = if (isPersian) "نور صفحه، صدا، سقف شارژ یا وای‌فای را با یک لمس تنظیم کنید"
                                else "Set brightness, volume, charge limit, or toggles directly below",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = { showActionPicker = true },
                            modifier = Modifier.testTag("add_action_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPersian) "افزودن اکشن" else "Add Action")
                        }
                    }
                }
            }
        }

        itemsIndexed(actions, key = { _, item -> item.id }) { index, action ->
            val catItem = TriggerAndActionRegistry.findActionCatalog(action.type)
            val baseTitle = catItem?.let { if (isPersian) it.titleFa else it.titleEn } ?: action.title
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("action_row_${action.id}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BadgePill(
                                text = if (action.isElseBranch) "ELSE #${index + 1}" else "#${index + 1}",
                                color = if (action.isElseBranch) Color(0xFFF43F5E) else Color(0xFF10B981)
                            )
                            Text(
                                text = action.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row {
                            IconButton(
                                onClick = { configuringAction = action },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("edit_action_${action.id}")
                            ) {
                                Icon(
                                    Icons.Filled.Tune,
                                    contentDescription = "More Action Options",
                                    modifier = Modifier.size(18.dp),
                                    tint = Color(0xFF10B981)
                                )
                            }
                            if (actions.size > 1) {
                                IconButton(
                                    enabled = index > 0,
                                    onClick = {
                                        val mutable = actions.toMutableList()
                                        val item = mutable.removeAt(index)
                                        mutable.add(index - 1, item)
                                        actions = mutable.mapIndexed { idx, ac -> ac.copy(order = idx) }
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Filled.ArrowUpward, contentDescription = "Move Up", modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    enabled = index < actions.lastIndex,
                                    onClick = {
                                        val mutable = actions.toMutableList()
                                        val item = mutable.removeAt(index)
                                        mutable.add(index + 1, item)
                                        actions = mutable.mapIndexed { idx, ac -> ac.copy(order = idx) }
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Filled.ArrowDownward, contentDescription = "Move Down", modifier = Modifier.size(16.dp))
                                }
                            }
                            IconButton(
                                onClick = {
                                    actions = actions.filterNot { it.id == action.id }
                                        .mapIndexed { idx, ac -> ac.copy(order = idx) }
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Remove Action",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Direct Inline Action Value Controls!
                    InlineActionValueControls(
                        action = action,
                        isPersian = isPersian,
                        onUpdateParams = { newParams ->
                            val updatedAction = action.copy(
                                title = formatActionTitleWithParams(baseTitle, action.type, newParams),
                                configuration = newParams
                            )
                            actions = actions.map { if (it.id == action.id) updatedAction else it }
                        }
                    )
                }
            }
        }

        // SECTION 3: OPTIONAL EXTRA CONDITIONS (Simple Inline Sliders)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF78350F).copy(alpha = 0.16f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPersian) "۳. شرط‌های کمکی (اختیاری)" else "3. Extra Conditions (Optional)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFBBF24)
                            )
                            Text(
                                text = if (isPersian) "فقط در صورتی اجرا شود که این شرط‌ها برقرار باشند"
                                else "Only run when these extra checks also match",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = { showConditionDialog = true },
                            modifier = Modifier.testTag("add_condition_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPersian) "افزودن شرط" else "Add Check")
                        }
                    }

                    conditionGroups.flatMap { it.rules }.forEach { rule ->
                        val numericRight = rule.rightOperand.toFloatOrNull()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(12.dp)
                                .testTag("condition_row_${rule.id}"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${rule.leftOperand} ${rule.comparison} ${rule.rightOperand}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFBBF24),
                                    modifier = Modifier.weight(1f)
                                )
                                Row {
                                    IconButton(
                                        onClick = { configuringConditionRule = rule },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .testTag("edit_condition_${rule.id}")
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit Condition Rule", tint = Color(0xFFFBBF24), modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            conditionGroups = conditionGroups.map { grp ->
                                                grp.copy(rules = grp.rules.filterNot { it.id == rule.id })
                                            }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Remove Condition", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            if (numericRight != null) {
                                Slider(
                                    value = numericRight.coerceIn(0f, 100f),
                                    onValueChange = { newVal ->
                                        val updatedRight = newVal.toInt().toString()
                                        conditionGroups = conditionGroups.map { grp ->
                                            grp.copy(
                                                rules = grp.rules.map { r ->
                                                    if (r.id == rule.id) r.copy(rightOperand = updatedRight) else r
                                                }
                                            )
                                        }
                                    },
                                    valueRange = 0f..100f
                                )
                            } else if (rule.rightOperand.equals("true", true) || rule.rightOperand.equals("false", true)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("true" to "Yes (True)", "false" to "No (False)").forEach { (boolVal, label) ->
                                        FilterChip(
                                            selected = rule.rightOperand.equals(boolVal, ignoreCase = true),
                                            onClick = {
                                                conditionGroups = conditionGroups.map { grp ->
                                                    grp.copy(
                                                        rules = grp.rules.map { r ->
                                                            if (r.id == rule.id) r.copy(rightOperand = boolVal) else r
                                                        }
                                                    )
                                                }
                                            },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SECTION 4: ROUTINE NAME, GROUP & APPEARANCE
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isPersian) "۴. نام و دسته‌بندی روتین" else "4. Routine Name & Category",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(if (isPersian) "نام روتین" else "Routine Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_routine_name_input")
                    )

                    // Room Group Selector in Editor
                    Text(
                        text = if (isPersian) "گروه (Productivity، Smart Home، Social و ...)"
                        else "Group",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF10B981)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("editor_routine_groups_row")
                    ) {
                        items(routineGroups, key = { it.id }) { grp ->
                            val isSelected = groupId == grp.id || groupName.equals(grp.name, ignoreCase = true)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    groupId = grp.id
                                    groupName = grp.name
                                    if (tags.none { it.equals(grp.name, ignoreCase = true) }) {
                                        tags = listOf(grp.name) + tags
                                    }
                                },
                                label = { Text(grp.name) },
                                modifier = Modifier.testTag("editor_group_chip_${grp.id}")
                            )
                        }
                    }

                    // Category Tags Selector
                    val allEditorTagChoices = remember(tags) {
                        (BuiltInRoutineTags + tags).distinct()
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("editor_category_tags_row")
                    ) {
                        items(allEditorTagChoices) { tagOption ->
                            val isSelected = tags.any { it.equals(tagOption, ignoreCase = true) }
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    tags = if (isSelected) {
                                        tags.filterNot { it.equals(tagOption, ignoreCase = true) }
                                    } else {
                                        tags + tagOption
                                    }
                                },
                                label = { Text("#$tagOption") },
                                modifier = Modifier.testTag("editor_tag_chip_$tagOption")
                            )
                        }
                    }

                    TextButton(
                        onClick = { showAppearanceAndTags = !showAppearanceAndTags },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (showAppearanceAndTags) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isPersian) "تغییر آیکون، رنگ، توضیحات یا برچسب سفارشی"
                            else "Customize Icon, Color, Description & Custom Tag"
                        )
                    }

                    if (showAppearanceAndTags) {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text(if (isPersian) "توضیحات" else "Description") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AvailableIcons) { ic ->
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (ic == iconName) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable { iconName = ic },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(resolveIconByName(ic), contentDescription = ic)
                                }
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AvailableColors) { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(parseHexColor(hex))
                                        .border(
                                            if (hex == colorHex) 2.5.dp else 0.dp,
                                            Color.White,
                                            CircleShape
                                        )
                                        .clickable { colorHex = hex }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customTagText,
                            onValueChange = { customTagText = it },
                            label = {
                                Text(
                                    if (isPersian) "برچسب جدید"
                                    else "Add Custom Tag (e.g., Office, Gym)"
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("editor_custom_tag_input")
                        )
                        FilledTonalButton(
                            onClick = {
                                val clean = customTagText.trim()
                                if (clean.isNotEmpty() && tags.none { it.equals(clean, ignoreCase = true) }) {
                                    tags = tags + clean
                                    customTagText = ""
                                }
                            },
                            modifier = Modifier.testTag("editor_add_custom_tag_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPersian) "افزودن" else "Add Tag")
                        }
                    }
                }
            }
        }

        // Bottom Save / Cancel Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isPersian) "انصراف" else "Cancel")
                }
                Button(
                    onClick = saveCurrentRoutine,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF10B981),
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_routine_editor_btn")
                ) {
                    Text(
                        text = if (isPersian) "ذخیره روتین" else "Save Routine",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun InlineTriggerValueControls(
    trigger: TriggerSpec,
    isPersian: Boolean,
    onUpdateParams: (Map<String, String>) -> Unit
) {
    val catalog = TriggerAndActionRegistry.findTriggerCatalog(trigger.type)
    val params = remember(trigger.configuration, trigger.type) {
        val merged = (catalog?.defaultParams ?: emptyMap()).toMutableMap()
        merged.putAll(trigger.configuration)
        merged
    }

    when (trigger.type) {
        "BATTERY_BELOW", "BATTERY_ABOVE" -> {
            val defaultThreshold = if (trigger.type == "BATTERY_ABOVE") 80f else 20f
            val currentPct = (params["threshold"]?.toFloatOrNull() ?: defaultThreshold).coerceIn(5f, 100f)
            val presets = if (trigger.type == "BATTERY_ABOVE") {
                listOf("70", "75", "80", "85", "90", "95")
            } else {
                listOf("10", "15", "20", "25", "30", "40")
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersian) "درصد باتری:" else "Battery Level:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "${currentPct.toInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF38BDF8)
                    )
                }
                Slider(
                    value = currentPct,
                    onValueChange = { newVal ->
                        onUpdateParams(params.toMutableMap().apply { put("threshold", newVal.toInt().toString()) })
                    },
                    valueRange = 5f..100f,
                    modifier = Modifier.testTag("inline_slider_trigger_${trigger.id}")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presets) { p ->
                        FilterChip(
                            selected = currentPct.toInt().toString() == p,
                            onClick = {
                                onUpdateParams(params.toMutableMap().apply { put("threshold", p) })
                            },
                            label = { Text("$p%") }
                        )
                    }
                }
            }
        }

        "BATTERY_TEMPERATURE" -> {
            val tempVal = (params["maxTempC"]?.toFloatOrNull() ?: 42f).coerceIn(25f, 55f)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersian) "حداکثر دمای باتری:" else "Temperature Limit:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "${tempVal.toInt()}°C",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFF59E0B)
                    )
                }
                Slider(
                    value = tempVal,
                    onValueChange = { newVal ->
                        onUpdateParams(params.toMutableMap().apply { put("maxTempC", newVal.toInt().toString()) })
                    },
                    valueRange = 25f..55f
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("36", "38", "40", "42", "45")) { t ->
                        FilterChip(
                            selected = tempVal.toInt().toString() == t,
                            onClick = {
                                onUpdateParams(params.toMutableMap().apply { put("maxTempC", t) })
                            },
                            label = { Text("$t°C") }
                        )
                    }
                }
            }
        }

        "TIME_RECURRING_SCHEDULE", "TIME_SPECIFIC", "TIME_WEEKDAYS", "TIME_SPECIFIC_DATETIME" -> {
            val currentTime = params["time"] ?: "08:00"
            val recType = (params["recurrenceType"] ?: if (trigger.type == "TIME_WEEKDAYS") "WEEKLY" else "DAILY").uppercase()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isPersian) "انتخاب سریع ساعت اجرا: $currentTime" else "Execution Time: $currentTime",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("04:00", "07:00", "08:00", "09:00", "12:00", "18:00", "22:00", "23:00")) { tm ->
                        FilterChip(
                            selected = currentTime == tm,
                            onClick = {
                                onUpdateParams(params.toMutableMap().apply { put("time", tm) })
                            },
                            label = { Text(tm) }
                        )
                    }
                }
                if (trigger.type == "TIME_RECURRING_SCHEDULE") {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("DAILY" to "Daily", "WEEKLY" to "Weekly", "CALENDAR_DAYS" to "Calendar").forEach { (k, label) ->
                            FilterChip(
                                selected = recType == k,
                                onClick = {
                                    onUpdateParams(params.toMutableMap().apply { put("recurrenceType", k) })
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }
                if (recType == "WEEKLY" || trigger.type == "TIME_WEEKDAYS") {
                    val dayKey = if (params.containsKey("days")) "days" else "daysOfWeek"
                    val currentDays = (params[dayKey] ?: "Mon,Tue,Wed,Thu,Fri")
                        .split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")) { day ->
                            val isSelected = currentDays.any { it.equals(day, ignoreCase = true) }
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    val nextDays = if (isSelected) {
                                        currentDays.filterNot { it.equals(day, ignoreCase = true) }
                                    } else {
                                        currentDays + day
                                    }
                                    onUpdateParams(
                                        params.toMutableMap().apply {
                                            put(dayKey, nextDays.ifEmpty { listOf("Mon") }.joinToString(","))
                                        }
                                    )
                                },
                                label = { Text(day) }
                            )
                        }
                    }
                }
            }
        }

        "TIME_INTERVAL" -> {
            val currentInterval = params["intervalMinutes"] ?: "60"
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isPersian) "فاصله تکرار: هر $currentInterval دقیقه" else "Repeat Interval: Every $currentInterval min",
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("15", "30", "60", "120", "240")) { mins ->
                        FilterChip(
                            selected = currentInterval == mins,
                            onClick = {
                                onUpdateParams(params.toMutableMap().apply { put("intervalMinutes", mins) })
                            },
                            label = { Text("${mins}m") }
                        )
                    }
                }
            }
        }

        else -> {
            if (params.isNotEmpty()) {
                val firstEntry = params.entries.first()
                OutlinedTextField(
                    value = firstEntry.value,
                    onValueChange = { newVal ->
                        onUpdateParams(params.toMutableMap().apply { put(firstEntry.key, newVal) })
                    },
                    label = { Text(friendlyParamLabel(firstEntry.key)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun InlineActionValueControls(
    action: ActionSpec,
    isPersian: Boolean,
    onUpdateParams: (Map<String, String>) -> Unit
) {
    val catalog = TriggerAndActionRegistry.findActionCatalog(action.type)
    val params = remember(action.configuration, action.type) {
        val merged = (catalog?.defaultParams ?: emptyMap()).toMutableMap()
        merged.putAll(action.configuration)
        merged
    }

    when {
        action.type == "POWER_CHARGE_LIMIT" -> {
            val maxPct = (params["maxChargePercent"]?.toFloatOrNull() ?: 80f).coerceIn(50f, 100f)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersian) "سقف مجاز شارژ باتری:" else "Stop Charging At:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "${maxPct.toInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF10B981)
                    )
                }
                Slider(
                    value = maxPct,
                    onValueChange = { newVal ->
                        val maxInt = newVal.toInt()
                        onUpdateParams(
                            params.toMutableMap().apply {
                                put("maxChargePercent", maxInt.toString())
                                put("resumeChargePercent", (maxInt - 5).coerceAtLeast(45).toString())
                            }
                        )
                    },
                    valueRange = 50f..100f
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("70", "75", "80", "85", "90", "95")) { p ->
                        FilterChip(
                            selected = maxPct.toInt().toString() == p,
                            onClick = {
                                val maxInt = p.toIntOrNull() ?: 80
                                onUpdateParams(
                                    params.toMutableMap().apply {
                                        put("maxChargePercent", p)
                                        put("resumeChargePercent", (maxInt - 5).toString())
                                    }
                                )
                            },
                            label = { Text("$p%") }
                        )
                    }
                }
            }
        }

        action.type == "SYS_SCHEDULED_RESTART" -> {
            val mode = params["restartMode"] ?: "FULL_REBOOT"
            val countdown = params["countdownSec"] ?: "30"
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isPersian) "نوع راه‌اندازی مجدد:" else "Restart Mode:",
                    style = MaterialTheme.typography.labelMedium
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(
                        listOf(
                            "FULL_REBOOT" to "Full Reboot",
                            "FAST_USERSPACE" to "Fast UI Reboot",
                            "SCHEDULED_POWER_CYCLE" to "Power Timer"
                        )
                    ) { (modeKey, modeLabel) ->
                        FilterChip(
                            selected = mode == modeKey,
                            onClick = {
                                onUpdateParams(params.toMutableMap().apply { put("restartMode", modeKey) })
                            },
                            label = { Text(modeLabel) }
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersian) "شمارش معکوس:" else "Warning Delay:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    listOf("10", "30", "60").forEach { sec ->
                        FilterChip(
                            selected = countdown == sec,
                            onClick = {
                                onUpdateParams(params.toMutableMap().apply { put("countdownSec", sec) })
                            },
                            label = { Text("${sec}s") }
                        )
                    }
                }
            }
        }

        params.containsKey("level") -> {
            val levelVal = (params["level"]?.toFloatOrNull() ?: 50f).coerceIn(0f, 100f)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPersian) "میزان درصد:" else "Level:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "${levelVal.toInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF10B981)
                    )
                }
                Slider(
                    value = levelVal,
                    onValueChange = { newVal ->
                        onUpdateParams(params.toMutableMap().apply { put("level", newVal.toInt().toString()) })
                    },
                    valueRange = 0f..100f
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("0", "20", "40", "60", "80", "100")) { preset ->
                        FilterChip(
                            selected = levelVal.toInt().toString() == preset,
                            onClick = {
                                onUpdateParams(params.toMutableMap().apply { put("level", preset) })
                            },
                            label = { Text("$preset%") }
                        )
                    }
                }
            }
        }

        params.containsKey("enabled") -> {
            val isEnabled = (params["enabled"] ?: "true").equals("true", ignoreCase = true)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = isEnabled,
                            onClick = {
                                onUpdateParams(params.toMutableMap().apply { put("enabled", "true") })
                            },
                            label = { Text(if (isPersian) "روشن (ON)" else "Turn ON") }
                        )
                        FilterChip(
                            selected = !isEnabled,
                            onClick = {
                                onUpdateParams(params.toMutableMap().apply { put("enabled", "false") })
                            },
                            label = { Text(if (isPersian) "خاموش (OFF)" else "Turn OFF") }
                        )
                    }
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { checked ->
                            onUpdateParams(params.toMutableMap().apply { put("enabled", checked.toString()) })
                        }
                    )
                }
                if (action.type == "CONN_CELLULAR_DATA_SET") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SIM 1", "SIM 2").forEach { sim ->
                            FilterChip(
                                selected = (params["simSlot"] ?: "SIM 1") == sim,
                                onClick = {
                                    onUpdateParams(params.toMutableMap().apply { put("simSlot", sim) })
                                },
                                label = { Text(sim) }
                            )
                        }
                    }
                }
            }
        }

        params.containsKey("mode") -> {
            val currentMode = params["mode"] ?: "VIBRATE"
            val modeOptions = when (action.type) {
                "SOUND_RINGER_MODE" -> listOf("NORMAL", "VIBRATE", "SILENT")
                else -> listOf("Balanced", "Performance", "Battery Saver", "Sleep", "Focus")
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(modeOptions) { m ->
                    FilterChip(
                        selected = currentMode.equals(m, ignoreCase = true),
                        onClick = {
                            onUpdateParams(params.toMutableMap().apply { put("mode", m) })
                        },
                        label = { Text(m) }
                    )
                }
            }
        }

        params.containsKey("seconds") -> {
            val currentSec = params["seconds"] ?: "30"
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("15" to "15s", "30" to "30s", "60" to "1m", "120" to "2m", "300" to "5m")) { (secVal, label) ->
                    FilterChip(
                        selected = currentSec == secVal,
                        onClick = {
                            onUpdateParams(params.toMutableMap().apply { put("seconds", secVal) })
                        },
                        label = { Text(label) }
                    )
                }
            }
        }

        params.containsKey("hz") -> {
            val currentHz = params["hz"] ?: "120"
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("60", "90", "120").forEach { hz ->
                    FilterChip(
                        selected = currentHz == hz,
                        onClick = {
                            onUpdateParams(params.toMutableMap().apply { put("hz", hz) })
                        },
                        label = { Text("${hz}Hz") }
                    )
                }
            }
        }

        params.isNotEmpty() -> {
            val firstEntry = params.entries.first()
            OutlinedTextField(
                value = firstEntry.value,
                onValueChange = { newVal ->
                    onUpdateParams(params.toMutableMap().apply { put(firstEntry.key, newVal) })
                },
                label = { Text(friendlyParamLabel(firstEntry.key)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun friendlyParamLabel(key: String): String {
    return when (key) {
        "threshold" -> "Battery Percentage (%)"
        "maxTempC" -> "Temperature Limit (°C)"
        "time" -> "Time (HH:MM)"
        "daysOfWeek", "days" -> "Days of Week (e.g. Mon,Tue,Wed)"
        "calendarDates", "date" -> "Calendar Date (YYYY-MM-DD)"
        "recurrenceType" -> "Schedule Pattern (DAILY / WEEKLY)"
        "intervalMinutes" -> "Interval (Minutes)"
        "maxChargePercent" -> "Stop Charging At (%)"
        "resumeChargePercent" -> "Resume Charging Below (%)"
        "level" -> "Level (%)"
        "enabled" -> "Turn ON (true / false)"
        "simSlot" -> "SIM Card Slot (SIM 1 / SIM 2)"
        "restartMode" -> "Restart Mode"
        "countdownSec" -> "Warning Countdown (Seconds)"
        "seconds" -> "Duration (Seconds)"
        "ssid" -> "Wi-Fi Network Name (SSID)"
        "deviceName" -> "Bluetooth Device Name"
        "packageName" -> "App Name or Package"
        "message", "body" -> "Notification Text"
        "title" -> "Notification Title"
        else -> key.replaceFirstChar { it.uppercase() }
    }
}

private fun formatActionTitleWithParams(
    baseTitle: String,
    type: String,
    params: Map<String, String>
): String {
    return when (type) {
        "CONN_WIFI_SET" -> "Turn Wi-Fi ${if ((params["enabled"] ?: "true").equals("true", true)) "ON" else "OFF"}"
        "CONN_CELLULAR_DATA_SET" -> "Turn Cellular Mobile Data ${if ((params["enabled"] ?: "true").equals("true", true)) "ON" else "OFF"} (${params["simSlot"] ?: "SIM 1"})"
        "CONN_BLUETOOTH_SET" -> "Turn Bluetooth ${if ((params["enabled"] ?: "true").equals("true", true)) "ON" else "OFF"}"
        "POWER_CHARGE_LIMIT" -> "Set Battery Charge Limit Protection (${params["maxChargePercent"] ?: "80"}%)"
        "DISPLAY_BRIGHTNESS", "DISPLAY_BRIGHTNESS_SET" -> "Set Screen Brightness to ${params["level"] ?: "50"}%"
        "SOUND_MEDIA_VOLUME" -> "Set Media Volume to ${params["level"] ?: "50"}%"
        "SOUND_RING_VOLUME" -> "Set Ringtone Volume to ${params["level"] ?: "70"}%"
        "SYS_SCHEDULED_RESTART" -> "Scheduled System Restart (${params["restartMode"] ?: "FULL_REBOOT"}, ${params["countdownSec"] ?: "30"}s)"
        else -> baseTitle
    }
}

private fun formatTriggerTitleWithParams(
    baseTitle: String,
    type: String,
    params: Map<String, String>
): String {
    return when (type) {
        "TIME_RECURRING_SCHEDULE" -> {
            val recType = (params["recurrenceType"] ?: "DAILY").uppercase()
            val time = params["time"] ?: "08:00"
            when (recType) {
                "WEEKLY" -> "Weekly (${params["daysOfWeek"] ?: "Mon,Tue,Wed,Thu,Fri"}) at $time"
                "CALENDAR_DAYS", "CALENDAR" -> "Calendar Days (${params["calendarDates"] ?: "2026-11-15"}) at $time"
                else -> "Daily at $time"
            }
        }
        "TIME_SPECIFIC_DATETIME" -> "On ${params["date"] ?: "2026-11-15"} at ${params["time"] ?: "08:00"} (${params["repeat"] ?: "ONCE"})"
        "BATTERY_BELOW" -> "Battery drops below ${params["threshold"] ?: "20"}%"
        "BATTERY_ABOVE" -> "Battery rises above ${params["threshold"] ?: "80"}%"
        "BATTERY_TEMPERATURE" -> "Battery temperature > ${params["maxTempC"] ?: "42"}°C"
        "TIME_SPECIFIC" -> "Specific Time: ${params["time"] ?: "23:00"}"
        "TIME_INTERVAL" -> "Every ${params["intervalMinutes"] ?: "60"} minutes"
        else -> baseTitle
    }
}

@Composable
private fun TriggerConfigEditDialog(
    trigger: TriggerSpec,
    isPersian: Boolean,
    onSaveUpdated: (TriggerSpec) -> Unit,
    onDismiss: () -> Unit
) {
    val catalog = TriggerAndActionRegistry.findTriggerCatalog(trigger.type)
    val initialMap = remember(trigger) {
        val merged = (catalog?.defaultParams ?: emptyMap()).toMutableMap()
        merged.putAll(trigger.configuration)
        merged
    }
    val editableParams = remember(trigger) {
        mutableStateMapOf<String, String>().apply { putAll(initialMap) }
    }
    var customKey by remember { mutableStateOf("") }
    var customVal by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isPersian) "ویرایش مقادیر شرط آغازگر (IF)"
                else "Edit Trigger Values: ${trigger.title}"
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (trigger.type == "TIME_RECURRING_SCHEDULE") {
                    item {
                        val recType = (editableParams["recurrenceType"] ?: "DAILY").uppercase()
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (isPersian) "نوع زمان‌بندی تکرارشونده:" else "Recurrence Frequency:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF38BDF8)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("DAILY" to "Daily", "WEEKLY" to "Weekly", "CALENDAR_DAYS" to "Calendar Days").forEach { (key, label) ->
                                    FilterChip(
                                        selected = recType == key,
                                        onClick = { editableParams["recurrenceType"] = key },
                                        label = { Text(label) }
                                    )
                                }
                            }
                            if (recType == "WEEKLY") {
                                val currentDays = (editableParams["daysOfWeek"] ?: "Mon,Tue,Wed,Thu,Fri")
                                    .split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                Text("Select Days of Week:", style = MaterialTheme.typography.labelSmall)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")) { day ->
                                        val isDaySelected = currentDays.any { it.equals(day, ignoreCase = true) }
                                        FilterChip(
                                            selected = isDaySelected,
                                            onClick = {
                                                val updated = if (isDaySelected) {
                                                    currentDays.filterNot { it.equals(day, ignoreCase = true) }
                                                } else {
                                                    currentDays + day
                                                }
                                                editableParams["daysOfWeek"] = updated.ifEmpty { listOf("Mon") }.joinToString(",")
                                            },
                                            label = { Text(day) }
                                        )
                                    }
                                }
                            }
                            if (recType == "CALENDAR_DAYS") {
                                Text("Quick Calendar Dates / Days:", style = MaterialTheme.typography.labelSmall)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf("2026-11-15", "2026-11-20", "2026-12-01", "1,15", "1,10,20")) { dt ->
                                        AssistChip(
                                            onClick = { editableParams["calendarDates"] = dt },
                                            label = { Text(dt) }
                                        )
                                    }
                                }
                            }
                            Text("Execution Time Presets:", style = MaterialTheme.typography.labelSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("07:00", "08:00", "09:00", "12:00", "18:00", "22:00", "23:00")) { tm ->
                                    AssistChip(
                                        onClick = { editableParams["time"] = tm },
                                        label = { Text(tm) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (trigger.type == "TIME_SPECIFIC_DATETIME") {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Special Calendar Date & Time",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF38BDF8)
                            )
                            Text("Quick Date Presets:", style = MaterialTheme.typography.labelSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("2026-11-14", "2026-11-15", "2026-11-20", "2026-12-01")) { dt ->
                                    AssistChip(
                                        onClick = { editableParams["date"] = dt },
                                        label = { Text(dt) }
                                    )
                                }
                            }
                            Text("Quick Time Presets:", style = MaterialTheme.typography.labelSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("07:00", "08:00", "12:00", "18:00", "22:30", "23:59")) { tm ->
                                    AssistChip(
                                        onClick = { editableParams["time"] = tm },
                                        label = { Text(tm) }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("ONCE", "DAILY").forEach { rep ->
                                    FilterChip(
                                        selected = (editableParams["repeat"] ?: "ONCE") == rep,
                                        onClick = { editableParams["repeat"] = rep },
                                        label = { Text("Repeat: $rep") }
                                    )
                                }
                            }
                        }
                    }
                }

                if (trigger.type == "BATTERY_BELOW" || trigger.type == "BATTERY_ABOVE") {
                    item {
                        val currentPct = (editableParams["threshold"]?.toFloatOrNull() ?: 80f).coerceIn(5f, 100f)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (trigger.type == "BATTERY_ABOVE") {
                                    "Battery Charge Limit / Upper Threshold: ${currentPct.toInt()}%"
                                } else {
                                    "Low Battery Threshold: ${currentPct.toInt()}%"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF38BDF8)
                            )
                            Slider(
                                value = currentPct,
                                onValueChange = { editableParams["threshold"] = it.toInt().toString() },
                                valueRange = 5f..100f,
                                modifier = Modifier.testTag("slider_trigger_threshold")
                            )
                            Text("Quick Presets:", style = MaterialTheme.typography.labelSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val presets = if (trigger.type == "BATTERY_ABOVE") {
                                    listOf("75", "80", "85", "90", "95", "100")
                                } else {
                                    listOf("10", "15", "20", "25", "30", "40")
                                }
                                items(presets) { preset ->
                                    AssistChip(
                                        onClick = { editableParams["threshold"] = preset },
                                        label = { Text("$preset%") }
                                    )
                                }
                            }
                        }
                    }
                }

                if (trigger.type == "BATTERY_TEMPERATURE") {
                    item {
                        val tempVal = (editableParams["maxTempC"]?.toFloatOrNull() ?: 42f).coerceIn(25f, 55f)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Thermal Limit Threshold: ${tempVal.toInt()}°C",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF59E0B)
                            )
                            Slider(
                                value = tempVal,
                                onValueChange = { editableParams["maxTempC"] = it.toInt().toString() },
                                valueRange = 25f..55f
                            )
                        }
                    }
                }

                items(editableParams.keys.toList()) { key ->
                    OutlinedTextField(
                        value = editableParams[key].orEmpty(),
                        onValueChange = { editableParams[key] = it },
                        label = { Text(friendlyParamLabel(key)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trigger_param_input_$key")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalMap = editableParams.toMap()
                    val baseTitle = catalog?.let { if (isPersian) it.titleFa else it.titleEn } ?: trigger.title
                    onSaveUpdated(
                        trigger.copy(
                            title = formatTriggerTitleWithParams(baseTitle, trigger.type, finalMap),
                            configuration = finalMap
                        )
                    )
                },
                modifier = Modifier.testTag("save_trigger_config_btn")
            ) {
                Text(if (isPersian) "ذخیره تغییرات" else "Save Values")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isPersian) "انصراف" else "Cancel")
            }
        }
    )
}

@Composable
private fun TriggerCatalogDialog(
    isPersian: Boolean,
    onSelect: (TriggerCatalogItem, Map<String, String>) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<TriggerCategory?>(null) }
    var selectedItem by remember { mutableStateOf<TriggerCatalogItem?>(null) }
    val editableParams = remember { mutableStateMapOf<String, String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isPersian) "انتخاب رویداد آغازگر (IF)" else "Select IF Trigger & Values")
        },
        text = {
            val item = selectedItem
            if (item != null) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text(item.titleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(item.descriptionEn, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                        SupportStateBadge(item.supportState, isPersian)
                    }

                    if (item.type == "BATTERY_BELOW" || item.type == "BATTERY_ABOVE") {
                        item {
                            val currentPct = (editableParams["threshold"]?.toFloatOrNull() ?: 80f).coerceIn(5f, 100f)
                            Text(
                                text = "Battery Percentage Threshold: ${currentPct.toInt()}%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Slider(
                                value = currentPct,
                                onValueChange = { editableParams["threshold"] = it.toInt().toString() },
                                valueRange = 5f..100f
                            )
                        }
                    }

                    items(editableParams.keys.toList()) { key ->
                        OutlinedTextField(
                            value = editableParams[key].orEmpty(),
                            onValueChange = { editableParams[key] = it },
                            label = { Text(friendlyParamLabel(key)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(TriggerCategory.entries) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                    label = { Text(if (isPersian) cat.titleFa else cat.titleEn) }
                                )
                            }
                        }
                    }
                    val filtered = TriggerAndActionRegistry.allTriggers.filter {
                        selectedCategory == null || it.category == selectedCategory
                    }
                    items(filtered) { tr ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (tr.defaultParams.isNotEmpty()) {
                                        editableParams.clear()
                                        editableParams.putAll(tr.defaultParams)
                                        selectedItem = tr
                                    } else {
                                        onSelect(tr, emptyMap())
                                    }
                                }
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isPersian) tr.titleFa else tr.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(tr.descriptionEn, style = MaterialTheme.typography.bodyMedium)
                                SupportStateBadge(tr.supportState, isPersian)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selectedItem != null) {
                Button(
                    onClick = {
                        val item = selectedItem!!
                        onSelect(item, editableParams.toMap())
                    }
                ) {
                    Text("Add Trigger")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun ActionCatalogDialog(
    isPersian: Boolean,
    onSelect: (ActionCatalogItem, Map<String, String>, Long, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<ActionCategory?>(null) }
    var selectedItem by remember { mutableStateOf<ActionCatalogItem?>(null) }
    val editableParams = remember { mutableStateMapOf<String, String>() }
    var delaySeconds by remember { mutableStateOf("0") }
    var isElseBranch by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isPersian) "انتخاب عملیات و تنظیم مقادیر (THEN / ELSE)" else "Select Action & Configure Values")
        },
        text = {
            val item = selectedItem
            if (item != null) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text(item.titleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        SupportStateBadge(item.supportState, isPersian)
                        if (item.limitationNoteEn != null) {
                            Text(item.limitationNoteEn, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFBBF24))
                        }
                    }

                    if (item.type == "POWER_CHARGE_LIMIT") {
                        item {
                            val maxPct = (editableParams["maxChargePercent"]?.toFloatOrNull() ?: 80f).coerceIn(50f, 100f)
                            val resumePct = (editableParams["resumeChargePercent"]?.toFloatOrNull() ?: 75f).coerceIn(40f, 95f)
                            val maxTemp = (editableParams["maxTempC"]?.toFloatOrNull() ?: 40f).coerceIn(30f, 50f)

                            Text(
                                text = "Max Charge Limit Stop: ${maxPct.toInt()}%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF10B981)
                            )
                            Slider(
                                value = maxPct,
                                onValueChange = { editableParams["maxChargePercent"] = it.toInt().toString() },
                                valueRange = 50f..100f
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("70", "75", "80", "85", "90", "95")) { p ->
                                    AssistChip(
                                        onClick = {
                                            editableParams["maxChargePercent"] = p
                                            editableParams["resumeChargePercent"] = ((p.toIntOrNull() ?: 80) - 5).toString()
                                        },
                                        label = { Text("Limit $p%") }
                                    )
                                }
                            }

                            Text(
                                text = "Resume Charging Below: ${resumePct.toInt()}%",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Slider(
                                value = resumePct,
                                onValueChange = { editableParams["resumeChargePercent"] = it.toInt().toString() },
                                valueRange = 40f..95f
                            )

                            Text(
                                text = "Max Safe Battery Temperature: ${maxTemp.toInt()}°C",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Slider(
                                value = maxTemp,
                                onValueChange = { editableParams["maxTempC"] = it.toInt().toString() },
                                valueRange = 30f..50f
                            )
                        }
                    }

                    if (item.type == "CONN_WIFI_SET" || item.type == "CONN_CELLULAR_DATA_SET") {
                        item {
                            val isEnabled = (editableParams["enabled"] ?: "true").equals("true", ignoreCase = true)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (item.type == "CONN_WIFI_SET") {
                                        "Target Wi-Fi State: ${if (isEnabled) "TURN ON" else "TURN OFF"}"
                                    } else {
                                        "Target Cellular Data State: ${if (isEnabled) "TURN ON" else "TURN OFF"}"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isEnabled) Color(0xFF10B981) else Color(0xFFF43F5E)
                                )
                                Switch(
                                    checked = isEnabled,
                                    onCheckedChange = { editableParams["enabled"] = it.toString() }
                                )
                            }
                            if (item.type == "CONN_CELLULAR_DATA_SET") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("SIM 1", "SIM 2").forEach { sim ->
                                        FilterChip(
                                            selected = (editableParams["simSlot"] ?: "SIM 1") == sim,
                                            onClick = { editableParams["simSlot"] = sim },
                                            label = { Text(sim) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(editableParams.keys.toList()) { key ->
                        OutlinedTextField(
                            value = editableParams[key].orEmpty(),
                            onValueChange = { editableParams[key] = it },
                            label = { Text(friendlyParamLabel(key)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = delaySeconds,
                            onValueChange = { delaySeconds = it },
                            label = { Text("Optional Delay Before Action (seconds)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Run in ELSE branch (when conditions fail)")
                            Switch(checked = isElseBranch, onCheckedChange = { isElseBranch = it })
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ActionCategory.entries) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                    label = { Text(if (isPersian) cat.titleFa else cat.titleEn) }
                                )
                            }
                        }
                    }
                    val filtered = TriggerAndActionRegistry.allActions.filter {
                        selectedCategory == null || it.category == selectedCategory
                    }
                    items(filtered) { ac ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    editableParams.clear()
                                    editableParams.putAll(ac.defaultParams)
                                    selectedItem = ac
                                }
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isPersian) ac.titleFa else ac.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(ac.descriptionEn, style = MaterialTheme.typography.bodyMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SupportStateBadge(ac.supportState, isPersian)
                                    CapabilityLevelBadge(ac.capabilityLevel, isPersian)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selectedItem != null) {
                Button(
                    onClick = {
                        val item = selectedItem!!
                        onSelect(
                            item,
                            editableParams.toMap(),
                            delaySeconds.toLongOrNull() ?: 0L,
                            isElseBranch
                        )
                    }
                ) {
                    Text("Add Action")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun ConditionRuleDialog(
    initialRule: ConditionRule?,
    initialGroupOp: String,
    onSaveRule: (String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var leftOperand by remember { mutableStateOf(initialRule?.leftOperand ?: "Battery Level") }
    var comparison by remember { mutableStateOf(initialRule?.comparison ?: "LESS_THAN") }
    var rightOperand by remember { mutableStateOf(initialRule?.rightOperand ?: "80") }
    var groupOp by remember { mutableStateOf(initialGroupOp) }

    val operands = listOf(
        "Battery Level",
        "Charging",
        "Wi-Fi Enabled",
        "Brightness",
        "Media Volume",
        "Mode: Sleep Mode",
        "Var: battery_charge_limit_pct"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialRule == null) "Add Logical Condition Rule" else "Edit Condition Rule & Value")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select Telemetry / State Operand:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(operands) { op ->
                        FilterChip(
                            selected = leftOperand == op,
                            onClick = { leftOperand = op },
                            label = { Text(op) }
                        )
                    }
                }
                Text("Comparison Operator:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ComparisonOperator.entries) { comp ->
                        FilterChip(
                            selected = comparison == comp.name,
                            onClick = { comparison = comp.name },
                            label = { Text("${comp.symbol} (${comp.labelEn})") }
                        )
                    }
                }

                if (leftOperand == "Battery Level" || leftOperand == "Brightness" || leftOperand == "Media Volume") {
                    val sliderVal = (rightOperand.toFloatOrNull() ?: 80f).coerceIn(0f, 100f)
                    Text(
                        text = "$leftOperand Threshold: ${sliderVal.toInt()}%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFBBF24)
                    )
                    Slider(
                        value = sliderVal,
                        onValueChange = { rightOperand = it.toInt().toString() },
                        valueRange = 0f..100f,
                        modifier = Modifier.testTag("condition_value_slider")
                    )
                }

                OutlinedTextField(
                    value = rightOperand,
                    onValueChange = { rightOperand = it },
                    label = { Text("Target Value (e.g. 20, 80, true, false, 20..80)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("condition_target_value_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("AND", "OR", "NOT").forEach { gOp ->
                        FilterChip(
                            selected = groupOp == gOp,
                            onClick = { groupOp = gOp },
                            label = { Text("Group $gOp") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveRule(leftOperand, comparison, rightOperand, groupOp) },
                modifier = Modifier.testTag("save_condition_rule_btn")
            ) {
                Text(if (initialRule == null) "Add Condition" else "Save Rule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ActionConfigEditDialog(
    action: ActionSpec,
    isPersian: Boolean,
    onSaveUpdated: (ActionSpec) -> Unit,
    onDismiss: () -> Unit
) {
    val catalog = TriggerAndActionRegistry.findActionCatalog(action.type)
    val initialMap = remember(action) {
        val merged = (catalog?.defaultParams ?: emptyMap()).toMutableMap()
        merged.putAll(action.configuration)
        if (merged.isEmpty()) {
            merged["value"] = "80"
        }
        merged
    }
    val editableParams = remember(action) {
        mutableStateMapOf<String, String>().apply { putAll(initialMap) }
    }
    var delaySec by remember { mutableStateOf((action.delayMs / 1000).toString()) }
    var isElseBranch by remember { mutableStateOf(action.isElseBranch) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isPersian) "ویرایش مقادیر عملیات: ${action.title}"
                else "Edit Action Values: ${action.title}"
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (action.type == "POWER_CHARGE_LIMIT") {
                    item {
                        val maxPct = (editableParams["maxChargePercent"]?.toFloatOrNull() ?: 80f).coerceIn(50f, 100f)
                        val resumePct = (editableParams["resumeChargePercent"]?.toFloatOrNull() ?: 75f).coerceIn(40f, 95f)
                        val maxTemp = (editableParams["maxTempC"]?.toFloatOrNull() ?: 40f).coerceIn(30f, 50f)

                        Text(
                            text = "Max Charge Limit: ${maxPct.toInt()}%",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                        Slider(
                            value = maxPct,
                            onValueChange = { editableParams["maxChargePercent"] = it.toInt().toString() },
                            valueRange = 50f..100f,
                            modifier = Modifier.testTag("slider_action_max_charge")
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("70", "75", "80", "85", "90", "95")) { p ->
                                AssistChip(
                                    onClick = {
                                        editableParams["maxChargePercent"] = p
                                        editableParams["resumeChargePercent"] = ((p.toIntOrNull() ?: 80) - 5).toString()
                                    },
                                    label = { Text("$p%") }
                                )
                            }
                        }

                        Text("Resume Charging Below: ${resumePct.toInt()}%", style = MaterialTheme.typography.titleSmall)
                        Slider(
                            value = resumePct,
                            onValueChange = { editableParams["resumeChargePercent"] = it.toInt().toString() },
                            valueRange = 40f..95f
                        )

                        Text("Thermal Cut-off Alert: ${maxTemp.toInt()}°C", style = MaterialTheme.typography.titleSmall)
                        Slider(
                            value = maxTemp,
                            onValueChange = { editableParams["maxTempC"] = it.toInt().toString() },
                            valueRange = 30f..50f
                        )
                    }
                } else if (editableParams.containsKey("level")) {
                    item {
                        val levelVal = (editableParams["level"]?.toFloatOrNull() ?: 50f).coerceIn(0f, 100f)
                        Text(
                            text = "Level Percentage: ${levelVal.toInt()}%",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                        Slider(
                            value = levelVal,
                            onValueChange = { editableParams["level"] = it.toInt().toString() },
                            valueRange = 0f..100f,
                            modifier = Modifier.testTag("slider_action_level")
                        )
                    }
                }

                if (action.type == "CONN_WIFI_SET" || action.type == "CONN_CELLULAR_DATA_SET") {
                    item {
                        val isEnabled = (editableParams["enabled"] ?: "true").equals("true", ignoreCase = true)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (action.type == "CONN_WIFI_SET") {
                                    "Wi-Fi Radio State: ${if (isEnabled) "TURN ON" else "TURN OFF"}"
                                } else {
                                    "Cellular Data State: ${if (isEnabled) "TURN ON" else "TURN OFF"}"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isEnabled) Color(0xFF10B981) else Color(0xFFF43F5E)
                            )
                            Switch(
                                checked = isEnabled,
                                onCheckedChange = { editableParams["enabled"] = it.toString() },
                                modifier = Modifier.testTag("switch_action_radio_state")
                            )
                        }
                        if (action.type == "CONN_CELLULAR_DATA_SET") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("SIM 1", "SIM 2").forEach { sim ->
                                    FilterChip(
                                        selected = (editableParams["simSlot"] ?: "SIM 1") == sim,
                                        onClick = { editableParams["simSlot"] = sim },
                                        label = { Text(sim) }
                                    )
                                }
                            }
                        }
                    }
                }

                items(editableParams.keys.toList()) { key ->
                    OutlinedTextField(
                        value = editableParams[key].orEmpty(),
                        onValueChange = { editableParams[key] = it },
                        label = { Text(friendlyParamLabel(key)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("action_param_input_$key")
                    )
                }

                item {
                    OutlinedTextField(
                        value = delaySec,
                        onValueChange = { delaySec = it },
                        label = { Text("Delay Before Execution (seconds)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Run in ELSE Branch")
                        Switch(checked = isElseBranch, onCheckedChange = { isElseBranch = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalMap = editableParams.toMap()
                    val baseTitle = catalog?.let { if (isPersian) it.titleFa else it.titleEn } ?: action.title
                    onSaveUpdated(
                        action.copy(
                            title = formatActionTitleWithParams(baseTitle, action.type, finalMap),
                            configuration = finalMap,
                            delayMs = (delaySec.toLongOrNull() ?: 0L) * 1000L,
                            isElseBranch = isElseBranch
                        )
                    )
                },
                modifier = Modifier.testTag("save_action_config_btn")
            ) {
                Text(if (isPersian) "ذخیره مقادیر" else "Update Values")
            }
        },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(if (isPersian) "انصراف" else "Cancel") }
            }
        )
    }

@Composable
private fun RecurringScheduleDialog(
    routine: RoutineEntity,
    isPersian: Boolean,
    onSaveSchedule: (recurrenceType: String, time: String, daysOfWeek: String, calendarDates: String) -> Unit,
    onDismiss: () -> Unit
) {
    val existingScheduleTrigger = remember(routine) {
        routine.triggers.find {
            it.type in listOf("TIME_RECURRING_SCHEDULE", "TIME_SPECIFIC", "TIME_WEEKDAYS", "TIME_SPECIFIC_DATETIME")
        }
    }
    val initialRecurrence = remember(existingScheduleTrigger) {
        when (existingScheduleTrigger?.type) {
            "TIME_RECURRING_SCHEDULE" -> (existingScheduleTrigger.configuration["recurrenceType"] ?: "DAILY").uppercase()
            "TIME_WEEKDAYS" -> "WEEKLY"
            "TIME_SPECIFIC_DATETIME" -> {
                val rep = existingScheduleTrigger.configuration["repeat"] ?: "ONCE"
                if (rep.equals("DAILY", ignoreCase = true)) "DAILY" else "CALENDAR_DAYS"
            }
            else -> "DAILY"
        }
    }
    val initialTime = remember(existingScheduleTrigger) {
        existingScheduleTrigger?.configuration?.get("time") ?: "08:00"
    }
    val initialDaysOfWeek = remember(existingScheduleTrigger) {
        existingScheduleTrigger?.configuration?.get("daysOfWeek")
            ?: existingScheduleTrigger?.configuration?.get("days")
            ?: "Mon,Tue,Wed,Thu,Fri"
    }
    val initialCalendarDates = remember(existingScheduleTrigger) {
        existingScheduleTrigger?.configuration?.get("calendarDates")
            ?: existingScheduleTrigger?.configuration?.get("date")
            ?: "2026-11-15,2026-12-01"
    }

    var recurrenceType by remember { mutableStateOf(initialRecurrence) } // DAILY, WEEKLY, CALENDAR_DAYS
    var time by remember { mutableStateOf(initialTime) }
    var selectedDays by remember {
        mutableStateOf(
            initialDaysOfWeek.split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("Mon", "Tue", "Wed", "Thu", "Fri") }
        )
    }
    var calendarDatesInput by remember { mutableStateOf(initialCalendarDates) }

    val allWeekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.EventRepeat,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8)
                )
                Text(
                    text = if (isPersian) "زمان‌بندی تکرارشونده"
                    else "Recurring Schedule",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recurring_schedule_dialog"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = routine.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF38BDF8),
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (isPersian) "۱. الگوی تکرار (روزانه، هفتگی یا روزهای تقویم):"
                    else "1. Schedule Pattern (Daily, Weekly, or Specific Calendar Days):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val modes = listOf(
                        "DAILY" to (if (isPersian) "روزانه" else "Daily"),
                        "WEEKLY" to (if (isPersian) "هفتگی" else "Weekly"),
                        "CALENDAR_DAYS" to (if (isPersian) "تقویمی" else "Calendar Days")
                    )
                    modes.forEach { (modeKey, modeLabel) ->
                        FilterChip(
                            selected = recurrenceType == modeKey,
                            onClick = { recurrenceType = modeKey },
                            label = {
                                Text(
                                    text = modeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.testTag("schedule_mode_chip_$modeKey")
                        )
                    }
                }

                if (recurrenceType == "WEEKLY") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isPersian) "انتخاب روزهای هفته:" else "Select Active Days of the Week:",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFA855F7),
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(allWeekDays) { day ->
                                val isSelected = selectedDays.any { it.equals(day, ignoreCase = true) }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedDays = if (isSelected) {
                                            selectedDays.filterNot { it.equals(day, ignoreCase = true) }
                                        } else {
                                            selectedDays + day
                                        }
                                    },
                                    label = { Text(day, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("schedule_weekday_chip_$day")
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AssistChip(
                                onClick = { selectedDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri") },
                                label = { Text(if (isPersian) "روزهای کاری" else "Weekdays", style = MaterialTheme.typography.labelSmall) }
                            )
                            AssistChip(
                                onClick = { selectedDays = listOf("Sat", "Sun") },
                                label = { Text(if (isPersian) "آخر هفته" else "Weekends", style = MaterialTheme.typography.labelSmall) }
                            )
                            AssistChip(
                                onClick = { selectedDays = allWeekDays },
                                label = { Text(if (isPersian) "همه روزها" else "All 7 Days", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                if (recurrenceType == "CALENDAR_DAYS") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isPersian) "تاریخ‌های تقویم (YYYY-MM-DD) یا روزهای ماه (مثلاً 1,15):"
                            else "Specific Calendar Dates (YYYY-MM-DD) or Month Days (e.g. 1,15):",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = calendarDatesInput,
                            onValueChange = { calendarDatesInput = it },
                            label = {
                                Text(
                                    if (isPersian) "تاریخ‌ها یا روزهای ماه (با کاما جدا شود)"
                                    else "Calendar Dates / Days (comma-separated)"
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("schedule_calendar_dates_input")
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val presets = listOf(
                                "2026-11-15",
                                "2026-11-15,2026-12-01",
                                "1,15",
                                "1,10,20",
                                "2026-12-31"
                            )
                            items(presets) { preset ->
                                AssistChip(
                                    onClick = { calendarDatesInput = preset },
                                    label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("schedule_calendar_preset_$preset")
                                )
                            }
                        }
                    }
                }

                Text(
                    text = if (isPersian) "۲. ساعت دقیق اجرای خودکار (24h):"
                    else "2. Execution Clock Time (24h HH:mm):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text(if (isPersian) "ساعت (مثلاً 08:00 یا 23:00)" else "Time HH:mm (e.g. 08:00 or 23:00)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("schedule_time_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("06:30", "08:00", "09:00", "12:30", "18:00", "21:30", "23:00")) { tm ->
                        AssistChip(
                            onClick = { time = tm },
                            label = { Text(tm, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("schedule_time_preset_$tm")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val daysStr = selectedDays.ifEmpty { listOf("Mon", "Tue", "Wed", "Thu", "Fri") }.joinToString(",")
                    onSaveSchedule(
                        recurrenceType,
                        time.trim().ifBlank { "08:00" },
                        daysStr,
                        calendarDatesInput.trim().ifBlank { "2026-11-15" }
                    )
                },
                modifier = Modifier.testTag("save_recurring_schedule_btn")
            ) {
                Text(if (isPersian) "ذخیره زمان‌بندی" else "Save Schedule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isPersian) "انصراف" else "Cancel")
            }
        }
    )
}

@Composable
private fun TemplateLibraryImportDialog(
    templates: List<RoutineTemplate>,
    activeRoutines: List<RoutineEntity>,
    isPersian: Boolean,
    onImportTemplate: (RoutineTemplate) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isPersian) "کتابخانه الگوهای آماده"
                else "Routine Template Library",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .testTag("template_library_dialog"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = if (isPersian) "الگوهای آماده (Battery Saver، Sleep Mode، Focus Mode و ...) را به لیست روتین‌های فعال خود اضافه کنید:"
                        else "Tap 'Import' on any pre-configured routine ('Battery Saver', 'Sleep Mode', 'Focus Mode', etc.) to add it directly to your active routines:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(templates, key = { "dlg_tpl_${it.id}" }) { tpl ->
                    val accent = parseHexColor(tpl.colorHex)
                    val isImported = activeRoutines.any { r ->
                        (r.id == tpl.routine.id || r.name.equals(tpl.routine.name, ignoreCase = true)) && r.enabled
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IconOrb(tpl.iconName, tpl.colorHex, size = 36.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPersian) tpl.titleFa else tpl.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isPersian) tpl.subtitleFa else tpl.subtitleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = { onImportTemplate(tpl) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("dialog_import_tpl_${tpl.id}")
                        ) {
                            Text(
                                text = if (isImported) {
                                    if (isPersian) "فعال ✓" else "Active ✓"
                                } else {
                                    if (isPersian) "درون‌ریزی" else "Import"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(if (isPersian) "بستن" else "Done")
            }
        }
    )
}

