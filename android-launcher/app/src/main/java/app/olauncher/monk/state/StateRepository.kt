package app.olauncher.monk.state

import android.content.Context
import androidx.core.content.edit
import app.olauncher.data.Prefs
import org.json.JSONArray
import org.json.JSONObject

/**
 * Small local State store. States own copies of the existing Olauncher home slots;
 * switching a State simply loads those slots into the existing HomeFragment surface.
 */
class StateRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun ensureInitialized(launcherPrefs: Prefs) {
        if (prefs.contains(STATES_JSON)) return
        val home = StateDefinition(
            id = HOME_ID,
            name = "HOME",
            setupCompleted = true,
            strictness = 0,
            apps = readHomeSlots(launcherPrefs),
            appCount = launcherPrefs.homeAppsNum,
        )
        saveDefinitions(defaultDefinitions(home))
        prefs.edit { putString(ACTIVE_STATE, HOME_ID) }
    }

    fun definitions(): List<StateDefinition> = decode(prefs.getString(STATES_JSON, null))

    fun activeId(): String = prefs.getString(ACTIVE_STATE, HOME_ID) ?: HOME_ID

    fun active(definitions: List<StateDefinition> = definitions()): StateDefinition =
        definitions.firstOrNull { it.id == activeId() } ?: definitions.first { it.id == HOME_ID }

    fun saveDefinition(definition: StateDefinition) {
        val updated = definitions().filterNot { it.id == definition.id } + definition
        saveDefinitions(updated)
    }

    fun updateState(
        id: String,
        apps: List<StateApp>,
        appCount: Int,
        strictness: Int,
        setupCompleted: Boolean = true,
    ) {
        val current = definitions().firstOrNull { it.id == id } ?: StateDefinition(id, id)
        saveDefinition(current.copy(apps = apps.take(MAX_APPS), appCount = appCount.coerceIn(0, MAX_APPS), strictness = strictness, setupCompleted = setupCompleted))
    }

    /** Capture edits made through the existing Olauncher slot editor. */
    fun syncCurrentHome(launcherPrefs: Prefs) {
        ensureInitialized(launcherPrefs)
        val current = active()
        updateState(
            id = current.id,
            apps = readHomeSlots(launcherPrefs),
            appCount = launcherPrefs.homeAppsNum,
            strictness = current.strictness,
            setupCompleted = current.setupCompleted,
        )
    }

    fun activate(id: String, launcherPrefs: Prefs): StateDefinition? {
        ensureInitialized(launcherPrefs)
        syncCurrentHome(launcherPrefs)
        val target = definitions().firstOrNull { it.id == id } ?: return null
        writeHomeSlots(launcherPrefs, target.apps, target.appCount)
        prefs.edit { putString(ACTIVE_STATE, target.id) }
        return target
    }

    fun readHomeSlots(launcherPrefs: Prefs): List<StateApp> = (1..MAX_APPS).mapNotNull { position ->
        val app = launcherPrefs.slot(position)
        if (app.packageName.isBlank() && app.label.isBlank()) null else app
    }

    private fun writeHomeSlots(launcherPrefs: Prefs, apps: List<StateApp>, appCount: Int) {
        val slots = apps.take(MAX_APPS)
        (1..MAX_APPS).forEach { position -> launcherPrefs.clearSlot(position) }
        slots.forEachIndexed { index, app -> launcherPrefs.writeSlot(index + 1, app) }
        launcherPrefs.homeAppsNum = appCount.coerceIn(0, MAX_APPS)
    }

    private fun defaultDefinitions(home: StateDefinition): List<StateDefinition> = listOf(
        home,
        StateDefinition("GYM", "GYM"),
        StateDefinition("STUDY", "STUDY"),
        StateDefinition("SCHOOL", "SCHOOL"),
        StateDefinition("WORK", "WORK"),
        StateDefinition("SKATEPARK", "SKATEPARK"),
        StateDefinition("SLEEP", "SLEEP"),
    )

    private fun saveDefinitions(definitions: List<StateDefinition>) {
        val array = JSONArray()
        definitions.forEach { definition ->
            val json = JSONObject()
                .put("id", definition.id)
                .put("name", definition.name)
                .put("setupCompleted", definition.setupCompleted)
                .put("strictness", definition.strictness)
                .put("appCount", definition.appCount)
            val apps = JSONArray()
            definition.apps.forEach { app ->
                apps.put(JSONObject()
                    .put("label", app.label)
                    .put("packageName", app.packageName)
                    .put("activityClassName", app.activityClassName ?: "")
                    .put("userString", app.userString)
                    .put("isShortcut", app.isShortcut)
                    .put("shortcutId", app.shortcutId))
            }
            json.put("apps", apps)
            array.put(json)
        }
        prefs.edit { putString(STATES_JSON, array.toString()) }
    }

    private fun decode(raw: String?): List<StateDefinition> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val json = array.getJSONObject(index)
                val appsJson = json.optJSONArray("apps") ?: JSONArray()
                val apps = (0 until appsJson.length()).map { appIndex ->
                    val app = appsJson.getJSONObject(appIndex)
                    StateApp(
                        label = app.optString("label"),
                        packageName = app.optString("packageName"),
                        activityClassName = app.optString("activityClassName").ifBlank { null },
                        userString = app.optString("userString"),
                        isShortcut = app.optBoolean("isShortcut"),
                        shortcutId = app.optString("shortcutId"),
                    )
                }
                StateDefinition(
                    id = json.optString("id"),
                    name = json.optString("name"),
                    setupCompleted = json.optBoolean("setupCompleted"),
                    strictness = json.optInt("strictness"),
                    apps = apps,
                    appCount = json.optInt("appCount", apps.size),
                )
            }.filter { it.id.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    companion object {
        const val HOME_ID = "HOME"
        const val MAX_APPS = 8
        private const val PREFS_NAME = "app.olauncher.monk.states"
        private const val STATES_JSON = "STATES_JSON"
        private const val ACTIVE_STATE = "ACTIVE_STATE"
    }
}

data class StateDefinition(
    val id: String,
    val name: String,
    val setupCompleted: Boolean = false,
    val strictness: Int = 0,
    val apps: List<StateApp> = emptyList(),
    val appCount: Int = apps.size,
)

data class StateApp(
    val label: String,
    val packageName: String,
    val activityClassName: String?,
    val userString: String,
    val isShortcut: Boolean = false,
    val shortcutId: String = "",
)

private fun Prefs.slot(position: Int): StateApp = when (position) {
    1 -> StateApp(appName1, appPackage1, appActivityClassName1, appUser1, isShortcut1, shortcutId1)
    2 -> StateApp(appName2, appPackage2, appActivityClassName2, appUser2, isShortcut2, shortcutId2)
    3 -> StateApp(appName3, appPackage3, appActivityClassName3, appUser3, isShortcut3, shortcutId3)
    4 -> StateApp(appName4, appPackage4, appActivityClassName4, appUser4, isShortcut4, shortcutId4)
    5 -> StateApp(appName5, appPackage5, appActivityClassName5, appUser5, isShortcut5, shortcutId5)
    6 -> StateApp(appName6, appPackage6, appActivityClassName6, appUser6, isShortcut6, shortcutId6)
    7 -> StateApp(appName7, appPackage7, appActivityClassName7, appUser7, isShortcut7, shortcutId7)
    else -> StateApp(appName8, appPackage8, appActivityClassName8, appUser8, isShortcut8, shortcutId8)
}

private fun Prefs.clearSlot(position: Int) {
    writeSlot(position, StateApp("", "", null, "", false, ""))
}

private fun Prefs.writeSlot(position: Int, app: StateApp) {
    when (position) {
        1 -> { appName1 = app.label; appPackage1 = app.packageName; appActivityClassName1 = app.activityClassName; appUser1 = app.userString; isShortcut1 = app.isShortcut; shortcutId1 = app.shortcutId }
        2 -> { appName2 = app.label; appPackage2 = app.packageName; appActivityClassName2 = app.activityClassName; appUser2 = app.userString; isShortcut2 = app.isShortcut; shortcutId2 = app.shortcutId }
        3 -> { appName3 = app.label; appPackage3 = app.packageName; appActivityClassName3 = app.activityClassName; appUser3 = app.userString; isShortcut3 = app.isShortcut; shortcutId3 = app.shortcutId }
        4 -> { appName4 = app.label; appPackage4 = app.packageName; appActivityClassName4 = app.activityClassName; appUser4 = app.userString; isShortcut4 = app.isShortcut; shortcutId4 = app.shortcutId }
        5 -> { appName5 = app.label; appPackage5 = app.packageName; appActivityClassName5 = app.activityClassName; appUser5 = app.userString; isShortcut5 = app.isShortcut; shortcutId5 = app.shortcutId }
        6 -> { appName6 = app.label; appPackage6 = app.packageName; appActivityClassName6 = app.activityClassName; appUser6 = app.userString; isShortcut6 = app.isShortcut; shortcutId6 = app.shortcutId }
        7 -> { appName7 = app.label; appPackage7 = app.packageName; appActivityClassName7 = app.activityClassName; appUser7 = app.userString; isShortcut7 = app.isShortcut; shortcutId7 = app.shortcutId }
        8 -> { appName8 = app.label; appPackage8 = app.packageName; appActivityClassName8 = app.activityClassName; appUser8 = app.userString; isShortcut8 = app.isShortcut; shortcutId8 = app.shortcutId }
    }
}
