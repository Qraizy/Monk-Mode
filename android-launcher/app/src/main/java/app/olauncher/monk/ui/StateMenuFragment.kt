package app.olauncher.monk.ui

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import app.olauncher.MainViewModel
import app.olauncher.R
import app.olauncher.data.Prefs
import app.olauncher.monk.state.StateDefinition
import app.olauncher.monk.state.StateRepository
import app.olauncher.ui.BaseFragment

/** Manual v0.1 State picker. It deliberately reuses the existing Home slot editor after switching. */
class StateMenuFragment : BaseFragment() {
    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var prefs: Prefs
    private lateinit var repository: StateRepository
    private lateinit var list: LinearLayout

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        prefs = Prefs(requireContext())
        repository = StateRepository(requireContext())
        repository.ensureInitialized(prefs)

        list = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28)
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
        return list
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        render()
    }

    private fun render() {
        list.removeAllViews()
        val active = repository.active()
        addText(getString(R.string.monk_states), 22, true, null)
        addText(getString(R.string.monk_state_menu_hint), 13, false, null)
        addText(getString(R.string.monk_state_current, active.name), 13, false, null)

        repository.definitions().forEach { state ->
            val suffix = when {
                state.id == active.id -> "  •  ACTIVE"
                !state.setupCompleted -> "  •  NOT SET UP"
                else -> ""
            }
            addText(state.name + suffix, 18, state.id == active.id, View.OnClickListener { choose(state) })
        }

        addText(getString(R.string.monk_state_edit_active), 15, false, View.OnClickListener {
            findNavController().popBackStack(R.id.mainFragment, false)
            requireContext().getString(R.string.monk_state_edit_active).let {
                android.widget.Toast.makeText(requireContext(), it, android.widget.Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun choose(state: StateDefinition) {
        if (!state.setupCompleted && state.id != StateRepository.HOME_ID) {
            showSetup(state)
            return
        }
        activate(state)
    }

    private fun showSetup(state: StateDefinition) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.monk_state_setup_title, state.name))
            .setMessage(R.string.monk_state_setup_message)
            .setPositiveButton(R.string.monk_state_use_home_apps) { _, _ ->
                showStrictness(state, useCurrentHome = true)
            }
            .setNegativeButton(R.string.monk_state_start_empty) { _, _ ->
                showStrictness(state, useCurrentHome = false)
            }
            .setNeutralButton(R.string.cancel, null)
            .show()
    }

    private fun showStrictness(state: StateDefinition, useCurrentHome: Boolean) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.monk_state_focus_title, state.name))
            .setMessage(R.string.monk_state_focus_message)
            .setPositiveButton(R.string.monk_state_open_focus) { _, _ ->
                val apps = if (useCurrentHome) repository.readHomeSlots(prefs) else emptyList()
                repository.updateState(state.id, apps, if (useCurrentHome) prefs.homeAppsNum else 0, 0)
                activate(repository.definitions().first { it.id == state.id })
            }
            .setNegativeButton(R.string.monk_state_focused) { _, _ ->
                val apps = if (useCurrentHome) repository.readHomeSlots(prefs) else emptyList()
                repository.updateState(state.id, apps, if (useCurrentHome) prefs.homeAppsNum else 0, 1)
                activate(repository.definitions().first { it.id == state.id })
            }
            .setNeutralButton(R.string.cancel, null)
            .show()
    }

    private fun activate(state: StateDefinition) {
        repository.activate(state.id, prefs)
        viewModel.refreshHome(true)
        findNavController().popBackStack(R.id.mainFragment, false)
        android.widget.Toast.makeText(
            requireContext(),
            getString(R.string.monk_state_ready, state.name),
            android.widget.Toast.LENGTH_SHORT,
        ).show()
    }

    private fun addText(text: String, size: Int, emphasized: Boolean, listener: View.OnClickListener?) {
        val view = TextView(requireContext()).apply {
            this.text = text
            textSize = size.toFloat()
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 18, 8, 18)
            setTextColor(if (emphasized) requireContext().getColor(app.olauncher.R.color.monk_accent) else requireContext().getColor(app.olauncher.R.color.white))
            typeface = if (emphasized) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.DEFAULT
            isClickable = listener != null
            setOnClickListener(listener)
        }
        list.addView(view, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }
}
