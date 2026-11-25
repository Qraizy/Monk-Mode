package app.olauncher.monk.state

import app.olauncher.monk.data.MorningRoutineStateSource
import app.olauncher.monk.model.MonkHomeState
import java.util.Calendar

/**
 * Selects the contextual home experience without taking ownership of the launcher itself.
 *
 * This first resolver intentionally has one explicit transition rule. Future resolvers for
 * schedules, manual state selection, habits, and interventions can be composed here.
 */
class MonkStateResolver(
    private val morningRoutineStateSource: MorningRoutineStateSource,
    private val isMorningWindowOpen: () -> Boolean = {
        Calendar.getInstance().get(Calendar.HOUR_OF_DAY) >= MORNING_START_HOUR
    },
) {
    fun resolve(): MonkHomeState = if (!isMorningWindowOpen() || morningRoutineStateSource.isMorningRoutineComplete()) {
        MonkHomeState.LAUNCHER
    } else {
        MonkHomeState.MORNING_ROUTINE
    }

    private companion object {
        const val MORNING_START_HOUR = 7
    }
}
