package app.olauncher.monk.model

/** The four launcher gesture directions exposed by Monk Mode. */
enum class MonkGestureDirection {
    UP,
    DOWN,
    LEFT,
    RIGHT,
}

/** Actions backed by capabilities already provided by Olauncher. */
enum class MonkGestureAction(val persistedValue: Int) {
    SEARCH(1),
    APP_DRAWER(2),
    NOTIFICATIONS(3),
    LAUNCH_APP(4),
    STATES(5),
    REMINDERS(6),
    ;

    companion object {
        fun fromPersistedValue(value: Int): MonkGestureAction =
            values().firstOrNull { it.persistedValue == value } ?: APP_DRAWER
    }
}

data class MonkGestureAppTarget(
    val label: String,
    val packageName: String,
    val activityClassName: String?,
    val userString: String,
    val isShortcut: Boolean,
    val shortcutId: String,
)
