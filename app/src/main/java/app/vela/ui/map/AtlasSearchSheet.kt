package app.vela.ui.map

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vela.R
import app.vela.ui.dpadHighlight
import app.vela.ui.theme.AtlasGlass
import app.vela.ui.theme.atlasPanelShadow
import kotlin.math.abs

/** The same text field stays mounted while this container moves between its detents. */
@Composable
internal fun AtlasSearchSheet(
    dock: Boolean, expanded: Boolean, focused: Boolean, sidebar: Boolean, sidebarWidth: Dp,
    onExpand: () -> Unit, onCollapse: () -> Unit, onDockMeasured: (Dp) -> Unit,
    edge: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val panel = dock || expanded
    val density = LocalDensity.current
    val shape = RoundedCornerShape(26.dp)
    BoxWithConstraints(Modifier.fillMaxSize().then(
        if (panel) Modifier.windowInsetsPadding(WindowInsets.safeDrawing.union(WindowInsets.ime))
        else Modifier,
    )) {
        val side = sidebar && panel
        val margin = if (side) 14.dp else 8.dp
        val available = (maxHeight - margin * 2).coerceAtLeast(1.dp)
        // A compact map keeps a horizontal row of controls above a tall sheet.
        val tallHeight = if (side) available else (available - 60.dp).coerceAtLeast(1.dp)
        // Leave room for both nearby rows when possible, even on a short unfolded display.
        // Preserve a distinct taller stop so a second upward pull can reveal recent searches.
        val libraryHeight = 526.dp + 174.dp * (density.fontScale - 1f).coerceAtLeast(0f)
        val middleLimit = (tallHeight - 52.dp).coerceAtLeast(minOf(280.dp, tallHeight))
        val regularHeight = maxOf(available * (if (side) .68f else .58f), libraryHeight)
            .coerceAtMost(middleLimit)
        var tall by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(expanded, focused) {
            if (!expanded) tall = false else if (focused) tall = true
        }
        var peek by remember { mutableStateOf(120.dp) }
        var dragHeight by remember { mutableStateOf<Dp?>(null) }
        val target = if (!expanded) peek else if (tall || focused) tallHeight else regularHeight
        val animated by animateDpAsState(
            targetValue = dragHeight ?: target,
            animationSpec = if (dragHeight == null) spring(dampingRatio = 1f, stiffness = 650f) else snap(),
            label = "Search sheet height",
        )
        val close by rememberUpdatedState(onCollapse)
        val open by rememberUpdatedState(onExpand)
        val active by rememberUpdatedState(expanded)
        val anchors by rememberUpdatedState(Triple(peek, regularHeight, tallHeight))
        var measured by remember { mutableStateOf(peek) }
        val current by rememberUpdatedState(measured)
        val placement = when {
            side -> Alignment.BottomStart
            panel -> Alignment.BottomCenter
            else -> Alignment.TopCenter
        }
        Box(
            Modifier.align(placement)
                .then(when {
                    side -> Modifier.widthIn(max = sidebarWidth).padding(margin).fillMaxWidth()
                    panel -> Modifier.padding(horizontal = 8.dp, vertical = margin).fillMaxWidth()
                    else -> Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                })
                .then(if (panel) edge.atlasPanelShadow(shape).coversMap() else Modifier)
                .then(if (panel) Modifier.pointerInput(Unit) {
                    // Wait for the dominant axis before taking the gesture: sideways swipes stay
                    // with the category carousel. An expanded card leaves its list free to scroll.
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        val wasOpen = active
                        if (wasOpen && down.position.y > 88.dp.toPx()) return@awaitEachGesture
                        val origin = current
                        var dx = 0f
                        var dy = 0f
                        var dragging = false
                        try {
                            do {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (event.changes.count { it.pressed } > 1) break
                                val delta = change.positionChange()
                                dx += delta.x
                                dy += delta.y
                                if (!dragging && abs(dx) > viewConfiguration.touchSlop && abs(dx) > abs(dy)) break
                                if (!dragging && abs(dy) > viewConfiguration.touchSlop && abs(dy) >= abs(dx)) {
                                    dragging = true
                                    if (!wasOpen && dy < 0f) open()
                                }
                                if (dragging) {
                                    change.consume()
                                    val (low, _, top) = anchors
                                    dragHeight = (origin - dy.toDp()).coerceIn(minOf(low, top), top)
                                }
                            } while (change.pressed)
                            if (dragging && !wasOpen && dy >= -18.dp.toPx()) {
                                close()
                            } else if (dragging && abs(dy) > 18.dp.toPx()) {
                                if (dy < 0f) {
                                    tall = wasOpen || origin - dy.toDp() > anchors.second + 55.dp
                                    open()
                                } else if (wasOpen) {
                                    // Close from either detent in a single downward pull.
                                    close()
                                }
                            }
                        } finally { dragHeight = null }
                    }
                } else Modifier)
                .then(if (panel && (expanded || dragHeight != null)) Modifier.height((dragHeight ?: animated).coerceAtMost(available)) else Modifier)
                .onSizeChanged {
                    measured = with(density) { it.height.toDp() }
                    if (dock && dragHeight == null) { peek = measured; onDockMeasured(measured) }
                },
        ) {
            if (panel) AtlasGlass(Modifier.matchParentSize(), shape = shape, panel = true) {}
            // Reserve the curved bottom edge before the scrollable body fills its height.
            Column(Modifier.fillMaxWidth().padding(horizontal = if (panel) 12.dp else 10.dp,
                vertical = if (panel) 0.dp else 8.dp)
                .padding(bottom = if (panel && expanded) 14.dp else 0.dp)) {
                if (panel) {
                    val label = stringResource(if (expanded) R.string.atlas_collapse_menu else R.string.atlas_expand_menu)
                    AtlasSheetHandle(Modifier.fillMaxWidth().height(36.dp), label) {
                        if (expanded) close() else open()
                    }
                    Spacer(Modifier.height(6.dp))
                }
                content()
                if (panel && !expanded) Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/** Keep a wide touch area but show pressed feedback only on the grip. */
@Composable
internal fun AtlasSheetHandle(
    modifier: Modifier,
    label: String?,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val gripWidth by animateDpAsState(
        if (pressed) 43.dp else 36.dp,
        animationSpec = spring(dampingRatio = .9f, stiffness = 980f),
        label = "Sheet grip",
    )
    Box(
        modifier.dpadHighlight(CircleShape)
            .semantics { if (label != null) contentDescription = label }
            .clickable(
                interactionSource = interactions, indication = null,
                enabled = enabled, role = Role.Button, onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Spacer(
            Modifier.width(gripWidth).height(5.dp)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = if (pressed) .62f else .32f), CircleShape),
        )
    }
}
