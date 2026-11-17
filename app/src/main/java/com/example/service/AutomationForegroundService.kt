package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AutomationRepository
import com.example.data.HyperRoutinesDatabase
import com.example.engine.AutomationExecutionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class AutomationForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var receiverRegistered = false

    companion object {
        const val ENGINE_CHANNEL_ID = "hyper_routines_engine_channel"
        const val NOTIFICATION_ID = 4096
    }

    private val dynamicSystemReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent?) {
            val action = intent?.action ?: return
            val mappedEvent = when (action) {
                Intent.ACTION_POWER_CONNECTED -> "CHARGING_STARTS"
                Intent.ACTION_POWER_DISCONNECTED -> "CHARGING_STOPS"
                Intent.ACTION_BATTERY_CHANGED -> "BATTERY_CHANGED"
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> "DEVICE_SCREEN_ON"
                Intent.ACTION_SCREEN_OFF -> "DEVICE_SCREEN_OFF"
                Intent.ACTION_HEADSET_PLUG, AudioManager.ACTION_HEADSET_PLUG -> {
                    val state = intent.getIntExtra("state", -1)
                    if (state == 1) "DEVICE_HEADPHONES_CONNECTED" else return
                }
                BluetoothDevice.ACTION_ACL_CONNECTED -> "BT_DEVICE_CONNECTED"
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> "BT_DEVICE_DISCONNECTED"
                BluetoothAdapter.ACTION_STATE_CHANGED -> "BT_STATE_CHANGED"
                Intent.ACTION_AIRPLANE_MODE_CHANGED -> "AIRPLANE_MODE_CHANGED"
                else -> return
            }

            serviceScope.launch {
                val db = HyperRoutinesDatabase.getInstance(applicationContext)
                val engine = AutomationExecutionEngine(applicationContext, db)
                val repo = AutomationRepository(applicationContext, db, engine)
                repo.evaluateEventBroadcast(mappedEvent)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(NOTIFICATION_ID, buildStatusNotification())
        registerDynamicReceivers()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        if (receiverRegistered) {
            runCatching { unregisterReceiver(dynamicSystemReceiver) }
            receiverRegistered = false
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun registerDynamicReceivers() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_HEADSET_PLUG)
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
        }
        runCatching {
            registerReceiver(dynamicSystemReceiver, filter)
            receiverRegistered = true
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val channel = NotificationChannel(
                ENGINE_CHANNEL_ID,
                getString(R.string.notification_channel_engine_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_engine_desc)
            }
            nm?.createNotificationChannel(channel)
        }
    }

    private fun buildStatusNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, ENGINE_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle("HyperRoutines Engine Active")
            .setContentText("Monitoring device events, modes, and scheduled routines")
            .setOngoing(true)
            .setContentIntent(pending)
            .build()
    }
}
