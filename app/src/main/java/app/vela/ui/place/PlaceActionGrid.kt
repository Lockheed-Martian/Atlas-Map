package app.vela.ui.place

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

internal const val PLACE_HANDLE_DP = 36
internal const val PLACE_BOTTOM_INSET_DP = 12
internal const val PLACE_BODY_PADDING_DP = 20

internal data class PlaceSheetHeights(val minimized: Float, val peek: Float, val expanded: Float)

/** All sizes are in dp. Fit complete rows before showing any of the photo gallery. */
internal fun placeSheetHeights(
    available: Float,
    sidebar: Boolean,
    parking: Boolean,
    headerAndActions: Float,
    details: Float,
): PlaceSheetHeights {
    val compact = PLACE_HANDLE_DP + headerAndActions + PLACE_BODY_PADDING_DP
    val withDetails = compact + details
    if (parking) {
        val height = withDetails.coerceAtLeast(236f).coerceAtMost(available)
        return PlaceSheetHeights(height, height, height)
    }
    val defaultPeek = if (sidebar) {
        available * .68f
    } else {
        minOf(available * .56f, (available - 232f).coerceAtLeast(available * .48f))
    }
    // Preserve the horizontal controls above an expanded phone card. On short windows
    // the body can still scroll when even the tallest card cannot hold every row.
    val expanded = if (sidebar) available else (available - 60f).coerceAtLeast(defaultPeek)
    // The fixed 12dp inset is part of the 20dp below the last row. Leaving only
    // 8dp inside the scrolling viewport keeps the next photo strip out of view.
    val peek = maxOf(defaultPeek, withDetails, compact + PLACE_BOTTOM_INSET_DP).coerceAtMost(expanded)
    val defaultMin = (available * .26f).coerceAtLeast(190f).coerceAtMost(available * .44f)
    // The fold interpolates between these stops, so they must remain distinct.
    val minimized = maxOf(defaultMin, compact).coerceAtMost((peek - PLACE_BOTTOM_INSET_DP).coerceAtLeast(0f))
    return PlaceSheetHeights(minimized, peek, expanded)
}

/** Balance rows to avoid a lone last button when possible. Six actions fit in two rows of three. */
internal fun actionRowSizes(count: Int, width: Int, minCell: Int, gap: Int): List<Int> {
    if (count == 0) return emptyList()
    val columns = ((width + gap) / (minCell + gap)).coerceIn(1, 4)
    val rows = (count + columns - 1) / columns
    return List(rows) { count / rows + if (it < count % rows) 1 else 0 }
}

@Composable
internal fun PlaceActionGrid(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier.fillMaxWidth().padding(top = 14.dp)) { actions, constraints ->
        val gap = 6.dp.roundToPx()
        val width = constraints.maxWidth
        val minimum = (76.dp.toPx() * fontScale.coerceAtLeast(1f)).toInt()
        val rows = actionRowSizes(actions.size, width, minimum, gap)
        var start = 0
        val cells = rows.map { count ->
            val cellWidth = (width - gap * (count - 1)) / count
            val row = actions.subList(start, start + count)
            start += count
            // Match heights within a row even when a translated label wraps.
            val height = maxOf(54.dp.roundToPx(), row.maxOf { it.minIntrinsicHeight(cellWidth) })
            row.map { it.measure(Constraints.fixed(cellWidth, height)) }
        }
        val height = cells.sumOf { it.first().height } + gap * (cells.size - 1).coerceAtLeast(0)
        layout(width, height) {
            var y = 0
            for (row in cells) {
                row.forEachIndexed { index, cell -> cell.placeRelative(index * (cell.width + gap), y) }
                y += row.first().height + gap
            }
        }
    }
}
