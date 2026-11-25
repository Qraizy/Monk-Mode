package app.olauncher.monk.reminder

import java.util.UUID

enum class ReminderStatus { CAPTURED, SCHEDULED, DUE, RESOLVED }
enum class ReminderRecurrence { NONE, DAILY, WEEKLY }

data class Reminder(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val dueAt: Long? = null,
    val status: ReminderStatus = if (dueAt == null) ReminderStatus.CAPTURED else ReminderStatus.SCHEDULED,
    val recurrence: ReminderRecurrence = ReminderRecurrence.NONE,
) {
    fun effectiveStatus(now: Long = System.currentTimeMillis()): ReminderStatus = when {
        status == ReminderStatus.RESOLVED -> ReminderStatus.RESOLVED
        dueAt != null && dueAt <= now -> ReminderStatus.DUE
        dueAt != null -> ReminderStatus.SCHEDULED
        else -> ReminderStatus.CAPTURED
    }
}
