package app.vela.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** Library and history keep the visible map as context in the same part of the window as search. */
@Composable
internal fun AtlasLibraryPanel(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val close = rememberUpdatedState(onDismiss)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
            val wide = usesMapSidebar(androidx.compose.ui.platform.LocalConfiguration.current)
            Box(Modifier.matchParentSize().pointerInput(Unit) { detectTapGestures { close.value() } })
            val inset = if (wide) 14.dp else 8.dp
            Surface(
                modifier = Modifier.align(if (wide) Alignment.BottomStart else Alignment.BottomCenter)
                    .width(if (wide) sidePanelWidth() else maxWidth).padding(inset)
                    .heightIn(max = (maxHeight - inset * 2).coerceAtLeast(1.dp)),
                shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
            ) {
                Column {
                    Box(Modifier.fillMaxWidth().height(24.dp).pointerInput(Unit) {
                        var distance = 0f
                        detectVerticalDragGestures(
                            onDragStart = { distance = 0f },
                            onDragEnd = { if (distance > 24.dp.toPx()) close.value() }
                        ) { _, dy -> distance += dy }
                    }, contentAlignment = Alignment.Center) {
                        Spacer(Modifier.size(36.dp, 5.dp).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .38f), CircleShape))
                    }
                    content()
                }
            }
        }
    }
}
