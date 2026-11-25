package app.olauncher.monk.model

enum class MonkBackgroundOption(val persistedValue: Int) {
    PURE_BLACK(0),
    MATRIX(1),
    DEFAULT_GALAXY(2),
    ;

    companion object {
        fun fromPersistedValue(value: Int): MonkBackgroundOption =
            values().firstOrNull { it.persistedValue == value } ?: DEFAULT_GALAXY
    }
}
