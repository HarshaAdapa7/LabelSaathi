package com.example.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.entity.ReminderEntity

object ReminderNotificationHelper {

    const val CHANNEL_MEDICATION_ID = "channel_healthcare_medication"
    const val CHANNEL_APPOINTMENT_ID = "channel_healthcare_appointment"
    const val CHANNEL_CHECKUP_ID = "channel_healthcare_checkup"
    const val CHANNEL_GENERAL_ID = "channel_healthcare_general"

    const val ACTION_DONE = "com.example.ACTION_REMINDER_DONE"
    const val ACTION_SNOOZE_10 = "com.example.ACTION_REMINDER_SNOOZE_10"
    const val ACTION_SNOOZE_30 = "com.example.ACTION_REMINDER_SNOOZE_30"
    const val ACTION_SNOOZE_60 = "com.example.ACTION_REMINDER_SNOOZE_60"
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val EXTRA_REMINDER_TITLE = "extra_reminder_title"
    const val EXTRA_REMINDER_TYPE = "extra_reminder_type"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val medChannel = NotificationChannel(
                CHANNEL_MEDICATION_ID,
                "Medication Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical daily medicine intake schedules and dosages"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 400, 200, 400)
            }

            val apptChannel = NotificationChannel(
                CHANNEL_APPOINTMENT_ID,
                "Doctor Appointments",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Upcoming doctor visits and departure alerts"
                enableVibration(true)
            }

            val checkupChannel = NotificationChannel(
                CHANNEL_CHECKUP_ID,
                "Health Checkups",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Periodic health examinations and tests"
            }

            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL_ID,
                "General Healthcare Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General health tasks and notifications"
            }

            notificationManager.createNotificationChannels(
                listOf(medChannel, apptChannel, checkupChannel, generalChannel)
            )
        }
    }

    fun showReminderNotification(context: Context, reminder: ReminderEntity) {
        createNotificationChannels(context)

        val notificationId = (reminder.id % 100000).toInt() + 1000

        // Main Tap Intent: opens app
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_REMINDER_ID, reminder.id)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: Done
        val doneIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_DONE
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(EXTRA_REMINDER_TITLE, reminder.title)
            putExtra(EXTRA_REMINDER_TYPE, reminder.itemType)
        }
        val donePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 1,
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: Snooze 10m
        val snooze10Intent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_SNOOZE_10
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(EXTRA_REMINDER_TITLE, reminder.title)
            putExtra(EXTRA_REMINDER_TYPE, reminder.itemType)
        }
        val snooze10PendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 2,
            snooze10Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: Snooze 30m
        val snooze30Intent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_SNOOZE_30
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(EXTRA_REMINDER_TITLE, reminder.title)
            putExtra(EXTRA_REMINDER_TYPE, reminder.itemType)
        }
        val snooze30PendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 3,
            snooze30Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = when (reminder.itemType) {
            "MEDICATION" -> CHANNEL_MEDICATION_ID
            "APPOINTMENT" -> CHANNEL_APPOINTMENT_ID
            "CHECKUP" -> CHANNEL_CHECKUP_ID
            else -> CHANNEL_GENERAL_ID
        }

        val iconRes = R.mipmap.ic_launcher
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val titleWithIcon = when (reminder.itemType) {
            "MEDICATION" -> "💊 ${reminder.title}"
            "APPOINTMENT" -> "👨‍⚕️ ${reminder.title}"
            "CHECKUP" -> "🩺 ${reminder.title}"
            else -> "🔔 ${reminder.title}"
        }

        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(iconRes)
            .setContentTitle(titleWithIcon)
            .setContentText(reminder.description)
            .setStyle(NotificationCompat.BigTextStyle().bigText(reminder.description))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setContentIntent(contentPendingIntent)
            .addAction(android.R.drawable.checkbox_on_background, "Done", donePendingIntent)
            .addAction(android.R.drawable.ic_lock_idle_alarm, "Snooze 10m", snooze10PendingIntent)
            .addAction(android.R.drawable.ic_lock_idle_alarm, "Snooze 30m", snooze30PendingIntent)

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(notificationId, notificationBuilder.build())
        } catch (e: SecurityException) {
            // Notification permission might not be granted yet on Android 13+
            e.printStackTrace()
        }
    }

    fun dismissNotification(context: Context, notificationId: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(notificationId)
    }
}
