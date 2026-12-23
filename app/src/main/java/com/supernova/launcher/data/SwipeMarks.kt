package com.supernova.launcher.data

import kotlinx.serialization.Serializable

// One swipe's mark on an icon, as the icon's Edit sets it.
@Serializable
data class SwipeMark(
    // Switched off: the swipe still works, with no mark.
    val hidden: Boolean = false,
    // "" = the labels' color; else #AARRGGBB.
    val color: String = ""
)

// The marks an icon shows: over it for a swipe up, under it for a swipe
// down, null for none. Each needs something on that swipe and its switch in
// the icon's Edit on.
data class SwipeMarks(val up: SwipeMark?, val down: SwipeMark?) {

    val any: Boolean get() = up != null || down != null

    companion object {
        fun of(item: LauncherItem): SwipeMarks {
            // A swipe-to-open folder's swipe up is its own.
            val opensOnSwipe = item.itemType == ItemType.FOLDER && item.swipeToOpen
            return SwipeMarks(
                up = item.swipeMark.takeIf { !it.hidden && (item.swipeAction != null || opensOnSwipe) },
                down = item.swipeMarkDown.takeIf { !it.hidden && item.swipeActionDown != null }
            )
        }

        // The marks of every icon that shows one switched off, once: what the
        // retired "Mark icons with swipe actions" setting did while off, made
        // each icon's own (#704).
        fun allHidden(current: LauncherModel): LauncherModel = current.copy(
            items = current.items.map {
                if (!of(it).any) return@map it
                it.copy(
                    swipeMark = it.swipeMark.copy(hidden = true),
                    swipeMarkDown = it.swipeMarkDown.copy(hidden = true)
                )
            }
        )
    }
}
