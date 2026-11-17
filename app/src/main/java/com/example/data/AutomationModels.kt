package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

enum class SupportState(val labelEn: String, val labelFa: String) {
    FULLY_SUPPORTED("Fully Supported", "پشتیبانی کامل"),
    REQUIRES_PERMISSION("Requires Permission", "نیازمند دسترسی"),
    REQUIRES_SHIZUKU("Requires Shizuku / ADB", "نیازمند Shizuku / ADB"),
    REQUIRES_ROOT("Requires Root", "نیازمند دسترسی روت"),
    NOT_SUPPORTED("Settings Panel Fallback", "پنل تنظیمات سیستم")
}

enum class CapabilityLevel(val level: Int, val titleEn: String, val titleFa: String) {
    LEVEL_1_STANDARD(1, "Level 1 – Standard Android", "سطح ۱ – اندروید استاندارد"),
    LEVEL_2_ENHANCED(2, "Level 2 – Enhanced Access", "سطح ۲ – دسترسی پیشرفته"),
    LEVEL_3_ADVANCED(3, "Level 3 – Shizuku / Privileged", "سطح ۳ – Shizuku / سطح سیستم")
}

enum class TriggerCategory(val titleEn: String, val titleFa: String) {
    TIME_DATE("Time & Date", "زمان و تاریخ"),
    LOCATION("Location & Geofence", "مکان و محدوده جغرافیایی"),
    APPLICATIONS("Applications", "برنامه‌ها"),
    CONNECTIVITY("Connectivity", "اتصالات شبکه"),
    BATTERY_POWER("Battery & Power", "باتری و انرژی"),
    DEVICE_EVENTS("Device Events", "رویدادهای دستگاه"),
    SOUND_NOTIFICATION("Sound & Notifications", "صدا و اعلان‌ها"),
    PHYSICAL_ACTIVITY("Physical Activity", "فعالیت بدنی"),
    MANUAL("Manual & Shortcuts", "اجرای دستی و میانبرها")
}

enum class ActionCategory(val titleEn: String, val titleFa: String) {
    CONNECTIVITY("Connectivity", "اتصالات"),
    SOUND_VIBRATION("Sound & Vibration", "صدا و لرزش"),
    DISPLAY("Display & Brightness", "صفحه‌نمایش و روشنایی"),
    BATTERY_POWER("Battery & Power", "باتری و نیرو"),
    APPLICATIONS("Applications", "برنامه‌ها"),
    NOTIFICATIONS("Notifications", "اعلان‌ها"),
    DEVICE_SYSTEM("Device & System", "دستگاه و سیستم"),
    TEXT_ASSISTANT("Text & Assistant (TTS)", "متن و دستیار صوتی"),
    MEDIA("Media Controls", "رسانه و موسیقی"),
    ADVANCED("Advanced Flow & Variables", "منطق پیشرفته و متغیرها")
}

enum class LogicalOperator(val symbol: String, val labelEn: String, val labelFa: String) {
    AND("AND", "All triggers/conditions match (AND)", "همه شرط‌ها برقرار باشند (AND)"),
    OR("OR", "Any trigger/condition matches (OR)", "حداقل یکی برقرار باشد (OR)"),
    NOT("NOT", "Invert condition (NOT)", "معکوس شرط (NOT)")
}

enum class ComparisonOperator(val symbol: String, val labelEn: String) {
    GREATER_THAN(">", "Greater than"),
    LESS_THAN("<", "Less than"),
    EQUAL_TO("==", "Equal to"),
    NOT_EQUAL_TO("!=", "Not equal to"),
    CONTAINS("CONTAINS", "Contains text"),
    DOES_NOT_CONTAIN("!CONTAINS", "Does not contain"),
    BETWEEN("BETWEEN", "Between range"),
    IS_ACTIVE("ACTIVE", "Is active"),
    IS_INACTIVE("INACTIVE", "Is inactive")
}

enum class ErrorPolicy(val labelEn: String) {
    CONTINUE("Continue next action"),
    STOP_ROUTINE("Stop routine on error"),
    ROLLBACK("Rollback previous state")
}

enum class ExecutionStatus(val labelEn: String, val labelFa: String) {
    RUNNING("Running", "در حال اجرا"),
    COMPLETED("Completed", "تکمیل شده"),
    FAILED("Failed", "ناموفق"),
    CANCELLED("Cancelled", "لغو شده"),
    WAITING("Waiting", "در انتظار"),
    SKIPPED("Skipped", "رد شده (شرط نامعتبر)")
}

@JsonClass(generateAdapter = true)
data class TriggerSpec(
    val id: String,
    val type: String,
    val title: String,
    val category: String,
    val configuration: Map<String, String> = emptyMap(),
    val enabled: Boolean = true
)

@JsonClass(generateAdapter = true)
data class ConditionRule(
    val id: String,
    val leftOperand: String,
    val comparison: String, // ComparisonOperator name
    val rightOperand: String,
    val negate: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ConditionGroup(
    val id: String,
    val operator: String = "AND", // AND, OR, NOT
    val rules: List<ConditionRule> = emptyList(),
    val elseActionIds: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ActionSpec(
    val id: String,
    val type: String,
    val title: String,
    val category: String,
    val configuration: Map<String, String> = emptyMap(),
    val order: Int = 0,
    val delayMs: Long = 0L,
    val errorPolicy: String = "CONTINUE",
    val isElseBranch: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ActionExecutionResult(
    val actionId: String,
    val actionTitle: String,
    val actionType: String,
    val success: Boolean,
    val supportState: String,
    val detailMessage: String,
    val durationMs: Long
)

val BuiltInRoutineTags = listOf(
    "Productivity",
    "Smart Home",
    "Social",
    "Work",
    "Home",
    "Battery",
    "Connectivity",
    "Sleep",
    "Study",
    "Driving",
    "Gaming",
    "Media"
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "routine_groups")
data class RoutineGroupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val nameFa: String = "",
    val description: String = "",
    val iconName: String = "Work",
    val colorHex: String = "#38BDF8",
    val isBuiltIn: Boolean = false,
    val displayOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val iconName: String,
    val colorHex: String,
    val enabled: Boolean,
    val triggerOperator: String = "AND",
    val triggers: List<TriggerSpec>,
    val conditionGroups: List<ConditionGroup>,
    val actions: List<ActionSpec>,
    val groupId: String = "group_productivity",
    val groupName: String = "Productivity",
    val tags: List<String> = listOf("Productivity"),
    val priority: Int = 5,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val lastExecutedAt: Long? = null,
    val executionCount: Int = 0
)

@Entity(tableName = "modes")
data class ModeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val nameFa: String,
    val description: String,
    val iconName: String,
    val colorHex: String,
    val isActive: Boolean = false,
    val isFavorite: Boolean = false,
    val isBuiltIn: Boolean = true,
    val priority: Int = 5,
    val expirationMinutes: Int = 0, // 0 = Until turned off
    val activatedAt: Long? = null,
    val dndEnabled: Boolean = false,
    val soundMode: String = "NORMAL", // NORMAL, VIBRATE, SILENT
    val brightnessLevel: Int = 65, // 0..100
    val mediaVolume: Int = 50, // 0..100
    val ringVolume: Int = 70, // 0..100
    val darkThemeEnabled: Boolean = true,
    val restrictedApps: List<String> = emptyList(),
    val activationConditions: List<TriggerSpec> = emptyList(),
    val deactivationConditions: List<TriggerSpec> = emptyList(),
    val actions: List<ActionSpec> = emptyList()
)

@Entity(tableName = "execution_logs")
data class ExecutionLogEntity(
    @PrimaryKey val id: String,
    val routineId: String,
    val routineName: String,
    val startedAt: Long,
    val completedAt: Long,
    val status: String, // ExecutionStatus.name
    val triggerSource: String,
    val actionResults: List<ActionExecutionResult>,
    val errorDetails: String? = null,
    val debugExplanation: String = ""
)

@Entity(tableName = "saved_variables")
data class VariableEntity(
    @PrimaryKey val key: String,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey val id: String,
    val label: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Float = 150f
)

class AutomationConverters {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val triggerListType = Types.newParameterizedType(List::class.java, TriggerSpec::class.java)
    private val conditionGroupListType = Types.newParameterizedType(List::class.java, ConditionGroup::class.java)
    private val actionListType = Types.newParameterizedType(List::class.java, ActionSpec::class.java)
    private val actionResultListType = Types.newParameterizedType(List::class.java, ActionExecutionResult::class.java)
    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)

    @TypeConverter
    fun fromTriggerList(list: List<TriggerSpec>?): String {
        return moshi.adapter<List<TriggerSpec>>(triggerListType).toJson(list ?: emptyList())
    }

    @TypeConverter
    fun toTriggerList(json: String?): List<TriggerSpec> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            moshi.adapter<List<TriggerSpec>>(triggerListType).fromJson(json) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    @TypeConverter
    fun fromConditionGroupList(list: List<ConditionGroup>?): String {
        return moshi.adapter<List<ConditionGroup>>(conditionGroupListType).toJson(list ?: emptyList())
    }

    @TypeConverter
    fun toConditionGroupList(json: String?): List<ConditionGroup> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            moshi.adapter<List<ConditionGroup>>(conditionGroupListType).fromJson(json) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    @TypeConverter
    fun fromActionList(list: List<ActionSpec>?): String {
        return moshi.adapter<List<ActionSpec>>(actionListType).toJson(list ?: emptyList())
    }

    @TypeConverter
    fun toActionList(json: String?): List<ActionSpec> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            moshi.adapter<List<ActionSpec>>(actionListType).fromJson(json) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    @TypeConverter
    fun fromActionResultList(list: List<ActionExecutionResult>?): String {
        return moshi.adapter<List<ActionExecutionResult>>(actionResultListType).toJson(list ?: emptyList())
    }

    @TypeConverter
    fun toActionResultList(json: String?): List<ActionExecutionResult> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            moshi.adapter<List<ActionExecutionResult>>(actionResultListType).fromJson(json) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    @TypeConverter
    fun fromStringList(list: List<String>?): String {
        return moshi.adapter<List<String>>(stringListType).toJson(list ?: emptyList())
    }

    @TypeConverter
    fun toStringList(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            moshi.adapter<List<String>>(stringListType).fromJson(json) ?: emptyList()
        }.getOrDefault(emptyList())
    }
}
