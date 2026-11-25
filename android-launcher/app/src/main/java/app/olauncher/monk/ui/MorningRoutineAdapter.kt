package app.olauncher.monk.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.recyclerview.widget.RecyclerView
import app.olauncher.R
import app.olauncher.databinding.ItemMorningRoutineBinding
import app.olauncher.helper.dpToPx
import app.olauncher.helper.getColorFromAttr
import app.olauncher.monk.model.RoutineItem

/**
 * Presentation-only adapter. It knows how far each row is from the product-defined current item,
 * but it does not decide what completion means or persist anything.
 */
class MorningRoutineAdapter(
    private val onItemToggled: (RoutineItem) -> Unit,
) : RecyclerView.Adapter<MorningRoutineAdapter.RoutineViewHolder>() {

    private var items: List<RoutineItem> = emptyList()
    private var completedItemIds: Set<String> = emptySet()
    private var currentIndex: Int? = null

    fun submitState(
        items: List<RoutineItem>,
        completedItemIds: Set<String>,
        currentIndex: Int?,
    ) {
        this.items = items
        this.completedItemIds = completedItemIds
        this.currentIndex = currentIndex
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoutineViewHolder =
        RoutineViewHolder(
            ItemMorningRoutineBinding.inflate(LayoutInflater.from(parent.context), parent, false),
        )

    override fun onBindViewHolder(holder: RoutineViewHolder, position: Int) {
        val item = items[position]
        val distance = currentIndex?.let { kotlin.math.abs(position - it) }
        val isCurrent = position == currentIndex
        val checkBox = holder.binding.routineItemCheckBox

        checkBox.setOnCheckedChangeListener(null)
        checkBox.text = item.title
        checkBox.isChecked = item.id in completedItemIds
        checkBox.contentDescription = holder.itemView.context.getString(
            R.string.monk_toggle_routine_item,
            item.title,
        )
        checkBox.textSize = if (isCurrent) 23f else 19f
        checkBox.alpha = when {
            isCurrent -> 1f
            distance == 1 -> 0.72f
            distance != null -> 0.48f
            else -> 0.72f
        }
        checkBox.minHeight = if (isCurrent) 72.dpToPx() else 56.dpToPx()
        checkBox.setTextColor(holder.itemView.context.getColorFromAttr(R.attr.primaryColor))
        checkBox.setOnCheckedChangeListener { _, _ -> onItemToggled(item) }
    }

    override fun getItemCount(): Int = items.size

    class RoutineViewHolder(
        val binding: ItemMorningRoutineBinding,
    ) : RecyclerView.ViewHolder(binding.root)
}
