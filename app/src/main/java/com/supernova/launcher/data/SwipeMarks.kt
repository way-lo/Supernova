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
// the icon's Edit on; "Mark icons with swipe actions" turns them all off.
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
    }
}
