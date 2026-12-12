package com.pixel.callreminderprototype.system.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.pixel.callreminderprototype.MainActivity
import com.pixel.callreminderprototype.domain.repository.AppNotifier
import com.pixel.callreminderprototype.system.alarm.NotificationActionReceiver
import com.pixel.callreminderprototype.system.call.IncomingCallActivity

class NotificationHelper(private val context: Context) : AppNotifier {

    fun ensureChannels() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val defaultRingtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val callChannel = NotificationChannel(
            CHANNEL_INCOMING_CALLS,
            "Voice Reminder Alerts",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Scheduled voice reminder alerts and full-screen presentation when permitted"
            enableVibration(true)
            setSound(defaultRingtoneUri, audioAttributes)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }

        val weatherChannel = NotificationChannel(
            CHANNEL_WEATHER_ALERTS,
            "Weather Briefings",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Scheduled daily weather briefing notifications and spoken alerts"
            enableVibration(true)
            setSound(defaultRingtoneUri, audioAttributes)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }

        val todoChannel = NotificationChannel(
            CHANNEL_TODO_ALERTS,
            "To-Do Alerts",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Scheduled notifications for due to-do tasks"
        }

        val dropbuyChannel = NotificationChannel(
            CHANNEL_DROPBUY_ALERTS,
            "Dropbuy Price Drops",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Alerts when a tracked product reaches your target price"
        }

        manager.createNotificationChannels(listOf(callChannel, weatherChannel, todoChannel, dropbuyChannel))
    }

    fun canUseFullScreenIntent(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            return nm.canUseFullScreenIntent()
        }
        return true
    }

    fun showIncomingCallNotification(
        id: String,
        title: String,
        spokenMessage: String,
        occurrenceMillis: Long,
        isReminder: Boolean,
        isWeather: Boolean = false,
    ): Boolean {
        if (!canPostNotifications()) return false
        ensureChannels()

        val allowFullScreen = canUseFullScreenIntent()
        val channelId = if (isWeather && !allowFullScreen) CHANNEL_WEATHER_ALERTS else CHANNEL_INCOMING_CALLS

        val alertIntent = IncomingCallActivity.createIntent(
            context = context,
            id = id,
            title = title,
            spokenMessage = spokenMessage,
            occurrenceMillis = occurrenceMillis,
            isReminder = isReminder,
        )

        val alertPendingIntent = PendingIntent.getActivity(
            context,
            id.hashCode(),
            alertIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val dismissIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_DISMISS
            data = Uri.parse("remindo://notif_action/dismiss/$id")
            putExtra(NotificationActionReceiver.EXTRA_ID, id)
            putExtra(NotificationActionReceiver.EXTRA_OCCURRENCE, occurrenceMillis)
            putExtra(NotificationActionReceiver.EXTRA_IS_REMINDER, isReminder)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            ("dismiss_$id").hashCode(),
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(spokenMessage)
            .setStyle(NotificationCompat.BigTextStyle().bigText(spokenMessage))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(alertPendingIntent)
            .addAction(0, "Open & Speak", alertPendingIntent)

        if (isReminder) {
            val doneIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = NotificationActionReceiver.ACTION_MARK_DONE
                data = Uri.parse("remindo://notif_action/done/$id")
                putExtra(NotificationActionReceiver.EXTRA_ID, id)
                putExtra(NotificationActionReceiver.EXTRA_OCCURRENCE, occurrenceMillis)
                putExtra(NotificationActionReceiver.EXTRA_IS_REMINDER, true)
            }
            val donePendingIntent = PendingIntent.getBroadcast(
                context,
                ("done_$id").hashCode(),
                doneIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            builder.addAction(0, "Mark Done", donePendingIntent)
        } else {
            builder.addAction(0, "Dismiss", dismissPendingIntent)
        }

        if (allowFullScreen) {
            builder.setFullScreenIntent(alertPendingIntent, true)
        }

        return postSafely(id.hashCode(), builder.build())
    }

    fun showTodoNotification(todoId: String, title: String, subtitle: String = "Scheduled for today"): Boolean {
        if (!canPostNotifications()) return false
        ensureChannels()

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_START_TAB, "todo")
        }
        val pi = PendingIntent.getActivity(
            context,
            todoId.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_TODO_ALERTS)
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle("To-Do: $title")
            .setContentText(subtitle)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        return postSafely(todoId.hashCode(), notification)
    }

    override fun showDropbuyPriceAlertNotification(
        productId: String,
        productTitle: String,
        formattedCurrentPrice: String,
        formattedTargetPrice: String,
    ) {
        if (!canPostNotifications()) return
        ensureChannels()

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_START_TAB, "dropbuy")
        }
        val pi = PendingIntent.getActivity(
            context,
            ("dropbuy_$productId").hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_DROPBUY_ALERTS)
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setContentTitle("Price Drop Alert: $productTitle")
            .setContentText("Now $formattedCurrentPrice (target $formattedTargetPrice)")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        postSafely(("dropbuy_$productId").hashCode(), notification)
    }

    override fun cancelNotification(id: String) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(id.hashCode())
        }
    }

    private fun postSafely(notificationId: Int, notification: android.app.Notification): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            return try {
                NotificationManagerCompat.from(context).notify(notificationId, notification)
                true
            } catch (_: SecurityException) {
                false
            }
        }
        return false
    }

    fun canPostNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    companion object {
        const val CHANNEL_INCOMING_CALLS = "remindo_incoming_calls"
        const val CHANNEL_WEATHER_ALERTS = "remindo_weather_alerts"
        const val CHANNEL_TODO_ALERTS = "remindo_todo_alerts"
        const val CHANNEL_DROPBUY_ALERTS = "remindo_dropbuy_alerts"
        const val EXTRA_START_TAB = "extra_start_tab"
    }
}
