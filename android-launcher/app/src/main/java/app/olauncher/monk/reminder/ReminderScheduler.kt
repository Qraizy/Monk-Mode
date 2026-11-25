package app.olauncher.monk.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import app.olauncher.MainActivity
import app.olauncher.R

class ReminderScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val repository = ReminderRepository(context)

    fun schedule(reminder: Reminder) {
        val dueAt = reminder.dueAt ?: return
        if (reminder.status == ReminderStatus.RESOLVED) return
        ensureChannel()
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode(reminder.id),
            ReminderReceiver.dueIntent(context, reminder.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAt, pending)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, dueAt, pending)
            }
        }.onFailure {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, dueAt, pending)
        }
    }

    fun cancel(reminder: Reminder) {
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode(reminder.id),
            ReminderReceiver.dueIntent(context, reminder.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.cancel(pending)
        NotificationManagerCompat.from(context).cancel(notificationId(reminder.id))
    }

    fun restoreAll() {
        repository.all(true).forEach { reminder ->
            when (reminder.effectiveStatus()) {
                ReminderStatus.SCHEDULED -> schedule(reminder)
                ReminderStatus.DUE -> notifyDue(reminder)
                else -> Unit
            }
        }
    }

    fun notifyDue(reminder: Reminder) {
        ensureChannel()
        val open = PendingIntent.getActivity(
            context,
            requestCode(reminder.id) + 1,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val complete = PendingIntent.getBroadcast(
            context,
            requestCode(reminder.id) + 2,
            ReminderReceiver.actionIntent(context, ReminderReceiver.ACTION_COMPLETE, reminder.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val snooze = PendingIntent.getBroadcast(
            context,
            requestCode(reminder.id) + 3,
            ReminderReceiver.actionIntent(context, ReminderReceiver.ACTION_SNOOZE, reminder.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(context.getString(R.string.monk_reminder_due_title))
            .setContentText(reminder.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(reminder.text))
            .setContentIntent(open)
            .setAutoCancel(false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(0, context.getString(R.string.monk_reminder_done), complete)
            .addAction(0, context.getString(R.string.monk_reminder_snooze), snooze)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(notificationId(reminder.id), notification) }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, context.getString(R.string.monk_reminder_channel), NotificationManager.IMPORTANCE_HIGH))
        }
    }

    private fun requestCode(id: String): Int = id.hashCode() and 0x7fffffff
    private fun notificationId(id: String): Int = requestCode(id) + 100000

    companion object {
        const val CHANNEL_ID = "monk_reminders"
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(EXTRA_ID) ?: return
        val repository = ReminderRepository(context)
        val reminder = repository.find(id) ?: return
        when (intent.action) {
            ACTION_COMPLETE -> {
                val updated = repository.complete(reminder)
                ReminderScheduler(context).cancel(reminder)
                if (updated.status != ReminderStatus.RESOLVED) ReminderScheduler(context).schedule(updated)
            }
            ACTION_SNOOZE -> {
                val updated = repository.snooze(reminder, SNOOZE_MILLIS)
                ReminderScheduler(context).cancel(reminder)
                ReminderScheduler(context).schedule(updated)
            }
            else -> ReminderScheduler(context).notifyDue(reminder.copy(status = ReminderStatus.DUE))
        }
    }

    companion object {
        const val ACTION_COMPLETE = "app.olauncher.monk.reminder.COMPLETE"
        const val ACTION_SNOOZE = "app.olauncher.monk.reminder.SNOOZE"
        private const val ACTION_DUE = "app.olauncher.monk.reminder.DUE"
        private const val EXTRA_ID = "REMINDER_ID"
        private const val SNOOZE_MILLIS = 60L * 60L * 1000L

        fun dueIntent(context: Context, id: String): Intent = Intent(context, ReminderReceiver::class.java).setAction(ACTION_DUE).putExtra(EXTRA_ID, id)
        fun actionIntent(context: Context, action: String, id: String): Intent = Intent(context, ReminderReceiver::class.java).setAction(action).putExtra(EXTRA_ID, id)
    }
}

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED || intent.action == Intent.ACTION_TIME_CHANGED || intent.action == Intent.ACTION_TIMEZONE_CHANGED) {
            ReminderScheduler(context).restoreAll()
        }
    }
}
