package com.supernova.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Test

class SwipeMarksTest {

    private val on = SwipeMark()
    private val off = SwipeMark(hidden = true)
    private val app = LauncherItem(id = "a", itemType = ItemType.APP)
    private val both = app.copy(swipeAction = "u", swipeActionDown = "d")
    private val folder = LauncherItem(id = "f", itemType = ItemType.FOLDER, swipeToOpen = true)

    @Test
    fun anIconWithNoSwipeHasNoMark() {
        assertFalse(SwipeMarks.of(app).any)
    }

    @Test
    fun eachSwipeHasItsOwnMark() {
        assertEquals(SwipeMarks(up = on, down = null), SwipeMarks.of(app.copy(swipeAction = "u")))
        assertEquals(SwipeMarks(up = null, down = on), SwipeMarks.of(app.copy(swipeActionDown = "d")))
        assertEquals(SwipeMarks(up = on, down = on), SwipeMarks.of(both))
    }

    @Test
    fun eachMarkIsHiddenOnItsOwn() {
        assertEquals(SwipeMarks(up = null, down = on), SwipeMarks.of(both.copy(swipeMark = off)))
        assertEquals(SwipeMarks(up = on, down = null), SwipeMarks.of(both.copy(swipeMarkDown = off)))
    }

    @Test
    fun eachMarkKeepsItsOwnColor() {
        val red = SwipeMark(color = "#FFE53935")
        assertEquals(SwipeMarks(up = red, down = on), SwipeMarks.of(both.copy(swipeMark = red)))
        assertEquals(SwipeMarks(up = on, down = red), SwipeMarks.of(both.copy(swipeMarkDown = red)))
    }

    @Test
    fun aSwipeToOpenFolderHasTheUpMark() {
        assertEquals(SwipeMarks(up = on, down = null), SwipeMarks.of(folder))
        assertFalse(SwipeMarks.of(folder.copy(swipeMark = off)).any)
    }

    @Test
    fun allHiddenSwitchesOffTheMarksThatShowAndLeavesTheRestAlone() {
        val red = both.copy(id = "r", swipeMark = SwipeMark(color = "#FFE53935"))
        val hidden = SwipeMarks.allHidden(LauncherModel(items = listOf(app, red, folder))).items
        assertSame(app, hidden[0])
        assertFalse(SwipeMarks.of(hidden[1]).any)
        assertEquals("a color stays for when it is back on", "#FFE53935", hidden[1].swipeMark.color)
        assertFalse(SwipeMarks.of(hidden[2]).any)
    }
}
