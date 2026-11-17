package com.example.service

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.R
import com.example.data.HyperRoutinesDatabase
import com.example.engine.AutomationExecutionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HyperRoutineWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action == "com.example.ACTION_WIDGET_SLEEP_MODE" ||
            action == "com.example.ACTION_WIDGET_RUN_ROUTINE"
        ) {
            val pendingResult = goAsync()
            val appContext = context.applicationContext
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                try {
                    val db = HyperRoutinesDatabase.getInstance(appContext)
                    val engine = AutomationExecutionEngine(appContext, db)
                    if (action == "com.example.ACTION_WIDGET_SLEEP_MODE") {
                        val sleepMode = db.modeDao().getModeById("mode_sleep")
                        if (sleepMode != null) {
                            engine.activateOrDeactivateMode(
                                sleepMode,
                                !sleepMode.isActive,
                                "Home Screen Widget"
                            )
                        }
                    } else if (action == "com.example.ACTION_WIDGET_RUN_ROUTINE") {
                        val routine = db.routineDao().getAllRoutinesOnce().firstOrNull()
                        if (routine != null) {
                            engine.executeRoutine(
                                routine,
                                "Home Screen Widget Quick Run",
                                ignoreConditions = true
                            )
                        }
                    }
                    refreshAllWidgets(appContext)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, HyperRoutineWidgetProvider::class.java)
            )
            for (id in ids) {
                updateAppWidget(context, manager, id)
            }
        }

        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                val db = HyperRoutinesDatabase.getInstance(context)
                val activeMode = db.modeDao().getAllModesOnce().firstOrNull { it.isActive }
                val engineActive = db.variableDao().getVariable("automation_engine_active")?.value != "false"

                val views = RemoteViews(context.packageName, R.layout.widget_hyper_routine)
                views.setTextViewText(
                    R.id.widget_status_badge,
                    if (engineActive) "ACTIVE" else "PAUSED"
                )
                views.setTextViewText(
                    R.id.widget_active_mode,
                    if (activeMode != null) "Active Mode: ${activeMode.name}" else "Active Mode: Standard Profile"
                )

                val sleepIntent = Intent(context, HyperRoutineWidgetProvider::class.java).apply {
                    action = "com.example.ACTION_WIDGET_SLEEP_MODE"
                }
                val sleepPending = PendingIntent.getBroadcast(
                    context,
                    101,
                    sleepIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_btn_sleep, sleepPending)

                val runIntent = Intent(context, HyperRoutineWidgetProvider::class.java).apply {
                    action = "com.example.ACTION_WIDGET_RUN_ROUTINE"
                }
                val runPending = PendingIntent.getBroadcast(
                    context,
                    102,
                    runIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_btn_work, runPending)

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
