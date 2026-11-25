package app.olauncher.monk.data

import android.content.Context
import androidx.core.content.edit
import app.olauncher.monk.model.RoutineDefinition
import app.olauncher.monk.model.RoutineItem
import app.olauncher.monk.model.RoutineSnapshot
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Local persistence boundary for the first Monk Mode routine.
 *
 * This deliberately uses a separate preferences file from Olauncher's [app.olauncher.data.Prefs].
 * Future routine history can migrate behind this repository to Room or DataStore without coupling
 * Monk Mode state to launcher configuration.
 */
class MorningRoutineRepository(context: Context) : MorningRoutineStateSource {

    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun snapshot(): RoutineSnapshot {
        val definition = loadDefinition()
        val validIds = definition.items.map { it.id }.toSet()
        val completedIds = if (preferences.getString(KEY_COMPLETED_DATE, null) == todayKey()) {
            preferences.getStringSet(KEY_COMPLETED_ITEM_IDS, emptySet())
        } else {
            emptySet()
        }
            .orEmpty()
            .filterTo(mutableSetOf()) { it in validIds }
        return RoutineSnapshot(definition, completedIds)
    }

    override fun isMorningRoutineComplete(): Boolean = snapshot().isComplete

    fun toggleItem(itemId: String): RoutineSnapshot {
        val current = snapshot()
        if (current.definition.items.none { it.id == itemId }) return current

        val updatedCompletedIds = current.completedItemIds.toMutableSet()
        if (!updatedCompletedIds.add(itemId)) updatedCompletedIds.remove(itemId)
        saveCompletedItemIds(updatedCompletedIds)
        return snapshot()
    }

    /**
     * Replaces the editable checklist. A new definition begins unchecked so that completed
     * state is never incorrectly attributed to changed routine steps.
     */
    fun updateItems(titles: List<String>): RoutineSnapshot {
        val uniqueTitles = linkedSetOf<String>()
        titles.map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { uniqueTitles.add(it) }

        val items = uniqueTitles.mapIndexed { index, title ->
            RoutineItem(
                id = "morning_${index}_${title.lowercase(Locale.ROOT).hashCode()}",
                title = title,
            )
        }

        val encodedItems = JSONArray().apply {
            items.forEach { item ->
                put(JSONObject().apply {
                    put(JSON_ID, item.id)
                    put(JSON_TITLE, item.title)
                })
            }
        }

        preferences.edit {
            putString(KEY_ITEMS, encodedItems.toString())
            remove(KEY_COMPLETED_ITEM_IDS)
            remove(KEY_COMPLETED_DATE)
        }
        return snapshot()
    }

    fun resetProgress(): RoutineSnapshot {
        preferences.edit {
            remove(KEY_COMPLETED_ITEM_IDS)
            remove(KEY_COMPLETED_DATE)
        }
        return snapshot()
    }

    private fun loadDefinition(): RoutineDefinition {
        val encodedItems = preferences.getString(KEY_ITEMS, null) ?: return defaultDefinition()
        return try {
            val itemsJson = JSONArray(encodedItems)
            val items = buildList {
                for (index in 0 until itemsJson.length()) {
                    val itemJson = itemsJson.getJSONObject(index)
                    val id = itemJson.optString(JSON_ID)
                    val title = itemJson.optString(JSON_TITLE).trim()
                    if (id.isNotBlank() && title.isNotBlank()) add(RoutineItem(id, title))
                }
            }
            RoutineDefinition(MORNING_ROUTINE_ID, MORNING_TITLE, items)
        } catch (_: Exception) {
            defaultDefinition()
        }
    }

    private fun defaultDefinition(): RoutineDefinition = RoutineDefinition(
        id = MORNING_ROUTINE_ID,
        title = MORNING_TITLE,
        items = DEFAULT_TITLES.mapIndexed { index, title ->
            RoutineItem("morning_default_$index", title)
        },
    )

    private fun saveCompletedItemIds(itemIds: Set<String>) {
        preferences.edit {
            putStringSet(KEY_COMPLETED_ITEM_IDS, itemIds)
            putString(KEY_COMPLETED_DATE, todayKey())
        }
    }

    private fun todayKey(): String = SimpleDateFormat(DATE_PATTERN, Locale.ROOT).format(Date())

    private companion object {
        const val PREFERENCES_NAME = "monk_mode_routines"
        const val KEY_ITEMS = "morning_routine_items"
        const val KEY_COMPLETED_ITEM_IDS = "morning_completed_item_ids"
        const val KEY_COMPLETED_DATE = "morning_completed_date"
        const val DATE_PATTERN = "yyyy-MM-dd"
        const val MORNING_ROUTINE_ID = "morning"
        const val MORNING_TITLE = "Morning"
        const val JSON_ID = "id"
        const val JSON_TITLE = "title"
        val DEFAULT_TITLES = listOf(
            "Drink water",
            "Wash and get ready",
            "Pack what you need",
            "Choose the first useful action",
        )
    }
}

/**
 * Small interface that allows state resolution to remain testable and later accept richer
 * evidence providers instead of depending directly on Android storage.
 */
interface MorningRoutineStateSource {
    fun isMorningRoutineComplete(): Boolean
}
