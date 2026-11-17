package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AutomationRepository
import com.example.data.HyperRoutinesDatabase
import com.example.engine.AutomationExecutionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AutomationBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val db = HyperRoutinesDatabase.getInstance(appContext)
                val engine = AutomationExecutionEngine(appContext, db)
                val repository = AutomationRepository(appContext, db, engine)

                when (action) {
                    Intent.ACTION_BOOT_COMPLETED,
                    Intent.ACTION_MY_PACKAGE_REPLACED -> {
                        repository.ensureInitialDataSeeded()
                        repository.rescheduleAllRoutineAlarms()
                        repository.evaluateEventBroadcast("DEVICE_BOOT_COMPLETED")
                    }
                    "com.example.ACTION_SCHEDULED_ROUTINE" -> {
                        val routineId = intent.getStringExtra("routine_id") ?: return@launch
                        val triggerTitle = intent.getStringExtra("trigger_title") ?: "Scheduled Alarm"
                        val routine = db.routineDao().getRoutineById(routineId)
                        if (routine != null && routine.enabled) {
                            engine.executeRoutine(routine, "Scheduled: $triggerTitle")
                            repository.scheduleExactAlarmsForRoutine(routine)
                        }
                    }
                    "com.example.ACTION_WIDGET_TRIGGER" -> {
                        val routineId = intent.getStringExtra("routine_id") ?: return@launch
                        val routine = db.routineDao().getRoutineById(routineId)
                        if (routine != null) {
                            engine.executeRoutine(routine, "Home Screen Widget Tap", ignoreConditions = true)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
