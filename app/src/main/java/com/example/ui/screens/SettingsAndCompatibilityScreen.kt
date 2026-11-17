package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.SavedLocationEntity
import com.example.data.VariableEntity
import com.example.engine.DeviceTelemetry
import com.example.engine.PermissionCapabilityStatus
import com.example.ui.components.CapabilityLevelBadge
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppThemeOption

@Composable
fun SettingsScreen(
    telemetry: DeviceTelemetry,
    permissions: List<PermissionCapabilityStatus>,
    variables: List<VariableEntity>,
    savedLocations: List<SavedLocationEntity>,
    themeOption: AppThemeOption,
    dynamicColor: Boolean,
    language: AppLanguage,
    engineActive: Boolean,
    foregroundServiceEnabled: Boolean,
    exportedJsonPreview: String?,
    onSetTheme: (AppThemeOption) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onToggleEngine: (Boolean) -> Unit,
    onToggleForegroundService: (Boolean) -> Unit,
    onOpenCompatibilityCenter: () -> Unit,
    onAddVariable: (String, String) -> Unit,
    onAddLocation: (String, Double, Double, Float) -> Unit,
    onDeleteLocation: (String) -> Unit,
    onExportJson: () -> Unit,
    onShareExportJson: () -> Unit = {},
    onCloseJsonPreview: () -> Unit,
    onImportJson: (String) -> Unit,
    onEmergencyDisableAll: () -> Unit
) {
    val isPersian = language == AppLanguage.PERSIAN
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var newVarKey by remember { mutableStateOf("") }
    var newVarVal by remember { mutableStateOf("") }
    var newLocLabel by remember { mutableStateOf("") }
    var newLocRadius by remember { mutableStateOf("150") }

    if (exportedJsonPreview != null) {
        AlertDialog(
            onDismissRequest = onCloseJsonPreview,
            title = {
                Text(
                    if (isPersian) "خروجی پایگاه داده Room (فایل JSON)"
                    else "Exported Room Database JSON"
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isPersian) "فایل hyperroutines_routines_export.json آماده ذخیره یا اشتراک‌گذاری است."
                        else "Serialized Room database saved to hyperroutines_routines_export.json and ready to share.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF38BDF8)
                    )
                    OutlinedTextField(
                        value = exportedJsonPreview,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onShareExportJson,
                    modifier = Modifier.testTag("dialog_share_json_file_btn")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPersian) "اشتراک‌گذاری فایل JSON" else "Share JSON File")
                }
            },
            dismissButton = {
                TextButton(onClick = onCloseJsonPreview) {
                    Text(if (isPersian) "بستن" else "Close")
                }
            }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import Backup JSON") },
            text = {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text("Paste HyperRoutines JSON") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportJson(importText)
                        showImportDialog = false
                    }
                ) {
                    Text("Import Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen_list"),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isPersian) "تنظیمات و کنترل سیستم" else "Settings & System Control",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // 1. System Permissions & Capabilities Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E3A8A).copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = Color(0xFF38BDF8))
                        Column {
                            Text(
                                text = if (isPersian) "مدیریت دسترسی‌های سیستم"
                                else "System Permissions & Capabilities",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${telemetry.brand} ${telemetry.model} • SDK ${telemetry.sdkInt}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF38BDF8)
                            )
                        }
                    }
                    Text(
                        text = if (isPersian) "مدیریت دسترسی‌های موردنیاز برای اجرای خودکار روتین‌ها در پس‌زمینه"
                        else "Configure system permissions and background execution settings for automation routines.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenCompatibilityCenter,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_open_compatibility_btn")
                    ) {
                        Text(if (isPersian) "مدیریت دسترسی‌ها" else "Manage System Permissions")
                    }
                }
            }
        }

        // 2. Theme & Localization (English LTR + Persian RTL)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isPersian) "پوسته، رنگ پویا و زبان (RTL / LTR)" else "Theme, Dynamic Color & Localization",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = if (isPersian) "انتخاب زبان برنامه:" else "Application Language & Layout Direction:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = language == lang,
                                onClick = { onSetLanguage(lang) },
                                label = { Text(lang.displayName) },
                                modifier = Modifier.testTag("lang_chip_${lang.code}")
                            )
                        }
                    }

                    Text(
                        text = if (isPersian) "حالت رنگ و پوسته:" else "Theme Mode:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeOption.entries.forEach { opt ->
                            FilterChip(
                                selected = themeOption == opt,
                                onClick = { onSetTheme(opt) },
                                label = { Text(opt.name) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPersian) "رنگ پویا Material You (اندروید ۱۲+)" else "Material You Dynamic Color (Android 12+)",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Switch(checked = dynamicColor, onCheckedChange = onSetDynamicColor)
                    }
                }
            }
        }

        // 3. Background Engine & Foreground Service Controls
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isPersian) "موتور پس‌زمینه و سرویس پایدار" else "Background Execution & Reliability",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPersian) "وضعیت کلی موتور خودکارسازی" else "Master Automation Engine",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Evaluate scheduled, broadcast, and sensor triggers",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = engineActive, onCheckedChange = onToggleEngine)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPersian) "سرویس پیش‌زمینه (Foreground Service)" else "Persistent Foreground Monitoring Service",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Keeps dynamic broadcast receivers alive under aggressive MIUI/HyperOS memory management",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = foregroundServiceEnabled,
                            onCheckedChange = onToggleForegroundService,
                            modifier = Modifier.testTag("settings_fgs_switch")
                        )
                    }
                }
            }
        }

        // 3.5 Battery Charge Limitations & Thermal Protection Editor
        item {
            val savedMaxCharge = variables.find { it.key == "battery_charge_limit_pct" }?.value?.toFloatOrNull() ?: 80f
            val savedResumeCharge = variables.find { it.key == "battery_resume_pct" }?.value?.toFloatOrNull() ?: 75f
            val savedLowGuard = variables.find { it.key == "battery_low_saver_pct" }?.value?.toFloatOrNull() ?: 20f
            val savedThermalCap = variables.find { it.key == "battery_max_temp_c" }?.value?.toFloatOrNull() ?: 40f

            var maxChargeLimit by remember(savedMaxCharge) { mutableStateOf(savedMaxCharge) }
            var resumeChargeLimit by remember(savedResumeCharge) { mutableStateOf(savedResumeCharge) }
            var lowBatteryTrigger by remember(savedLowGuard) { mutableStateOf(savedLowGuard) }
            var thermalCutOff by remember(savedThermalCap) { mutableStateOf(savedThermalCap) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("battery_charge_limits_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF064E3B).copy(alpha = 0.25f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isPersian) "تنظیم محدودیت شارژ باتری و محافظت حرارتی"
                        else "Battery Charge Limitations & Thermal Guard",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF34D399)
                    )
                    Text(
                        text = if (isPersian) "تنظیم سقف مجاز شارژ (مثلاً ۸۰٪)، آستانه شروع مجدد شارژ، محافظ باتری ضعیف و هشدار دمای باتری:"
                        else "Customize maximum charge ceiling (e.g. 80%), auto-resume threshold, low-battery saver trigger, and thermal cut-off:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = if (isPersian) "حداکثر سقف شارژ (Stop Charging Limit): ${maxChargeLimit.toInt()}%"
                        else "Maximum Charge Ceiling: ${maxChargeLimit.toInt()}%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    androidx.compose.material3.Slider(
                        value = maxChargeLimit,
                        onValueChange = { maxChargeLimit = it },
                        valueRange = 50f..100f,
                        modifier = Modifier.testTag("settings_max_charge_slider")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(75f, 80f, 85f, 90f, 95f, 100f).forEach { preset ->
                            FilterChip(
                                selected = maxChargeLimit.toInt() == preset.toInt(),
                                onClick = {
                                    maxChargeLimit = preset
                                    resumeChargeLimit = (preset - 5f).coerceAtLeast(40f)
                                },
                                label = { Text("${preset.toInt()}%") }
                            )
                        }
                    }

                    Text(
                        text = if (isPersian) "شروع مجدد شارژ زیر: ${resumeChargeLimit.toInt()}%"
                        else "Resume Charging Below: ${resumeChargeLimit.toInt()}%",
                        style = MaterialTheme.typography.titleSmall
                    )
                    androidx.compose.material3.Slider(
                        value = resumeChargeLimit,
                        onValueChange = { resumeChargeLimit = it },
                        valueRange = 40f..95f
                    )

                    Text(
                        text = if (isPersian) "آستانه فعال‌سازی ذخیره باتری: ${lowBatteryTrigger.toInt()}%"
                        else "Low-Battery Saver Threshold: ${lowBatteryTrigger.toInt()}%",
                        style = MaterialTheme.typography.titleSmall
                    )
                    androidx.compose.material3.Slider(
                        value = lowBatteryTrigger,
                        onValueChange = { lowBatteryTrigger = it },
                        valueRange = 5f..50f
                    )

                    Text(
                        text = if (isPersian) "حداکثر دمای مجاز باتری: ${thermalCutOff.toInt()}°C (دمای فعلی: ${telemetry.batteryTempCelsius}°C)"
                        else "Max Safe Battery Temperature: ${thermalCutOff.toInt()}°C (Live: ${telemetry.batteryTempCelsius}°C)",
                        style = MaterialTheme.typography.titleSmall
                    )
                    androidx.compose.material3.Slider(
                        value = thermalCutOff,
                        onValueChange = { thermalCutOff = it },
                        valueRange = 30f..50f
                    )

                    Button(
                        onClick = {
                            onAddVariable("battery_charge_limit_pct", maxChargeLimit.toInt().toString())
                            onAddVariable("battery_resume_pct", resumeChargeLimit.toInt().toString())
                            onAddVariable("battery_low_saver_pct", lowBatteryTrigger.toInt().toString())
                            onAddVariable("battery_max_temp_c", thermalCutOff.toInt().toString())
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981),
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("apply_battery_limits_btn")
                    ) {
                        Text(
                            if (isPersian) "ذخیره و اعمال محدودیت‌های باتری (${maxChargeLimit.toInt()}%)"
                            else "Save & Apply Battery Charge Limits (${maxChargeLimit.toInt()}%)"
                        )
                    }
                }
            }
        }

        // 4. Saved Geofence Locations Manager
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color(0xFF10B981))
                        Text(
                            text = if (isPersian) "مکان‌های ذخیره‌شده (Geofences)" else "Saved Geofence Locations",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    savedLocations.forEach { loc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(loc.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${loc.latitude}, ${loc.longitude} • Radius: ${loc.radiusMeters.toInt()}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteLocation(loc.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete Location", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newLocLabel,
                            onValueChange = { newLocLabel = it },
                            label = { Text("Place Name") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newLocRadius,
                            onValueChange = { newLocRadius = it },
                            label = { Text("Radius (m)") },
                            modifier = Modifier.width(105.dp)
                        )
                        FilledTonalButton(
                            onClick = {
                                if (newLocLabel.isNotBlank()) {
                                    onAddLocation(
                                        newLocLabel,
                                        35.7000,
                                        51.4000,
                                        newLocRadius.toFloatOrNull() ?: 150f
                                    )
                                    newLocLabel = ""
                                }
                            }
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Add Location")
                        }
                    }
                }
            }
        }

        // 5. Engine Variables Store
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isPersian) "متغیرهای سراسری موتور (Variables)" else "Automation Engine Variables",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    variables.forEach { v ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(v.key, style = MaterialTheme.typography.labelMedium)
                            Text(v.value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newVarKey,
                            onValueChange = { newVarKey = it },
                            label = { Text("Var Key") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newVarVal,
                            onValueChange = { newVarVal = it },
                            label = { Text("Value") },
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalButton(
                            onClick = {
                                if (newVarKey.isNotBlank()) {
                                    onAddVariable(newVarKey.trim(), newVarVal.trim())
                                    newVarKey = ""
                                    newVarVal = ""
                                }
                            }
                        ) {
                            Text("Set")
                        }
                    }
                }
            }
        }

        // 6. Backup, Export/Import & Privacy Controls
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isPersian) "پشتیبان‌گیری، خروجی JSON و حریم خصوصی" else "Backup, Restore & Local-First Privacy",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "100% On-Device Storage: Routines, modes, and location geofences are stored strictly in encrypted local Room SQLite storage and never uploaded to external servers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onShareExportJson,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0284C7),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share_json_file_btn")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isPersian) "خروجی پایگاه داده Room به فایل JSON و اشتراک‌گذاری"
                            else "Export Room Routines to JSON File & Share"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onExportJson,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_json_btn")
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPersian) "پیش‌نمایش JSON" else "Preview JSON")
                        }
                        OutlinedButton(
                            onClick = { showImportDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_json_btn")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isPersian) "ورودی JSON" else "Import JSON")
                        }
                    }

                    Button(
                        onClick = onEmergencyDisableAll,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF43F5E),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPersian) "غیرفعال‌سازی اضطراری تمام خودکارسازی‌ها" else "Emergency Disable All Automations Now")
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun CompatibilityCenterModal(
    telemetry: DeviceTelemetry,
    permissions: List<PermissionCapabilityStatus>,
    isPersian: Boolean,
    onRequestPermissionAction: (PermissionCapabilityStatus) -> Unit,
    onRefreshPermissions: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("compatibility_center_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPersian) "مدیریت دسترسی‌های سیستم" else "System Permissions & Capabilities",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${telemetry.manufacturer} ${telemetry.model} • SDK ${telemetry.sdkInt}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF38BDF8)
                    )
                }
                IconButton(onClick = onRefreshPermissions) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh Permissions")
                }
            }
        }

        // 3 Capability Tiers Overview Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isPersian) "سطوح سه‌گانه دسترسی در HyperRoutines" else "Three-Tier Capability Architecture",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• Level 1 (Standard Android): Volume, Vibrate, Flashlight Torch, TTS Speech, Alarms, App Launch, Internet Panel.\n" +
                            "• Level 2 (Enhanced Access): Do Not Disturb Policy, System Brightness/Timeout (WRITE_SETTINGS), App Usage Detection, Notification Listener, Xiaomi AutoStart.\n" +
                            "• Level 3 (Advanced / Shizuku): Optional privileged toggles (Airplane Mode, Battery Saver); falls back to 1-tap system settings panels without Root.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(permissions, key = { it.id }) { perm ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("perm_card_${perm.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                                imageVector = if (perm.isGranted) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = if (perm.isGranted) Color(0xFF10B981) else Color(0xFFF59E0B)
                            )
                            Text(
                                text = if (isPersian) perm.titleFa else perm.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        CapabilityLevelBadge(perm.level, isPersian)
                    }

                    Text(
                        text = if (isPersian) perm.explanationFa else perm.explanationEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (perm.isGranted) {
                                if (isPersian) "وضعیت: فعال و تایید شده" else "Status: Granted"
                            } else {
                                if (isPersian) "وضعیت: نیازمند تایید کاربر" else "Status: Action Needed"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (perm.isGranted) Color(0xFF10B981) else Color(0xFFF59E0B)
                        )

                        FilledTonalButton(
                            onClick = { onRequestPermissionAction(perm) },
                            modifier = Modifier.testTag("grant_perm_btn_${perm.id}")
                        ) {
                            Text(
                                if (perm.isGranted) {
                                    if (isPersian) "بررسی مجدد" else "Open Settings"
                                } else {
                                    if (isPersian) "اعطای دسترسی" else "Grant Access"
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("close_compatibility_center_btn")
            ) {
                Text(if (isPersian) "بازگشت به برنامه" else "Done & Return")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
