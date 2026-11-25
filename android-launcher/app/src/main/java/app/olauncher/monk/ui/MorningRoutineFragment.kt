package app.olauncher.monk.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import app.olauncher.R
import app.olauncher.databinding.FragmentMorningRoutineBinding
import app.olauncher.helper.dpToPx
import app.olauncher.helper.getColorFromAttr
import app.olauncher.monk.model.RoutineSnapshot
import app.olauncher.ui.BaseFragment
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Contextual routine surface. Product state remains in the ViewModel/repository; this class owns
 * only presentation wiring, safe-area handling, and the non-aggressive auto-alignment policy.
 */
class MorningRoutineFragment : BaseFragment() {

    private var _binding: FragmentMorningRoutineBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MorningRoutineViewModel
    private lateinit var routineAdapter: MorningRoutineAdapter
    private var previousCurrentItemId: String? = null
    private var baselinePadding: InsetsPadding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentMorningRoutineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[MorningRoutineViewModel::class.java]
        routineAdapter = MorningRoutineAdapter { item -> viewModel.toggleItem(item.id) }

        binding.routineItems.layoutManager = LinearLayoutManager(requireContext())
        binding.routineItems.adapter = routineAdapter
        binding.editRoutine.setOnClickListener { showRoutineEditor() }
        updateMorningDate()

        installInsetHandling()
        viewModel.routine.observe(viewLifecycleOwner) { snapshot -> render(snapshot) }
        viewModel.completionEvent.observe(viewLifecycleOwner) { navigateToLauncher() }
        viewModel.load()
    }

    override fun onResume() {
        super.onResume()
        updateMorningDate()
    }

    private fun updateMorningDate() {
        if (_binding != null) {
            binding.morningDate.text = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
        }
    }

    private fun installInsetHandling() {
        baselinePadding = InsetsPadding(
            start = binding.root.paddingStart,
            top = binding.root.paddingTop,
            end = binding.root.paddingEnd,
            bottom = binding.root.paddingBottom,
        )
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            val baseline = baselinePadding ?: InsetsPadding(0, 0, 0, 0)
            root.updatePadding(
                left = baseline.start + bars.left,
                top = baseline.top + bars.top,
                right = baseline.end + bars.right,
                bottom = baseline.bottom + bars.bottom,
            )
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun render(snapshot: RoutineSnapshot) {
        binding.progressText.text = getString(
            R.string.monk_progress,
            snapshot.completedCount,
            snapshot.totalCount,
        )
        binding.progressIndicator.max = snapshot.totalCount.coerceAtLeast(1)
        binding.progressIndicator.progress = snapshot.completedCount
        binding.progressIndicator.contentDescription = binding.progressText.text
        binding.emptyRoutine.visibility = if (snapshot.definition.items.isEmpty()) View.VISIBLE else View.GONE
        binding.routineItems.visibility = if (snapshot.definition.items.isEmpty()) View.GONE else View.VISIBLE

        routineAdapter.submitState(
            items = snapshot.definition.items,
            completedItemIds = snapshot.completedItemIds,
            currentIndex = snapshot.currentIncompleteIndex,
        )

        val currentItemId = snapshot.currentItem?.id
        if (currentItemId != null && currentItemId != previousCurrentItemId) {
            binding.routineItems.post { alignCurrentItem(snapshot) }
        }
        previousCurrentItemId = currentItemId
    }

    /** Align only when product state advances; manual scroll is otherwise left alone. */
    private fun alignCurrentItem(snapshot: RoutineSnapshot) {
        val position = snapshot.currentIncompleteIndex ?: return
        val layoutManager = binding.routineItems.layoutManager as? LinearLayoutManager ?: return
        val targetOffset = (binding.routineItems.height / 2) - (72.dpToPx() / 2)
        layoutManager.scrollToPositionWithOffset(position, targetOffset.coerceAtLeast(20.dpToPx()))
    }

    private fun showRoutineEditor() {
        val currentTitles = viewModel.routine.value
            ?.definition
            ?.items
            ?.joinToString(separator = "\n") { it.title }
            .orEmpty()
        val editor = EditText(requireContext()).apply {
            setText(currentTitles)
            setTextColor(requireContext().getColorFromAttr(R.attr.primaryColor))
            setHintTextColor(requireContext().getColorFromAttr(R.attr.primaryColorTrans50))
            hint = getString(R.string.monk_routine_editor_hint)
            minLines = 5
            maxLines = 10
            isSingleLine = false
            textSize = 18f
            setSelectAllOnFocus(false)
        }
        val container = FrameLayout(requireContext()).apply {
            val horizontalPadding = 24.dpToPx()
            setPadding(horizontalPadding, 0, horizontalPadding, 0)
            addView(
                editor,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ),
            )
        }

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.monk_edit_routine)
            .setMessage(R.string.monk_routine_editor_description)
            .setView(container)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save) { _, _ ->
                viewModel.updateItems(editor.text.toString().lines())
            }
            .show()
    }

    private fun navigateToLauncher() {
        if (!isAdded) return
        findNavController().navigate(R.id.action_morningRoutineFragment_to_mainFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        baselinePadding = null
    }

    private data class InsetsPadding(
        val start: Int,
        val top: Int,
        val end: Int,
        val bottom: Int,
    )
}
