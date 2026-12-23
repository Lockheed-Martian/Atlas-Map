package app.vela.ui.map

import androidx.compose.ui.draw.alpha

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import app.vela.ui.settings.GroupDivider
import app.vela.ui.settings.SettingsGroup
import app.vela.ui.settings.SettingsSwitch
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.vela.R
import app.vela.core.data.tiles.MapStyle
import app.vela.ui.BikeShareLayer
import app.vela.ui.Buildings3d
import app.vela.ui.GoogleFree
import app.vela.ui.MapLook
import app.vela.ui.MapPoiPrefs
import app.vela.ui.SatelliteLayer
import app.vela.ui.Topography
import app.vela.ui.Traffic
import app.vela.ui.TransitLayer
import app.vela.ui.dpadClickable
import app.vela.ui.dpadHighlight
import app.vela.ui.icons.Sym
import app.vela.ui.rememberDpadAutoFocus
import app.vela.ui.theme.isMapAmoled
import app.vela.ui.theme.isMapDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AtlasLayersSheet(vm: MapViewModel, onClose: () -> Unit) {
    val config = LocalConfiguration.current
    val height = (config.screenHeightDp.dp * 0.82f).coerceAtLeast(170.dp)
    if (config.screenWidthDp >= 600) {
        Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                Box(Modifier.matchParentSize().pointerInput(onClose) { detectTapGestures { onClose() } })
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(start = 12.dp, end = 72.dp, top = 12.dp)
                        .width(400.dp),
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(26.dp),
                ) {
                    Column(Modifier.padding(top = 8.dp)) { LayerSheetContent(vm, onClose, height) }
                }
            }
        }
        return
    }
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetMaxWidth = 520.dp,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        dragHandle = {
            Box(Modifier.padding(vertical = 9.dp).size(width = 34.dp, height = 5.dp)
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .42f), CircleShape))
        },
    ) {
        LayerSheetContent(vm, onClose, height)
    }
}

@Composable
private fun LayerSheetContent(vm: MapViewModel, onClose: () -> Unit, height: androidx.compose.ui.unit.Dp) {
    Column(Modifier.fillMaxWidth().heightIn(max = height)) {
        Row(Modifier.fillMaxWidth().padding(start = 22.dp, end = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.map_layers), Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose, modifier = Modifier.size(48.dp).dpadHighlight(CircleShape)) {
                Box(Modifier.size(38.dp).shadow(2.dp, CircleShape)
                    .background(MaterialTheme.colorScheme.surface, CircleShape),
                    contentAlignment = Alignment.Center) {
                    Icon(Sym.Close, stringResource(R.string.place_close), Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            LayersPanel(vm, onClose)
        }
    }
}

/** One tile: its label, whether it is the chosen or on one (ringed), what a press does, the
 *  requester for the tile that takes focus when the panel opens, and its picture. */
private class Tile(
    val label: String,
    val on: Boolean,
    val onClick: () -> Unit,
    val focus: FocusRequester? = null,
    val picture: @Composable () -> Unit,
)

@Composable
internal fun LayersPanel(vm: MapViewModel, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val firstTile = rememberDpadAutoFocus()
    val googleFree = GoogleFree.on.value
    val placesSource = MapPoiPrefs.effectiveSource
    Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, bottom = 16.dp)) {
        GroupTitle(stringResource(R.string.map_layers_type))
        MapTypeTiles(firstTile) { vm.onSatelliteToggled() }
        GroupTitle(stringResource(R.string.map_layers_details))
        SettingsGroup {
            LayerToggle(Sym.Traffic, stringResource(R.string.map_layers_traffic), Traffic.on.value) { Traffic.set(ctx, !Traffic.on.value) }
            GroupDivider(52.dp)
            LayerToggle(Sym.Train, stringResource(R.string.map_layers_transit), TransitLayer.on.value) { TransitLayer.set(ctx, !TransitLayer.on.value) }
            GroupDivider(52.dp)
            LayerToggle(Sym.DirectionsBike, stringResource(R.string.map_layers_bike_share), BikeShareLayer.on.value) { BikeShareLayer.set(ctx, !BikeShareLayer.on.value) }
            GroupDivider(52.dp)
            LayerToggle(Sym.Terrain, stringResource(R.string.map_layers_terrain), Topography.on.value) { Topography.set(ctx, !Topography.on.value) }
            GroupDivider(52.dp)
            LayerToggle(Sym.Apartment, stringResource(R.string.settings_buildings_3d), Buildings3d.on.value) { Buildings3d.set(ctx, !Buildings3d.on.value) }
        }
        GroupTitle(stringResource(R.string.map_layers_places_title))
        SettingsGroup {
            listOf(
                Triple(MapPoiPrefs.SOURCE_OPEN, R.string.settings_places_source_open, Sym.Storefront),
                Triple(MapPoiPrefs.SOURCE_GOOGLE, R.string.settings_places_source_google, Sym.Language),
                Triple(MapPoiPrefs.SOURCE_BOTH, R.string.settings_places_source_both, Sym.Merge),
            ).forEachIndexed { index, (id, label, glyph) ->
                if (index > 0) GroupDivider(52.dp)
                val chosen = placesSource == id
                LayerRow(glyph, stringResource(label), Modifier.semantics { selected = chosen; role = Role.RadioButton },
                    enabled = !googleFree || id == MapPoiPrefs.SOURCE_OPEN,
                    onClick = { if (!googleFree) MapPoiPrefs.setPlacesSource(ctx, id) }) {
                    if (chosen) Icon(Sym.Check, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
            GroupDivider(52.dp)
            if (googleFree) {
                Text(stringResource(R.string.settings_places_source_no_google), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
            }
            LayerToggle(Sym.Shield, stringResource(R.string.settings_google_free), GoogleFree.on.value) {
                GoogleFree.set(ctx, !GoogleFree.on.value)
            }
        }
        Spacer(Modifier.height(16.dp))
        SettingsGroup {
            LayerRow(Sym.DirectionsCar, stringResource(R.string.driving_mode),
                onClick = { onClose(); vm.enterDrivingMode() })
            GroupDivider(52.dp)
            LayerRow(Sym.Straighten, stringResource(R.string.measure_distance),
                onClick = { onClose(); vm.startMeasure() })
        }
    }
}


@Composable
private fun MapTypeTiles(firstTile: FocusRequester?, onSatellite: () -> Unit) {
    val ctx = LocalContext.current
    val satellite = SatelliteLayer.on.value
    val look = MapLook.style.value
    TileRows(
        MapStyle.entries.mapIndexed { i, s ->
            Tile(
                label = stringResource(lookLabel(s)),
                on = !satellite && look == s,
                focus = firstTile.takeIf { i == 0 },
                onClick = {
                    if (look != s) MapLook.set(ctx, s)
                    if (satellite) {
                        SatelliteLayer.set(ctx, false)
                        onSatellite()
                    }
                },
            ) { LookSwatch(s) }
        } + Tile(
            label = stringResource(R.string.map_layers_satellite),
            on = satellite,
            onClick = {
                SatelliteLayer.set(ctx, !satellite)
                onSatellite()
            },
        ) { SatelliteSwatch() },
    )
}

@Composable
internal fun DriveLayerTiles(onSatellite: () -> Unit) {
    val ctx = LocalContext.current
    MapTypeTiles(null, onSatellite)
    LayerToggle(Sym.Traffic, stringResource(R.string.map_layers_traffic), Traffic.on.value) {
        Traffic.set(ctx, !Traffic.on.value)
    }
}

@Composable
internal fun SwitchRow(text: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    LayerToggle(Sym.DirectionsCar, text, checked) { onToggle(!checked) }
}

@Composable
private fun LayerRow(
    icon: ImageVector, text: String, modifier: Modifier = Modifier,
    enabled: Boolean = true, onClick: () -> Unit, accessory: @Composable () -> Unit = {},
) {
    Row(modifier.fillMaxWidth().alpha(if (enabled) 1f else .46f).dpadHighlight(RoundedCornerShape(12.dp)).dpadClickable(enabled = enabled, onClick = onClick)
        .heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.width(12.dp))
        accessory()
    }
}

@Composable
private fun LayerToggle(icon: ImageVector, text: String, checked: Boolean, onToggle: () -> Unit) {
    LayerRow(icon, text, Modifier.semantics { role = Role.Switch; toggleableState = ToggleableState(checked) },
        onClick = onToggle) { SettingsSwitch(checked) }
}

internal fun lookLabel(look: MapStyle): Int = when (look) {
    MapStyle.LIBERTY -> R.string.settings_map_look_liberty
    MapStyle.BRIGHT -> R.string.settings_map_look_bright
    MapStyle.POSITRON -> R.string.settings_map_look_positron
    MapStyle.FIORD -> R.string.settings_map_look_fiord
    MapStyle.DARK -> R.string.settings_map_look_dark
}

@Composable
private fun GroupTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = 4.dp, top = 14.dp, bottom = 6.dp).semantics { heading() })
}

@Composable
private fun TileRows(tiles: List<Tile>) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Preserve complete map labels when the user enlarges the text.
        val labelWidth = 105.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
        val columns = (maxWidth / labelWidth).toInt().coerceIn(1, 3)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            tiles.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { LayerTile(it, Modifier.weight(1f)) }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun LayerTile(tile: Tile, modifier: Modifier) {
    val shape = RoundedCornerShape(16.dp)
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier.then(if (tile.focus != null) Modifier.focusRequester(tile.focus) else Modifier)
            .dpadHighlight(shape).clip(shape)
            .background(if (scheme.background == scheme.surface) scheme.surfaceContainer else scheme.surface)
            .then(if (tile.on) Modifier.border(2.dp, scheme.primary, shape) else Modifier)
            .semantics { selected = tile.on; role = Role.RadioButton }
            .dpadClickable(onClick = tile.onClick),
    ) {
        Box(Modifier.fillMaxWidth().height(60.dp).clip(androidx.compose.ui.graphics.RectangleShape)) {
            tile.picture()
            if (tile.on) Box(Modifier.align(Alignment.TopEnd).padding(6.dp).size(23.dp)
                .background(scheme.primary, CircleShape).border(1.5.dp, scheme.surface, CircleShape),
                contentAlignment = Alignment.Center) {
                Icon(Sym.Check, null, Modifier.size(16.dp), tint = scheme.onPrimary)
            }
        }
        Text(tile.label, Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 7.dp),
            style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center,
            fontWeight = if (tile.on) FontWeight.SemiBold else FontWeight.Medium,
            color = if (tile.on) scheme.primary else scheme.onSurface)
    }
}

/** The colors a look's swatch is drawn from: its land, water, park, buildings, and a minor and a
 *  major road, each with the casing the look draws under it (none where the look has none). */
private class LookPalette(
    val land: Color,
    val water: Color,
    val park: Color,
    val building: Color,
    val minor: Color,
    val minorCasing: Color? = null,
    val major: Color,
    val majorCasing: Color? = null,
)

// The Vela look is the palette `applyLight`, `applyDark` and `applyAmoled` paint over Liberty
// (VelaMapView); the other four are the colors in OpenFreeMap's style files as served.
private val VELA_LIGHT = LookPalette(
    land = Color(0xFFF4EFE6), water = Color(0xFF9BD6EF), park = Color(0xFFC2DFB4), building = Color(0xFFE6DFD3),
    minor = Color.White, minorCasing = Color(0xFFD6D0C5), major = Color(0xFFFFCF78), majorCasing = Color(0xFFD4A85F),
)
private val VELA_DARK = LookPalette(
    land = Color(0xFF25272B), water = Color(0xFF173448), park = Color(0xFF2C4136), building = Color(0xFF393A40),
    minor = Color(0xFF595B61), major = Color(0xFFAC9363),
)
private val VELA_AMOLED = LookPalette(
    land = Color(0xFF000000), water = Color(0xFF04080C), park = Color(0xFF050E0A), building = Color(0xFF111418),
    minor = Color(0xFF1A1D22), major = Color(0xFF22262C),
)
private val BRIGHT = LookPalette(
    land = Color(0xFFF8F4F0), water = Color(0xFFAECFE2), park = Color(0xFFD8E8C8), building = Color(0xFFF2EAE2),
    minor = Color(0xFFFFFFFF), minorCasing = Color(0xFFCFCDCA), major = Color(0xFFFFEEAA), majorCasing = Color(0xFFE9AC77),
)
private val POSITRON = LookPalette(
    land = Color(0xFFF2F3F0), water = Color(0xFFC2C8CA), park = Color(0xFFE6E9E5), building = Color(0xFFEAEAE5),
    minor = Color(0xFFE0E0E0), major = Color(0xFFFFFFFF), majorCasing = Color(0xFFD5D5D5),
)
private val FIORD = LookPalette(
    land = Color(0xFF45516E), water = Color(0xFF38435C), park = Color(0xFF4A5C68), building = Color(0xFF2A3450),
    minor = Color(0xFF5A678C), major = Color(0xFF3C4357), majorCasing = Color(0xFF5A678C),
)
private val DARK = LookPalette(
    land = Color(0xFF0C0C0C), water = Color(0xFF1B1B1D), park = Color(0xFF202020), building = Color(0xFF0A0A0A),
    minor = Color(0xFF2A2A2A), major = Color(0xFF121212), majorCasing = Color(0xFF3C3C3C),
)

/** Locally drawn previews share one street plan so the change in map style is easy to compare. */
@Composable
private fun LookSwatch(look: MapStyle) {
    val palette = when (look) {
        MapStyle.LIBERTY -> if (isMapAmoled()) VELA_AMOLED else if (isMapDark()) VELA_DARK else VELA_LIGHT
        MapStyle.BRIGHT -> BRIGHT
        MapStyle.POSITRON -> POSITRON
        MapStyle.FIORD -> FIORD
        MapStyle.DARK -> DARK
    }
    MapPreview(palette)
}

private val SATELLITE = LookPalette(
    land = Color(0xFF556844), water = Color(0xFF31556A), park = Color(0xFF284329),
    building = Color(0xFF939289), minor = Color(0xFFB3B1A1), major = Color(0xFFD9CDB6),
)

@Composable
private fun SatelliteSwatch() = MapPreview(SATELLITE)

@Composable
private fun MapPreview(palette: LookPalette) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(palette.land)
        drawOval(palette.water, Offset(.58f * w, -.7f * h), Size(w, 1.35f * h))
        rotate(-18f) {
            val unit = 20.dp.toPx()
            val origin = center - Offset(unit * .5f, unit * .5f)
            val columns = (w / unit).toInt() + 1
            val rows = (h / unit).toInt() + 1
            for (i in -columns..columns) {
                val x = origin.x + i * unit
                if (x > .69f * w) break
                road(Offset(x, -w), Offset(x, h + w), 1.5.dp.toPx(), palette.minor, palette.minorCasing)
                for (j in -rows..rows) {
                    val block = Offset(x, origin.y + j * unit)
                    if ((i + j) % 4 == 0) {
                        drawRoundRect(palette.park, block + Offset(unit * .1f, unit * .1f),
                            Size(unit * .8f, unit * .8f), CornerRadius(2.dp.toPx()))
                    } else {
                        drawRect(palette.building, block + Offset(unit * .15f, unit * .15f), Size(unit * .32f, unit * .7f))
                        drawRect(palette.building, block + Offset(unit * .55f, unit * .15f), Size(unit * .28f, unit * .47f))
                    }
                }
            }
            for (j in -rows..rows) {
                val y = origin.y + j * unit
                road(Offset(-h, y), Offset(w * .72f, y), 1.5.dp.toPx(), palette.minor, palette.minorCasing)
            }
            road(Offset(-h, center.y + unit), Offset(w + h, center.y - unit * .4f),
                3.dp.toPx(), palette.major, palette.majorCasing)
        }
    }
}

/** A road line as the looks draw one: its casing first, a little wider, then the fill. */
private fun DrawScope.road(from: Offset, to: Offset, width: Float, fill: Color, casing: Color?) {
    if (casing != null) drawLine(casing, from, to, strokeWidth = width + 2.dp.toPx(), cap = StrokeCap.Butt)
    drawLine(fill, from, to, strokeWidth = width, cap = StrokeCap.Butt)
}
