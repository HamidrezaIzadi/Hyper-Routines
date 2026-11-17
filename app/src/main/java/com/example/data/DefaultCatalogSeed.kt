package com.example.data

data class RoutineTemplate(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val subtitleEn: String,
    val subtitleFa: String,
    val categoryTag: String,
    val iconName: String,
    val colorHex: String,
    val routine: RoutineEntity
)

object DefaultCatalogSeed {

    fun builtInModes(): List<ModeEntity> = listOf(
        ModeEntity(
            id = "mode_sleep",
            name = "Sleep Mode",
            nameFa = "حالت خواب",
            description = "Dim screen to 10%, enable Do Not Disturb, mute media & activate eye comfort for restful sleep.",
            iconName = "Bedtime",
            colorHex = "#6366F1",
            isActive = false,
            isFavorite = true,
            isBuiltIn = true,
            priority = 10,
            expirationMinutes = 480,
            dndEnabled = true,
            soundMode = "SILENT",
            brightnessLevel = 10,
            mediaVolume = 0,
            ringVolume = 0,
            darkThemeEnabled = true,
            restrictedApps = listOf("com.instagram.android", "com.zhiliaoapp.musically"),
            activationConditions = listOf(
                TriggerSpec("t_sleep_1", "TIME_SPECIFIC", "At 23:00 every night", "TIME_DATE", mapOf("time" to "23:00"))
            ),
            actions = listOf(
                ActionSpec("a_sleep_1", "SOUND_DND_ENABLE", "Enable Do Not Disturb", "SOUND_VIBRATION", order = 0),
                ActionSpec("a_sleep_2", "DISPLAY_BRIGHTNESS", "Set Brightness to 10%", "DISPLAY", mapOf("level" to "10"), order = 1),
                ActionSpec("a_sleep_3", "SOUND_MEDIA_VOLUME", "Set Media Volume to 0%", "SOUND_VIBRATION", mapOf("level" to "0"), order = 2)
            )
        ),
        ModeEntity(
            id = "mode_work",
            name = "Work Mode",
            nameFa = "حالت کار",
            description = "Silence social notifications, switch ringer to vibrate, and prioritize productivity tools.",
            iconName = "Work",
            colorHex = "#0284C7",
            isActive = false,
            isFavorite = true,
            isBuiltIn = true,
            priority = 8,
            expirationMinutes = 240,
            dndEnabled = true,
            soundMode = "VIBRATE",
            brightnessLevel = 70,
            mediaVolume = 20,
            ringVolume = 0,
            darkThemeEnabled = false,
            activationConditions = listOf(
                TriggerSpec("t_work_1", "LOCATION_ARRIVE_WORK", "Arrive at Work Geofence", "LOCATION", mapOf("location" to "Work Office"))
            ),
            actions = listOf(
                ActionSpec("a_work_1", "SOUND_MODE_VIBRATE", "Set Sound Mode to Vibrate", "SOUND_VIBRATION", order = 0),
                ActionSpec("a_work_2", "SOUND_DND_ENABLE", "Enable Priority DND", "SOUND_VIBRATION", order = 1)
            )
        ),
        ModeEntity(
            id = "mode_study",
            name = "Study Mode",
            nameFa = "حالت مطالعه و درس",
            description = "Deep focus profile with 65% brightness, low media volume, and DND active.",
            iconName = "School",
            colorHex = "#10B981",
            isActive = false,
            isFavorite = true,
            isBuiltIn = true,
            priority = 8,
            expirationMinutes = 120,
            dndEnabled = true,
            soundMode = "SILENT",
            brightnessLevel = 65,
            mediaVolume = 15,
            ringVolume = 0,
            darkThemeEnabled = false
        ),
        ModeEntity(
            id = "mode_driving",
            name = "Driving Mode",
            nameFa = "حالت رانندگی",
            description = "Hands-free safety profile: high brightness, read notifications aloud via TTS, and launch navigation.",
            iconName = "DirectionsCar",
            colorHex = "#F59E0B",
            isActive = false,
            isBuiltIn = true,
            priority = 9,
            expirationMinutes = 90,
            dndEnabled = true,
            soundMode = "NORMAL",
            brightnessLevel = 90,
            mediaVolume = 75,
            ringVolume = 80,
            darkThemeEnabled = true
        ),
        ModeEntity(
            id = "mode_exercise",
            name = "Exercise Mode",
            nameFa = "حالت ورزش",
            description = "Boost media volume to 80%, silence work alerts, and keep display active during workouts.",
            iconName = "FitnessCenter",
            colorHex = "#F43F5E",
            isActive = false,
            isBuiltIn = true,
            priority = 7,
            expirationMinutes = 60,
            dndEnabled = false,
            soundMode = "VIBRATE",
            brightnessLevel = 80,
            mediaVolume = 80,
            ringVolume = 30
        ),
        ModeEntity(
            id = "mode_relax",
            name = "Relax Mode",
            nameFa = "حالت آرامش",
            description = "Warm comfort display settings, gentle volume levels, and quiet notifications.",
            iconName = "SelfImprovement",
            colorHex = "#A855F7",
            isActive = false,
            isBuiltIn = true,
            priority = 5,
            expirationMinutes = 60,
            dndEnabled = true,
            soundMode = "VIBRATE",
            brightnessLevel = 35,
            mediaVolume = 40,
            ringVolume = 20
        ),
        ModeEntity(
            id = "mode_gaming",
            name = "Gaming Mode",
            nameFa = "حالت بازی (HyperBoost)",
            description = "Block incoming banner interruptions, lock brightness at 85%, and optimize audio output.",
            iconName = "SportsEsports",
            colorHex = "#EC4899",
            isActive = false,
            isBuiltIn = true,
            priority = 9,
            expirationMinutes = 120,
            dndEnabled = true,
            soundMode = "VIBRATE",
            brightnessLevel = 85,
            mediaVolume = 70,
            ringVolume = 0
        ),
        ModeEntity(
            id = "mode_cinema",
            name = "Cinema Mode",
            nameFa = "حالت سینما",
            description = "Zero ringtone/vibration interruptions and ultra-low 15% screen brightness in dark theaters.",
            iconName = "Movie",
            colorHex = "#8B5CF6",
            isActive = false,
            isBuiltIn = true,
            priority = 9,
            expirationMinutes = 150,
            dndEnabled = true,
            soundMode = "SILENT",
            brightnessLevel = 15,
            mediaVolume = 0,
            ringVolume = 0
        ),
        ModeEntity(
            id = "mode_meeting",
            name = "Meeting Mode",
            nameFa = "حالت جلسه",
            description = "Strict silent profile for executive meetings and conference calls.",
            iconName = "Groups",
            colorHex = "#0EA5E9",
            isActive = false,
            isBuiltIn = true,
            priority = 9,
            expirationMinutes = 60,
            dndEnabled = true,
            soundMode = "SILENT",
            brightnessLevel = 45,
            mediaVolume = 0,
            ringVolume = 0
        ),
        ModeEntity(
            id = "mode_reading",
            name = "Reading Mode",
            nameFa = "حالت کتاب‌خوانی",
            description = "Extended screen timeout, soft 45% brightness, and distraction-free environment.",
            iconName = "MenuBook",
            colorHex = "#14B8A6",
            isActive = false,
            isBuiltIn = true,
            priority = 6,
            expirationMinutes = 90,
            dndEnabled = true,
            soundMode = "SILENT",
            brightnessLevel = 45,
            mediaVolume = 10,
            ringVolume = 0
        ),
        ModeEntity(
            id = "mode_travel",
            name = "Travel Mode",
            nameFa = "حالت سفر",
            description = "Conserve battery while keeping navigation and essential alerts accessible.",
            iconName = "FlightTakeoff",
            colorHex = "#3B82F6",
            isActive = false,
            isBuiltIn = true,
            priority = 7,
            expirationMinutes = 360,
            dndEnabled = false,
            soundMode = "NORMAL",
            brightnessLevel = 55,
            mediaVolume = 50,
            ringVolume = 85
        ),
        ModeEntity(
            id = "mode_battery_saver",
            name = "Battery Saving Mode",
            nameFa = "حالت ذخیره باتری",
            description = "Aggressive power conservation for Xiaomi/HyperOS: reduce brightness to 20% & limit background load.",
            iconName = "BatterySaver",
            colorHex = "#22C55E",
            isActive = false,
            isBuiltIn = true,
            priority = 10,
            expirationMinutes = 0,
            dndEnabled = false,
            soundMode = "VIBRATE",
            brightnessLevel = 20,
            mediaVolume = 25,
            ringVolume = 50
        ),
        ModeEntity(
            id = "mode_custom_default",
            name = "Custom HyperProfile",
            nameFa = "حالت سفارشی من",
            description = "Fully customizable user operating mode with conflict priority and auto-restore.",
            iconName = "Tune",
            colorHex = "#38BDF8",
            isActive = false,
            isBuiltIn = false,
            priority = 6,
            expirationMinutes = 60,
            dndEnabled = false,
            soundMode = "NORMAL",
            brightnessLevel = 60,
            mediaVolume = 50,
            ringVolume = 60
        )
    )

    fun builtInRoutineGroups(): List<RoutineGroupEntity> = listOf(
        RoutineGroupEntity(
            id = "group_productivity",
            name = "Productivity",
            nameFa = "بهره‌وری و کار",
            description = "Focus timers, office arrival, study routines, and executive meeting flows",
            iconName = "Work",
            colorHex = "#38BDF8",
            isBuiltIn = true,
            displayOrder = 1
        ),
        RoutineGroupEntity(
            id = "group_smart_home",
            name = "Smart Home",
            nameFa = "خانه هوشمند",
            description = "Home Wi-Fi arrival, ambient lighting, comfort profiles, and scheduled home actions",
            iconName = "Home",
            colorHex = "#10B981",
            isBuiltIn = true,
            displayOrder = 2
        ),
        RoutineGroupEntity(
            id = "group_social",
            name = "Social",
            nameFa = "اجتماعی و پیام‌رسان",
            description = "Social media focus guards, messaging alerts, TTS announcements, and audio sharing",
            iconName = "Groups",
            colorHex = "#EC4899",
            isBuiltIn = true,
            displayOrder = 3
        ),
        RoutineGroupEntity(
            id = "group_battery",
            name = "Battery & Power",
            nameFa = "باتری و شارژ",
            description = "Smart 80% charge limiters, thermal protection, and low-battery shields",
            iconName = "Bolt",
            colorHex = "#F59E0B",
            isBuiltIn = true,
            displayOrder = 4
        ),
        RoutineGroupEntity(
            id = "group_connectivity",
            name = "Connectivity",
            nameFa = "اتصالات شبکه",
            description = "Special date/time Wi-Fi & Cellular switches, Bluetooth, and SIM rules",
            iconName = "Wifi",
            colorHex = "#A855F7",
            isBuiltIn = true,
            displayOrder = 5
        ),
        RoutineGroupEntity(
            id = "group_lifestyle",
            name = "Sleep & Lifestyle",
            nameFa = "خواب و سبک زندگی",
            description = "Bedtime automation, driving safety, gaming boost, and headphone flows",
            iconName = "Bedtime",
            colorHex = "#6366F1",
            isBuiltIn = true,
            displayOrder = 6
        )
    )

    fun discoverTemplates(): List<RoutineTemplate> = listOf(
        RoutineTemplate(
            id = "tpl_battery_saver",
            titleEn = "Battery Saver",
            titleFa = "حالت ذخیره باتری (Battery Saver)",
            subtitleEn = "IF Battery < 20% AND Not Charging → Activate Battery Saving Mode, Brightness 20%, Media 20% & Alert",
            subtitleFa = "اگر باتری زیر ۲۰٪ و در حال شارژ نباشد ← فعال‌سازی ذخیره باتری، روشنایی ۲۰٪ و اعلان",
            categoryTag = "Battery & Power",
            iconName = "BatterySaver",
            colorHex = "#22C55E",
            routine = RoutineEntity(
                id = "routine_battery_shield",
                name = "Battery Saver (< 20%)",
                description = "IF Battery below 20% AND Device is not charging THEN enable battery-saving profile, reduce brightness to 20%, set media volume to 20%, and notify.",
                iconName = "BatterySaver",
                colorHex = "#22C55E",
                enabled = true,
                isFavorite = true,
                triggerOperator = "AND",
                triggers = listOf(
                    TriggerSpec("tr_bat_1", "BATTERY_BELOW", "Battery drops below 20%", "BATTERY_POWER", mapOf("threshold" to "20")),
                    TriggerSpec("tr_bat_2", "CHARGING_STOPS", "Device is not charging", "BATTERY_POWER", mapOf("charging" to "false"))
                ),
                conditionGroups = listOf(
                    ConditionGroup(
                        id = "cg_bat_1",
                        operator = "AND",
                        rules = listOf(
                            ConditionRule("cr_bat_1", "Battery Level", "LESS_THAN", "20")
                        )
                    )
                ),
                actions = listOf(
                    ActionSpec("ac_bat_1", "ADV_ACTIVATE_MODE", "Activate Battery Saving Mode", "ADVANCED", mapOf("modeId" to "mode_battery_saver", "modeName" to "Battery Saving Mode"), order = 0),
                    ActionSpec("ac_bat_2", "DISPLAY_BRIGHTNESS", "Reduce Brightness to 20%", "DISPLAY", mapOf("level" to "20"), order = 1),
                    ActionSpec("ac_bat_3", "SOUND_MEDIA_VOLUME", "Set Media Volume to 20%", "SOUND_VIBRATION", mapOf("level" to "20"), order = 2),
                    ActionSpec("ac_bat_4", "NOTIF_SHOW_CUSTOM", "Display Battery Warning Notification", "NOTIFICATIONS", mapOf("title" to "HyperRoutines Power Guard", "message" to "Battery < 20%: Power saving profile activated."), order = 3)
                ),
                groupId = "group_battery",
                groupName = "Battery & Power",
                tags = listOf("Battery", "Productivity", "Battery Saver"),
                priority = 10
            )
        ),
        RoutineTemplate(
            id = "tpl_sleep",
            titleEn = "Sleep Mode",
            titleFa = "حالت خواب شبانه (Sleep Mode)",
            subtitleEn = "Daily at 23:00 → Enable DND, Brightness 10%, Dark Mode, Media 0% & Activate Sleep Mode",
            subtitleFa = "هر شب ساعت ۲۳:۰۰ ← فعال‌سازی مزاحم نشوید، روشنایی ۱۰٪، صدای رسانه ۰٪ و حالت خواب",
            categoryTag = "Sleep & Lifestyle",
            iconName = "Bedtime",
            colorHex = "#6366F1",
            routine = RoutineEntity(
                id = "routine_sleep_auto",
                name = "Sleep Mode",
                description = "Daily recurring schedule at 23:00: Enable DND, dim screen to 10%, mute media, and activate Sleep Mode.",
                iconName = "Bedtime",
                colorHex = "#6366F1",
                enabled = true,
                isFavorite = true,
                triggerOperator = "AND",
                triggers = listOf(
                    TriggerSpec(
                        "tr_sleep_1",
                        "TIME_RECURRING_SCHEDULE",
                        "Daily at 23:00",
                        "TIME_DATE",
                        mapOf(
                            "recurrenceType" to "DAILY",
                            "time" to "23:00",
                            "daysOfWeek" to "Mon,Tue,Wed,Thu,Fri,Sat,Sun"
                        )
                    )
                ),
                conditionGroups = listOf(
                    ConditionGroup(
                        id = "cg_sleep_1",
                        operator = "AND",
                        rules = listOf(
                            ConditionRule("cr_1", "Mode: Driving Mode", "IS_INACTIVE", "true")
                        )
                    )
                ),
                actions = listOf(
                    ActionSpec("ac_sleep_1", "SOUND_DND_ENABLE", "Enable Do Not Disturb", "SOUND_VIBRATION", order = 0),
                    ActionSpec("ac_sleep_2", "DISPLAY_BRIGHTNESS", "Set Screen Brightness to 10%", "DISPLAY", mapOf("level" to "10"), order = 1),
                    ActionSpec("ac_sleep_3", "DISPLAY_DARK_MODE", "Enable Dark Mode", "DISPLAY", mapOf("enabled" to "true"), order = 2),
                    ActionSpec("ac_sleep_4", "SOUND_MEDIA_VOLUME", "Set Media Volume to 0%", "SOUND_VIBRATION", mapOf("level" to "0"), order = 3),
                    ActionSpec("ac_sleep_5", "ADV_ACTIVATE_MODE", "Activate Sleep Mode", "ADVANCED", mapOf("modeId" to "mode_sleep", "modeName" to "Sleep Mode"), order = 4)
                ),
                groupId = "group_smart_home",
                groupName = "Smart Home",
                tags = listOf("Smart Home", "Sleep", "Home", "Sleep Mode"),
                priority = 9
            )
        ),
        RoutineTemplate(
            id = "tpl_study",
            titleEn = "Focus Mode",
            titleFa = "حالت تمرکز عمیق (Focus Mode)",
            subtitleEn = "Weekly (Mon–Fri at 09:00) or Study App Opens → Enable Priority DND, Brightness 65%, Study/Focus Mode",
            subtitleFa = "هفتگی (دوشنبه تا جمعه ۰۹:۰۰) یا باز شدن برنامه مطالعه ← حذف مزاحمت، روشنایی ۶۵٪ و حالت تمرکز",
            categoryTag = "Productivity",
            iconName = "School",
            colorHex = "#10B981",
            routine = RoutineEntity(
                id = "routine_study_focus",
                name = "Focus Mode",
                description = "Weekly recurring schedule (Mon–Fri at 09:00) or when opening a study/work app: Enable DND, set brightness to 65%, set media volume to 20%, and activate Focus/Study Mode.",
                iconName = "School",
                colorHex = "#10B981",
                enabled = true,
                isFavorite = true,
                triggerOperator = "OR",
                triggers = listOf(
                    TriggerSpec(
                        "tr_focus_sched_1",
                        "TIME_RECURRING_SCHEDULE",
                        "Weekly (Mon,Tue,Wed,Thu,Fri) at 09:00",
                        "TIME_DATE",
                        mapOf(
                            "recurrenceType" to "WEEKLY",
                            "time" to "09:00",
                            "daysOfWeek" to "Mon,Tue,Wed,Thu,Fri"
                        )
                    ),
                    TriggerSpec("tr_study_1", "APP_OPENED", "App Opened: Google Docs / Notes", "APPLICATIONS", mapOf("packageName" to "com.google.android.apps.docs", "appName" to "Docs / Study App"))
                ),
                conditionGroups = emptyList(),
                actions = listOf(
                    ActionSpec("ac_study_1", "SOUND_DND_ENABLE", "Enable Do Not Disturb", "SOUND_VIBRATION", order = 0),
                    ActionSpec("ac_study_2", "DISPLAY_BRIGHTNESS", "Set Brightness to 65%", "DISPLAY", mapOf("level" to "65"), order = 1),
                    ActionSpec("ac_study_3", "SOUND_MEDIA_VOLUME", "Set Media Volume to 20%", "SOUND_VIBRATION", mapOf("level" to "20"), order = 2),
                    ActionSpec("ac_study_4", "ADV_ACTIVATE_MODE", "Activate Study Mode", "ADVANCED", mapOf("modeId" to "mode_study", "modeName" to "Study Mode"), order = 3)
                ),
                groupId = "group_productivity",
                groupName = "Productivity",
                tags = listOf("Productivity", "Study", "Work", "Focus Mode"),
                priority = 8
            )
        ),
        RoutineTemplate(
            id = "tpl_scheduled_restart",
            titleEn = "Scheduled System Restart",
            titleFa = "ری‌استارت زمان‌بندی‌شده سیستم",
            subtitleEn = "Weekly (Sun,Wed at 04:00) & Battery > 25% → 30s Countdown & Automated System Reboot",
            subtitleFa = "هفتگی (یکشنبه و چهارشنبه ساعت ۰۴:۰۰ بامداد) ← شمارش معکوس ۳۰ ثانیه‌ای و ری‌استارت خودکار",
            categoryTag = "Device & System",
            iconName = "Bolt",
            colorHex = "#00F0FF",
            routine = RoutineEntity(
                id = "routine_scheduled_restart",
                name = "Scheduled System Restart (04:00)",
                description = "Automatically reboots or refreshes the system at 04:00 AM on scheduled days when battery > 25% to clear memory and maintain peak fluency.",
                iconName = "Bolt",
                colorHex = "#00F0FF",
                enabled = true,
                isFavorite = true,
                triggerOperator = "AND",
                triggers = listOf(
                    TriggerSpec(
                        "tr_restart_sched_1",
                        "TIME_RECURRING_SCHEDULE",
                        "Weekly (Sun,Wed) at 04:00",
                        "TIME_DATE",
                        mapOf(
                            "recurrenceType" to "WEEKLY",
                            "time" to "04:00",
                            "daysOfWeek" to "Sun,Wed"
                        )
                    )
                ),
                conditionGroups = listOf(
                    ConditionGroup(
                        id = "cg_restart_safe",
                        operator = "AND",
                        rules = listOf(
                            ConditionRule("cr_restart_bat", "Battery Level", "GREATER_THAN", "25")
                        )
                    )
                ),
                actions = listOf(
                    ActionSpec(
                        "ac_restart_sys_1",
                        "SYS_SCHEDULED_RESTART",
                        "Execute Scheduled System Restart (FULL_REBOOT)",
                        "DEVICE_SYSTEM",
                        mapOf(
                            "restartMode" to "FULL_REBOOT",
                            "countdownSec" to "30",
                            "requireIdleAndScreenOff" to "true"
                        ),
                        order = 0
                    ),
                    ActionSpec(
                        "ac_restart_notif_2",
                        "NOTIF_SHOW_CUSTOM",
                        "Pre-Reboot Countdown Notification",
                        "NOTIFICATIONS",
                        mapOf(
                            "title" to "Scheduled System Restart",
                            "message" to "Scheduled maintenance reboot armed for 04:00 (30s countdown)."
                        ),
                        order = 1
                    )
                ),
                groupId = "group_productivity",
                groupName = "Productivity",
                tags = listOf("Productivity", "Battery", "Smart Home"),
                priority = 9
            )
        ),
        RoutineTemplate(
            id = "tpl_scheduled_wifi_cellular",
            titleEn = "Calendar-Day Wi-Fi & Cellular Switch",
            titleFa = "زمان‌بندی تقویمی وای‌فای و اینترنت سیم‌کارت",
            subtitleEn = "On Specific Calendar Days (2026-11-15, 2026-12-01 at 08:00) → Turn Wi-Fi ON & Cellular Data OFF",
            subtitleFa = "در روزهای مشخص تقویم ← روشن/خاموش کردن وای‌فای و دیتای موبایل",
            categoryTag = "Connectivity & Schedule",
            iconName = "Wifi",
            colorHex = "#38BDF8",
            routine = RoutineEntity(
                id = "routine_scheduled_wifi_data",
                name = "Scheduled Wi-Fi & Mobile Data",
                description = "On specific calendar dates and exact clock time: Turn Wi-Fi ON or OFF and switch Cellular Mobile Data ON or OFF.",
                iconName = "Wifi",
                colorHex = "#38BDF8",
                enabled = true,
                triggerOperator = "AND",
                triggers = listOf(
                    TriggerSpec(
                        "tr_dt_wifi_1",
                        "TIME_RECURRING_SCHEDULE",
                        "Calendar Days (2026-11-15, 2026-12-01) at 08:00",
                        "TIME_DATE",
                        mapOf(
                            "recurrenceType" to "CALENDAR_DAYS",
                            "date" to "2026-11-15",
                            "calendarDates" to "2026-11-15,2026-12-01",
                            "time" to "08:00",
                            "repeat" to "ONCE"
                        )
                    )
                ),
                conditionGroups = emptyList(),
                actions = listOf(
                    ActionSpec(
                        "ac_wifi_set_1",
                        "CONN_WIFI_SET",
                        "Turn Wi-Fi ON",
                        "CONNECTIVITY",
                        mapOf("enabled" to "true", "ssid" to "ANY"),
                        order = 0
                    ),
                    ActionSpec(
                        "ac_cell_set_2",
                        "CONN_CELLULAR_DATA_SET",
                        "Turn Cellular Mobile Data OFF (SIM 1)",
                        "CONNECTIVITY",
                        mapOf("enabled" to "false", "simSlot" to "SIM 1"),
                        order = 1
                    ),
                    ActionSpec(
                        "ac_net_notif_3",
                        "NOTIF_SHOW_CUSTOM",
                        "Notify Scheduled Radio Switch",
                        "NOTIFICATIONS",
                        mapOf(
                            "title" to "Scheduled Connectivity Applied",
                            "message" to "Wi-Fi turned ON & Cellular Data set to OFF per calendar schedule."
                        ),
                        order = 2
                    )
                ),
                groupId = "group_smart_home",
                groupName = "Smart Home",
                tags = listOf("Smart Home", "Connectivity", "Home", "Work"),
                priority = 9
            )
        ),
        RoutineTemplate(
            id = "tpl_gaming",
            titleEn = "Gaming HyperBoost",
            titleFa = "تقویت‌کننده بازی (Gaming Boost)",
            subtitleEn = "When Game Launches → Gaming Mode, Brightness 85%, Media 75%, DND On",
            subtitleFa = "هنگام اجرای بازی ← حالت بازی، روشنایی ۸۵٪، صدای رسانه ۷۵٪ و حذف مزاحمت",
            categoryTag = "Gaming",
            iconName = "SportsEsports",
            colorHex = "#EC4899",
            routine = RoutineEntity(
                id = "routine_gaming_boost",
                name = "Gaming HyperBoost",
                description = "When opening a game: Activate Gaming Mode, lock brightness at 85%, set media volume to 75%, and enable Do Not Disturb.",
                iconName = "SportsEsports",
                colorHex = "#EC4899",
                enabled = false,
                triggerOperator = "OR",
                triggers = listOf(
                    TriggerSpec("tr_game_1", "APP_OPENED", "Selected Game Launched", "APPLICATIONS", mapOf("packageName" to "com.supercell.clashofclans", "appName" to "Selected Game"))
                ),
                conditionGroups = emptyList(),
                actions = listOf(
                    ActionSpec("ac_game_1", "ADV_ACTIVATE_MODE", "Activate Gaming Mode", "ADVANCED", mapOf("modeId" to "mode_gaming", "modeName" to "Gaming Mode"), order = 0),
                    ActionSpec("ac_game_2", "DISPLAY_BRIGHTNESS", "Set Brightness to 85%", "DISPLAY", mapOf("level" to "85"), order = 1),
                    ActionSpec("ac_game_3", "SOUND_MEDIA_VOLUME", "Set Media Volume to 75%", "SOUND_VIBRATION", mapOf("level" to "75"), order = 2),
                    ActionSpec("ac_game_4", "SOUND_DND_ENABLE", "Enable Do Not Disturb", "SOUND_VIBRATION", order = 3)
                ),
                groupId = "group_social",
                groupName = "Social",
                tags = listOf("Social", "Gaming", "Home"),
                priority = 8
            )
        ),
        RoutineTemplate(
            id = "tpl_charging",
            titleEn = "Smart Battery Charge Limit (80% Guard)",
            titleFa = "محدودکننده هوشمند شارژ باتری (محافظت ۸۰٪)",
            subtitleEn = "When Charging & Battery ≥ 80% → Enforce 80% Charge Limit, Thermal Guard (40°C) & Alert",
            subtitleFa = "هنگام شارژ و رسیدن به ۸۰٪ ← اعمال سقف شارژ ۸۰٪، محافظت دمایی ۴۰ درجه و هشدار",
            categoryTag = "Battery & Power",
            iconName = "Bolt",
            colorHex = "#F59E0B",
            routine = RoutineEntity(
                id = "routine_smart_charging",
                name = "Smart Battery Charge Limit (80%)",
                description = "When charging starts or battery reaches 80%: Set max charge limit to 80%, resume at 75%, thermal threshold 40°C, and notify.",
                iconName = "Bolt",
                colorHex = "#F59E0B",
                enabled = true,
                triggerOperator = "OR",
                triggers = listOf(
                    TriggerSpec("tr_chg_1", "CHARGING_STARTS", "Charger Connected", "BATTERY_POWER", mapOf("source" to "AC/USB/Wireless")),
                    TriggerSpec("tr_chg_2", "BATTERY_ABOVE", "Battery Rises Above 80%", "BATTERY_POWER", mapOf("threshold" to "80"))
                ),
                conditionGroups = listOf(
                    ConditionGroup(
                        id = "cg_chg_limit",
                        operator = "AND",
                        rules = listOf(
                            ConditionRule("cr_chg_1", "Battery Level", "LESS_THAN", "100")
                        )
                    )
                ),
                actions = listOf(
                    ActionSpec(
                        "ac_chg_limit",
                        "POWER_CHARGE_LIMIT",
                        "Set Battery Charge Limit Protection (80%)",
                        "BATTERY_POWER",
                        mapOf("maxChargePercent" to "80", "resumeChargePercent" to "75", "maxTempC" to "40"),
                        order = 0
                    ),
                    ActionSpec("ac_chg_1", "SYS_READ_BATTERY", "Read Battery Level & Temperature", "DEVICE_SYSTEM", order = 1),
                    ActionSpec("ac_chg_2", "NOTIF_SHOW_CUSTOM", "Show Charging Protection Notification", "NOTIFICATIONS", mapOf("title" to "HyperCharge 80% Limit Guard", "message" to "Battery charge limit set to 80% (Thermal cap: 40°C) to extend battery lifespan."), order = 2)
                ),
                groupId = "group_battery",
                groupName = "Battery & Power",
                tags = listOf("Battery", "Smart Home", "Home"),
                priority = 8
            )
        ),
        RoutineTemplate(
            id = "tpl_home_arrive",
            titleEn = "Arrive Home Comfort",
            titleFa = "ورود به خانه",
            subtitleEn = "When Entering Home Geofence → Wi-Fi Panel, Normal Sound Profile, Disable Work DND",
            subtitleFa = "هنگام ورود به محدوده خانه ← پنل وای‌فای، صدای معمولی و غیرفعال‌سازی DND کاری",
            categoryTag = "Smart Home",
            iconName = "Home",
            colorHex = "#38BDF8",
            routine = RoutineEntity(
                id = "routine_arrive_home",
                name = "Arrive Home Comfort",
                description = "When arriving home: Prompt Wi-Fi connection, restore normal ringer volume, and disable Do Not Disturb.",
                iconName = "Home",
                colorHex = "#38BDF8",
                enabled = false,
                triggerOperator = "OR",
                triggers = listOf(
                    TriggerSpec("tr_home_1", "LOCATION_ARRIVE_HOME", "Arrive at Home (150m Geofence)", "LOCATION", mapOf("location" to "Home"))
                ),
                conditionGroups = emptyList(),
                actions = listOf(
                    ActionSpec("ac_home_1", "SOUND_DND_DISABLE", "Disable Do Not Disturb", "SOUND_VIBRATION", order = 0),
                    ActionSpec("ac_home_2", "SOUND_MODE_NORMAL", "Set Sound Mode to Normal", "SOUND_VIBRATION", order = 1),
                    ActionSpec("ac_home_3", "SOUND_RING_VOLUME", "Set Ringtone Volume to 75%", "SOUND_VIBRATION", mapOf("level" to "75"), order = 2)
                ),
                groupId = "group_smart_home",
                groupName = "Smart Home",
                tags = listOf("Smart Home", "Home", "Connectivity"),
                priority = 7
            )
        ),
        RoutineTemplate(
            id = "tpl_leaving_home",
            titleEn = "Leaving Home Commute",
            titleFa = "خروج از خانه و عزیمت",
            subtitleEn = "When Leaving Home → Display Key/Wallet Reminder, Adjust Sound & Launch Navigation",
            subtitleFa = "هنگام خروج از خانه ← یادآور کلید و کیف پول، تنظیم صدا و باز کردن مسیریاب",
            categoryTag = "Location",
            iconName = "DirectionsWalk",
            colorHex = "#14B8A6",
            routine = RoutineEntity(
                id = "routine_leave_home",
                name = "Leaving Home Commute",
                description = "When leaving home location: Display a reminder notification, adjust outdoor sound profile, and launch Maps.",
                iconName = "DirectionsWalk",
                colorHex = "#14B8A6",
                enabled = false,
                triggerOperator = "AND",
                triggers = listOf(
                    TriggerSpec("tr_leave_1", "LOCATION_LEAVE_HOME", "Leave Home Geofence", "LOCATION", mapOf("location" to "Home"))
                ),
                conditionGroups = emptyList(),
                actions = listOf(
                    ActionSpec("ac_leave_1", "NOTIF_SHOW_CUSTOM", "Display Checklist Reminder", "NOTIFICATIONS", mapOf("title" to "Leaving Home", "message" to "Remember keys, wallet, and earbuds!"), order = 0),
                    ActionSpec("ac_leave_2", "SOUND_RING_VOLUME", "Set Outdoor Ringtone Volume to 90%", "SOUND_VIBRATION", mapOf("level" to "90"), order = 1),
                    ActionSpec("ac_leave_3", "APP_OPEN_URL", "Launch Navigation Maps", "APPLICATIONS", mapOf("url" to "geo:0,0?q=Work"), order = 2)
                ),
                tags = listOf("Home", "Work"),
                priority = 7
            )
        ),
        RoutineTemplate(
            id = "tpl_driving",
            titleEn = "Driving & Car Bluetooth",
            titleFa = "خودکارسازی رانندگی و بلوتوث خودرو",
            subtitleEn = "When Driving or Car BT Connects → Driving Mode, DND, Navigation & Music",
            subtitleFa = "هنگام تشخیص رانندگی یا اتصال بلوتوث خودرو ← حالت رانندگی، مسیریاب و موسیقی",
            categoryTag = "Driving & Mobility",
            iconName = "DirectionsCar",
            colorHex = "#F59E0B",
            routine = RoutineEntity(
                id = "routine_driving_auto",
                name = "Driving & Car Bluetooth",
                description = "When driving is detected or car Bluetooth connects: Activate Driving Mode, enable DND, and launch navigation.",
                iconName = "DirectionsCar",
                colorHex = "#F59E0B",
                enabled = false,
                triggerOperator = "OR",
                triggers = listOf(
                    TriggerSpec("tr_drv_1", "ACTIVITY_DRIVING", "Driving Activity Detected", "PHYSICAL_ACTIVITY", emptyMap()),
                    TriggerSpec("tr_drv_2", "BT_DEVICE_CONNECTED", "Connected to Car Bluetooth", "CONNECTIVITY", mapOf("deviceName" to "Car Audio"))
                ),
                conditionGroups = emptyList(),
                actions = listOf(
                    ActionSpec("ac_drv_1", "ADV_ACTIVATE_MODE", "Activate Driving Mode", "ADVANCED", mapOf("modeId" to "mode_driving", "modeName" to "Driving Mode"), order = 0),
                    ActionSpec("ac_drv_2", "SOUND_DND_ENABLE", "Enable Do Not Disturb", "SOUND_VIBRATION", order = 1),
                    ActionSpec("ac_drv_3", "TTS_SPEAK_TEXT", "Announce Driving Mode via TTS", "TEXT_ASSISTANT", mapOf("text" to "Driving Mode activated. Safe travels."), order = 2)
                ),
                tags = listOf("Driving", "Connectivity"),
                priority = 9
            )
        ),
        RoutineTemplate(
            id = "tpl_work_arrive",
            titleEn = "Work Office Arrival",
            titleFa = "حضور در محل کار",
            subtitleEn = "When Arriving at Work → Activate Work Mode, Set Vibrate & Priority DND",
            subtitleFa = "هنگام رسیدن به محل کار ← فعال‌سازی حالت کار، لرزش و مزاحم نشوید",
            categoryTag = "Productivity",
            iconName = "Work",
            colorHex = "#0284C7",
            routine = RoutineEntity(
                id = "routine_work_arrive",
                name = "Work Office Arrival",
                description = "When arriving at work: Activate Work Mode, switch ringer to Vibrate, and enable priority DND.",
                iconName = "Work",
                colorHex = "#0284C7",
                enabled = false,
                triggerOperator = "AND",
                triggers = listOf(
                    TriggerSpec("tr_wrk_1", "LOCATION_ARRIVE_WORK", "Arrive at Work Geofence", "LOCATION", mapOf("location" to "Work"))
                ),
                conditionGroups = emptyList(),
                actions = listOf(
                    ActionSpec("ac_wrk_1", "ADV_ACTIVATE_MODE", "Activate Work Mode", "ADVANCED", mapOf("modeId" to "mode_work", "modeName" to "Work Mode"), order = 0),
                    ActionSpec("ac_wrk_2", "SOUND_MODE_VIBRATE", "Set Sound Mode to Vibrate", "SOUND_VIBRATION", order = 1),
                    ActionSpec("ac_wrk_3", "SOUND_DND_ENABLE", "Enable Priority DND", "SOUND_VIBRATION", order = 2)
                ),
                tags = listOf("Work"),
                priority = 8
            )
        ),
        RoutineTemplate(
            id = "tpl_meeting",
            titleEn = "Executive Meeting Silence",
            titleFa = "سکوت خودکار جلسات",
            subtitleEn = "At Scheduled Meeting → Activate Meeting Mode, Enable DND & Dim Brightness to 40%",
            subtitleFa = "در زمان جلسه ← فعال‌سازی حالت جلسه، بی‌صدا کردن و کاهش روشنایی به ۴۰٪",
            categoryTag = "Productivity",
            iconName = "Groups",
            colorHex = "#0EA5E9",
            routine = RoutineEntity(
                id = "routine_meeting_silence",
                name = "Executive Meeting Silence",
                description = "At a scheduled meeting: Activate Meeting Mode, enable strict DND, and reduce brightness to 40%.",
                iconName = "Groups",
                colorHex = "#0EA5E9",
                enabled = false,
                triggerOperator = "AND",
                triggers = listOf(
                    TriggerSpec("tr_mtg_1", "TIME_SPECIFIC", "Weekdays at 10:00 AM", "TIME_DATE", mapOf("time" to "10:00", "days" to "Mon,Tue,Wed,Thu,Fri"))
                ),
                conditionGroups = emptyList(),
                actions = listOf(
                    ActionSpec("ac_mtg_1", "ADV_ACTIVATE_MODE", "Activate Meeting Mode", "ADVANCED", mapOf("modeId" to "mode_meeting", "modeName" to "Meeting Mode"), order = 0),
                    ActionSpec("ac_mtg_2", "SOUND_DND_ENABLE", "Enable Do Not Disturb", "SOUND_VIBRATION", order = 1),
                    ActionSpec("ac_mtg_3", "DISPLAY_BRIGHTNESS", "Reduce Brightness to 40%", "DISPLAY", mapOf("level" to "40"), order = 2)
                ),
                groupId = "group_productivity",
                groupName = "Productivity",
                tags = listOf("Productivity", "Work"),
                priority = 8
            )
        ),
        RoutineTemplate(
            id = "tpl_headphones",
            titleEn = "Headphones Music & Social Audio",
            titleFa = "پخش موسیقی با اتصال هدفون",
            subtitleEn = "When Wired/BT Headphones Connect → Set Safe Volume 55% & Open Music Player",
            subtitleFa = "هنگام اتصال هدفون ← تنظیم صدای امن ۵۵٪ و باز کردن پخش‌کننده موسیقی",
            categoryTag = "Social",
            iconName = "Headphones",
            colorHex = "#A855F7",
            routine = RoutineEntity(
                id = "routine_headphones_connect",
                name = "Headphones Music Launcher",
                description = "When headphones connect: Set media volume to a comfortable 55% and launch your music player.",
                iconName = "Headphones",
                colorHex = "#A855F7",
                enabled = true,
                triggerOperator = "OR",
                triggers = listOf(
                    TriggerSpec("tr_hp_1", "DEVICE_HEADPHONES_CONNECTED", "Headphones Connected", "DEVICE_EVENTS", emptyMap())
                ),
                conditionGroups = emptyList(),
                actions = listOf(
                    ActionSpec("ac_hp_1", "SOUND_MEDIA_VOLUME", "Set Media Volume to 55%", "SOUND_VIBRATION", mapOf("level" to "55"), order = 0),
                    ActionSpec("ac_hp_2", "MEDIA_OPEN_PLAYER", "Open Music Application", "MEDIA", emptyMap(), order = 1)
                ),
                groupId = "group_social",
                groupName = "Social",
                tags = listOf("Social", "Media", "Home"),
                priority = 6
            )
        ),
        RoutineTemplate(
            id = "tpl_bt_disconnect",
            titleEn = "Bluetooth Disconnect Audio Restore",
            titleFa = "بازگردانی صدا پس از قطع بلوتوث",
            subtitleEn = "When Disconnecting from Bluetooth → Pause Media & Restore Standard Audio Profile",
            subtitleFa = "هنگام قطع اتصال بلوتوث ← توقف رسانه و بازگردانی پروفایل صوتی استاندارد",
            categoryTag = "Media & Audio",
            iconName = "BluetoothDisabled",
            colorHex = "#64748B",
            routine = RoutineEntity(
                id = "routine_bt_disconnect",
                name = "Bluetooth Disconnect Audio Restore",
                description = "When disconnecting from a Bluetooth audio device: Pause active media playback and restore media volume to 25%.",
                iconName = "BluetoothDisabled",
                colorHex = "#64748B",
                enabled = true,
                triggerOperator = "AND",
                triggers = listOf(
                    TriggerSpec("tr_btd_1", "BT_DEVICE_DISCONNECTED", "Disconnected from Bluetooth Device", "CONNECTIVITY", emptyMap())
                ),
                conditionGroups = emptyList(),
                actions = listOf(
                    ActionSpec("ac_btd_1", "MEDIA_PLAY_PAUSE", "Pause Active Media", "MEDIA", emptyMap(), order = 0),
                    ActionSpec("ac_btd_2", "SOUND_MEDIA_VOLUME", "Restore Media Volume to 25%", "SOUND_VIBRATION", mapOf("level" to "25"), order = 1)
                ),
                groupId = "group_connectivity",
                groupName = "Connectivity",
                tags = listOf("Connectivity", "Media"),
                priority = 6
            )
        )
    )
}
