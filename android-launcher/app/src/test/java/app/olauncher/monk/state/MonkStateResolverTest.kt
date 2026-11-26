package app.olauncher.monk.state

import app.olauncher.monk.data.MorningRoutineStateSource
import app.olauncher.monk.model.MonkHomeState
import org.junit.Assert.assertEquals
import org.junit.Test

class MonkStateResolverTest {

    @Test
    fun `routes to morning routine while it remains incomplete`() {
        val resolver = MonkStateResolver(
            FakeMorningRoutineStateSource(isComplete = false),
            isMorningWindowOpen = { true },
        )

        assertEquals(MonkHomeState.MORNING_ROUTINE, resolver.resolve())
    }

    @Test
    fun `routes to normal launcher after morning routine completes`() {
        val resolver = MonkStateResolver(
            FakeMorningRoutineStateSource(isComplete = true),
            isMorningWindowOpen = { true },
        )

        assertEquals(MonkHomeState.LAUNCHER, resolver.resolve())
    }

    @Test
    fun `keeps normal launcher before morning window`() {
        val resolver = MonkStateResolver(
            FakeMorningRoutineStateSource(isComplete = false),
            isMorningWindowOpen = { false },
        )

        assertEquals(MonkHomeState.LAUNCHER, resolver.resolve())
    }

    private class FakeMorningRoutineStateSource(
        private val isComplete: Boolean,
    ) : MorningRoutineStateSource {
        override fun isMorningRoutineComplete(): Boolean = isComplete
    }
}
