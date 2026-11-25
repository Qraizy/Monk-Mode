package app.olauncher.monk.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import app.olauncher.R
import app.olauncher.monk.data.MorningRoutineRepository
import app.olauncher.monk.model.MonkHomeState
import app.olauncher.monk.state.MonkStateResolver
import app.olauncher.ui.BaseFragment

/**
 * Navigation gate between Monk Mode's contextual states and the preserved Olauncher home screen.
 */
class MonkModeHostFragment : BaseFragment() {

    private var routed = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = inflater.inflate(R.layout.fragment_monk_mode_host, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        routeToCurrentState()
    }

    private fun routeToCurrentState() {
        if (routed) return
        routed = true

        val resolver = MonkStateResolver(MorningRoutineRepository(requireContext()))
        val action = when (resolver.resolve()) {
            MonkHomeState.MORNING_ROUTINE -> R.id.action_monkModeHostFragment_to_morningRoutineFragment
            MonkHomeState.LAUNCHER -> R.id.action_monkModeHostFragment_to_mainFragment
        }
        findNavController().navigate(action)
    }
}
