package app.vela.ui.map

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import app.vela.ui.nav.DrivingChrome

/** Small things that float over the map and decide for themselves when to show. One call from
 *  MapScreen, which has no room for more (see the size notes there). */
@Composable
internal fun BoxScope.MapFloaters(state: MapUiState, vm: MapViewModel) {
    // Driving mode's bar and buttons (issue #727); it draws only while the gates let it.
    DrivingChrome(state, vm)
    if (state.replaying && !state.demoDriving) ReplayControls(state, vm)
    MapKeysCrosshair(state)
}

/** Drive chrome that comes back after the step list closes pops in (a short scale and fade)
 *  where it used to appear all at once. */
internal fun Modifier.popIn(): Modifier = composed {
    val t = remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        t.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.7f, stiffness = 380f))
    }
    graphicsLayer { alpha = t.value.coerceIn(0f, 1f); scaleX = 0.8f + 0.2f * t.value; scaleY = 0.8f + 0.2f * t.value }
}
