package com.example.engine

import android.Manifest
import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.data.CapabilityLevel

data class DeviceTelemetry(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val androidRelease: String,
    val sdkInt: Int,
    val isXiaomiFamily: Boolean,
    val hyperOsOrMiuiVersion: String,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val batteryTempCelsius: Float,
    val batteryVoltageMv: Int,
    val wifiEnabled: Boolean,
    val isNetworkConnected: Boolean,
    val ringerModeLabel: String,
    val mediaVolumePercent: Int,
    val ringVolumePercent: Int,
    val screenBrightnessPercent: Int,
    val isDndActive: Boolean,
    val isIgnoringBatteryOptimizations: Boolean
)

data class PermissionCapabilityStatus(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val explanationEn: String,
    val explanationFa: String,
    val level: CapabilityLevel,
    val isGranted: Boolean,
    val actionType: String
)

object XiaomiCompatibilityHelper {

    fun getSystemProperty(key: String): String {
        return runCatching {
            val systemProperties = Class.forName("android.os.SystemProperties")
            val getMethod = systemProperties.getMethod("get", String::class.java, String::class.java)
            (getMethod.invoke(null, key, "") as? String)?.trim().orEmpty()
        }.getOrDefault("")
    }

    fun detectHyperOsOrMiuiVersion(): String {
        val hyperOsVersion = getSystemProperty("ro.mi.os.version.name")
            .ifBlank { getSystemProperty("ro.build.version.incremental") }
        val miuiVersion = getSystemProperty("ro.miui.ui.version.name")
        val miuiCode = getSystemProperty("ro.miui.ui.version.code")

        return when {
            getSystemProperty("ro.mi.os.version.name").isNotBlank() ->
                "Xiaomi HyperOS ${getSystemProperty("ro.mi.os.version.name")}"
            miuiVersion.isNotBlank() ->
                "MIUI $miuiVersion (Code $miuiCode)"
            Build.MANUFACTURER.lowercase().let { it.contains("xiaomi") || it.contains("redmi") || it.contains("poco") } ->
                "HyperOS / MIUI (${hyperOsVersion.ifBlank { "Detected" }})"
            else ->
                "Standard Android ${Build.VERSION.RELEASE} (Compatibility Layer Ready)"
        }
    }

    fun isXiaomiDevice(): Boolean {
        val mfg = "${Build.MANUFACTURER} ${Build.BRAND}".lowercase()
        return mfg.contains("xiaomi") ||
            mfg.contains("redmi") ||
            mfg.contains("poco") ||
            getSystemProperty("ro.miui.ui.version.name").isNotBlank() ||
            getSystemProperty("ro.mi.os.version.name").isNotBlank()
    }

    fun readLiveTelemetry(context: Context): DeviceTelemetry {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else 75
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 310) ?: 310
        val voltage = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4100) ?: 4100

        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val wifiEnabled = runCatching { wifiManager?.isWifiEnabled == true }.getOrDefault(true)

        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val isOnline = runCatching {
            val net = connectivityManager?.activeNetwork
            val caps = connectivityManager?.getNetworkCapabilities(net)
            caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        }.getOrDefault(true)

        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val ringerModeLabel = when (audioManager?.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "Silent"
            AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
            else -> "Normal"
        }

        val mediaMax = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val mediaCur = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 7
        val mediaPct = ((mediaCur * 100f) / mediaMax).toInt().coerceIn(0, 100)

        val ringMax = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_RING) ?: 7).coerceAtLeast(1)
        val ringCur = audioManager?.getStreamVolume(AudioManager.STREAM_RING) ?: 5
        val ringPct = ((ringCur * 100f) / ringMax).toInt().coerceIn(0, 100)

        val rawBrightness = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        }.getOrDefault(128)
        val brightnessPct = ((rawBrightness * 100f) / 255f).toInt().coerceIn(0, 100)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val dndActive = notificationManager?.currentInterruptionFilter != null &&
            notificationManager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val ignoringBatteryOpt = runCatching {
            powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true
        }.getOrDefault(false)

        return DeviceTelemetry(
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
            brand = Build.BRAND.replaceFirstChar { it.uppercase() },
            model = Build.MODEL,
            androidRelease = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            isXiaomiFamily = isXiaomiDevice(),
            hyperOsOrMiuiVersion = detectHyperOsOrMiuiVersion(),
            batteryLevel = batteryPct,
            isCharging = isCharging,
            batteryTempCelsius = tempTenths / 10f,
            batteryVoltageMv = voltage,
            wifiEnabled = wifiEnabled,
            isNetworkConnected = isOnline,
            ringerModeLabel = ringerModeLabel,
            mediaVolumePercent = mediaPct,
            ringVolumePercent = ringPct,
            screenBrightnessPercent = brightnessPct,
            isDndActive = dndActive,
            isIgnoringBatteryOptimizations = ignoringBatteryOpt
        )
    }

    fun hasWriteSettingsPermission(context: Context): Boolean =
        Settings.System.canWrite(context)

    fun hasDndPolicyPermission(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        return nm?.isNotificationPolicyAccessGranted == true
    }

    fun hasUsageStatsPermission(context: Context): Boolean {
        return runCatching {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            }
            mode == AppOpsManager.MODE_ALLOWED
        }.getOrDefault(false)
    }

    fun hasNotificationListenerPermission(context: Context): Boolean {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
        return flat.contains(context.packageName)
    }

    fun hasExactAlarmPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            alarmManager?.canScheduleExactAlarms() == true
        } else {
            true
        }
    }

    fun hasPostNotificationsPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun hasLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
    }

    fun evaluateAllPermissions(context: Context): List<PermissionCapabilityStatus> {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val batteryUnrestricted = runCatching {
            pm?.isIgnoringBatteryOptimizations(context.packageName) == true
        }.getOrDefault(false)

        return listOf(
            PermissionCapabilityStatus(
                id = "POST_NOTIFICATIONS",
                titleEn = "1. Notification Alerts",
                titleFa = "۱. دسترسی نمایش اعلان‌ها",
                explanationEn = "Required to display routine execution alerts, battery warnings, and foreground status.",
                explanationFa = "برای نمایش اعلان‌های اجرای روتین، هشدار باتری و وضعیت موتور خودکارسازی ضروری است.",
                level = CapabilityLevel.LEVEL_1_STANDARD,
                isGranted = hasPostNotificationsPermission(context),
                actionType = "RUNTIME_NOTIF"
            ),
            PermissionCapabilityStatus(
                id = "NOTIFICATION_POLICY",
                titleEn = "2. Do Not Disturb Policy Access",
                titleFa = "۲. دسترسی مدیریت مزاحم نشوید (DND)",
                explanationEn = "Required to toggle Do Not Disturb and switch ringer to Silent Mode automatically.",
                explanationFa = "برای فعال/غیرفعال کردن حالت مزاحم نشوید و بی‌صدا کردن گوشی در حالت خواب یا جلسه.",
                level = CapabilityLevel.LEVEL_2_ENHANCED,
                isGranted = hasDndPolicyPermission(context),
                actionType = "SETTINGS_DND"
            ),
            PermissionCapabilityStatus(
                id = "WRITE_SETTINGS",
                titleEn = "3. Modify System Settings",
                titleFa = "۳. تغییر تنظیمات سیستم (روشنایی و صفحه)",
                explanationEn = "Required to change screen brightness level, auto-brightness, screen timeout, and auto-rotate.",
                explanationFa = "برای تغییر خودکار درصد روشنایی صفحه، زمان خاموش شدن صفحه و چرخش خودکار.",
                level = CapabilityLevel.LEVEL_2_ENHANCED,
                isGranted = hasWriteSettingsPermission(context),
                actionType = "SETTINGS_WRITE"
            ),
            PermissionCapabilityStatus(
                id = "USAGE_STATS",
                titleEn = "4. App Usage Access",
                titleFa = "۴. دسترسی تشخیص برنامه در حال اجرا",
                explanationEn = "Required to detect when specific apps or games open/close for Study & Gaming routines.",
                explanationFa = "برای تشخیص باز یا بسته شدن برنامه‌ها و بازی‌ها در روتین‌های مطالعه و گیمینگ.",
                level = CapabilityLevel.LEVEL_2_ENHANCED,
                isGranted = hasUsageStatsPermission(context),
                actionType = "SETTINGS_USAGE"
            ),
            PermissionCapabilityStatus(
                id = "NOTIFICATION_LISTENER",
                titleEn = "5. Notification Listener Access",
                titleFa = "۵. دسترسی خواندن رویداد اعلان‌ها",
                explanationEn = "Required to trigger routines when incoming notifications match specific apps or keywords.",
                explanationFa = "برای اجرای خودکار روتین هنگام دریافت اعلان از برنامه‌ها یا مخاطبین مشخص.",
                level = CapabilityLevel.LEVEL_2_ENHANCED,
                isGranted = hasNotificationListenerPermission(context),
                actionType = "SETTINGS_NOTIF_LISTENER"
            ),
            PermissionCapabilityStatus(
                id = "LOCATION",
                titleEn = "6. Location & Geofencing Access",
                titleFa = "۶. دسترسی مکان‌یابی (خانه و محل کار)",
                explanationEn = "Required to trigger Home and Work arrival/departure geofence automations.",
                explanationFa = "برای تشخیص ورود و خروج از محدوده جغرافیایی خانه یا محل کار.",
                level = CapabilityLevel.LEVEL_2_ENHANCED,
                isGranted = hasLocationPermission(context),
                actionType = "RUNTIME_LOCATION"
            ),
            PermissionCapabilityStatus(
                id = "EXACT_ALARM",
                titleEn = "7. Exact Alarm Scheduling",
                titleFa = "۷. زمان‌بندی دقیق ساعت و آلارم",
                explanationEn = "Required to trigger bedtime, morning, and meeting routines at the exact minute.",
                explanationFa = "برای اجرای دقیق روتین‌های زمانی در ساعت مشخص حتی در حالت Doze.",
                level = CapabilityLevel.LEVEL_2_ENHANCED,
                isGranted = hasExactAlarmPermission(context),
                actionType = "SETTINGS_ALARM"
            ),
            PermissionCapabilityStatus(
                id = "BATTERY_UNRESTRICTED",
                titleEn = "8. Unrestricted Battery (MIUI / HyperOS)",
                titleFa = "۸. عدم محدودیت باتری در پس‌زمینه (HyperOS)",
                explanationEn = "Prevents Xiaomi HyperOS PowerKeeper from killing background automation triggers.",
                explanationFa = "جلوگیری از بسته شدن سرویس خودکارسازی توسط مدیریت باتری شیائومی (PowerKeeper).",
                level = CapabilityLevel.LEVEL_2_ENHANCED,
                isGranted = batteryUnrestricted,
                actionType = "SETTINGS_BATTERY"
            ),
            PermissionCapabilityStatus(
                id = "XIAOMI_AUTOSTART",
                titleEn = "9. Xiaomi AutoStart & Background Pop-ups",
                titleFa = "۹. شروع خودکار شیائومی (AutoStart)",
                explanationEn = "Opens MIUI/HyperOS Security Center AutoStart manager for boot & background survival.",
                explanationFa = "باز کردن صفحه AutoStart در برنامه Security شیائومی برای پایداری پس از ری‌استارت.",
                level = CapabilityLevel.LEVEL_2_ENHANCED,
                isGranted = batteryUnrestricted,
                actionType = "SETTINGS_XIAOMI_AUTOSTART"
            )
        )
    }

    fun openPermissionSettings(context: Context, actionType: String): Boolean {
        val intent = when (actionType) {
            "SETTINGS_DND" -> Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            "SETTINGS_WRITE" -> Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
            "SETTINGS_USAGE" -> Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            "SETTINGS_NOTIF_LISTENER" -> Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            "SETTINGS_ALARM" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:${context.packageName}")
                )
            } else {
                Intent(Settings.ACTION_DATE_SETTINGS)
            }
            "SETTINGS_BATTERY" -> Intent(
                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:${context.packageName}")
            )
            "SETTINGS_XIAOMI_AUTOSTART" -> buildXiaomiAutoStartIntent(context)
            else -> Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse {
            runCatching {
                val fallback = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    private fun buildXiaomiAutoStartIntent(context: Context): Intent {
        val candidates = listOf(
            Intent().setComponent(
                ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
                )
            ),
            Intent("miui.intent.action.OP_AUTO_START").addCategory(Intent.CATEGORY_DEFAULT),
            Intent().setComponent(
                ComponentName(
                    "com.miui.powerkeeper",
                    "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"
                )
            ).putExtra("package_name", context.packageName)
                .putExtra("package_label", "HyperRoutines")
        )
        val pm = context.packageManager
        for (candidate in candidates) {
            if (pm.resolveActivity(candidate, PackageManager.MATCH_DEFAULT_ONLY) != null) {
                return candidate
            }
        }
        return Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")
        )
    }
}
