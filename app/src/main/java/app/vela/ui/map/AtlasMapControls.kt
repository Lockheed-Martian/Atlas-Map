package app.vela.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.vela.R
import app.vela.ui.LayersButton
import app.vela.ui.dpadHighlight
import app.vela.ui.icons.Sym
import app.vela.ui.theme.AtlasGlass
import org.maplibre.android.maps.MapLibreMap
import kotlin.math.roundToInt

/** The panorama already occupies the status bar. Only the lower pane's safe area matters. */
@Composable
internal fun StreetViewMapControls(
    controller: MapDpadController,
    vm: MapViewModel,
    locate: () -> Unit,
    attribution: @Composable BoxScope.() -> Unit,
) {
    BoxWithConstraints(
        Modifier.fillMaxSize()
            .consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(bottom = 10.dp),
    ) {
        attribution()
        // Four 48dp buttons, two 8dp gaps and the rail's end or top margin.
        AtlasMapControls(controller, vm, locate, horizontal = maxHeight < 218.dp && maxWidth >= 220.dp)
    }
}

private class CameraAngles {
    var bearing by mutableFloatStateOf(0f)
    var pitched by mutableStateOf(false)
}

/** Sample both angles together so extending the compass with a 3D button costs no extra map reads. */
@Composable
private fun rememberCameraAngles(map: MapLibreMap?): CameraAngles {
    val angles = remember(map) { CameraAngles() }
    DisposableEffect(map) {
        fun position() {
            val camera = map?.cameraPosition ?: return
            angles.bearing = camera.bearing.toFloat()
            angles.pitched = camera.tilt > 1.0
        }
        val listener = MapLibreMap.OnCameraMoveListener { position() }
        position()
        map?.addOnCameraMoveListener(listener)
        onDispose { map?.removeOnCameraMoveListener(listener) }
    }
    return angles
}

/** A single layout reserves a distinct hit target for each action and for the live compass. */
@Composable
internal fun BoxScope.AtlasMapControls(controller: MapDpadController, vm: MapViewModel, locate: () -> Unit, horizontal: Boolean) {
    val angles = rememberCameraAngles(controller.map)
    var layers by remember { mutableStateOf(false) }
    val placement = Modifier.align(Alignment.TopEnd)
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End))
        .padding(top = 10.dp, end = 12.dp)
    val controls: @Composable () -> Unit = {
        ControlCapsule(horizontal) {
            if (LayersButton.on.value) {
                RailButton(stringResource(R.string.map_layers), { layers = true }) {
                    Icon(Sym.Map, null, Modifier.size(22.dp))
                }
            }
            RailButton(stringResource(R.string.mapscreen_center_on_my_location), locate) {
                LocationPointer()
            }
        }
        ControlCapsule {
            RailButton(stringResource(if (angles.pitched) R.string.atlas_flat else R.string.atlas_tilt), { controller.onTogglePerspective?.invoke() }) {
                RailLabel(if (angles.pitched) "2D" else "3D", size = 17, maxHeight = 22.dp)
            }
        }
        AtlasCompass(controller, stringResource(R.string.atlas_reset_compass), angles)
    }
    if (horizontal) {
        Row(placement, horizontalArrangement = Arrangement.spacedBy(8.dp)) { controls() }
    } else {
        Column(
            placement.width(48.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) { controls() }
    }
    if (layers) AtlasLayersSheet(vm) { layers = false }
}

/** The same compass is available independently beside the navigation controls. */
@Composable
internal fun AtlasCompass(controller: MapDpadController, label: String = stringResource(R.string.atlas_reset_compass)) {
    AtlasCompass(controller, label, rememberCameraAngles(controller.map))
}

private val headings = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")

@Composable
private fun AtlasCompass(controller: MapDpadController, label: String, angles: CameraAngles) {
    val heading by remember(angles) {
        derivedStateOf { headings[(angles.bearing / 45f).roundToInt().mod(headings.size)] }
    }
    // The scroll viewport ends flush with the compass and would cut off a drop shadow.
    ControlCapsule(elevation = 0.dp) {
        RailButton(label, { controller.onResetCompass?.invoke() },
            Modifier.semantics { stateDescription = heading }) {
            val ticks = MaterialTheme.colorScheme.onSurface
            val red = app.vela.ui.SheetPalette.statusRed(app.vela.ui.theme.isAppInDarkTheme())
            // Bearing changes transform the dial layer only. The heading stays upright.
            Canvas(Modifier.size(42.dp).graphicsLayer { rotationZ = -angles.bearing }) {
                val north = Path().apply {
                    moveTo(center.x, .4.dp.toPx())
                    lineTo(center.x - 2.5.dp.toPx(), 6.dp.toPx())
                    lineTo(center.x + 2.5.dp.toPx(), 6.dp.toPx())
                    close()
                }
                drawPath(north, red)
                for (tick in 1 until 24) rotate(tick * 15f) {
                    val major = tick % 3 == 0
                    drawLine(
                        ticks.copy(alpha = if (major) .7f else .46f),
                        Offset(center.x, 1.5.dp.toPx()),
                        Offset(center.x, (if (major) 4.6.dp else 3.2.dp).toPx()),
                        strokeWidth = (if (major) 1.6.dp else 1.dp).toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
            if (heading.length == 1) RailLabel(heading, size = 17, maxHeight = 21.dp)
            else RailLabel(heading, size = 12, maxHeight = 14.dp)
        }
    }
}

@Composable
private fun RailLabel(text: String, size: Int, maxHeight: Dp) {
    // Zoom with the text setting until the label would cover the compass ticks.
    val opticalSize = with(LocalDensity.current) { size.sp.toDp().coerceAtMost(maxHeight).toSp() }
    Text(text, fontSize = opticalSize, lineHeight = opticalSize * 1.16f, maxLines = 1,
        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
internal fun LocationPointer(modifier: Modifier = Modifier) {
    val ink = LocalContentColor.current
    Canvas(modifier.size(22.dp)) {
        val arrow = Path().apply {
            moveTo(2.dp.toPx(), 10.7.dp.toPx())
            lineTo(19.8.dp.toPx(), 2.2.dp.toPx())
            lineTo(11.3.dp.toPx(), 20.dp.toPx())
            lineTo(10.7.dp.toPx(), 11.3.dp.toPx())
            close()
        }
        drawPath(arrow, ink, style = Stroke(width = 1.95.dp.toPx(), join = StrokeJoin.Round))
    }
}

@Composable
private fun ControlCapsule(
    horizontal: Boolean = false,
    elevation: Dp = 3.dp,
    content: @Composable () -> Unit,
) {
    Box(Modifier.shadow(elevation, CircleShape, clip = true)) {
        AtlasGlass(Modifier.matchParentSize(), shape = CircleShape) {}
        if (horizontal) Row { content() } else Column { content() }
    }
}

@Composable
private fun RailButton(label: String, action: () -> Unit, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(modifier.size(48.dp).dpadHighlight(CircleShape).clip(CircleShape)
        .then(if (pressed) Modifier.background(MaterialTheme.colorScheme.onSurface.copy(alpha = .1f)) else Modifier)
        .semantics { contentDescription = label }.clickable(
            role = Role.Button, onClick = action, interactionSource = interaction, indication = null,
        ),
        contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) { content() }
    }
}

internal fun usesMapSidebar(configuration: android.content.res.Configuration): Boolean =
    configuration.screenWidthDp >= 600 || configuration.screenWidthDp > configuration.screenHeightDp
