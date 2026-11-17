package com.example.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.data.AutomationRepository
import com.example.data.HyperRoutinesDatabase
import com.example.engine.AutomationExecutionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HyperNotificationListenerService : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val posted = sbn ?: return
        if (posted.packageName == packageName) return

        val extras = posted.notification?.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val combined = "$title $text".trim()

        scope.launch {
            val db = HyperRoutinesDatabase.getInstance(applicationContext)
            val engine = AutomationExecutionEngine(applicationContext, db)
            val repo = AutomationRepository(applicationContext, db, engine)
            repo.evaluateEventBroadcast(
                eventType = "NOTIF_RECEIVED",
                metadata = mapOf(
                    "packageName" to posted.packageName,
                    "text" to combined
                )
            )
        }
    }
}
