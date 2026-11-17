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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ModeEntity
import com.example.ui.components.AvailableColors
import com.example.ui.components.AvailableIcons
import com.example.ui.components.HyperOsFavoriteButton
import com.example.ui.components.HyperOsGlassCard
import com.example.ui.components.IconOrb
import com.example.ui.components.parseHexColor
import com.example.ui.components.resolveIconByName

@Composable
fun ModesScreen(
    modes: List<ModeEntity>,
    editingMode: ModeEntity?,
    isPersian: Boolean,
    onToggleMode: (ModeEntity) -> Unit,
    onEditMode: (ModeEntity) -> Unit,
    onCreateCustomMode: () -> Unit,
    onSaveMode: (ModeEntity) -> Unit,
    onDeleteCustomMode: (ModeEntity) -> Unit,
    onCloseEditor: () -> Unit,
    onToggleFavorite: (ModeEntity) -> Unit = {}
) {
    if (editingMode != null) {
        ModeEditorSheet(
            initialMode = editingMode,
            isPersian = isPersian,
            onSave = onSaveMode,
            onCancel = onCloseEditor
        )
        return
    }

    var filterFavoritesOnly by remember { mutableStateOf(false) }
    val activeModes = modes.filter { it.isActive }.sortedByDescending { it.priority }
    val favoriteCount = remember(modes) { modes.count { it.isFavorite } }
    val displayedModes = remember(modes, filterFavoritesOnly) {
        if (filterFavoritesOnly) modes.filter { it.isFavorite } else modes
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("modes_screen_list"),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPersian) "سیستم حالت‌ها و پروفایل‌ها" else "Operating Modes & Profiles",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isPersian) "مدیریت اولویت‌ها، حالت‌های محبوب و بازگردانی خودکار تنظیمات"
                        else "13 built-in + custom profiles with favorites & priority conflict resolution",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onCreateCustomMode,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("create_custom_mode_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isPersian) "حالت جدید" else "Custom", maxLines = 1)
                }
            }
        }

        // Favorites & All Filter Row
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.testTag("modes_filter_row")
            ) {
                item {
                    FilterChip(
                        selected = !filterFavoritesOnly,
                        onClick = { filterFavoritesOnly = false },
                        label = {
                            Text(
                                text = if (isPersian) "همه حالت‌ها (${modes.size})" else "All Modes (${modes.size})",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("mode_filter_ALL")
                    )
                }
                item {
                    FilterChip(
                        selected = filterFavoritesOnly,
                        onClick = { filterFavoritesOnly = !filterFavoritesOnly },
                        label = {
                            Text(
                                text = if (isPersian) "★ حالت‌های محبوب ($favoriteCount)" else "★ Favorite Modes ($favoriteCount)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (filterFavoritesOnly) Color(0xFFFBBF24) else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        modifier = Modifier.testTag("mode_filter_FAVORITES")
                    )
                }
            }
        }

        // Conflict Resolution Policy Card
        item {
            HyperOsGlassCard(
                accentColor = MaterialTheme.colorScheme.primary,
                cornerRadius = 22.dp,
                highlighted = activeModes.isNotEmpty(),
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = if (isPersian) "مدیریت تداخل حالت‌ها (Priority Engine)"
                            else "Active Conflict Resolution Policy",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (activeModes.isEmpty()) {
                                if (isPersian) "هیچ حالتی فعال نیست. تنظیمات استاندارد دستگاه برقرار است."
                                else "No active mode overrides. Standard system snapshot is active."
                            } else {
                                val top = activeModes.first()
                                "Primary Precedence: ${top.name} (Priority ${top.priority}). Previous device settings are snapshotted and restored when all modes end."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(displayedModes, key = { it.id }) { mode ->
            val accent = parseHexColor(mode.colorHex)
            HyperOsGlassCard(
                accentColor = accent,
                cornerRadius = 24.dp,
                highlighted = mode.isActive,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_item_${mode.id}")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IconOrb(mode.iconName, mode.colorHex, size = 46.dp)
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isPersian) mode.nameFa else mode.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(accent.copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "P${mode.priority}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent
                                        )
                                    }
                                }
                                Text(
                                    text = mode.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HyperOsFavoriteButton(
                                isFavorite = mode.isFavorite,
                                onToggle = { onToggleFavorite(mode) },
                                modifier = Modifier.testTag("mode_favorite_btn_${mode.id}")
                            )
                            Switch(
                                checked = mode.isActive,
                                onCheckedChange = { onToggleMode(mode) },
                                modifier = Modifier.testTag("switch_mode_${mode.id}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DND: ${if (mode.dndEnabled) "ON" else "OFF"} • Sound: ${mode.soundMode} • Brt: ${mode.brightnessLevel}% • Media: ${mode.mediaVolume}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row {
                            IconButton(
                                onClick = { onEditMode(mode) },
                                modifier = Modifier.testTag("edit_mode_${mode.id}")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Configure Mode", modifier = Modifier.size(18.dp))
                            }
                            if (!mode.isBuiltIn) {
                                IconButton(
                                    onClick = { onDeleteCustomMode(mode) },
                                    modifier = Modifier.testTag("delete_mode_${mode.id}")
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Delete Custom Mode",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun ModeEditorSheet(
    initialMode: ModeEntity,
    isPersian: Boolean,
    onSave: (ModeEntity) -> Unit,
    onCancel: () -> Unit
) {
    BackHandler { onCancel() }

    var name by remember { mutableStateOf(initialMode.name) }
    var nameFa by remember { mutableStateOf(initialMode.nameFa) }
    var description by remember { mutableStateOf(initialMode.description) }
    var iconName by remember { mutableStateOf(initialMode.iconName) }
    var colorHex by remember { mutableStateOf(initialMode.colorHex) }
    var priority by remember { mutableFloatStateOf(initialMode.priority.toFloat()) }
    var expirationMinutes by remember { mutableFloatStateOf(initialMode.expirationMinutes.toFloat()) }
    var dndEnabled by remember { mutableStateOf(initialMode.dndEnabled) }
    var soundMode by remember { mutableStateOf(initialMode.soundMode) }
    var brightness by remember { mutableFloatStateOf(initialMode.brightnessLevel.toFloat()) }
    var mediaVolume by remember { mutableFloatStateOf(initialMode.mediaVolume.toFloat()) }
    var ringVolume by remember { mutableFloatStateOf(initialMode.ringVolume.toFloat()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = if (isPersian) "ویرایشگر حالت عملیاتی (Mode)" else "Configure Operating Mode Profile",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Mode Name (English)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = nameFa,
                onValueChange = { nameFa = it },
                label = { Text("نام حالت (فارسی)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Profile Description") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text("Select Icon & Color", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AvailableIcons) { ic ->
                    val selected = ic == iconName
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { iconName = ic },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(resolveIconByName(ic), contentDescription = ic)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(AvailableColors) { hex ->
                    val col = parseHexColor(hex)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(col)
                            .border(
                                width = if (hex == colorHex) 3.dp else 0.dp,
                                color = Color.White,
                                shape = CircleShape
                            )
                            .clickable { colorHex = hex }
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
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
                        Text("Enable Do Not Disturb (DND)", style = MaterialTheme.typography.titleSmall)
                        Switch(checked = dndEnabled, onCheckedChange = { dndEnabled = it })
                    }

                    Text("Sound Profile: $soundMode", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("NORMAL", "VIBRATE", "SILENT").forEach { modeOpt ->
                            FilterChip(
                                selected = soundMode == modeOpt,
                                onClick = { soundMode = modeOpt },
                                label = { Text(modeOpt) }
                            )
                        }
                    }

                    Text("Screen Brightness: ${brightness.toInt()}%", style = MaterialTheme.typography.titleSmall)
                    Slider(
                        value = brightness,
                        onValueChange = { brightness = it },
                        valueRange = 5f..100f
                    )

                    Text("Media Volume: ${mediaVolume.toInt()}%", style = MaterialTheme.typography.titleSmall)
                    Slider(
                        value = mediaVolume,
                        onValueChange = { mediaVolume = it },
                        valueRange = 0f..100f
                    )

                    Text("Ringtone Volume: ${ringVolume.toInt()}%", style = MaterialTheme.typography.titleSmall)
                    Slider(
                        value = ringVolume,
                        onValueChange = { ringVolume = it },
                        valueRange = 0f..100f
                    )

                    Text("Conflict Priority Level: P${priority.toInt()} (1-10)", style = MaterialTheme.typography.titleSmall)
                    Slider(
                        value = priority,
                        onValueChange = { priority = it },
                        valueRange = 1f..10f,
                        steps = 8
                    )

                    Text(
                        text = if (expirationMinutes.toInt() == 0) "Auto-Expiration: Until turned off"
                        else "Auto-Expiration: ${expirationMinutes.toInt()} minutes",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = expirationMinutes,
                        onValueChange = { expirationMinutes = it },
                        valueRange = 0f..480f
                    )
                }
            }
        }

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
                    onClick = {
                        onSave(
                            initialMode.copy(
                                name = name.ifBlank { "Custom Mode" },
                                nameFa = nameFa.ifBlank { name },
                                description = description,
                                iconName = iconName,
                                colorHex = colorHex,
                                priority = priority.toInt(),
                                expirationMinutes = expirationMinutes.toInt(),
                                dndEnabled = dndEnabled,
                                soundMode = soundMode,
                                brightnessLevel = brightness.toInt(),
                                mediaVolume = mediaVolume.toInt(),
                                ringVolume = ringVolume.toInt()
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_mode_btn")
                ) {
                    Text(if (isPersian) "ذخیره حالت" else "Save Mode")
                }
            }
        }
    }
}
