package app.olauncher.monk.reminder

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import app.olauncher.R
import app.olauncher.ui.BaseFragment
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ReminderFragment : BaseFragment() {
    private lateinit var repository: ReminderRepository
    private lateinit var scheduler: ReminderScheduler
    private lateinit var list: LinearLayout
    private lateinit var capture: EditText

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        repository = ReminderRepository(requireContext())
        scheduler = ReminderScheduler(requireContext())
        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 28, 28, 18)
            setBackgroundColor(Color.TRANSPARENT)
        }
        val heading = TextView(requireContext()).apply {
            text = getString(R.string.monk_reminders)
            textSize = 24f
            setTextColor(requireContext().getColor(R.color.white))
            setPadding(8, 4, 8, 2)
        }
        root.addView(heading)
        val subtitle = TextView(requireContext()).apply {
            text = getString(R.string.monk_reminders_hint)
            textSize = 13f
            setTextColor(requireContext().getColor(R.color.white))
            alpha = 0.68f
            setPadding(8, 0, 8, 16)
        }
        root.addView(subtitle)
        val captureRow = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        capture = EditText(requireContext()).apply {
            hint = getString(R.string.monk_reminder_capture_hint)
            textSize = 16f
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setTextColor(requireContext().getColor(R.color.white))
            setHintTextColor(requireContext().getColor(R.color.white))
            alpha = 0.9f
            setPadding(8, 8, 8, 8)
        }
        captureRow.addView(capture, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val add = Button(requireContext()).apply {
            text = getString(R.string.monk_reminder_add)
            setOnClickListener { captureReminder(null) }
        }
        captureRow.addView(add, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(captureRow)
        val schedule = Button(requireContext()).apply {
            text = getString(R.string.monk_reminder_schedule)
            setOnClickListener { chooseDateTime() }
        }
        root.addView(schedule, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val scroll = ScrollView(requireContext())
        list = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL; setPadding(0, 18, 0, 80) }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        return root
    }

    override fun onResume() {
        super.onResume()
        if (::list.isInitialized) render()
    }

    private fun captureReminder(dueAt: Long?, recurrence: ReminderRecurrence = ReminderRecurrence.NONE) {
        val text = capture.text.toString().trim()
        if (text.isBlank()) {
            capture.error = getString(R.string.monk_reminder_empty)
            return
        }
        val reminder = repository.create(text, dueAt, recurrence)
        if (dueAt != null) {
            scheduler.schedule(reminder)
            requestNotificationPermissionIfNeeded()
        }
        capture.text?.clear()
        render()
    }

    private fun chooseDateTime() {
        if (capture.text.toString().trim().isBlank()) {
            capture.error = getString(R.string.monk_reminder_empty)
            return
        }
        val calendar = Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 1); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
        DatePickerDialog(requireContext(), { _, year, month, day ->
            TimePickerDialog(requireContext(), { _, hour, minute ->
                calendar.set(year, month, day, hour, minute, 0)
                chooseRecurrence(calendar.timeInMillis)
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun chooseRecurrence(dueAt: Long) {
        val options = arrayOf(getString(R.string.monk_repeat_none), getString(R.string.monk_repeat_daily), getString(R.string.monk_repeat_weekly))
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(R.string.monk_repeat_title)
            .setItems(options) { _, which ->
                captureReminder(dueAt, ReminderRecurrence.values()[which])
            }
            .show()
    }

    private fun render() {
        list.removeAllViews()
        val reminders = repository.all()
        if (reminders.isEmpty()) {
            addLabel(getString(R.string.monk_reminders_empty), false)
            return
        }
        var currentBucket = -1
        reminders.forEach { reminder ->
            val bucket = bucket(reminder)
            if (bucket != currentBucket) {
                currentBucket = bucket
                addLabel(bucketLabel(bucket), true)
            }
            addReminderRow(reminder)
        }
    }

    private fun addReminderRow(reminder: Reminder) {
        val row = TextView(requireContext()).apply {
            text = buildString {
                append(reminder.text)
                if (reminder.dueAt != null) append("\n").append(formatDue(reminder.dueAt))
                if (reminder.recurrence != ReminderRecurrence.NONE) append("  ·  ").append(reminder.recurrence.name.lowercase(Locale.getDefault()))
            }
            textSize = if (reminder.effectiveStatus() == ReminderStatus.DUE) 18f else 16f
            setTextColor(requireContext().getColor(R.color.white))
            alpha = if (reminder.effectiveStatus() == ReminderStatus.DUE) 1f else 0.84f
            setPadding(12, 14, 12, 14)
            setOnClickListener { showActions(reminder) }
        }
        list.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }

    private fun showActions(reminder: Reminder) {
        val actions = arrayOf(getString(R.string.monk_reminder_done), getString(R.string.monk_reminder_snooze), getString(R.string.monk_reminder_delete))
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(reminder.text)
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> {
                        val updated = repository.complete(reminder)
                        scheduler.cancel(reminder)
                        if (updated.status != ReminderStatus.RESOLVED) scheduler.schedule(updated)
                        render()
                    }
                    1 -> {
                        val updated = repository.snooze(reminder, ReminderRepository.HOUR)
                        scheduler.cancel(reminder)
                        scheduler.schedule(updated)
                        render()
                    }
                    2 -> {
                        repository.delete(reminder)
                        scheduler.cancel(reminder)
                        render()
                    }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun addLabel(text: String, strong: Boolean) {
        list.addView(TextView(requireContext()).apply {
            this.text = text
            textSize = if (strong) 13f else 15f
            setTextColor(requireContext().getColor(R.color.monk_accent))
            alpha = if (strong) 0.95f else 0.7f
            setPadding(8, 16, 8, 8)
        })
    }

    private fun bucket(reminder: Reminder): Int = when (reminder.effectiveStatus()) {
        ReminderStatus.DUE -> 0
        ReminderStatus.SCHEDULED -> if (reminder.dueAt != null && isToday(reminder.dueAt)) 1 else 2
        ReminderStatus.CAPTURED -> 3
        ReminderStatus.RESOLVED -> 4
    }

    private fun bucketLabel(bucket: Int): String = when (bucket) {
        0 -> getString(R.string.monk_reminders_now)
        1 -> getString(R.string.monk_reminders_today)
        2 -> getString(R.string.monk_reminders_upcoming)
        else -> getString(R.string.monk_reminders_later)
    }

    private fun isToday(timestamp: Long): Boolean {
        val now = Calendar.getInstance()
        val date = Calendar.getInstance().apply { timeInMillis = timestamp }
        return now.get(Calendar.YEAR) == date.get(Calendar.YEAR) && now.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)
    }

    private fun formatDue(timestamp: Long): String = SimpleDateFormat("EEE, d MMM · HH:mm", Locale.getDefault()).format(Date(timestamp))

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 && requireContext().checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            requireActivity().requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 9021)
        }
    }
}
