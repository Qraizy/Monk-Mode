package app.olauncher.monk.model

/**
 * A contextual surface that may replace the ordinary launcher home screen.
 *
 * New states can be added here without changing Olauncher's app discovery or
 * launching implementation.
 */
enum class MonkHomeState {
    MORNING_ROUTINE,
    LAUNCHER,
}

data class RoutineItem(
    val id: String,
    val title: String,
)

data class RoutineDefinition(
    val id: String,
    val title: String,
    val items: List<RoutineItem>,
)

data class RoutineSnapshot(
    val definition: RoutineDefinition,
    val completedItemIds: Set<String>,
) {
    val completedCount: Int
        get() = definition.items.count { it.id in completedItemIds }

    val totalCount: Int
        get() = definition.items.size

    val isComplete: Boolean
        get() = totalCount > 0 && completedCount == totalCount

    /** The next required incomplete item in sequence, or null when the routine is complete/empty. */
    val currentIncompleteIndex: Int?
        get() = definition.items.indexOfFirst { it.id !in completedItemIds }
            .takeIf { it >= 0 }

    val currentItem: RoutineItem?
        get() = currentIncompleteIndex?.let { definition.items[it] }

    fun isItemComplete(item: RoutineItem): Boolean = item.id in completedItemIds
}
