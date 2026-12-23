package app.vela.ui.place

import app.vela.ui.icons.Sym
import app.vela.ui.icons.SymOutlined

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import app.vela.R
import app.vela.core.model.Route
import app.vela.core.model.TravelMode
import app.vela.ui.SheetPalette
import app.vela.ui.dpadHighlight
import app.vela.ui.formatDistance
import app.vela.ui.formatDuration
import app.vela.ui.nav.StepRow
import app.vela.ui.nav.StopDividerRow
import app.vela.ui.theme.isAppInDarkTheme
import kotlinx.coroutines.launch

/** A single floating sheet keeps the route and its endpoints together. The map
 *  remains interactive above it, including Vela's alternative route bubbles. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun AtlasDirectionsPanel(
    currentMode: TravelMode,
    routes: List<Route>,
    activeRoute: Route?,
    flockOnRoute: List<Int> = emptyList(),
    modeEtas: Map<TravelMode, String> = emptyMap(),
    onModeSelected: (TravelMode) -> Unit,
    avoidTolls: Boolean = false,
    avoidHighways: Boolean = false,
    avoidFerries: Boolean = false,
    onAvoidTolls: (Boolean) -> Unit = {},
    onAvoidTollsThisTrip: () -> Unit = {},
    onAvoidHighways: (Boolean) -> Unit = {},
    onAvoidFerries: (Boolean) -> Unit = {},
    onStartNav: () -> Unit,
    onSearchAlongRoute: (String) -> Unit,
    onTimeSelected: (Int, Long?) -> Unit = { _, _ -> },
    onEditStops: () -> Unit,
    altsOpen: Boolean = false,
    onAltsOpenChange: (Boolean) -> Unit = {},
    onSelectRoute: (Int) -> Unit = {},
    onShare: () -> Unit,
    onClose: () -> Unit,
    onStep: (Int) -> Unit = {},
    destName: String? = null,
    destAddress: String? = null,
    legStarts: List<Pair<Int, String>> = emptyList(),
    minimizeTick: Int = 0,
    onCollapsedChange: (Boolean) -> Unit = {},
    endpoints: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onShowTraffic: (() -> Unit)? = null,
) {
    val dark = isAppInDarkTheme()
    val ink = SheetPalette.ink(dark)
    val dim = SheetPalette.dim(dark)
    val collapsed = remember { mutableStateOf(true) }
    val firstFocus = app.vela.ui.rememberDpadAutoFocus() // D-pad: the panel opens on the Drive tab
    // Start asks first on a drive with tolls while "Warn before a route with tolls" is on (#909).
    val startClick = tollCheckedStart(currentMode, activeRoute, avoidTolls, onAvoidTollsThisTrip, onStartNav)
    // A third, smaller state below the summary (issue #616): the time and Start on one line, so a
    // small screen can see the route. Handle tap: minimized -> summary -> details. Swipe
    // down from the summary minimizes, swipe up restores; a map pan minimizes.
    val minimized = remember { mutableStateOf(false) }
    // Back on the minimized picker brings the picker back; only the next Back leaves the route.
    RoutePanelBack(minimized.value) { minimized.value = false }
    var downPull by remember { mutableStateOf(0f) }
    val bodyMax = LocalConfiguration.current.screenHeightDp * .58f
    val bodyH = remember { Animatable(0f) }
    val settleSpec = remember { spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 350f) }
    val decay = remember { exponentialDecay<Float>(frictionMultiplier = 1.6f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val bodyScroll = rememberScrollState()
    val options = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    var showOptions by remember { mutableStateOf(false) }
    LaunchedEffect(collapsed.value, bodyMax) {
        onCollapsedChange(collapsed.value)
        val target = if (collapsed.value) 0f else bodyMax
        if (bodyH.targetValue != target) bodyH.animateTo(target, settleSpec)
        if (!collapsed.value && showOptions) options.bringIntoView()
        showOptions = false
    }
    fun dragBy(dyPx: Float) {
        val dyDp = with(density) { dyPx.toDp().value }
        if (minimized.value) { downPull += dyDp; return }
        if (bodyH.value <= 0f && dyDp > 0f) downPull += dyDp else if (dyDp < 0f) downPull = 0f
        scope.launch { bodyH.snapTo((bodyH.value - dyDp).coerceIn(0f, bodyMax)) }
    }
    fun settle(velocityPxPerSec: Float) {
        val vDp = with(density) { velocityPxPerSec.toDp().value }
        val pulled = downPull; downPull = 0f
        if (minimized.value) {
            if (vDp < -FLING_COMMIT_DPS || pulled < -40f) minimized.value = false
            return
        }
        if (bodyH.value <= 0f && (vDp > FLING_COMMIT_DPS || pulled > 40f)) { minimized.value = true; return }
        val naturalEnd = decay.calculateTargetValue(bodyH.value, -vDp)
        val target = when {
            vDp < -FLING_COMMIT_DPS -> bodyMax
            vDp > FLING_COMMIT_DPS -> 0f
            else -> if (kotlin.math.abs(naturalEnd) < kotlin.math.abs(bodyMax - naturalEnd)) 0f else bodyMax
        }
        scope.launch {
            bodyH.animateTo(target, settleSpec, initialVelocity = -vDp)
            collapsed.value = target == 0f
        }
    }
    val conn = remember(bodyMax, density, activeRoute != null) {
        object : NestedScrollConnection {
            private var dragging = false
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                // Give a short viewport its own scroll before growing the sheet. Keep
                // ownership through a drag even as newly revealed steps add scroll range.
                val pullDown = available.y > 0f && bodyScroll.value == 0
                val pullUp = available.y < 0f && bodyH.value < bodyMax && activeRoute != null &&
                    (dragging || bodyScroll.value == bodyScroll.maxValue)
                if (!pullDown && !pullUp) return Offset.Zero
                dragging = true
                dragBy(available.y)
                return Offset(0f, available.y)
            }
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (dragging) { dragging = false; settle(available.y); return available }
                return Velocity.Zero
            }
        }
    }
    var seenTick by remember { mutableStateOf(minimizeTick) }
    LaunchedEffect(minimizeTick) {
        if (minimizeTick == seenTick) return@LaunchedEffect
        seenTick = minimizeTick
        if (collapsed.value) { minimized.value = true; return@LaunchedEffect }
        bodyH.animateTo(0f, settleSpec)
        collapsed.value = true
    }

    val route = activeRoute ?: routes.firstOrNull()
    val short = LocalConfiguration.current.screenHeightDp < 560 || density.fontScale > 1.4f
    app.vela.ui.theme.AtlasGlassCard(
        modifier.mapCardBounds(),
        shape = MapCardShape,
        contentColor = ink,
    ) {
        Column(
            Modifier.pointerInput(bodyMax, density) {
                sheetDragGestures(dragBy = { dragBy(it) }, settle = { settle(it) })
            }.padding(bottom = 10.dp),
        ) {
            app.vela.ui.map.AtlasSheetHandle(
                // Reserve the handle’s expanded 48dp tap area above the actions.
                Modifier.fillMaxWidth().padding(bottom = 10.dp).height(28.dp),
                label = stringResource(if (minimized.value || (collapsed.value && !altsOpen)) R.string.settings_expand else R.string.settings_collapse),
            ) {
                when {
                    minimized.value -> minimized.value = false
                    altsOpen -> onAltsOpenChange(false)
                    else -> collapsed.value = !collapsed.value
                }
            }
            if (minimized.value) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 18.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (route == null) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.weight(1f))
                    } else {
                        val duration = formatDuration(route.durationInTrafficSeconds ?: route.durationSeconds)
                        val distance = formatDistance(route.distanceMeters)
                        Column(Modifier.weight(1f)) {
                            Text(duration, style = MaterialTheme.typography.headlineSmall, color = trafficEtaColor(route, dark) ?: ink)
                            Text(distance, style = MaterialTheme.typography.bodyMedium, color = dim)
                        }
                        RouteGo(duration, distance, route.summary, startClick.active)
                    }
                    RoundAction(Sym.Close, stringResource(R.string.place_close_directions), dark, onClick = onClose)
                }
                return@Column
            }
            DirectionsHeader(onShare, onClose, onOptions = if (route == null) null else ({
                onAltsOpenChange(false)
                if (collapsed.value) {
                    showOptions = true
                    collapsed.value = false
                } else {
                    scope.launch { options.bringIntoView() }
                }
            }))
            // A single viewport works on both short sidebars and phones at large text sizes.
            Column(Modifier.weight(1f, fill = false).nestedScroll(conn).verticalScroll(bodyScroll)) {
                Spacer(Modifier.height(6.dp))
                ModeTabs(currentMode, modeEtas, ink, onModeSelected, firstFocus = firstFocus)
                val locations: @Composable () -> Unit = {
                    Box(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) { endpoints() }
                }
                if (!short) locations()
                if (route == null) {
                    Row(
                        Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(stringResource(R.string.place_finding_route), style = MaterialTheme.typography.bodyMedium, color = dim)
                    }
                } else {
                    AtlasRouteChoices(
                        routes, activeRoute, flockOnRoute, altsOpen, startClick,
                        onSelect = { i -> onSelectRoute(i); onAltsOpenChange(false) },
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                }
                if (short) locations()
                if (currentMode == TravelMode.BICYCLE) {
                    Column(Modifier.padding(horizontal = 18.dp)) {
                        BikeShareTripsChip()
                        BikeShareTripCards(ink, dim, dark)
                    }
                }
                if (route != null) {
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (routes.size > 1) {
                            RoutePill(
                                if (altsOpen) stringResource(R.string.exp_chooser_alts_back) else
                                    androidx.compose.ui.res.pluralStringResource(R.plurals.exp_chooser_alts, routes.size - 1, routes.size - 1),
                                if (altsOpen) Sym.ArrowBack else Sym.AltRoute,
                            ) { onAltsOpenChange(!altsOpen) }
                        } else {
                            Text(stringResource(R.string.exp_chooser_alts_none), style = MaterialTheme.typography.bodyMedium, color = dim)
                        }
                        RoutePill(stringResource(R.string.exp_chooser_add_stops), Sym.AddLocationAlt, onClick = onEditStops)
                    }
                    if (onShowTraffic != null) TrafficOnTapRow(onShowTraffic, ink, Modifier.padding(horizontal = 18.dp))
                }
                // Options, search along the route and the turn list share the same scroll.
                val bodyComposed by remember { derivedStateOf { !collapsed.value || bodyH.value > 1f } }
                if (bodyComposed && route != null) {
                    Column(
                        Modifier
                            .graphicsLayer {
                                alpha = (bodyH.value / 120f).coerceIn(0f, 1f)
                                clip = true
                                compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
                            }
                            .layout { measurable, constraints ->
                                val pl = measurable.measure(constraints)
                                // Reveal only the dragged distance, even for a 100-turn
                                // route. At full height the viewport scrolls to the end.
                                val h = if (bodyH.value >= bodyMax) pl.height
                                    else minOf(pl.height, bodyH.value.dp.roundToPx().coerceAtLeast(0))
                                layout(pl.width, h) { pl.place(0, 0) }
                            },
                    ) {
                        Column(Modifier.padding(top = 12.dp)) {
                            Box(Modifier.bringIntoViewRequester(options).padding(horizontal = 16.dp)) {
                                DepartTimeChooser(route, dim, isTransit = false, onTimeSelected = onTimeSelected)
                            }
                            if (currentMode == TravelMode.DRIVE) {
                                val camerasOn = app.vela.ui.FlockRouteAlert.on.value
                                val ctx = androidx.compose.ui.platform.LocalContext.current
                                AvoidChipsRow(
                                    avoidTolls, avoidHighways, avoidFerries, camerasOn,
                                    onAvoidTolls, onAvoidHighways, onAvoidFerries,
                                    onCameras = { toggleAvoidCameras(ctx, it) },
                                    labelColor = dim,
                                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                                )
                                if ((avoidTolls || avoidHighways || avoidFerries) && routes.isNotEmpty() && routes.all { it.avoidNotHonored }) {
                                    Row(Modifier.padding(start = 20.dp, end = 16.dp, top = 8.dp), verticalAlignment = Alignment.Top) {
                                        Icon(SymOutlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(stringResource(R.string.place_avoid_not_honored), style = MaterialTheme.typography.bodyMedium, color = ink)
                                    }
                                }
                            }
                            Text(
                                stringResource(R.string.exp_chooser_along),
                                style = MaterialTheme.typography.titleSmall,
                                color = ink,
                                modifier = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 8.dp),
                            )
                            Row(
                                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                app.vela.ui.QuickCategories.all().map { Triple(it.label, it.query, it.icon) }.forEach { (labelRes, query, icon) ->
                                    RoutePill(stringResource(labelRes), icon) { onSearchAlongRoute(query) }
                                }
                            }
                            if (route.maneuvers.isNotEmpty()) {
                                Text(
                                    stringResource(R.string.place_steps),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ink,
                                    modifier = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 4.dp),
                                )
                                // A street in a script the app's language cannot read shows the
                                // Latin name the route brought for it (Route.roadNamesLatin, SPEC 9.2).
                                val uiLang = app.vela.ui.AppLocale.effective().language
                                val latin = route.roadNamesLatin
                                Column(Modifier.padding(start = 20.dp, end = 8.dp)) {
                                    route.maneuvers.forEachIndexed { i, m ->
                                        legStarts.firstOrNull { it.first == i }?.let { (_, name) -> StopDividerRow(name) }
                                        StepRow(
                                            m = m, active = false, highlighted = false,
                                            romanize = { s -> if (s.isEmpty() || latin.isEmpty()) s else app.vela.core.voice.SpokenScript.forDisplay(s, uiLang, latin) },
                                            destName = destName, destAddress = destAddress,
                                            // The list drops to the summary, or it covers the map
                                            // the step is shown on. Keys go back to the Drive tab.
                                            onClick = {
                                                onStep(i)
                                                collapsed.value = true
                                                runCatching { firstFocus.requestFocus() }
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** What a route's time says beside the fastest route's, in the summary and in the list of routes
 *  alike, so the two never disagree: under [SAME_TIME_S] slower is about the same time. */
internal enum class RouteTimeWord { FASTEST, SAME, SLOWER }

internal const val SAME_TIME_S = 60.0

internal fun routeTimeWord(isFastest: Boolean, etaS: Double, fastestS: Double): RouteTimeWord = when {
    isFastest -> RouteTimeWord.FASTEST
    etaS - fastestS < SAME_TIME_S -> RouteTimeWord.SAME
    else -> RouteTimeWord.SLOWER
}

/** Whether the route picker on screen is minimized. MapScreen reads it to leave Back to the
 *  picker (it cannot take another argument: the method size limit). */
internal object RoutePanelState {
    val minimized = mutableStateOf(false)
}

/** A minimized route picker takes Back to restore itself (user 2026-10-06: a back swipe while
 *  looking at the route on the map closed the route and brought the place card back). */
@Composable
internal fun RoutePanelBack(minimized: Boolean, restore: () -> Unit) {
    androidx.compose.runtime.DisposableEffect(minimized) {
        RoutePanelState.minimized.value = minimized
        onDispose { RoutePanelState.minimized.value = false }
    }
    androidx.activity.compose.BackHandler(enabled = minimized && app.vela.ui.LocalSheetActive.current, onBack = restore)
}

@Composable
internal fun RoundAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, dark: Boolean, onClick: () -> Unit) {
    val tint = SheetPalette.dim(dark)
    HeaderCircleButton(icon, label, tint, tint, size = 48.dp, onClick = onClick)
}


/** Keep the four modes visible at typical widths. Stack the icon over the ETA on a narrow
 *  sidebar or with larger type. Unusually long localizations can still scroll into view. */
@Composable
internal fun ModeTabs(
    currentMode: TravelMode,
    modeEtas: Map<TravelMode, String>,
    ink: androidx.compose.ui.graphics.Color,
    onModeSelected: (TravelMode) -> Unit,
    modifier: Modifier = Modifier,
    /** D-pad: where focus lands when the panel opens (the Drive tab). */
    firstFocus: androidx.compose.ui.focus.FocusRequester? = null,
) {
    BoxWithConstraints(modifier.padding(horizontal = 12.dp)) {
        val dark = isAppInDarkTheme()
        val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
        val stacked = maxWidth < 380.dp * scale
        // Large text wraps within equal quarters. Scroll only when four touch
        // targets cannot physically fit, so Bike stays visible at 150% type.
        val scroll = maxWidth < 210.dp
        val group = RoundedCornerShape(if (stacked) 20.dp else 26.dp)
        val chip = RoundedCornerShape(if (stacked) 17.dp else 23.dp)
        val background = if (dark) androidx.compose.ui.graphics.Color(0xFF515159) else androidx.compose.ui.graphics.Color.White
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(group).background(app.vela.ui.theme.AtlasControls.field(dark))
                .then(if (scroll) Modifier.horizontalScroll(rememberScrollState()) else Modifier)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            listOf(
                Triple(TravelMode.DRIVE, R.string.place_mode_drive, Sym.DirectionsCar),
                Triple(TravelMode.TRANSIT, R.string.place_mode_transit, Sym.DirectionsBus),
                Triple(TravelMode.WALK, R.string.place_mode_walk, Sym.DirectionsWalk),
                Triple(TravelMode.BICYCLE, R.string.place_mode_bike, Sym.DirectionsBike),
            ).forEach { (mode, label, icon) ->
                val selected = mode == currentMode
                val tint = if (selected) MaterialTheme.colorScheme.primary else ink
                val item = (if (mode == TravelMode.DRIVE && firstFocus != null) Modifier.focusRequester(firstFocus) else Modifier)
                    .then(if (scroll) Modifier.widthIn(min = 72.dp * scale) else Modifier.weight(1f))
                    .fillMaxHeight().clip(chip)
                    .background(if (selected) background else androidx.compose.ui.graphics.Color.Transparent)
                    .dpadHighlight(chip)
                    .selectable(selected = selected, role = androidx.compose.ui.semantics.Role.Tab) { onModeSelected(mode) }
                    .heightIn(min = 48.dp).padding(horizontal = 3.dp, vertical = 4.dp)
                val content: @Composable () -> Unit = {
                    Icon(icon, contentDescription = stringResource(label), tint = tint, modifier = Modifier.size(20.dp))
                    Text(
                        modeEtas[mode] ?: stringResource(label), style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, color = tint,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
                if (stacked) {
                    Column(item, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { content() }
                } else {
                    Row(item, verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) { content() }
                }
            }
        }
    }
}

/** A saved route's mark in the route lists (issue #622): its name in a filled pill, so it reads
 *  as YOURS at a glance instead of as one more "via". */
@Composable
internal fun SavedRouteChip(name: String, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Sym.Bookmark, contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            stringResource(R.string.route_saved_label, name),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
    }
}

/** The pickers' "Avoid cameras": flips the saved switch and asks for the routes again. */
internal fun toggleAvoidCameras(context: android.content.Context, on: Boolean) {
    app.vela.ui.FlockRouteAlert.set(context, on)
    app.vela.ui.RouteActions.camerasChanged?.invoke()
}

/** One avoid chip: a stadium pill with a focus ring; a tap asks for the other state. */
@Composable
private fun AvoidChip(label: Int, selected: Boolean, onChange: (Boolean) -> Unit) {
    RoutePill(stringResource(label), selected = selected) { onChange(!selected) }
}

/**
 * The route picker's avoid row: one "Avoid" label and four short chips, tolls, highways, ferries
 * and cameras (with "Avoid" on every chip the fourth sat off the edge of a phone, unseen). It
 * scrolls sideways when the four do not fit. The step list's Drive options draw the same row
 * (issue #1121); each caller decides what a change does.
 */
@Composable
internal fun AvoidChipsRow(
    tolls: Boolean,
    highways: Boolean,
    ferries: Boolean,
    cameras: Boolean,
    onTolls: (Boolean) -> Unit,
    onHighways: (Boolean) -> Unit,
    onFerries: (Boolean) -> Unit,
    onCameras: (Boolean) -> Unit,
    labelColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).then(modifier),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.place_avoid_label), style = MaterialTheme.typography.labelLarge, color = labelColor)
        AvoidChip(R.string.place_avoid_short_tolls, tolls, onTolls)
        AvoidChip(R.string.place_avoid_short_highways, highways, onHighways)
        AvoidChip(R.string.place_avoid_short_ferries, ferries, onFerries)
        AvoidChip(R.string.place_avoid_short_cameras, cameras, onCameras)
    }
}
