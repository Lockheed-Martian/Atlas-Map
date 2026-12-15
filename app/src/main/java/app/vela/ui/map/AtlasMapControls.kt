package app.vela.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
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
import app.vela.ui.icons.SymOutlined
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

/** A single layout reserves a distinct hit target for each action and for the live compass. */
@Composable
internal fun BoxScope.AtlasMapControls(controller: MapDpadController, vm: MapViewModel, locate: () -> Unit, horizontal: Boolean) {
    val map = controller.map
    var bearing by remember { mutableFloatStateOf(0f) }
    var pitched by remember { mutableStateOf(false) }
    var layers by remember { mutableStateOf(false) }
    DisposableEffect(map) {
        fun position() {
            val camera = map?.cameraPosition ?: return
            bearing = camera.bearing.toFloat()
            pitched = camera.tilt > 1.0
        }
        val listener = MapLibreMap.OnCameraMoveListener { position() }
        position()
        map?.addOnCameraMoveListener(listener)
        onDispose { map?.removeOnCameraMoveListener(listener) }
    }
    val placement = Modifier.align(Alignment.TopEnd)
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End))
        .padding(top = 10.dp, end = 12.dp)
    val controls: @Composable () -> Unit = {
        ControlCapsule(horizontal) {
            if (LayersButton.on.value) {
                RailButton(stringResource(R.string.map_layers), { layers = true }) {
                    Icon(Sym.Map, null, Modifier.size(23.dp))
                }
            }
            RailButton(stringResource(R.string.mapscreen_center_on_my_location), locate) {
                Icon(SymOutlined.Navigation, null, Modifier.size(25.dp).rotate(42f))
            }
        }
        ControlCapsule {
            RailButton(stringResource(if (pitched) R.string.atlas_flat else R.string.atlas_tilt), { controller.onTogglePerspective?.invoke() }) {
                Text(if (pitched) "2D" else "3D", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        val heading = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")[(bearing / 45f).roundToInt().mod(8)]
        // The scroll viewport ends flush with the compass and would cut off a drop shadow.
        ControlCapsule(elevation = 0.dp) {
            RailButton(stringResource(R.string.atlas_reset_compass), { controller.onResetCompass?.invoke() },
                Modifier.semantics { stateDescription = heading }) {
                val ticks = MaterialTheme.colorScheme.onSurface.copy(alpha = .68f)
                val northColor = app.vela.ui.SheetPalette.statusRed(app.vela.ui.theme.isAppInDarkTheme())
                Canvas(Modifier.size(42.dp)) {
                    rotate(-bearing) {
                        for (tick in 0 until 24) rotate(tick * 15f) {
                            if (tick == 0) {
                                val north = Path().apply {
                                    moveTo(center.x, 1.dp.toPx())
                                    lineTo(center.x-2.2.dp.toPx(), 6.dp.toPx())
                                    lineTo(center.x+2.2.dp.toPx(), 6.dp.toPx())
                                    close()
                                }
                                drawPath(north, northColor)
                            } else {
                                val major = tick % 3 == 0
                                drawLine(ticks, Offset(center.x, 1.5.dp.toPx()),
                                    Offset(center.x, (if (major) 5.dp else 3.5.dp).toPx()), (if (major) 1.7.dp else 1.dp).toPx())
                            }
                        }
                    }
                }
                Text(heading, fontSize = if (heading.length == 1) 16.sp else 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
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
    Box(modifier.size(48.dp).dpadHighlight(CircleShape)
        .semantics { contentDescription = label }.clickable(role = Role.Button, onClick = action),
        contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) { content() }
    }
}

internal fun usesMapSidebar(configuration: android.content.res.Configuration): Boolean =
    configuration.screenWidthDp >= 600 || configuration.screenWidthDp > configuration.screenHeightDp
