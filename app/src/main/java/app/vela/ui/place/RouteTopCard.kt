package app.vela.ui.place

import app.vela.ui.icons.Sym

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import app.vela.ui.item
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vela.R
import app.vela.ui.dpadHighlight
import app.vela.ui.dpadFieldEscape
import app.vela.ui.SheetPalette
import app.vela.ui.theme.isAppInDarkTheme

// The map result pins' red (PoiIcons.RESULT_RED) — the destination pin on this card is the same
// species as the pin the route ends at on the map, so the two must stay the same ink.
internal val DestinationRed = Color(0xFFDB4437)

// Keep both rows aligned with their trailing circular controls.
private val ENDPOINT_ROW = 48.dp
private val GLYPH_RAIL = 26.dp

/** Editable endpoints inside the directions sheet, including partially resolved trip links. */
@Composable
fun RouteTopCard(
    originName: String,
    originIsMe: Boolean,
    destinationName: String,
    stops: List<String> = emptyList(),
    showStopControls: Boolean = true, // false on transit: no waypoints there
    onEditOrigin: (() -> Unit)? = null,
    onEditDestination: (() -> Unit)? = null,
    onEditStops: () -> Unit = {},
    onAddStop: (() -> Unit)? = null,
    onSwap: () -> Unit,
    // Saving the picked route (issue #622) under a name; null hides the item (no route yet, transit).
    onSaveRoute: ((String, Boolean) -> Unit)? = null,
    defaultRouteName: String = "",
    // The saved route the chooser was opened from: "Save changes to <name>" overwrites it.
    editingRouteName: String? = null,
    onUpdateRoute: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val dark = isAppInDarkTheme()
    val ink = SheetPalette.ink(dark)
    val dim = SheetPalette.dim(dark)
    val link = LinkTrip.view.value
    val resolving = link?.resolving == true
    // One inset surface, with the same hit areas and trailing controls for every mode.
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(SheetPalette.bg(dark).copy(alpha = if (dark) .88f else .78f))
            .padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
    ) {
        if (resolving) Column(Modifier.weight(1f)) {
            LinkTripRows(link, meName = originName, ink = ink, dim = dim)
        } else Column(Modifier.weight(1f)) {
            EndpointRow(
                text = originName,
                textColor = if (originIsMe) MaterialTheme.colorScheme.primary else ink,
                editable = onEditOrigin != null,
                editLabel = stringResource(R.string.place_change_start),
                onClick = onEditOrigin,
            ) {
                OriginMark(originIsMe, dim)
            }
            ConnectorRow(dim)
            if (stops.isNotEmpty() && showStopControls) {
                // The handle matches the stops editor. The card's own
                // controls were a swap and a plus, so nothing said stops can be reordered.
                // The handle is the same glyph the stops editor drags by; tapping the row
                // opens that editor.
                EndpointRow(
                    text = stops.first(),
                    textColor = ink,
                    editable = true,
                    editLabel = stringResource(R.string.stops_edit),
                    onClick = onEditStops,
                    trailing = { Icon(Sym.DragHandle, contentDescription = null, tint = dim, modifier = Modifier.size(20.dp).padding(end = 2.dp)) },
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(dim))
                }
                // Extra stops read as their own quiet line under the first (the old inline
                // "+N" was easy to miss, user 2026-07-14) - a second door into the stops editor
                // (user 2026-07-14). Its pencil went the same way as the endpoint rows' (issue
                // #255); the row carries the label instead.
                if (stops.size > 1) {
                    val editStopsLabel = stringResource(R.string.stops_edit)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .dpadHighlight(RoundedCornerShape(8.dp))
                            .semantics { contentDescription = editStopsLabel }
                            .clickable { onEditStops() },
                    ) {
                        Spacer(Modifier.width(GLYPH_RAIL + 8.dp))
                        Text(
                            pluralStringResource(R.plurals.topcard_more_stops, stops.size - 1, stops.size - 1),
                            style = MaterialTheme.typography.labelMedium,
                            color = dim,
                        )
                        Spacer(Modifier.weight(1f))
                        Icon(Sym.DragHandle, contentDescription = null, tint = dim, modifier = Modifier.size(20.dp).padding(end = 2.dp))
                    }
                }
                ConnectorRow(dim)
            }
            EndpointRow(
                text = destinationName,
                textColor = ink,
                bold = true,
                editable = onEditDestination != null,
                editLabel = stringResource(R.string.place_change_destination),
                onClick = onEditDestination,
            ) {
                Icon(Sym.Place, contentDescription = null, tint = DestinationRed, modifier = Modifier.size(20.dp))
            }
            // A place from the link that found nothing stays named here until the trip is edited.
            link?.takeIf { it.notFound.isNotEmpty() }?.let { v ->
                NotFoundNote(v)
                // A dialog of its own for each place, so the next one is announced as new.
                LinkTrip.asking.value?.let { ask -> androidx.compose.runtime.key(ask) { LinkTripDialog(v, ask) } }
            }
        }
        // Separate adjacent touch targets even when accessibility expands smaller icons.
        if (!resolving) Column(Modifier.padding(start = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (showStopControls || onSaveRoute != null) {
                var menu by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                var naming by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                var pinning by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                if (pinning) TripShortcutDialog(destinationName, travelModeKey = app.vela.ui.RouteActions.modeKey?.invoke() ?: "drive", onDismiss = { pinning = false })
                if (naming && onSaveRoute != null) {
                    var draft by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(defaultRouteName) }
                    var keepStops by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
                    app.vela.ui.VelaDialog(
                        onDismissRequest = { naming = false },
                        title = stringResource(R.string.route_save_title),
                        confirmText = stringResource(R.string.list_save),
                        onConfirm = { naming = false; onSaveRoute(draft, keepStops && stops.isNotEmpty()) },
                        dismissText = stringResource(R.string.list_cancel),
                        onDismiss = { naming = false },
                    ) {
                        androidx.compose.material3.OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it.take(60) },
                            singleLine = true,
                            label = { Text(stringResource(R.string.route_save_hint)) },
                            modifier = Modifier.fillMaxWidth().dpadHighlight().dpadFieldEscape(),
                        )
                        // A trip with stops: are they places you stop at (a run), or only the
                        // points that bent the route (a shape)?
                        if (stops.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            ) {
                                Text(stringResource(R.string.route_save_keep_stops), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                androidx.compose.material3.Switch(checked = keepStops, onCheckedChange = { keepStops = it }, modifier = Modifier.dpadHighlight(CircleShape))
                            }
                            if (!keepStops) Text(stringResource(R.string.route_save_keep_stops_hint), style = MaterialTheme.typography.bodySmall, color = dim)
                        }
                    }
                }
                Box {
                    HeaderCircleButton(Sym.MoreHoriz, stringResource(R.string.exp_chooser_more), ink, dim, size = ENDPOINT_ROW) { menu = true }
                    app.vela.ui.VelaMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        if (showStopControls) {
                            item(stringResource(R.string.stops_edit)) { menu = false; onEditStops() }
                            if (onAddStop != null) item(stringResource(R.string.place_add_stop)) { menu = false; onAddStop() }
                        }
                        if (editingRouteName != null && onUpdateRoute != null) {
                            item(stringResource(R.string.route_update, editingRouteName)) { menu = false; onUpdateRoute(stops.isNotEmpty()) }
                        }
                        if (onSaveRoute != null) item(stringResource(R.string.route_save)) { menu = false; naming = true }
                        item(stringResource(R.string.trip_shortcut_add)) { menu = false; pinning = true }
                    }
                }
            }
            HeaderCircleButton(Sym.SwapVert, stringResource(R.string.place_swap_start_destination), ink, dim, size = ENDPOINT_ROW, onClick = onSwap)
        }
    }
}

@Composable
internal fun OriginMark(isMe: Boolean, dim: Color) {
    val color = if (isMe) MaterialTheme.colorScheme.primary else dim
    Box(
        Modifier.size(18.dp).background(color.copy(alpha = .16f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(12.dp).background(color, CircleShape).border(1.5.dp, Color.White, CircleShape))
    }
}

@Composable
private fun EndpointRow(
    text: String,
    textColor: Color,
    editable: Boolean,
    editLabel: String,
    onClick: (() -> Unit)?,
    bold: Boolean = false,
    // Drawn after the text at the row's end (the stops' drag handle).
    trailing: (@Composable () -> Unit)? = null,
    glyph: @Composable () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ENDPOINT_ROW)
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .dpadHighlight(RoundedCornerShape(10.dp))
                        // The pencil carried the row's accessibility name; with it gone the row
                        // has to say what tapping it does, or a screen reader just reads a place
                        // name with no hint that it is an edit control.
                        .semantics { contentDescription = editLabel }
                        .clickable { onClick() }
                } else Modifier,
            ),
    ) {
        Box(Modifier.width(GLYPH_RAIL), contentAlignment = Alignment.Center) { glyph() }
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

/** How many of a link's stops the loading card lists before the rest are counted. */
private const val LINK_ROWS_MAX = 6

/**
 * The card while a link's places are looked up: the start (or you), every stop and the end, each
 * by the name or address the link carries, with a mark for where its lookup stands. Nothing here
 * is a control; the sheet’s close button still cancels.
 */
@Composable
private fun LinkTripRows(link: LinkTrip.View, meName: String, ink: Color, dim: Color) {
    val me = link.origin == null
    EndpointRow(
        text = link.origin?.label ?: meName,
        textColor = if (me) MaterialTheme.colorScheme.primary else ink,
        editable = false, editLabel = "", onClick = null,
        trailing = link.origin?.lookup?.let { l -> @Composable { LookupMark(l) } },
    ) {
        OriginMark(me, dim)
    }
    ConnectorRow(dim)
    for (s in link.stops.take(LINK_ROWS_MAX)) {
        EndpointRow(
            text = s.label, textColor = ink, editable = false, editLabel = "", onClick = null,
            trailing = { LookupMark(s.lookup) },
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(dim))
        }
        ConnectorRow(dim)
    }
    if (link.stops.size > LINK_ROWS_MAX) {
        val more = link.stops.size - LINK_ROWS_MAX
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(GLYPH_RAIL + 8.dp))
            Text(pluralStringResource(R.plurals.topcard_more_stops, more, more), style = MaterialTheme.typography.labelMedium, color = dim)
        }
        ConnectorRow(dim)
    }
    EndpointRow(
        text = link.destination.label, textColor = ink, bold = true,
        editable = false, editLabel = "", onClick = null,
        trailing = { LookupMark(link.destination.lookup) },
    ) {
        Icon(Sym.Place, contentDescription = null, tint = DestinationRed, modifier = Modifier.size(20.dp))
    }
    Text(
        stringResource(R.string.link_trip_finding),
        style = MaterialTheme.typography.labelMedium,
        color = dim,
        modifier = Modifier
            .padding(start = GLYPH_RAIL + 8.dp, top = 2.dp, bottom = 4.dp)
            .semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite },
    )
}

/** Where one place's lookup stands: a spinner, a check, or a warning when it found nothing. */
@Composable
private fun LookupMark(lookup: LinkTrip.Lookup) {
    val m = Modifier.padding(end = 6.dp).size(18.dp)
    when (lookup) {
        LinkTrip.Lookup.LOOKING -> {
            val cd = stringResource(R.string.link_trip_looking_cd)
            androidx.compose.material3.CircularProgressIndicator(
                m.padding(1.dp).semantics { contentDescription = cd }, strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary,
            )
        }
        LinkTrip.Lookup.FOUND -> Icon(Sym.Check, contentDescription = stringResource(R.string.link_trip_found_cd), tint = MaterialTheme.colorScheme.primary, modifier = m)
        LinkTrip.Lookup.NOT_FOUND -> Icon(Sym.Warning, contentDescription = stringResource(R.string.link_trip_not_found_cd), tint = MaterialTheme.colorScheme.error, modifier = m)
    }
}

/**
 * A trip from a link with a place that found nothing: one line on the card saying how many, with
 * "Fix" to open the dialog again. The dialog itself ([LinkTripDialog]) shows when the trip lands.
 */
@Composable
private fun NotFoundNote(link: LinkTrip.View) {
    val n = link.notFound.size
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 2.dp).semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite },
    ) {
        Box(Modifier.width(GLYPH_RAIL), contentAlignment = Alignment.Center) {
            Icon(Sym.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            pluralStringResource(R.plurals.link_trip_places_missing, n, n),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f),
        )
        androidx.compose.material3.TextButton(
            onClick = { LinkTrip.asking.value = link.nextMissing() },
            modifier = Modifier.dpadHighlight(CircleShape),
        ) { Text(stringResource(R.string.link_trip_fix)) }
    }
}

/**
 * The not-found dialog, one place at a time: a stop offers the stop search on the link's own
 * words (the pick goes back where the link had the stop), the start offers the start picker.
 * Skipping moves on to the next missing place; the card's line stays for coming back.
 */
@Composable
private fun LinkTripDialog(link: LinkTrip.View, ask: Int) {
    val start = ask == LinkTrip.START
    val label = if (start) link.missingStart
        else link.stops.getOrNull(ask)?.takeIf { it.lookup == LinkTrip.Lookup.NOT_FOUND }?.label
    if (label == null) {
        // Answered some other way since it was asked.
        androidx.compose.runtime.LaunchedEffect(ask) { LinkTrip.asking.value = null }
        return
    }
    val skip = { LinkTrip.asking.value = link.nextMissing(after = ask) }
    app.vela.ui.VelaDialog(
        onDismissRequest = skip,
        title = stringResource(if (start) R.string.link_trip_start_title else R.string.link_trip_stop_title),
        confirmText = stringResource(if (start) R.string.link_trip_pick_start else R.string.link_trip_search),
        onConfirm = { LinkTrip.asking.value = null; if (start) LinkTrip.pickStart() else LinkTrip.find(ask) },
        dismissText = stringResource(if (start) R.string.link_trip_start_here else R.string.link_trip_skip),
        onDismiss = { if (start) LinkTrip.startHere() else skip() },
    ) {
        Text(stringResource(if (start) R.string.link_trip_start_missing else R.string.link_trip_stop_missing, label))
    }
}

@Composable
private fun ConnectorRow(dim: Color) {
    HorizontalDivider(
        modifier = Modifier.padding(start = GLYPH_RAIL + 8.dp, end = 6.dp),
        color = dim.copy(alpha = .18f),
        thickness = .5.dp,
    )
}

private val SHORTCUT_GLYPHS: Map<String, androidx.compose.ui.graphics.vector.ImageVector> = mapOf(
    "drive" to Sym.DirectionsCar, "transit" to Sym.DirectionsBus, "bike" to Sym.DirectionsBike, "walk" to Sym.DirectionsWalk,
    "home" to Sym.Home, "work" to Sym.Work, "star" to Sym.Star, "favorite" to Sym.Favorite, "flag" to Sym.Flag,
    "place" to Sym.Place, "restaurant" to Sym.Restaurant, "shopping" to Sym.ShoppingCart,
)

/** Name, glyph and look for a trip's home-screen shortcut (issue #675), then the launcher's own
 *  confirmation. The look can copy the launcher's themed icons, which a shortcut does not get
 *  by itself. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun TripShortcutDialog(destinationName: String, travelModeKey: String, onDismiss: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = androidx.compose.runtime.remember { context.getSharedPreferences("vela_settings", android.content.Context.MODE_PRIVATE) }
    var name by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(destinationName.take(24)) }
    var icon by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(travelModeKey) }
    var themed by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(prefs.getBoolean("trip_shortcut_themed", false)) }
    app.vela.ui.VelaDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.trip_shortcut_add),
        confirmText = stringResource(R.string.trip_shortcut_add),
        onConfirm = {
            prefs.edit().putBoolean("trip_shortcut_themed", themed).apply()
            onDismiss()
            app.vela.ui.RouteActions.pinTrip?.invoke(name, icon, themed)
        },
        dismissText = stringResource(R.string.list_cancel),
        onDismiss = onDismiss,
    ) {
        androidx.compose.material3.OutlinedTextField(
            value = name, onValueChange = { name = it.take(24) }, singleLine = true,
            modifier = Modifier.fillMaxWidth().dpadHighlight().dpadFieldEscape(),
        )
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 12.dp),
        ) {
            app.vela.ui.map.PoiIcons.SHORTCUT_ICON_KEYS.forEach { key ->
                val sel = key == icon
                androidx.compose.material3.Surface(
                    shape = CircleShape,
                    color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(44.dp).dpadHighlight(CircleShape).clickable { icon = key },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            SHORTCUT_GLYPHS[key] ?: Sym.DirectionsCar, contentDescription = key,
                            tint = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text(stringResource(R.string.trip_shortcut_themed), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            androidx.compose.material3.Switch(checked = themed, onCheckedChange = { themed = it }, modifier = Modifier.dpadHighlight(CircleShape))
        }
    }
}
