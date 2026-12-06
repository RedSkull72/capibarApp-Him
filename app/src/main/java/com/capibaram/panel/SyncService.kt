package com.capibaram.panel

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class SyncService : Service() {

    private var listener: ValueEventListener? = null

    override fun onCreate() {
        super.onCreate()
        if (FirebaseApp.getApps(this).isEmpty()) {
            val options = FirebaseOptions.Builder()
                .setApiKey("AIzaSyC0v5GzJLZ1E0FsmU4TJfztBnxjCsVgxe0")
                .setApplicationId("1:1015974172861:web:d30546189b1003bcbfbfd4")
                .setDatabaseUrl("https://capibara-e1188-default-rtdb.europe-west1.firebasedatabase.app")
                .setProjectId("capibara-e1188")
                .build()
            FirebaseApp.initializeApp(this, options)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundNotification()
        attachFirebaseListener()
        return START_STICKY
    }

    private fun startForegroundNotification() {
        val channelId = "capibaram_him_sync"
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Canlı Widget Bağlantısı",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }

        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply { putExtra("open_tab", "inbox") },
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Capibaram 🦫")
            .setContentText("Canlı bağlantı aktif")
            .setSmallIcon(R.drawable.ic_panel)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(102, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(102, notification)
        }
    }

    private fun attachFirebaseListener() {
        if (listener != null) return
        val dbRef = FirebaseDatabase.getInstance().getReference("live_widget_him")
        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) return
                val data = WidgetData(
                    title = snapshot.child("title").getValue(String::class.java) ?: "ONDAN NOT",
                    message = snapshot.child("message").getValue(String::class.java) ?: "",
                    imageBase64 = snapshot.child("imageBase64").getValue(String::class.java) ?: "",
                    animation = snapshot.child("animation").getValue(String::class.java) ?: "none",
                    bgColor = snapshot.child("bgColor").getValue(String::class.java) ?: "#1e222d",
                    fgColor = snapshot.child("fgColor").getValue(String::class.java) ?: "#ffffff",
                    font = snapshot.child("font").getValue(String::class.java) ?: "default",
                    updatedAt = snapshot.child("updatedAt").getValue(Long::class.java) ?: 0L
                )
                WidgetData.save(this@SyncService, data)
                CapibaraWidgetProvider.updateAllWidgets(this@SyncService)
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        dbRef.addValueEventListener(listener!!)
    }

    override fun onDestroy() {
        listener?.let {
            FirebaseDatabase.getInstance().getReference("live_widget_him").removeEventListener(it)
        }
        listener = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}