package app.vela.ui.map

import app.vela.ui.place.actionRowSizes
import app.vela.ui.place.placeSheetHeights
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AtlasPanelTest {
    @Test fun unfoldedPanelUsesHalfTheWindowAndLeavesRoomForMapControls() {
        assertEquals(420f, mapPanelWidthDp(840, 700), .01f)
        assertEquals(350f, mapPanelWidthDp(700, 840), .01f)
        assertEquals(480f, mapPanelWidthDp(1280, 800), .01f)
        assertEquals(367.08f, mapPanelWidthDp(874, 402), .01f)
    }

    @Test fun placeButtonsHaveBalancedRowsAtPhoneAndLargeTextWidths() {
        assertEquals(listOf(4, 3), actionRowSizes(7, 346, 76, 6))
        assertEquals(listOf(3, 3), actionRowSizes(6, 346, 76, 6))
        assertEquals(listOf(3, 2, 2), actionRowSizes(7, 346, 106, 6))
        assertEquals(listOf(2, 2, 2), actionRowSizes(6, 252, 106, 6))
    }

    @Test fun twoColumnsFitTheLastRowAndGrowWhenMoreActionsLoad() {
        val rows = actionRowSizes(7, 346, 122, 6)
        assertEquals(listOf(2, 2, 2, 1), rows)
        val grid = 14f + 4 * 70f + 3 * 6f
        val header = 108f
        val details = 86f
        val height = placeSheetHeights(750f, false, false, header + grid, details)
        assertTrue(height.minimized >= 36f + header + grid + 20f)
        assertEquals(height.minimized + details, height.peek, .01f)
        assertTrue(height.peek < height.expanded)
        val initial = placeSheetHeights(750f, false, false, header + grid - 76f, details)
        assertTrue(height.peek > initial.peek)
    }

    @Test fun shortAndWideWindowsKeepTheMapAccessible() {
        for (available in listOf(216f, 340f, 690f)) for (sidebar in listOf(false, true)) {
            val height = placeSheetHeights(available, sidebar, false, 416f, 108f)
            assertTrue(height.minimized < height.peek)
            assertTrue(height.peek <= height.expanded)
            assertEquals(if (sidebar) available else available - 60f, height.expanded, .01f)
        }
    }

    @Test fun parkingHasOneStopThatAlsoFitsWrappedActions() {
        val height = placeSheetHeights(700f, false, true, 320f, 63f)
        assertEquals(height.peek, height.minimized, .01f)
        assertEquals(height.peek, height.expanded, .01f)
        assertTrue(height.peek >= 36f + 320f + 63f + 20f)
    }

    @Test fun rowsFitAndRetainEveryAction() {
        for (width in 168..480 step 8) for (minimum in listOf(76, 106, 152)) for (count in 0..9) {
            val rows = actionRowSizes(count, width, minimum, 6)
            assertEquals(count, rows.sum())
            assertTrue(rows.all { it in 1..4 && it * minimum + (it - 1) * 6 <= width })
        }
    }
}
