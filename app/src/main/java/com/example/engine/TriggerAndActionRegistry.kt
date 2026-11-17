package com.example.engine

import com.example.data.ActionCategory
import com.example.data.CapabilityLevel
import com.example.data.SupportState
import com.example.data.TriggerCategory

data class TriggerCatalogItem(
    val type: String,
    val titleEn: String,
    val titleFa: String,
    val descriptionEn: String,
    val category: TriggerCategory,
    val capabilityLevel: CapabilityLevel,
    val supportState: SupportState,
    val defaultParams: Map<String, String> = emptyMap(),
    val paramHints: Map<String, String> = emptyMap()
)

data class ActionCatalogItem(
    val type: String,
    val titleEn: String,
    val titleFa: String,
    val descriptionEn: String,
    val category: ActionCategory,
    val capabilityLevel: CapabilityLevel,
    val supportState: SupportState,
    val permissionRequired: String? = null,
    val limitationNoteEn: String? = null,
    val defaultParams: Map<String, String> = emptyMap(),
    val paramHints: Map<String, String> = emptyMap()
)

object TriggerAndActionRegistry {

    val allTriggers: List<TriggerCatalogItem> = listOf(
        // A. Time & Date
        TriggerCatalogItem(
            type = "TIME_RECURRING_SCHEDULE",
            titleEn = "Recurring Schedule (Daily / Weekly / Calendar Days)",
            titleFa = "زمان‌بندی تکرارشونده (روزانه / هفتگی / روزهای تقویم)",
            descriptionEn = "Execute automatically on a Daily, Weekly (selected weekdays), or Specific Calendar-Day schedule",
            category = TriggerCategory.TIME_DATE,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf(
                "recurrenceType" to "DAILY",
                "time" to "08:00",
                "daysOfWeek" to "Mon,Tue,Wed,Thu,Fri",
                "calendarDates" to "2026-11-15,2026-12-01"
            ),
            paramHints = mapOf(
                "recurrenceType" to "DAILY, WEEKLY, or CALENDAR_DAYS",
                "time" to "Execution time HH:mm (24h)",
                "daysOfWeek" to "Weekdays (Mon,Tue,Wed,Thu,Fri,Sat,Sun)",
                "calendarDates" to "Dates YYYY-MM-DD or month days (1,15,30)"
            )
        ),
        TriggerCatalogItem(
            type = "TIME_SPECIFIC_DATETIME",
            titleEn = "Special Date & Exact Time",
            titleFa = "تاریخ و ساعت مشخص (تقویم)",
            descriptionEn = "Schedule on a specific calendar date (YYYY-MM-DD) and exact time (HH:mm) via AlarmManager",
            category = TriggerCategory.TIME_DATE,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("date" to "2026-11-15", "time" to "08:00", "repeat" to "ONCE"),
            paramHints = mapOf("date" to "Date YYYY-MM-DD", "time" to "Time HH:mm (24h)", "repeat" to "ONCE or DAILY")
        ),
        TriggerCatalogItem(
            type = "TIME_SPECIFIC",
            titleEn = "Specific Time of Day",
            titleFa = "زمان مشخص در روز",
            descriptionEn = "Trigger at an exact clock time via AlarmManager",
            category = TriggerCategory.TIME_DATE,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("time" to "23:00", "days" to "Mon,Tue,Wed,Thu,Fri,Sat,Sun"),
            paramHints = mapOf("time" to "HH:mm (24h)", "days" to "Comma-separated days")
        ),
        TriggerCatalogItem(
            type = "TIME_DAILY_SCHEDULE",
            titleEn = "Daily Schedule Window",
            titleFa = "بازه زمانی روزانه",
            descriptionEn = "Active between start and end time every day",
            category = TriggerCategory.TIME_DATE,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("startTime" to "09:00", "endTime" to "17:00"),
            paramHints = mapOf("startTime" to "Start HH:mm", "endTime" to "End HH:mm")
        ),
        TriggerCatalogItem(
            type = "TIME_WEEKDAYS",
            titleEn = "Selected Weekdays",
            titleFa = "روزهای منتخب هفته",
            descriptionEn = "Run on specific days of the week",
            category = TriggerCategory.TIME_DATE,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("days" to "Mon,Tue,Wed,Thu,Fri", "time" to "08:00"),
            paramHints = mapOf("days" to "Days (Mon..Sun)", "time" to "HH:mm")
        ),
        TriggerCatalogItem(
            type = "TIME_SUNRISE_SUNSET",
            titleEn = "Sunrise or Sunset",
            titleFa = "طلوع یا غروب خورشید",
            descriptionEn = "Astronomical solar event with optional minute offset",
            category = TriggerCategory.TIME_DATE,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("event" to "SUNSET", "offsetMinutes" to "0"),
            paramHints = mapOf("event" to "SUNRISE or SUNSET", "offsetMinutes" to "Offset (-60 to +60)")
        ),
        TriggerCatalogItem(
            type = "TIME_INTERVAL",
            titleEn = "Repeating Time Interval",
            titleFa = "بازه زمانی تکرارشونده",
            descriptionEn = "Execute periodically every N minutes",
            category = TriggerCategory.TIME_DATE,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("intervalMinutes" to "60"),
            paramHints = mapOf("intervalMinutes" to "Interval in minutes")
        ),
        TriggerCatalogItem(
            type = "TIME_ALARM_DISMISSED",
            titleEn = "Alarm Dismissed",
            titleFa = "خاموش کردن زنگ ساعت",
            descriptionEn = "When a system clock alarm is dismissed",
            category = TriggerCategory.TIME_DATE,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),

        // B. Location
        TriggerCatalogItem(
            type = "LOCATION_ARRIVE_HOME",
            titleEn = "Arrive at Home Geofence",
            titleFa = "ورود به محدوده خانه",
            descriptionEn = "Enter saved Home radius (low-power Geofencing)",
            category = TriggerCategory.LOCATION,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            defaultParams = mapOf("location" to "Home", "radiusMeters" to "150"),
            paramHints = mapOf("location" to "Saved place label", "radiusMeters" to "Radius in meters")
        ),
        TriggerCatalogItem(
            type = "LOCATION_LEAVE_HOME",
            titleEn = "Leave Home Geofence",
            titleFa = "خروج از محدوده خانه",
            descriptionEn = "Exit saved Home geofence radius",
            category = TriggerCategory.LOCATION,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            defaultParams = mapOf("location" to "Home", "radiusMeters" to "150")
        ),
        TriggerCatalogItem(
            type = "LOCATION_ARRIVE_WORK",
            titleEn = "Arrive at Work Geofence",
            titleFa = "ورود به محل کار",
            descriptionEn = "Enter saved Work office radius",
            category = TriggerCategory.LOCATION,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            defaultParams = mapOf("location" to "Work", "radiusMeters" to "200")
        ),
        TriggerCatalogItem(
            type = "LOCATION_CUSTOM_GEOFENCE",
            titleEn = "Enter/Exit Custom Geofence",
            titleFa = "ورود یا خروج از مکان سفارشی",
            descriptionEn = "Custom coordinates and radius transition",
            category = TriggerCategory.LOCATION,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            defaultParams = mapOf("transition" to "ENTER", "lat" to "35.6892", "lng" to "51.3890", "radiusMeters" to "200"),
            paramHints = mapOf("transition" to "ENTER or EXIT", "lat" to "Latitude", "lng" to "Longitude")
        ),

        // C. Applications
        TriggerCatalogItem(
            type = "APP_OPENED",
            titleEn = "Application Opened / Foreground",
            titleFa = "باز شدن برنامه مشخص",
            descriptionEn = "Detected via UsageStatsManager foreground events",
            category = TriggerCategory.APPLICATIONS,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            defaultParams = mapOf("packageName" to "com.google.android.youtube", "appName" to "YouTube"),
            paramHints = mapOf("packageName" to "Android package name", "appName" to "Display label")
        ),
        TriggerCatalogItem(
            type = "APP_CLOSED",
            titleEn = "User Leaves Application",
            titleFa = "خروج از برنامه مشخص",
            descriptionEn = "When selected app moves to background",
            category = TriggerCategory.APPLICATIONS,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            defaultParams = mapOf("packageName" to "com.google.android.youtube", "appName" to "YouTube")
        ),
        TriggerCatalogItem(
            type = "APP_USAGE_DURATION",
            titleEn = "App Usage Duration Reached",
            titleFa = "رسیدن به سقف زمان استفاده از برنامه",
            descriptionEn = "Daily screen time threshold for selected app",
            category = TriggerCategory.APPLICATIONS,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            defaultParams = mapOf("packageName" to "com.instagram.android", "minutes" to "45")
        ),

        // D. Connectivity
        TriggerCatalogItem(
            type = "WIFI_STATE_CHANGED",
            titleEn = "Wi-Fi Enabled / Disabled",
            titleFa = "تغییر وضعیت روشن/خاموش وای‌فای",
            descriptionEn = "Monitors WifiManager state transitions",
            category = TriggerCategory.CONNECTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("state" to "ENABLED"),
            paramHints = mapOf("state" to "ENABLED or DISABLED")
        ),
        TriggerCatalogItem(
            type = "WIFI_CONNECTED_SSID",
            titleEn = "Connected to Wi-Fi Network",
            titleFa = "اتصال به شبکه وای‌فای",
            descriptionEn = "Connected to any or specific SSID",
            category = TriggerCategory.CONNECTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("ssid" to "Home_5G"),
            paramHints = mapOf("ssid" to "Wi-Fi SSID (or ANY)")
        ),
        TriggerCatalogItem(
            type = "BT_DEVICE_CONNECTED",
            titleEn = "Connected to Bluetooth Device",
            titleFa = "اتصال به دستگاه بلوتوث",
            descriptionEn = "Triggers when car audio, watch, or earbuds connect",
            category = TriggerCategory.CONNECTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            defaultParams = mapOf("deviceName" to "Car Audio"),
            paramHints = mapOf("deviceName" to "Bluetooth device name")
        ),
        TriggerCatalogItem(
            type = "BT_DEVICE_DISCONNECTED",
            titleEn = "Disconnected from Bluetooth Device",
            titleFa = "قطع اتصال از دستگاه بلوتوث",
            descriptionEn = "Triggers when Bluetooth accessory disconnects",
            category = TriggerCategory.CONNECTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            defaultParams = mapOf("deviceName" to "ANY")
        ),
        TriggerCatalogItem(
            type = "AIRPLANE_MODE_CHANGED",
            titleEn = "Airplane Mode Changed",
            titleFa = "تغییر وضعیت حالت پرواز",
            descriptionEn = "System broadcast ACTION_AIRPLANE_MODE_CHANGED",
            category = TriggerCategory.CONNECTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("enabled" to "true")
        ),

        // E. Battery & Power
        TriggerCatalogItem(
            type = "BATTERY_BELOW",
            titleEn = "Battery Drops Below Threshold",
            titleFa = "کاهش باتری به زیر درصد مشخص",
            descriptionEn = "Real-time BatteryManager percentage check",
            category = TriggerCategory.BATTERY_POWER,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("threshold" to "20"),
            paramHints = mapOf("threshold" to "Percentage (1-99)")
        ),
        TriggerCatalogItem(
            type = "BATTERY_ABOVE",
            titleEn = "Battery Rises Above Threshold",
            titleFa = "افزایش باتری به بالای درصد مشخص",
            descriptionEn = "E.g. 85% battery protection alert while charging",
            category = TriggerCategory.BATTERY_POWER,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("threshold" to "85"),
            paramHints = mapOf("threshold" to "Percentage (1-100)")
        ),
        TriggerCatalogItem(
            type = "CHARGING_STARTS",
            titleEn = "Charging Starts (AC / USB / Wireless)",
            titleFa = "شروع شارژ شدن دستگاه",
            descriptionEn = "ACTION_POWER_CONNECTED broadcast",
            category = TriggerCategory.BATTERY_POWER,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("source" to "ANY")
        ),
        TriggerCatalogItem(
            type = "CHARGING_STOPS",
            titleEn = "Charging Stops / Unplugged",
            titleFa = "جدا شدن شارژر",
            descriptionEn = "ACTION_POWER_DISCONNECTED broadcast",
            category = TriggerCategory.BATTERY_POWER,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),
        TriggerCatalogItem(
            type = "BATTERY_TEMPERATURE",
            titleEn = "Battery Temperature Threshold",
            titleFa = "عبور دمای باتری از حد مجاز",
            descriptionEn = "Thermal guard trigger in °C",
            category = TriggerCategory.BATTERY_POWER,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("maxTempC" to "42"),
            paramHints = mapOf("maxTempC" to "Temperature in Celsius")
        ),

        // F. Device Events
        TriggerCatalogItem(
            type = "DEVICE_SCREEN_ON",
            titleEn = "Screen Turned On / Unlocked",
            titleFa = "روشن شدن صفحه یا باز شدن قفل",
            descriptionEn = "ACTION_USER_PRESENT or ACTION_SCREEN_ON",
            category = TriggerCategory.DEVICE_EVENTS,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),
        TriggerCatalogItem(
            type = "DEVICE_SCREEN_OFF",
            titleEn = "Screen Turned Off / Locked",
            titleFa = "خاموش شدن صفحه نمایش",
            descriptionEn = "ACTION_SCREEN_OFF event",
            category = TriggerCategory.DEVICE_EVENTS,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),
        TriggerCatalogItem(
            type = "DEVICE_BOOT_COMPLETED",
            titleEn = "Device Rebooted / Boot Completed",
            titleFa = "راه‌اندازی مجدد دستگاه (Boot)",
            descriptionEn = "Runs after MIUI / HyperOS finishes booting",
            category = TriggerCategory.DEVICE_EVENTS,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),
        TriggerCatalogItem(
            type = "DEVICE_HEADPHONES_CONNECTED",
            titleEn = "Wired or BT Headphones Connected",
            titleFa = "اتصال هدفون سیمی یا بلوتوث",
            descriptionEn = "AudioManager headset plug broadcast",
            category = TriggerCategory.DEVICE_EVENTS,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),
        TriggerCatalogItem(
            type = "DEVICE_NFC_SCANNED",
            titleEn = "NFC Tag Detected",
            titleFa = "اسکن تگ NFC",
            descriptionEn = "Triggered when scanning a paired NFC tag ID",
            category = TriggerCategory.DEVICE_EVENTS,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("tagId" to "HYPER_DESK_01")
        ),

        // G. Sound & Notification Events
        TriggerCatalogItem(
            type = "NOTIF_RECEIVED",
            titleEn = "Notification Received from App/Keyword",
            titleFa = "دریافت اعلان حاوی کلمه کلیدی",
            descriptionEn = "Requires NotificationListenerService access",
            category = TriggerCategory.SOUND_NOTIFICATION,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            defaultParams = mapOf("keyword" to "Urgent", "appPackage" to "ANY"),
            paramHints = mapOf("keyword" to "Keyword in title/body", "appPackage" to "Package or ANY")
        ),
        TriggerCatalogItem(
            type = "DND_STATE_CHANGED",
            titleEn = "Do Not Disturb State Changed",
            titleFa = "تغییر وضعیت مزاحم نشوید (DND)",
            descriptionEn = "NotificationManager interruption filter broadcast",
            category = TriggerCategory.SOUND_NOTIFICATION,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),

        // H. Physical Activity
        TriggerCatalogItem(
            type = "ACTIVITY_DRIVING",
            titleEn = "Driving Activity Detected",
            titleFa = "تشخیص وضعیت رانندگی",
            descriptionEn = "Uses Android Activity Recognition transitions",
            category = TriggerCategory.PHYSICAL_ACTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION
        ),
        TriggerCatalogItem(
            type = "ACTIVITY_WALKING_RUNNING",
            titleEn = "Walking or Running Detected",
            titleFa = "تشخیص پیاده‌روی یا دویدن",
            descriptionEn = "Physical activity transition sensor",
            category = TriggerCategory.PHYSICAL_ACTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            defaultParams = mapOf("activity" to "WALKING")
        ),

        // I. Manual Triggers
        TriggerCatalogItem(
            type = "MANUAL_EXECUTION",
            titleEn = "Manual Tap / Widget / Quick Tile",
            titleFa = "اجرای دستی / ویجت / کاشی تنظیمات سریع",
            descriptionEn = "Run on demand from app, home widget, or QS tile",
            category = TriggerCategory.MANUAL,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        )
    )

    val allActions: List<ActionCatalogItem> = listOf(
        // 6.1 Connectivity Actions
        ActionCatalogItem(
            type = "CONN_WIFI_SET",
            titleEn = "Turn Wi-Fi ON / OFF",
            titleFa = "روشن یا خاموش کردن وای‌فای (Wi-Fi)",
            descriptionEn = "Turns Wi-Fi ON or OFF (uses WifiManager on Android 9 / Shizuku, or floating Wi-Fi panel on Android 10+)",
            category = ActionCategory.CONNECTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.FULLY_SUPPORTED,
            limitationNoteEn = "On Android 10+ without Shizuku, Android security opens the floating Wi-Fi toggle panel alongside setting the target state.",
            defaultParams = mapOf("enabled" to "true", "ssid" to "ANY"),
            paramHints = mapOf("enabled" to "true (ON) or false (OFF)", "ssid" to "Optional target SSID")
        ),
        ActionCatalogItem(
            type = "CONN_CELLULAR_DATA_SET",
            titleEn = "Turn Cellular / Mobile Data ON / OFF",
            titleFa = "روشن یا خاموش کردن اینترنت سیم‌کارت (Mobile Data)",
            descriptionEn = "Turns Mobile Data ON or OFF (Shizuku/privileged toggle or 1-tap Data Roaming/Usage panel)",
            category = ActionCategory.CONNECTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_3_ADVANCED,
            supportState = SupportState.REQUIRES_SHIZUKU,
            limitationNoteEn = "Android restricts silent third-party cellular radio toggles to Shizuku/ADB (svc data enable/disable); opens floating Internet Connectivity / Mobile Data panel on unprivileged devices.",
            defaultParams = mapOf("enabled" to "true", "simSlot" to "SIM 1"),
            paramHints = mapOf("enabled" to "true (ON) or false (OFF)", "simSlot" to "SIM 1 or SIM 2")
        ),
        ActionCatalogItem(
            type = "CONN_WIFI_PANEL",
            titleEn = "Toggle Wi-Fi / Open Internet Panel",
            titleFa = "تغییر وضعیت وای‌فای / پنل اینترنت",
            descriptionEn = "On Android 10+ opens the floating System Internet Panel; direct toggle on legacy/Shizuku",
            category = ActionCategory.CONNECTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.NOT_SUPPORTED,
            limitationNoteEn = "Android 10+ (API 29+) restricts silent third-party Wi-Fi toggling. Opens floating Settings.Panel.ACTION_INTERNET_CONNECTIVITY.",
            defaultParams = mapOf("enable" to "true")
        ),
        ActionCatalogItem(
            type = "CONN_BLUETOOTH_SETTINGS",
            titleEn = "Configure Bluetooth Connection",
            titleFa = "مدیریت اتصال بلوتوث",
            descriptionEn = "Opens Bluetooth settings or toggles via BLUETOOTH_CONNECT",
            category = ActionCategory.CONNECTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            permissionRequired = "BLUETOOTH_CONNECT",
            limitationNoteEn = "Android 13+ deprecates silent background Bluetooth disable; launches Bluetooth settings panel when restricted.",
            defaultParams = mapOf("enable" to "true")
        ),
        ActionCatalogItem(
            type = "CONN_AIRPLANE_SETTINGS",
            titleEn = "Open Airplane Mode Settings",
            titleFa = "باز کردن تنظیمات حالت پرواز",
            descriptionEn = "Direct toggle requires Shizuku/Write Secure Settings; launches Airplane Settings cleanly",
            category = ActionCategory.CONNECTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_3_ADVANCED,
            supportState = SupportState.REQUIRES_SHIZUKU,
            limitationNoteEn = "WRITE_SECURE_SETTINGS requires Shizuku/ADB; provides instant 1-tap system settings fallback."
        ),
        ActionCatalogItem(
            type = "CONN_NFC_SETTINGS",
            titleEn = "Open NFC Settings",
            titleFa = "باز کردن تنظیمات NFC",
            descriptionEn = "Opens system NFC configuration screen",
            category = ActionCategory.CONNECTIVITY,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),

        // 6.2 Sound and Vibration Actions
        ActionCatalogItem(
            type = "SOUND_MEDIA_VOLUME",
            titleEn = "Set Media Volume",
            titleFa = "تنظیم صدای رسانه و موسیقی",
            descriptionEn = "Directly sets AudioManager.STREAM_MUSIC volume percentage",
            category = ActionCategory.SOUND_VIBRATION,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("level" to "40"),
            paramHints = mapOf("level" to "Volume % (0-100)")
        ),
        ActionCatalogItem(
            type = "SOUND_RING_VOLUME",
            titleEn = "Set Ringtone Volume",
            titleFa = "تنظیم صدای زنگ تماس",
            descriptionEn = "Directly sets AudioManager.STREAM_RING volume percentage",
            category = ActionCategory.SOUND_VIBRATION,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("level" to "75"),
            paramHints = mapOf("level" to "Volume % (0-100)")
        ),
        ActionCatalogItem(
            type = "SOUND_ALARM_VOLUME",
            titleEn = "Set Alarm Volume",
            titleFa = "تنظیم صدای هشدار (آلارم)",
            descriptionEn = "Directly sets AudioManager.STREAM_ALARM volume percentage",
            category = ActionCategory.SOUND_VIBRATION,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("level" to "85"),
            paramHints = mapOf("level" to "Volume % (0-100)")
        ),
        ActionCatalogItem(
            type = "SOUND_MODE_NORMAL",
            titleEn = "Set Sound Mode to Normal",
            titleFa = "تغییر حالت صدا به معمولی (باصدا)",
            descriptionEn = "Sets AudioManager.RINGER_MODE_NORMAL",
            category = ActionCategory.SOUND_VIBRATION,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),
        ActionCatalogItem(
            type = "SOUND_MODE_VIBRATE",
            titleEn = "Set Sound Mode to Vibrate",
            titleFa = "تغییر حالت صدا به لرزش (Vibrate)",
            descriptionEn = "Sets AudioManager.RINGER_MODE_VIBRATE",
            category = ActionCategory.SOUND_VIBRATION,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),
        ActionCatalogItem(
            type = "SOUND_MODE_SILENT",
            titleEn = "Set Sound Mode to Silent",
            titleFa = "تغییر حالت صدا به بی‌صدا (Silent)",
            descriptionEn = "Sets RINGER_MODE_SILENT (requires Notification Policy Access)",
            category = ActionCategory.SOUND_VIBRATION,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            permissionRequired = "NOTIFICATION_POLICY"
        ),
        ActionCatalogItem(
            type = "SOUND_DND_ENABLE",
            titleEn = "Enable Do Not Disturb (Priority)",
            titleFa = "فعال‌سازی مزاحم نشوید (DND)",
            descriptionEn = "Sets NotificationManager.INTERRUPTION_FILTER_PRIORITY",
            category = ActionCategory.SOUND_VIBRATION,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            permissionRequired = "NOTIFICATION_POLICY"
        ),
        ActionCatalogItem(
            type = "SOUND_DND_DISABLE",
            titleEn = "Disable Do Not Disturb",
            titleFa = "غیرفعال‌سازی مزاحم نشوید",
            descriptionEn = "Restores NotificationManager.INTERRUPTION_FILTER_ALL",
            category = ActionCategory.SOUND_VIBRATION,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            permissionRequired = "NOTIFICATION_POLICY"
        ),

        // 6.3 Display Actions
        ActionCatalogItem(
            type = "DISPLAY_BRIGHTNESS",
            titleEn = "Set Screen Brightness",
            titleFa = "تنظیم روشنایی صفحه‌نمایش",
            descriptionEn = "Writes Settings.System.SCREEN_BRIGHTNESS (0-100%)",
            category = ActionCategory.DISPLAY,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            permissionRequired = "WRITE_SETTINGS",
            defaultParams = mapOf("level" to "50"),
            paramHints = mapOf("level" to "Brightness % (0-100)")
        ),
        ActionCatalogItem(
            type = "DISPLAY_AUTO_BRIGHTNESS",
            titleEn = "Toggle Adaptive / Auto Brightness",
            titleFa = "تغییر وضعیت روشنایی خودکار",
            descriptionEn = "Updates SCREEN_BRIGHTNESS_MODE in Settings.System",
            category = ActionCategory.DISPLAY,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            permissionRequired = "WRITE_SETTINGS",
            defaultParams = mapOf("enabled" to "true"),
            paramHints = mapOf("enabled" to "true or false")
        ),
        ActionCatalogItem(
            type = "DISPLAY_TIMEOUT",
            titleEn = "Set Screen Timeout Duration",
            titleFa = "تنظیم زمان خاموش شدن صفحه",
            descriptionEn = "Sets SCREEN_OFF_TIMEOUT in seconds",
            category = ActionCategory.DISPLAY,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            permissionRequired = "WRITE_SETTINGS",
            defaultParams = mapOf("seconds" to "60"),
            paramHints = mapOf("seconds" to "Timeout seconds (15, 30, 60, 300)")
        ),
        ActionCatalogItem(
            type = "DISPLAY_AUTO_ROTATE",
            titleEn = "Enable / Disable Auto-Rotate",
            titleFa = "فعال یا غیرفعال کردن چرخش خودکار",
            descriptionEn = "Sets Settings.System.ACCELEROMETER_ROTATION",
            category = ActionCategory.DISPLAY,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.REQUIRES_PERMISSION,
            permissionRequired = "WRITE_SETTINGS",
            defaultParams = mapOf("enabled" to "true")
        ),
        ActionCatalogItem(
            type = "DISPLAY_DARK_MODE",
            titleEn = "Set Dark / Light Theme",
            titleFa = "تغییر پوسته تاریک / روشن",
            descriptionEn = "Updates app & UiModeManager night state",
            category = ActionCategory.DISPLAY,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("enabled" to "true")
        ),

        // 6.4 Battery and Power Actions
        ActionCatalogItem(
            type = "POWER_CHARGE_LIMIT",
            titleEn = "Set Battery Charge Limit Protection",
            titleFa = "تنظیم محدودیت شارژ باتری (محافظت از باتری)",
            descriptionEn = "Sets max charge limit (e.g. 80%, 85%, 90%) with auto-resume threshold and thermal guard",
            category = ActionCategory.BATTERY_POWER,
            capabilityLevel = CapabilityLevel.LEVEL_2_ENHANCED,
            supportState = SupportState.FULLY_SUPPORTED,
            limitationNoteEn = "Alerts via high-priority notification & TTS when battery reaches target limit; applies hardware charge stop on HyperOS devices with Shizuku/Smart Charging support.",
            defaultParams = mapOf("maxChargePercent" to "80", "resumeChargePercent" to "75", "maxTempC" to "40"),
            paramHints = mapOf(
                "maxChargePercent" to "Stop Charge Limit % (50-100)",
                "resumeChargePercent" to "Resume Charging Below % (40-95)",
                "maxTempC" to "Thermal Alert Limit °C (30-50)"
            )
        ),
        ActionCatalogItem(
            type = "POWER_BATTERY_SAVER_SETTINGS",
            titleEn = "Battery Saver Profile / Settings",
            titleFa = "ذخیره باتری / تنظیمات انرژی شیائومی",
            descriptionEn = "Opens MIUI/HyperOS Battery Saver or applies low-power display/sound profile",
            category = ActionCategory.BATTERY_POWER,
            capabilityLevel = CapabilityLevel.LEVEL_3_ADVANCED,
            supportState = SupportState.REQUIRES_SHIZUKU,
            limitationNoteEn = "Direct global low_power toggle requires WRITE_SECURE_SETTINGS (Shizuku); automatically applies local brightness/volume reduction and opens Battery Saver settings.",
            defaultParams = mapOf("targetBrightness" to "20", "maxTempC" to "42"),
            paramHints = mapOf("targetBrightness" to "Low-power Brightness %", "maxTempC" to "Max Safe Temp °C")
        ),

        // 6.5 Application Actions
        ActionCatalogItem(
            type = "APP_LAUNCH",
            titleEn = "Launch Installed Application",
            titleFa = "اجرای برنامه نصب‌شده",
            descriptionEn = "Starts target package via PackageManager launch intent",
            category = ActionCategory.APPLICATIONS,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("packageName" to "com.android.settings"),
            paramHints = mapOf("packageName" to "Target package name")
        ),
        ActionCatalogItem(
            type = "APP_OPEN_URL",
            titleEn = "Open Website URL / Deep Link",
            titleFa = "باز کردن لینک وب یا مسیریاب",
            descriptionEn = "Launches ACTION_VIEW intent with custom URI",
            category = ActionCategory.APPLICATIONS,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("url" to "https://www.google.com"),
            paramHints = mapOf("url" to "https:// or geo: URI")
        ),

        // 6.6 Notification Actions
        ActionCatalogItem(
            type = "NOTIF_SHOW_CUSTOM",
            titleEn = "Show Custom Notification",
            titleFa = "نمایش اعلان سفارشی",
            descriptionEn = "Posts a real Android status bar notification via NotificationManager",
            category = ActionCategory.NOTIFICATIONS,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            permissionRequired = "POST_NOTIFICATIONS",
            defaultParams = mapOf("title" to "HyperRoutines Alert", "message" to "Routine executed successfully"),
            paramHints = mapOf("title" to "Notification Title", "message" to "Notification Body")
        ),
        ActionCatalogItem(
            type = "NOTIF_VIBRATE_PATTERN",
            titleEn = "Vibrate Device (Haptic Pulse)",
            titleFa = "لرزش دستگاه با الگوی سفارشی",
            descriptionEn = "Triggers hardware Vibrator / VibrationEffect",
            category = ActionCategory.NOTIFICATIONS,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("durationMs" to "400"),
            paramHints = mapOf("durationMs" to "Duration in ms (100-2000)")
        ),

        // 6.7 Device and System Actions
        ActionCatalogItem(
            type = "SYS_SCHEDULED_RESTART",
            titleEn = "Scheduled System Restart / Reboot",
            titleFa = "ری‌استارت زمان‌بندی‌شده دستگاه (Reboot)",
            descriptionEn = "Schedules or triggers a system reboot, fast UI restart, or timed power cycle with countdown guard",
            category = ActionCategory.DEVICE_SYSTEM,
            capabilityLevel = CapabilityLevel.LEVEL_3_ADVANCED,
            supportState = SupportState.FULLY_SUPPORTED,
            limitationNoteEn = "Direct silent kernel reboot uses PowerManager/Shizuku or Scheduled Power On/Off timer with pre-reboot notification countdown.",
            defaultParams = mapOf(
                "restartMode" to "FULL_REBOOT",
                "countdownSec" to "30",
                "requireIdleAndScreenOff" to "true"
            ),
            paramHints = mapOf(
                "restartMode" to "FULL_REBOOT, FAST_REBOOT, or POWER_OFF_ON_TIMER",
                "countdownSec" to "Warning countdown seconds (10-120)",
                "requireIdleAndScreenOff" to "true (Wait for idle) or false"
            )
        ),
        ActionCatalogItem(
            type = "SYS_FLASHLIGHT_TOGGLE",
            titleEn = "Enable / Disable Flashlight Torch",
            titleFa = "روشن یا خاموش کردن چراغ‌قوه",
            descriptionEn = "Directly controls CameraManager.setTorchMode without needing CAMERA permission",
            category = ActionCategory.DEVICE_SYSTEM,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("enabled" to "true"),
            paramHints = mapOf("enabled" to "true (ON) or false (OFF)")
        ),
        ActionCatalogItem(
            type = "SYS_READ_BATTERY",
            titleEn = "Read Live Battery & Thermal State",
            titleFa = "خواندن وضعیت لحظه‌ای باتری و دما",
            descriptionEn = "Reads real BatteryManager level, voltage, and temperature into variables",
            category = ActionCategory.DEVICE_SYSTEM,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),
        ActionCatalogItem(
            type = "SYS_OPEN_SETTINGS",
            titleEn = "Open Selected System Settings",
            titleFa = "باز کردن صفحه تنظیمات سیستم",
            descriptionEn = "Opens Display, Sound, Location, or HyperOS Security settings",
            category = ActionCategory.DEVICE_SYSTEM,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("screen" to "DISPLAY"),
            paramHints = mapOf("screen" to "DISPLAY, SOUND, LOCATION, WIFI, BATTERY")
        ),

        // 6.8 Text and Assistant Actions
        ActionCatalogItem(
            type = "TTS_SPEAK_TEXT",
            titleEn = "Read Text Aloud (TextToSpeech)",
            titleFa = "خواندن صوتی متن (TTS)",
            descriptionEn = "Uses Android TextToSpeech engine to speak custom announcement",
            category = ActionCategory.TEXT_ASSISTANT,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("text" to "HyperRoutines automation completed."),
            paramHints = mapOf("text" to "Announcement text to speak")
        ),
        ActionCatalogItem(
            type = "TEXT_COPY_CLIPBOARD",
            titleEn = "Copy Text to Clipboard",
            titleFa = "کپی کردن متن در حافظه کلیپ‌بورد",
            descriptionEn = "Writes custom text or variable output to ClipboardManager",
            category = ActionCategory.TEXT_ASSISTANT,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("text" to "Copied from HyperRoutines"),
            paramHints = mapOf("text" to "Text to copy")
        ),

        // 6.9 Media Actions
        ActionCatalogItem(
            type = "MEDIA_PLAY_PAUSE",
            titleEn = "Play / Pause Active Media",
            titleFa = "پخش یا توقف موسیقی در حال پخش",
            descriptionEn = "Dispatches KEYCODE_MEDIA_PLAY_PAUSE via AudioManager",
            category = ActionCategory.MEDIA,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),
        ActionCatalogItem(
            type = "MEDIA_OPEN_PLAYER",
            titleEn = "Open Music Player Application",
            titleFa = "باز کردن برنامه پخش موسیقی",
            descriptionEn = "Launches system music player intent",
            category = ActionCategory.MEDIA,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED
        ),

        // 6.10 Advanced Actions
        ActionCatalogItem(
            type = "ADV_WAIT_DELAY",
            titleEn = "Wait / Delay Execution",
            titleFa = "توقف و انتظار زمانی (Delay)",
            descriptionEn = "Suspends routine flow for specified seconds before next action",
            category = ActionCategory.ADVANCED,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("seconds" to "3"),
            paramHints = mapOf("seconds" to "Wait duration in seconds")
        ),
        ActionCatalogItem(
            type = "ADV_ACTIVATE_MODE",
            titleEn = "Activate Operating Mode",
            titleFa = "فعال‌سازی حالت سیستم (Mode)",
            descriptionEn = "Activates a HyperRoutines Mode with priority conflict resolution",
            category = ActionCategory.ADVANCED,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("modeId" to "mode_sleep", "modeName" to "Sleep Mode"),
            paramHints = mapOf("modeId" to "Mode ID", "modeName" to "Mode Name")
        ),
        ActionCatalogItem(
            type = "ADV_DEACTIVATE_MODE",
            titleEn = "Deactivate Operating Mode",
            titleFa = "غیرفعال‌سازی حالت و بازگردانی تنظیمات",
            descriptionEn = "Deactivates a Mode and restores previous device settings",
            category = ActionCategory.ADVANCED,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("modeId" to "mode_sleep")
        ),
        ActionCatalogItem(
            type = "ADV_SAVE_VARIABLE",
            titleEn = "Save / Calculate Variable",
            titleFa = "ذخیره متغیر یا محاسبه ریاضی",
            descriptionEn = "Persists a key-value variable or performs math (+, -, *, /)",
            category = ActionCategory.ADVANCED,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("key" to "counter", "expression" to "+1"),
            paramHints = mapOf("key" to "Variable name", "expression" to "Value or +1 / *2")
        ),
        ActionCatalogItem(
            type = "ADV_RUN_ROUTINE",
            titleEn = "Chain / Run Another Routine",
            titleFa = "اجرای زنجیره‌ای روتین دیگر",
            descriptionEn = "Triggers another routine with loop-depth protection",
            category = ActionCategory.ADVANCED,
            capabilityLevel = CapabilityLevel.LEVEL_1_STANDARD,
            supportState = SupportState.FULLY_SUPPORTED,
            defaultParams = mapOf("targetRoutineId" to "routine_smart_charging")
        )
    )

    fun findTriggerCatalog(type: String): TriggerCatalogItem? =
        allTriggers.find { it.type == type }

    fun findActionCatalog(type: String): ActionCatalogItem? =
        allActions.find { it.type == type }
}
