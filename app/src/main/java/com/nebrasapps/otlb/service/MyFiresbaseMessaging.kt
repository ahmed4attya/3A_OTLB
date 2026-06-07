package com.nebrasapps.otlb.service

import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.nebrasapps.otlb.R
import com.nebrasapps.otlb.ServiceProviderHome
import com.nebrasapps.otlb.pojo.Token
import com.nebrasapps.otlb.utils.Constants

class MyFiresbaseMessaging : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        updateTokenToServer(token)
    }

    private fun updateTokenToServer(refreshedToken: String) {
        val db = FirebaseDatabase.getInstance()
        val tokens = db.getReference("Tokens")
        val tokenObj = Token(refreshedToken)

        FirebaseAuth.getInstance().currentUser?.let { user ->
            tokens.child(user.uid).setValue(tokenObj)
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        // check activity is opened or not when new request available
        if (!isActivityRunning()) {
            val intent = Intent(this, ServiceProviderHome::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
        } else {
            val intent = Intent(Constants.NEW_REQUEST).apply {
                putExtra("reuqst", "new")
            }
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
        }
        pushNotif()
    }

    private fun pushNotif() {
        val channelId = "otlb_notifications"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "OTLB Notifications", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(this, channelId).apply {
            setContentTitle("OTLB")
            setContentText("New Request available")
            setAutoCancel(true)
            setSmallIcon(R.mipmap.ic_launcher)
            setLargeIcon(BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher))
            setSound(Uri.parse("android.resource://$packageName/${R.raw.notification_snd}"))
            priority = NotificationCompat.PRIORITY_MAX
        }

        notificationManager.notify(0, builder.build())
    }

    private fun isActivityRunning(): Boolean {
        // This is a simplified check. In a real modern app, we'd use LifecycleObserver
        // or a shared state in a Repository.
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val activities = activityManager.getRunningTasks(10)
        return if (activities.isNotEmpty()) {
            activities[0].topActivity?.className?.contains("ServiceProviderHome") == true
        } else {
            false
        }
    }
}
