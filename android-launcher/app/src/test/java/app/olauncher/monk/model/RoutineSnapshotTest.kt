package app.olauncher.monk.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoutineSnapshotTest {

    private val definition = RoutineDefinition(
        id = "morning",
        title = "Morning",
        items = listOf(
            RoutineItem("one", "One"),
            RoutineItem("two", "Two"),
            RoutineItem("three", "Three"),
        ),
    )

    @Test
    fun `current item is first incomplete item in sequence`() {
        val snapshot = RoutineSnapshot(definition, completedItemIds = setOf("one"))

        assertEquals(1, snapshot.currentIncompleteIndex)
        assertEquals("two", snapshot.currentItem?.id)
    }

    @Test
    fun `completed items remain inspectable while no current item remains`() {
        val snapshot = RoutineSnapshot(
            definition,
            completedItemIds = definition.items.map { it.id }.toSet(),
        )

        assertNull(snapshot.currentIncompleteIndex)
        assertNull(snapshot.currentItem)
        assertEquals(3, snapshot.completedCount)
    }
}
