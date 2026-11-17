package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActionSpec
import com.example.data.AutomationRepository
import com.example.data.ConditionGroup
import com.example.data.ConditionRule
import com.example.data.ExecutionStatus
import com.example.data.HyperRoutinesDatabase
import com.example.data.RoutineEntity
import com.example.data.TriggerSpec
import com.example.engine.AutomationExecutionEngine
import com.example.engine.XiaomiCompatibilityHelper
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: HyperRoutinesDatabase
    private lateinit var engine: AutomationExecutionEngine
    private lateinit var repository: AutomationRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, HyperRoutinesDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        engine = AutomationExecutionEngine(context, db)
        repository = AutomationRepository(context, db, engine)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `verify app_name and initial catalog seed`() = runBlocking {
        val appName = context.getString(R.string.app_name)
        assertEquals("HyperRoutines", appName)

        repository.ensureInitialDataSeeded()
        val modes = db.modeDao().getAllModesOnce()
        val routines = db.routineDao().getAllRoutinesOnce()

        assertEquals(13, modes.size)
        assertTrue(routines.isNotEmpty())
    }

    @Test
    fun `verify IF-THEN condition evaluation and ELSE branch execution`() = runBlocking {
        val routine = RoutineEntity(
            id = "test_if_else",
            name = "Battery Threshold Test",
            description = "Tests IF and ELSE branch selection",
            iconName = "Bolt",
            colorHex = "#38BDF8",
            enabled = true,
            triggerOperator = "AND",
            triggers = listOf(
                TriggerSpec("t1", "BATTERY_BELOW", "Battery < 10%", "BATTERY_POWER", mapOf("threshold" to "10"))
            ),
            conditionGroups = listOf(
                ConditionGroup(
                    id = "cg1",
                    operator = "AND",
                    rules = listOf(
                        ConditionRule("r1", "Battery Level", "LESS_THAN", "5")
                    )
                )
            ),
            actions = listOf(
                ActionSpec(
                    id = "a_then",
                    type = "ADV_SAVE_VARIABLE",
                    title = "Set Branch THEN",
                    category = "ADVANCED",
                    configuration = mapOf("key" to "branch", "expression" to "THEN_EXECUTED"),
                    order = 0,
                    isElseBranch = false
                ),
                ActionSpec(
                    id = "a_else",
                    type = "ADV_SAVE_VARIABLE",
                    title = "Set Branch ELSE",
                    category = "ADVANCED",
                    configuration = mapOf("key" to "branch", "expression" to "ELSE_EXECUTED"),
                    order = 1,
                    isElseBranch = true
                )
            )
        )

        db.routineDao().upsertRoutine(routine)
        val log = engine.executeRoutine(routine, "UnitTestTrigger", ignoreConditions = false)
        assertEquals(ExecutionStatus.COMPLETED.name, log.status)
        val branchVar = db.variableDao().getVariable("branch")
        assertNotNull(branchVar)
        assertEquals("ELSE_EXECUTED", branchVar?.value)
    }

    @Test
    fun `verify mode activation priority conflict and restoration`() = runBlocking {
        repository.ensureInitialDataSeeded()
        val sleepMode = db.modeDao().getModeById("mode_sleep")!!
        val workMode = db.modeDao().getModeById("mode_work")!!

        val log1 = repository.toggleModeActive(sleepMode, true, "Test")
        assertEquals(ExecutionStatus.COMPLETED.name, log1.status)
        assertTrue(db.modeDao().getModeById("mode_sleep")!!.isActive)

        // Work mode has lower priority (8 < 10), conflict resolution note should mention Sleep Mode
        val log2 = repository.toggleModeActive(workMode, true, "Test")
        assertTrue(log2.debugExplanation.contains("Sleep Mode"))

        // Emergency stop should deactivate all modes and disable all routines
        repository.emergencyDisableAllAutomations()
        assertFalse(db.modeDao().getModeById("mode_sleep")!!.isActive)
        assertFalse(db.modeDao().getModeById("mode_work")!!.isActive)
    }

    @Test
    fun `verify JSON backup export and import roundtrip`() = runBlocking {
        repository.ensureInitialDataSeeded()
        val json = repository.exportBackupJson()
        assertTrue(json.contains("routine_sleep_auto"))
        assertTrue(repository.importBackupJson(json))

        val telemetry = XiaomiCompatibilityHelper.readLiveTelemetry(context)
        assertTrue(telemetry.batteryLevel in 0..100)
    }

    @Test
    fun `verify special date and time Wi-Fi and cellular data switch execution`() = runBlocking {
        val scheduledRoutine = RoutineEntity(
            id = "test_scheduled_wifi_cellular",
            name = "Special Date Wi-Fi & Cellular Switch",
            description = "Turns Wi-Fi ON and Cellular Data OFF on a special date and time",
            iconName = "Wifi",
            colorHex = "#38BDF8",
            enabled = true,
            triggerOperator = "AND",
            triggers = listOf(
                TriggerSpec(
                    id = "tr_dt_1",
                    type = "TIME_SPECIFIC_DATETIME",
                    title = "Special Date & Exact Time",
                    category = "TIME_SCHEDULE",
                    configuration = mapOf(
                        "date" to "2026-12-31",
                        "time" to "23:30",
                        "repeat" to "ONCE"
                    )
                )
            ),
            conditionGroups = emptyList(),
            actions = listOf(
                ActionSpec(
                    id = "ac_wifi_1",
                    type = "CONN_WIFI_SET",
                    title = "Turn Wi-Fi ON / OFF",
                    category = "CONNECTIVITY",
                    configuration = mapOf("enabled" to "true", "ssid" to "Home_5G"),
                    order = 0
                ),
                ActionSpec(
                    id = "ac_cell_1",
                    type = "CONN_CELLULAR_DATA_SET",
                    title = "Turn Cellular / Mobile Data ON / OFF",
                    category = "CONNECTIVITY",
                    configuration = mapOf("enabled" to "false", "simSlot" to "SIM 2"),
                    order = 1
                )
            )
        )

        repository.saveRoutine(scheduledRoutine)
        val log = repository.runRoutineNow(scheduledRoutine, "Special Date & Time Trigger")
        assertEquals(ExecutionStatus.COMPLETED.name, log.status)
        assertEquals("ON", db.variableDao().getVariable("scheduled_wifi_state")?.value)
        assertEquals("OFF", db.variableDao().getVariable("scheduled_cellular_data_state")?.value)
    }

    @Test
    fun `verify routine category tagging and filtering persistence`() = runBlocking {
        repository.ensureInitialDataSeeded()
        val seededRoutines = db.routineDao().getAllRoutinesOnce()
        assertTrue(seededRoutines.any { it.tags.contains("Battery") })
        assertTrue(seededRoutines.any { it.tags.contains("Home") })

        val workBatteryRoutine = seededRoutines.first().copy(
            id = "test_tagged_routine",
            name = "Work & Battery Flow",
            tags = listOf("Work", "Battery", "OfficeCustom")
        )
        repository.saveRoutine(workBatteryRoutine)

        val fetched = db.routineDao().getRoutineById("test_tagged_routine")
        assertNotNull(fetched)
        assertEquals(listOf("Work", "Battery", "OfficeCustom"), fetched?.tags)

        // Verify keyword search across routine name, tags, trigger config, and action config
        assertTrue(com.example.ui.screens.matchesRoutineSearchQuery(fetched!!, "Work"))
        assertTrue(com.example.ui.screens.matchesRoutineSearchQuery(fetched, "OfficeCustom"))
        assertTrue(com.example.ui.screens.matchesRoutineSearchQuery(fetched, "Work Battery"))
        assertFalse(com.example.ui.screens.matchesRoutineSearchQuery(fetched, "NonExistentKeywordXYZ"))
    }

    @Test
    fun `verify routine enabled status toggle and timestamped execution log history`() = runBlocking {
        repository.ensureInitialDataSeeded()
        val firstRoutine = db.routineDao().getAllRoutinesOnce().first()

        // Toggle routine disabled then re-enabled
        repository.toggleRoutineEnabled(firstRoutine.id, false)
        assertFalse(db.routineDao().getRoutineById(firstRoutine.id)!!.enabled)

        repository.toggleRoutineEnabled(firstRoutine.id, true)
        assertTrue(db.routineDao().getRoutineById(firstRoutine.id)!!.enabled)

        // Execute routine and verify log screen history entry with timestamps
        val executedLog = repository.runRoutineNow(firstRoutine, "Manual Test Execution")
        assertTrue(executedLog.startedAt > 0L)
        assertTrue(executedLog.completedAt >= executedLog.startedAt)
        assertEquals(firstRoutine.name, executedLog.routineName)
        assertEquals("Manual Test Execution", executedLog.triggerSource)
    }

    @Test
    fun `verify Room RoutineGroupEntity grouping and search by name or category`() = runBlocking {
        repository.ensureInitialDataSeeded()
        val seededGroups = db.routineGroupDao().getAllGroupsOnce()
        assertTrue(seededGroups.any { it.name == "Productivity" })
        assertTrue(seededGroups.any { it.name == "Smart Home" })
        assertTrue(seededGroups.any { it.name == "Social" })

        // Create a new custom Room RoutineGroupEntity
        val customGroup = com.example.data.RoutineGroupEntity(
            id = "group_custom_ai_prompts",
            name = "AI Prompts",
            nameFa = "پرامپت‌های هوشمند",
            description = "Custom prompt flows",
            iconName = "AutoAwesome",
            colorHex = "#38BDF8",
            isBuiltIn = false
        )
        repository.saveRoutineGroup(customGroup)
        assertNotNull(db.routineGroupDao().getGroupById("group_custom_ai_prompts"))

        // Assign a routine to the Smart Home group and verify search by category name
        val smartHomeGroup = seededGroups.first { it.name == "Smart Home" }
        val routine = db.routineDao().getAllRoutinesOnce().first()
        repository.assignRoutineToGroup(routine, smartHomeGroup)

        val updatedRoutine = db.routineDao().getRoutineById(routine.id)!!
        assertEquals("group_smart_home", updatedRoutine.groupId)
        assertEquals("Smart Home", updatedRoutine.groupName)
        assertTrue(com.example.ui.screens.matchesRoutineSearchQuery(updatedRoutine, "Smart Home"))
        assertTrue(com.example.ui.screens.matchesRoutineSearchQuery(updatedRoutine, updatedRoutine.name))
    }

    @Test
    fun `verify Room JSON file serialization, share intent and 7-day execution frequency buckets`() = runBlocking {
        repository.ensureInitialDataSeeded()

        // 1. Verify Room database serialization to JSON file
        val jsonFile = repository.exportRoutinesToJsonFile()
        assertTrue(jsonFile.exists())
        assertEquals("hyperroutines_routines_export.json", jsonFile.name)
        val fileContent = jsonFile.readText()
        assertTrue(fileContent.contains("routine_sleep_auto"))
        assertTrue(fileContent.contains("routineGroups"))

        // 2. Verify Share intent generation for the exported JSON file
        val shareChooserIntent = repository.createShareJsonIntent(jsonFile, fileContent)
        assertEquals(android.content.Intent.ACTION_CHOOSER, shareChooserIntent.action)
        val targetIntent = shareChooserIntent.getParcelableExtra<android.content.Intent>(android.content.Intent.EXTRA_INTENT)
        assertNotNull(targetIntent)
        assertEquals(android.content.Intent.ACTION_SEND, targetIntent?.action)
        assertEquals("application/json", targetIntent?.type)

        // 3. Verify 7-day routine execution frequency bar chart buckets
        val allSeededLogs = db.routineDao().getAllRoutinesOnce().let {
            // Execute one additional routine today and compute 7-day buckets
            val r = it.first()
            val newLog = repository.runRoutineNow(r, "Weekly Chart Test")
            listOf(newLog)
        }
        val buckets = com.example.ui.screens.computeLast7DaysExecutionBuckets(allSeededLogs)
        assertEquals(7, buckets.size)
        assertTrue(buckets.last().totalCount >= 1)
    }

    @Test
    fun `verify pre-configured template import and daily weekly calendar recurring schedules`() = runBlocking {
        repository.ensureInitialDataSeeded()

        // 1. Verify pre-configured template library includes 'Battery Saver', 'Sleep Mode', and 'Focus Mode'
        val templates = com.example.data.DefaultCatalogSeed.discoverTemplates()
        val templateTitles = templates.map { it.titleEn }
        assertTrue(templateTitles.contains("Battery Saver"))
        assertTrue(templateTitles.contains("Sleep Mode"))
        assertTrue(templateTitles.contains("Focus Mode"))

        // 2. Verify importing a pre-configured template activates it in the active routines list
        val focusTemplate = templates.first { it.titleEn == "Focus Mode" }
        val importedRoutine = repository.importTemplateToActiveRoutines(focusTemplate, enableImmediately = true)
        assertTrue(importedRoutine.enabled)
        val persistedFocus = db.routineDao().getRoutineById(importedRoutine.id)
        assertNotNull(persistedFocus)
        assertTrue(persistedFocus!!.enabled)

        // 3. Verify recurring schedule updates for DAILY, WEEKLY, and CALENDAR_DAYS
        val dailyUpdated = repository.updateRoutineRecurringSchedule(
            routine = importedRoutine,
            recurrenceType = "DAILY",
            time = "22:30",
            daysOfWeek = "Mon,Tue,Wed,Thu,Fri,Sat,Sun",
            calendarDates = ""
        )
        val dailyTrigger = dailyUpdated.triggers.first { it.type == "TIME_RECURRING_SCHEDULE" }
        assertEquals("DAILY", dailyTrigger.configuration["recurrenceType"])
        assertEquals("22:30", dailyTrigger.configuration["time"])
        val dailyCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.NOVEMBER, 14, 22, 30, 0)
        }
        assertTrue(com.example.ui.components.matchesRecurringSchedule(dailyTrigger, dailyCal.timeInMillis))

        val weeklyUpdated = repository.updateRoutineRecurringSchedule(
            routine = dailyUpdated,
            recurrenceType = "WEEKLY",
            time = "08:45",
            daysOfWeek = "Mon,Wed,Fri",
            calendarDates = ""
        )
        val weeklyTrigger = weeklyUpdated.triggers.first { it.type == "TIME_RECURRING_SCHEDULE" }
        assertEquals("WEEKLY", weeklyTrigger.configuration["recurrenceType"])
        assertEquals("Mon,Wed,Fri", weeklyTrigger.configuration["daysOfWeek"])

        // Test calendar-day match against a known date (e.g. 2026-12-31 at 09:15)
        val calendarUpdated = repository.updateRoutineRecurringSchedule(
            routine = weeklyUpdated,
            recurrenceType = "CALENDAR_DAYS",
            time = "09:15",
            daysOfWeek = "",
            calendarDates = "2026-12-31,15"
        )
        val calendarTrigger = calendarUpdated.triggers.first { it.type == "TIME_RECURRING_SCHEDULE" }
        assertEquals("CALENDAR_DAYS", calendarTrigger.configuration["recurrenceType"])
        val cal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.DECEMBER, 31, 9, 15, 0)
        }
        assertTrue(com.example.ui.components.matchesRecurringSchedule(calendarTrigger, cal.timeInMillis))
    }

    @Test
    fun `verify scheduled system restart and favorite items persistence`() = runBlocking {
        repository.ensureInitialDataSeeded()

        // 1. Verify Scheduled System Restart configuration and execution
        val restartRoutine = repository.configureScheduledRestart(
            enabled = true,
            time = "03:30",
            recurrenceType = "WEEKLY",
            daysOfWeek = "Sun,Wed",
            restartMode = "FULL_REBOOT",
            countdownSec = 30,
            requireIdle = true,
            executeNow = true
        )
        assertEquals("routine_scheduled_restart", restartRoutine.id)
        assertTrue(restartRoutine.enabled)
        assertTrue(restartRoutine.isFavorite)
        assertTrue(restartRoutine.actions.any { it.type == "SYS_SCHEDULED_RESTART" })
        assertEquals("ARMED_EXECUTED", db.variableDao().getVariable("scheduled_restart_status")?.value)
        assertEquals("FULL_REBOOT", db.variableDao().getVariable("scheduled_restart_mode")?.value)
        assertEquals("03:30", db.variableDao().getVariable("scheduled_restart_time")?.value)

        // 2. Verify Favorite Items toggling and persistence on Routines and Modes
        val anyRoutine = db.routineDao().getAllRoutinesOnce().first { it.id != "routine_scheduled_restart" }
        val initialRoutineFav = anyRoutine.isFavorite
        repository.toggleRoutineFavorite(anyRoutine.id, !initialRoutineFav)
        assertEquals(!initialRoutineFav, db.routineDao().getRoutineById(anyRoutine.id)!!.isFavorite)

        val anyMode = db.modeDao().getAllModesOnce().first()
        val initialModeFav = anyMode.isFavorite
        repository.toggleModeFavorite(anyMode.id, !initialModeFav)
        assertEquals(!initialModeFav, db.modeDao().getModeById(anyMode.id)!!.isFavorite)
    }
}


