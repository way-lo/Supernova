package com.supernova.launcher.ui

import androidx.core.view.isVisible
import com.supernova.launcher.R
import com.supernova.launcher.data.SwipeMark
import com.supernova.launcher.databinding.RowSwipeMarkBinding
import com.supernova.launcher.databinding.SheetAppEditBinding

// The Edit sheet's rows under Swipe up and Swipe down: whether that swipe's
// mark shows on this icon. Each is there only while its swipe does something
// and "Mark icons with swipe actions" is on, and saves at once, as the swipe
// rows do.
internal class SwipeMarkRows(
    binding: SheetAppEditBinding,
    private val viewModel: LauncherViewModel,
    private val itemId: String
) {
    private val context = binding.root.context
    private val item = viewModel.state.value.model.items.firstOrNull { it.id == itemId }
    private val upRow = Row(binding.swipeUpMark, item?.swipeMark, down = false)
    private val downRow = Row(binding.swipeDownMark, item?.swipeMarkDown, down = true)

    // up and down: whether that swipe does something now.
    fun render(up: Boolean, down: Boolean) {
        val prefs = viewModel.state.value.prefs
        // A locked desktop hides the swipe rows, and these with them.
        val marksOn = prefs.iconSwipeIndicator && !prefs.desktopLocked
        upRow.binding.root.isVisible = marksOn && up
        downRow.binding.root.isVisible = marksOn && down
    }

    private inner class Row(val binding: RowSwipeMarkBinding, saved: SwipeMark?, private val down: Boolean) {
        private var mark = saved ?: SwipeMark()

        init {
            binding.markSwitch.contentDescription =
                context.getString(if (down) R.string.swipe_down_show_mark else R.string.swipe_up_show_mark)
            binding.markSwitch.isChecked = !mark.hidden
            binding.markSwitch.setOnCheckedChangeListener { _, checked ->
                mark = mark.copy(hidden = !checked)
                viewModel.setSwipeMark(itemId, mark, down)
            }
            // The whole row toggles it, as the sheet's other switch rows do.
            binding.root.setOnClickListener { binding.markSwitch.toggle() }
        }
    }
}
