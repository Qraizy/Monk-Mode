package app.olauncher.monk.reminder

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicReference

class ReminderRepository(context: Context) {
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val cache = AtomicReference<List<Reminder>?>(null)

    @Synchronized
    fun all(includeResolved: Boolean = false): List<Reminder> {
        val reminders = cache.get() ?: decode(preferences.getString(KEY_REMINDERS, null)).also(cache::set)
        return reminders
            .map { it.copy(status = it.effectiveStatus()) }
            .filter { includeResolved || it.status != ReminderStatus.RESOLVED }
            .sortedWith(compareBy<Reminder> { bucket(it) }.thenBy { it.dueAt ?: Long.MAX_VALUE }.thenByDescending { it.createdAt })
    }

    @Synchronized
    fun create(text: String, dueAt: Long? = null, recurrence: ReminderRecurrence = ReminderRecurrence.NONE): Reminder {
        val reminder = Reminder(text = text.trim(), dueAt = dueAt, recurrence = recurrence)
        saveAll((cache.get() ?: all(true)) + reminder)
        return reminder
    }

    @Synchronized
    fun update(reminder: Reminder): Reminder {
        saveAll((cache.get() ?: all(true)).map { if (it.id == reminder.id) reminder else it })
        return reminder
    }

    @Synchronized
    fun find(id: String): Reminder? = all(true).firstOrNull { it.id == id }

    @Synchronized
    fun complete(reminder: Reminder): Reminder {
        val next = when (reminder.recurrence) {
            ReminderRecurrence.NONE -> reminder.copy(status = ReminderStatus.RESOLVED)
            ReminderRecurrence.DAILY -> reminder.copy(dueAt = (reminder.dueAt ?: System.currentTimeMillis()) + DAY, status = ReminderStatus.SCHEDULED)
            ReminderRecurrence.WEEKLY -> reminder.copy(dueAt = (reminder.dueAt ?: System.currentTimeMillis()) + WEEK, status = ReminderStatus.SCHEDULED)
        }
        return update(next)
    }

    @Synchronized
    fun snooze(reminder: Reminder, durationMillis: Long): Reminder =
        update(reminder.copy(dueAt = System.currentTimeMillis() + durationMillis, status = ReminderStatus.SCHEDULED))

    @Synchronized
    fun delete(reminder: Reminder) {
        saveAll((cache.get() ?: all(true)).filterNot { it.id == reminder.id })
    }

    private fun bucket(reminder: Reminder): Int = when (reminder.effectiveStatus()) {
        ReminderStatus.DUE -> 0
        ReminderStatus.SCHEDULED -> 1
        ReminderStatus.CAPTURED -> 2
        ReminderStatus.RESOLVED -> 3
    }

    private fun saveAll(reminders: List<Reminder>) {
        cache.set(reminders)
        val array = JSONArray()
        reminders.forEach { reminder ->
            array.put(JSONObject()
                .put("id", reminder.id)
                .put("text", reminder.text)
                .put("createdAt", reminder.createdAt)
                .put("dueAt", reminder.dueAt ?: JSONObject.NULL)
                .put("status", reminder.status.name)
                .put("recurrence", reminder.recurrence.name))
        }
        preferences.edit { putString(KEY_REMINDERS, array.toString()) }
    }

    private fun decode(raw: String?): List<Reminder> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val json = array.optJSONObject(index) ?: return@mapNotNull null
                Reminder(
                    id = json.optString("id"),
                    text = json.optString("text").trim(),
                    createdAt = json.optLong("createdAt", System.currentTimeMillis()),
                    dueAt = if (json.isNull("dueAt")) null else json.optLong("dueAt"),
                    status = runCatching { ReminderStatus.valueOf(json.optString("status")) }.getOrDefault(ReminderStatus.CAPTURED),
                    recurrence = runCatching { ReminderRecurrence.valueOf(json.optString("recurrence")) }.getOrDefault(ReminderRecurrence.NONE),
                ).takeIf { it.id.isNotBlank() && it.text.isNotBlank() }
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val PREFS_NAME = "app.olauncher.monk.reminders"
        private const val KEY_REMINDERS = "REMINDERS_JSON"
        const val DAY = 24L * 60L * 60L * 1000L
        const val WEEK = 7L * DAY
        const val HOUR = 60L * 60L * 1000L
    }
}
