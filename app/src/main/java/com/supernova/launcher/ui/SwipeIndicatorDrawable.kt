package com.supernova.launcher.ui

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable
import androidx.core.graphics.ColorUtils
import com.supernova.launcher.data.SwipeMark
import com.supernova.launcher.data.SwipeMarks

// The marks on an icon that has a swipe action bound to it. An icon swipe is
// otherwise invisible - nothing about the icon says a flick will do anything -
// so a short bar marks it: a rounded line across the icon box, drawn over the
// icon as its foreground so it costs no layout and never moves the label.
//
// The bar is on the side the swipe goes to: across the top for a swipe up,
// across the bottom for a swipe down, and both for an icon with both. Each is
// in the color its Edit gave it, or in defaultColor, the labels'.
class SwipeIndicatorDrawable(
    density: Float,
    defaultColor: Int,
    marks: SwipeMarks
) : Drawable() {

    // A bar's color, and an edge under it in the opposite shade, because the
    // mark is drawn over the wallpaper as often as over an icon: a plain
    // light bar disappears on a pale one, and a dark one on a dark one.
    private class Bar(color: Int) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            val alpha = EDGE_ALPHA * Color.alpha(color) / MAX_ALPHA
            this.color = ColorUtils.setAlphaComponent(PressScale.contrast(color), alpha)
        }

        constructor(mark: SwipeMark, defaultColor: Int) : this(LabelStyler.parseColor(mark.color, defaultColor))
    }

    private val up = marks.up?.let { Bar(it, defaultColor) }
    private val down = marks.down?.let { Bar(it, defaultColor) }

    private val thickness = 2f * density
    private val inset = 1f * density
    private val rect = RectF()

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        up?.let { drawBar(canvas, it, b.top + inset) }
        down?.let { drawBar(canvas, it, b.bottom - thickness - inset) }
    }

    private fun drawBar(canvas: Canvas, bar: Bar, top: Float) {
        val b = bounds
        // A third of the icon's width, centred: wide enough to read as
        // deliberate, narrow enough not to look like an underline.
        val width = b.width() / 3f
        val left = b.exactCenterX() - width / 2f
        rect.set(left, top, left + width, top + thickness)
        val radius = thickness / 2f
        canvas.drawRoundRect(
            rect.left, rect.top + inset, rect.right, rect.bottom + inset, radius, radius, bar.edge
        )
        canvas.drawRoundRect(rect, radius, radius, bar.fill)
    }

    override fun setAlpha(alpha: Int) {
        listOfNotNull(up, down).forEach { it.fill.alpha = alpha }
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        listOfNotNull(up, down).forEach { it.fill.colorFilter = colorFilter }
    }

    @Deprecated("Deprecated in Drawable", ReplaceWith("PixelFormat.TRANSLUCENT"))
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    private companion object {
        const val EDGE_ALPHA = 90
        const val MAX_ALPHA = 255
    }
}
