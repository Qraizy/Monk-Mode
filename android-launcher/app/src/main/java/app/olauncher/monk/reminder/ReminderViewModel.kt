package app.olauncher.monk.reminder

import android.app.Application
import androidx.lifecycle.AndroidViewModel

/** Thin lifecycle-owned access point for the local reminder store. */
class ReminderViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ReminderRepository(application)

    fun reminders(): List<Reminder> = repository.all()
    fun capture(text: String): Reminder = repository.create(text)
    fun schedule(text: String, dueAt: Long, recurrence: ReminderRecurrence): Reminder =
        repository.create(text, dueAt, recurrence)
    fun complete(reminder: Reminder): Reminder = repository.complete(reminder)
    fun snooze(reminder: Reminder): Reminder = repository.snooze(reminder, ReminderRepository.HOUR)
    fun delete(reminder: Reminder) = repository.delete(reminder)
}
