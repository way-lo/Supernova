package com.supernova.launcher.ui

import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import com.supernova.launcher.R
import com.supernova.launcher.data.SwipeMark
import com.supernova.launcher.databinding.RowSwipeMarkBinding
import com.supernova.launcher.databinding.SheetAppEditBinding
import com.supernova.launcher.ui.settings.ColorPick
import com.supernova.launcher.ui.settings.ColorSheet
import com.supernova.launcher.ui.theme.PaletteFactory
import com.supernova.launcher.ui.theme.ThemeEngine

// The Edit sheet's rows under Swipe up and Swipe down: whether that swipe's
// mark shows on this icon, and in which color. Each is there only while its
// swipe does something and "Mark icons with swipe actions" is on, and saves
// at once, as the swipe rows do.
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

    // What a mark with no color of its own is drawn in on the home screen.
    private fun defaultColor(): Int =
        LabelStyler.parseColor(viewModel.state.value.prefs.labelColor, context.getColor(R.color.onWallpaper))

    private fun dot(color: Int): Drawable = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
        setStroke(context.dp(1), context.getColor(R.color.settingsDivider))
        setSize(context.dp(DOT_DP), context.dp(DOT_DP))
    }

    private inner class Row(val binding: RowSwipeMarkBinding, saved: SwipeMark?, private val down: Boolean) {
        private val colorTitle = if (down) R.string.swipe_down_mark_color else R.string.swipe_up_mark_color
        private var mark = saved ?: SwipeMark()
        private val save = Runnable { viewModel.setSwipeMark(itemId, mark, down) }

        init {
            binding.markSwitch.contentDescription =
                context.getString(if (down) R.string.swipe_down_show_mark else R.string.swipe_up_show_mark)
            binding.markSwitch.isChecked = !mark.hidden
            binding.markSwitch.setOnCheckedChangeListener { _, checked -> change(mark.copy(hidden = !checked)) }
            // The whole row toggles it, as the sheet's other switch rows do.
            binding.root.setOnClickListener { binding.markSwitch.toggle() }
            binding.markColor.contentDescription = context.getString(colorTitle)
            binding.markColor.setOnClickListener { pickColor() }
            showColor()
        }

        // The color sheet's sliders send every color they pass over, and each
        // save writes the whole layout: it waits until they stop.
        private fun change(to: SwipeMark, saveDelay: Long = 0L) {
            mark = to
            showColor()
            binding.root.removeCallbacks(save)
            binding.root.postDelayed(save, saveDelay)
        }

        // A mark that doesn't show has no color to pick.
        private fun showColor() {
            binding.markColor.isInvisible = mark.hidden
            binding.markColor.setImageDrawable(dot(LabelStyler.parseColor(mark.color, defaultColor())))
        }

        private fun pickColor() {
            val prefs = viewModel.state.value.prefs
            val palette = PaletteFactory.resolve(
                context, prefs.paletteSource, prefs.paletteSeed, ThemeEngine.accentColor(context, prefs.accentColor)
            )
            ColorSheet(context, palette, ColorPick(colorTitle, mark.color, defaultColor())).show {
                change(mark.copy(color = it), SAVE_DELAY_MS)
            }
        }
    }

    private companion object {
        const val DOT_DP = 24
        const val SAVE_DELAY_MS = 250L
    }
}
