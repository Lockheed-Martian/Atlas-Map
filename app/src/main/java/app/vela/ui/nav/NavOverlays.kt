package app.vela.ui.nav

import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.IconButton
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.verticalScroll
import app.vela.ui.theme.AtlasGlass
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.layout.imePadding
import app.vela.ui.theme.AtlasGlassCard
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.border
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.navigationBarsPadding
import app.vela.ui.icons.Sym
import app.vela.ui.icons.SymOutlined

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import app.vela.ui.map.coversMap
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.animation.core.animateFloat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vela.R
import app.vela.core.model.Lane
import app.vela.core.model.ManeuverType
import app.vela.ui.SheetPalette
import app.vela.ui.formatArrivalClock
import kotlinx.coroutines.launch
import app.vela.ui.formatDistance
import app.vela.ui.formatDuration
import app.vela.ui.theme.isAppInDarkTheme
import app.vela.ui.theme.isAppInAmoled
import androidx.compose.foundation.BorderStroke
// D-pad-only operation (docs/dpad.md) — one import block so upstream merges stay clean.
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import app.vela.ui.dpadFieldEscape
import app.vela.ui.dpadAutoFocus
import app.vela.ui.dpadHighlight
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor

/**
 * Top banner during navigation, styled like Google's: a large directional turn
 * arrow for [type], the distance to the maneuver, the instruction with any
 * **highway/exit shields** pulled out of the text, a **lane-guidance** strip
 * (from [laneHint]), and a compact "then <icon>" preview of the maneuver after
 * this one ([nextText]/[nextType]).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManeuverBanner(
    text: String,
    distanceMeters: Double,
    type: ManeuverType = ManeuverType.STRAIGHT,
    // Roundabout shape for [type], when the router measured one - lets the glyph be drawn at the
    // real exit angle and circulation instead of a fixed picture (issue #259). Null draws neutral.
    roundabout: app.vela.core.model.RoundaboutGeometry? = null,
    ref: String? = null,
    // The road the shown maneuver enters, written as it stands in [text] (shortened, romanized).
    // When [text] contains it, the card puts it on its own large line ([TurnCardText]).
    road: String? = null,
    laneHint: String? = null,
    lanes: List<Lane> = emptyList(),
    nextText: String? = null,
    nextType: ManeuverType? = null,
    nextRoundabout: app.vela.core.model.RoundaboutGeometry? = null,
    nextRef: String? = null,
    currentRef: String? = null, // highway ref of the road being driven -> persistent shield chip
    nextDistanceMeters: Double? = null,
    // Destination lines for the ARRIVE step (name + address, either may be blank — offline
    // routing can have only a street, an address, or nothing but the tapped coordinates).
    destName: String? = null,
    destAddress: String? = null,
    // Approach gate for lane arrows AND the compound "then" row — speed-scaled by the caller
    // (max(800 m, v×30 s)): a 75 mph exit needs the lanes ~1 km out, a city turn at 800 m.
    laneShowM: Double = LANE_SHOW_M,
    previewing: Boolean = false,
    // Off-route latch: the banner headline becomes "Rerouting..." (Google-style) instead of a stale
    // old-route instruction. Step preview still shows the previewed step normally.
    offRoute: Boolean = false,
    // Off the route with no signal and no way back planned (NavSession): "No signal" and where
    // the route is, instead of a "Rerouting..." that never ends.
    backToRoute: app.vela.core.nav.BackToRoute? = null,
    // OpenStreetMap bans this turn and the way round was too long to take instead (TurnBans):
    // a warning line under the instruction.
    mayBeBanned: Boolean = false,
    showInstructionText: Boolean = true,
    onPreviewNext: () -> Unit = {},
    onPreviewPrev: () -> Unit = {},
    onExitPreview: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // Swiping the banner left/right walks the upcoming steps (Google-style): the
    // card grays out, shows that step, and the map's preview marker + camera move
    // there (driven by previewStepIndex). Tapping it resumes live guidance.
    // The instruction stays bright on a dark directional banner in both appearance modes.
    // Preserve the user's wallpaper colors and the independent preview state.
    val night = app.vela.ui.theme.isMapDark()
    val material = app.vela.ui.theme.wallpaperColorsInUse()
    val scheme = MaterialTheme.colorScheme
    val container = when {
        material -> if (previewing) scheme.surfaceVariant else scheme.primaryContainer
        previewing -> NavPreviewGray
        isAppInAmoled() -> Color.Black
        else -> app.vela.ui.theme.AtlasControls.turnPanel(night)
    }
    val content = if (material) (if (previewing) scheme.onSurfaceVariant else scheme.onPrimaryContainer)
    else androidx.compose.ui.graphics.Color.White
    val previewSaid = stringResource(R.string.nav_preview_tap_resume)
    // The card tracks your finger as you drag (translationX = offsetX); on release
    // past a threshold it slides the rest of the way out, swaps to the next/prev
    // step, then the new card slides in from the opposite edge — like flicking a
    // pager. Below threshold it springs back.
    // Off the route the old route's next step and lanes are stale: neither shows while it asks
    // for a new one, nor with no signal to ask with.
    // The rules are TurnCard's, which a trip's card lines and their replay use too.
    val offLine = app.vela.core.nav.TurnCard.offLine(offRoute, backToRoute != null, previewing)
    // Previewing an individual step hides the following turn.
    val thenShown = app.vela.core.nav.TurnCard.thenShown(nextText, nextType, nextDistanceMeters, distanceMeters, laneShowM, previewing, offLine)
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    // `pointerInput(Unit)` builds the gesture detector ONCE, capturing these lambdas
    // as they were at first composition — which closed over the *first* step index.
    // Without this, every swipe re-ran previewStep(liveStep+1) → the same card forever.
    // rememberUpdatedState keeps the captured refs pointing at the latest lambdas.
    val latestNext by rememberUpdatedState(onPreviewNext)
    val latestPrev by rememberUpdatedState(onPreviewPrev)
    // COMPACT mode on very short screens (ported from alltechdev/vela-dpad, credit ars18):
    // the 54dp glyph + full paddings buried the map on sub-500dp-tall displays, so the banner
    // shrinks its chrome there. Ordinary phones and tall head units never trip the gate.
    val compact = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 500
    // LARGE TEXT: in portrait the card and its "Then" tab stay within BANNER_MAX_FRACTION of the
    // screen. Past it the card's text steps down, never below the default size, and tries one step
    // back up at each new maneuver (never within one, so it cannot flip between two sizes).
    val baseDensity = LocalDensity.current
    val conf = LocalConfiguration.current
    // In real px (the configuration's density): "Interface size" scales LocalDensity, not the screen.
    val capPx = if (conf.screenHeightDp > conf.screenWidthDp) {
        (conf.screenHeightDp * conf.densityDpi / 160f * BANNER_MAX_FRACTION).roundToInt()
    } else Int.MAX_VALUE
    val fitFloor = (1f / baseDensity.fontScale).coerceAtMost(1f)
    val fit = remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    LaunchedEffect(text, type, previewing, offRoute) {
        if (fit.floatValue < 1f) fit.floatValue = (fit.floatValue / BANNER_FIT_STEP).coerceAtMost(1f)
    }
    androidx.compose.runtime.CompositionLocalProvider(
        LocalDensity provides androidx.compose.ui.unit.Density(baseDensity.density, baseDensity.fontScale * fit.floatValue),
    ) {
    // Main card + detached "then" strip share the caller's slot, so measured
    // offsets below (compass, chips) stay right.
    Column(
        modifier.onSizeChanged { s ->
            if (s.height > capPx && fit.floatValue > fitFloor + 0.001f) {
                val step = (capPx.toFloat() / s.height).coerceIn(BANNER_FIT_MIN_STEP, BANNER_FIT_STEP)
                fit.floatValue = (fit.floatValue * step).coerceAtLeast(fitFloor)
            }
        },
    ) {
    Card(
        Modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = offsetX.value }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dx ->
                        change.consume()
                        scope.launch { offsetX.snapTo(offsetX.value + dx) }
                    },
                    onDragEnd = {
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        scope.launch {
                            when {
                                offsetX.value <= -110f -> {
                                    offsetX.animateTo(-w); latestNext(); offsetX.snapTo(w); offsetX.animateTo(0f)
                                }
                                offsetX.value >= 110f -> {
                                    offsetX.animateTo(w); latestPrev(); offsetX.snapTo(-w); offsetX.animateTo(0f)
                                }
                                else -> offsetX.animateTo(0f)
                            }
                        }
                    },
                )
            }
            // D-pad step preview (docs/dpad.md): focus the banner, then LEFT/RIGHT walk the
            // upcoming steps (the key mirror of the swipe above); OK resumes live guidance
            // (via the clickable below while previewing). Placed BEFORE the clickable so key
            // events bubbling up from its focus target reach this handler; the extra
            // focusable() only exists when the clickable isn't there (one focus stop always).
            .dpadHighlight(RoundedCornerShape(12.dp))
            .onKeyEvent { ev ->
                val previewKey = ev.key == Key.DirectionLeft || ev.key == Key.DirectionRight
                when {
                    !previewKey -> false
                    ev.type != KeyEventType.KeyUp -> true // consume the DOWN so focus doesn't move
                    ev.key == Key.DirectionRight -> { latestNext(); true }
                    else -> { latestPrev(); true }
                }
            }
            .then(
                // The gray says it is a preview, as on Google's card; a screen reader hears it.
                if (previewing) Modifier.semantics { stateDescription = previewSaid }.clickable(onClick = onExitPreview) else Modifier.focusable(),
            ),
        shape = RoundedCornerShape(if (compact) 22.dp else 28.dp),
        border = BorderStroke(0.7.dp, content.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
    ) {
        val noSignal = backToRoute != null && !previewing
        val rerouting = (offRoute || noSignal) && !previewing
        val full = text.ifEmpty { stringResource(R.string.nav_maneuver_continue) }
        val strings = app.vela.core.i18n.NavStringsRegistry.current()
        // Sentence layout: headline = the SPOKEN form of the instruction (primary sign destination
        // only), so the card and the voice can never disagree; the chips row carries the stylized
        // route + exit. The sign's secondary cities ([rest]) are a dim one-liner, subordinate, and
        // harmless if a monster sign ellipsizes it (user-agreed design 2026-07-16).
        val headline = strings.spokenSign(full)
        val rest = if (headline.length < full.length) full.substring(headline.length).trim(':', ' ') else ""
        val signs = app.vela.core.nav.TurnCard.signs(text, ref, type, currentRef, rerouting)
        // Glance layout, placed as Google's card places it: the arrow, then the distance on top,
        // the exit tab and shields on their own row (with the sign's streets beside them), and ONE
        // large line for where you are going: the road entered, or the sign's towns. The verb is
        // not shown (the arrow and the exit tab say it); a roundabout keeps its exit phrase.
        // Depart ("Head north"), the arrival, rerouting and a step the language cannot take apart
        // keep the sentence layout.
        val parts = app.vela.core.nav.TurnCard.textParts(full, road, type, rerouting, signs, strings)
        val glance = parts != null
        // The road you're ON, as its stylized shield - persistent for the whole stretch (user
        // 2026-07-16: on the TOP card, and always, not only when a maneuver mentions the route).
        // Skipped when the upcoming maneuver's own chips already show the same route, while
        // rerouting (the headline owns the row), and on a swiped-ahead step.
        val cur = app.vela.core.nav.TurnCard.currentShield(currentRef, rerouting, signs, previewing)
        val padV = when {
            compact -> 8.dp
            glance -> 12.dp
            else -> 16.dp
        }
        // Only show lane guidance when you're actually APPROACHING the maneuver (Google-style):
        // otherwise the arrows sit there for miles telling you to pick a lane for an exit way
        // ahead. In step preview (swiping ahead) always, since you're inspecting a step.
        val laneOn = app.vela.core.nav.TurnCard.lanesShown(distanceMeters, laneShowM, previewing, offLine, lanes, laneHint)
        val padStart = when {
            compact -> 12.dp
            glance -> 14.dp
            else -> 18.dp
        }
        Column {
        Column(
            Modifier.padding(
                start = padStart,
                end = if (compact) 12.dp else 18.dp,
                top = padV,
                bottom = if (laneOn) 8.dp else padV,
            ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // The refresh glyph SPINS while rerouting (user 2026-07-16: nothing moved, so a
                    // slow fetch read as frozen). The angle is read in graphicsLayer - a draw-phase
                    // read, so the infinite transition never recomposes the banner; it only exists
                    // while rerouting is showing at all.
                    if (noSignal) {
                        Icon(Sym.PublicOff, contentDescription = null, modifier = Modifier.size(if (compact) 36.dp else 54.dp))
                    } else if (rerouting) {
                        val spin = androidx.compose.animation.core.rememberInfiniteTransition(label = "reroute")
                        val angle by spin.animateFloat(
                            initialValue = 0f, targetValue = 360f,
                            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                                androidx.compose.animation.core.tween(1100, easing = androidx.compose.animation.core.LinearEasing),
                            ),
                            label = "reroute-angle",
                        )
                        Icon(
                            Sym.Refresh,
                            contentDescription = null,
                            modifier = Modifier
                                .size(if (compact) 36.dp else 54.dp)
                                .graphicsLayer { rotationZ = angle },
                        )
                    } else Icon(
                        if (isRoundabout(type)) rememberRoundaboutGlyph(roundabout) else maneuverIcon(type),
                        // In the glance layout the arrow stands for the verb the card no longer
                        // writes, so a screen reader hears the whole instruction from it.
                        contentDescription = if (glance || !showInstructionText) full else null,
                        modifier = Modifier.size(
                            when {
                                compact -> 36.dp
                                glance -> 62.dp
                                else -> 54.dp
                            },
                        ),
                    )
                }
                Spacer(Modifier.width(if (compact) 10.dp else 14.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // One line that shrinks to fit beside the shield: wrapped at large text it
                        // took two headline lines. Reset only when its length changes, not on
                        // every distance tick.
                        val distText = when {
                            noSignal -> stringResource(R.string.nav_no_signal)
                            rerouting -> stringResource(R.string.nav_rerouting)
                            else -> formatDistance(distanceMeters)
                        }
                        // At a glance the distance sits above the road, a size under it and in
                        // the regular weight, as on Google's card.
                        FitText(
                            distText,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = if (compact) 23.sp else 30.sp,
                                lineHeight = if (compact) 27.sp else 35.sp,
                                letterSpacing = (-0.7).sp,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = LocalContentColor.current,
                            modifier = Modifier.weight(1f),
                            resetKey = distText.length,
                        )
                        if (cur != null) {
                            Spacer(Modifier.width(8.dp))
                            SignChip(Sign(isExit = false, label = cur), onBanner = true)
                        }
                    }
                    // The sign's streets ride beside the exit tab, as Google writes "519B J St".
                    val signRoads = if (showInstructionText) parts?.signRoads.orEmpty() else ""
                    if (signs.isNotEmpty() || signRoads.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 2.dp, bottom = 1.dp),
                        ) {
                            signs.forEach { SignChip(it, onBanner = true, exitLeft = exitOnLeft(type)) }
                            if (signRoads.isNotEmpty()) Text(
                                roadNames(signRoads),
                                style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.align(Alignment.CenterVertically).clearAndSetSemantics { },
                            )
                        }
                    }
                    if (noSignal && backToRoute != null) {
                        Text(
                            stringResource(backToRouteRes(backToRoute.side), formatDistance(backToRoute.meters)),
                            style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = BANNER_HEADLINE_LINES,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (parts != null && showInstructionText) Column(Modifier.clearAndSetSemantics { }) {
                        if (isRoundabout(type) && parts.lead.isNotEmpty()) Text(
                            parts.lead,
                            style = MaterialTheme.typography.bodyLarge,
                            color = content.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        // Empty when the sign named only the route the chips already show.
                        // Google's sizes: the road in medium, a sign's towns in the regular weight.
                        if (parts.main.isNotEmpty()) {
                            val mainStyle = MaterialTheme.typography.titleLarge.copy(
                                fontSize = if (compact) 18.sp else 22.sp,
                                lineHeight = if (compact) 22.sp else 27.sp,
                                letterSpacing = (-0.4).sp,
                                fontWeight = if (parts.towns) FontWeight.Medium else FontWeight.SemiBold,
                            )
                            if (parts.towns && " / " in parts.main) {
                                // A sign's towns keep to one line, as Google's card does: as many as fit,
                                // the first at least (it may wrap). The voice still reads the whole sign.
                                androidx.compose.foundation.layout.BoxWithConstraints {
                                    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
                                    val w = constraints.maxWidth
                                    val shown = remember(parts.main, w, mainStyle) {
                                        val towns = parts.main.split(" / ")
                                        (towns.size downTo 2).map { towns.take(it).joinToString(" / ") }.firstOrNull { t ->
                                            !measurer.measure(roadNames(t), mainStyle, maxLines = 1, constraints = Constraints(maxWidth = w)).hasVisualOverflow
                                        } ?: towns.first()
                                    }
                                    Text(roadNames(shown), style = mainStyle, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            } else Text(roadNames(parts.main), style = mainStyle, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        if (parts.sub.isNotEmpty()) Text(
                            parts.sub,
                            style = MaterialTheme.typography.bodyLarge,
                            color = content.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else if (!rerouting && showInstructionText) {
                        Text(
                            headline,
                            style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = BANNER_HEADLINE_LINES,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (rest.isNotBlank()) Text(
                            rest,
                            style = MaterialTheme.typography.bodyMedium,
                            color = content.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (mayBeBanned && !rerouting) TurnBanWarning(content)
                    // The arrive step names WHERE you're arriving (Google-style): the business or
                    // label, and its address when that adds anything. Skip a line that would just
                    // repeat the instruction text.
                    if (showInstructionText && type == ManeuverType.ARRIVE) {
                        val name = destName?.trim().orEmpty()
                        val addr = destAddress?.trim()?.takeIf { it.isNotEmpty() && !it.equals(name, ignoreCase = true) }
                        if (name.isNotEmpty() && !text.contains(name, ignoreCase = true)) {
                            Text(
                                name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                        addr?.let {
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = content.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }
        // Lanes on a darker strip across the card's foot, centered, as on Google's card: the real
        // per-lane diagram from OSRM (a cell per lane, the arrows for THIS turn lit) when we have
        // it, else the count-based hint from Google's markup.
        if (laneOn) {
            Box(
                // The per-lane diagram brings its own margins, Google's: the strip is 56 dp.
                Modifier.fillMaxWidth().background(if (previewing && !material) NavPreviewStrip else Color.Black.copy(alpha = 0.22f))
                    .padding(vertical = if (lanes.isNotEmpty()) 0.dp else 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                // With the wallpaper's colors the unlit arrows sit halfway between the ink and the strip,
                // so they stay faint but visible on a pale card as on a dark one.
                val laneDim = if (material) androidx.compose.ui.graphics.lerp(content, Color.Black.copy(alpha = 0.22f).compositeOver(container), 0.55f) else null
                if (lanes.isNotEmpty()) LaneDiagram(lanes, type, on = content, plain = true, compact = compact, dimInk = laneDim)
                else laneHint?.let { LaneGuide(it, type, on = content) }
            }
        }
        }
        if (thenShown && nextText != null && nextType != null) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(1.dp).background(content.copy(alpha = 0.14f)))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = if (compact) 5.dp else 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text(
                    stringResource(R.string.nav_compound_then).replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelLarge,
                    color = content.copy(alpha = 0.8f),
                )
                Icon(
                    if (isRoundabout(nextType)) rememberRoundaboutGlyph(nextRoundabout) else maneuverIcon(nextType),
                    contentDescription = if (showInstructionText) null else nextText,
                    modifier = Modifier.size(22.dp),
                )
                if (showInstructionText) {
                    Text(
                        roadNames(app.vela.core.nav.TurnCard.thenRow(nextText)),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
    }
    }
}

private const val BANNER_MAX_FRACTION = 0.33f
/** One step of the card's text toward fitting, and back up at a new maneuver. */
private const val BANNER_FIT_STEP = 0.9f
/** The largest single step down, for a card far over its height. */
private const val BANNER_FIT_MIN_STEP = 0.7f
/** The instruction's most lines before it is cut with an ellipsis. */
private const val BANNER_HEADLINE_LINES = 3

// Show the lane diagram only within this distance of the maneuver (~0.5 mi): beyond it the arrows are
// just noise telling you to pick a lane for an exit miles ahead.
internal const val LANE_SHOW_M = app.vela.core.nav.TurnCard.LANE_SHOW_M

/** [text] in a first-strong isolate (U+2068 .. U+2069): a figure and its unit ("15.3 mi") keep
 *  their order and stay together inside a line in a right-to-left language. */
internal fun bidiIsolate(text: String): String = "\u2068" + text + "\u2069"

internal val NavPreviewGray = androidx.compose.ui.graphics.Color(0xFF51565B)
internal val NavPreviewStrip = androidx.compose.ui.graphics.Color(0xFF373B40)
// The nav bottom bar as a drag handle (see NavControls): how far it must be lifted to commit to
// the step sheet, how far it may lift at all, and the upward fling speed that commits regardless.
private const val NAV_BAR_LIFT_COMMIT_DP = 56
private const val NAV_BAR_LIFT_MAX_FRACTION = 0.5f // of the screen height: the sheet's list cap
private const val NAV_BAR_FLING_PX_S = 900f

/** True when the next maneuver follows closely enough to show the compound "then ..." preview
 *  ([app.vela.core.nav.TurnCard.isCompoundNext]). */
internal fun isCompoundNext(nextDistanceMeters: Double?): Boolean = app.vela.core.nav.TurnCard.isCompoundNext(nextDistanceMeters)

/** The line under "No signal" that says where the route is ("The route is 300 ft to your left"),
 *  on the phone's card, the glance screen and the car's card. Its argument is the distance. */
internal fun backToRouteRes(side: app.vela.core.nav.BackToRoute.Side?): Int = when (side) {
    app.vela.core.nav.BackToRoute.Side.LEFT -> R.string.nav_back_to_route_left
    app.vela.core.nav.BackToRoute.Side.RIGHT -> R.string.nav_back_to_route_right
    app.vela.core.nav.BackToRoute.Side.AHEAD -> R.string.nav_back_to_route_ahead
    app.vela.core.nav.BackToRoute.Side.BEHIND -> R.string.nav_back_to_route_behind
    null -> R.string.nav_back_to_route_away
}

/** A suffix belongs with its street name, even on two lines. */
internal fun roadNames(text: String): String =
    text.split(" / ").joinToString(" / ") { name ->
        val suffix = app.vela.core.util.RoadNameShort.trailingType(name)
        if (suffix == null) name else name.trimEnd().dropLast(suffix.length).trimEnd() + "\u00A0" + suffix
    }

/** True when the exit leaves on the left, so its tab's arrow points that way. */
internal fun exitOnLeft(type: ManeuverType): Boolean = when (type) {
    ManeuverType.RAMP_LEFT, ManeuverType.SLIGHT_LEFT, ManeuverType.KEEP_LEFT, ManeuverType.FORK_LEFT,
    ManeuverType.TURN_LEFT, ManeuverType.SHARP_LEFT -> true
    else -> false
}

/** A highway shield or exit tab extracted from an instruction. */
internal typealias Sign = app.vela.core.nav.CardSign

/** The turn card's badges ([app.vela.core.nav.TurnCard.roadSigns]). */
internal fun roadSigns(text: String, explicitRef: String? = null): List<Sign> = app.vela.core.nav.TurnCard.roadSigns(text, explicitRef)

/** The step's own ref for its shields, or null for an exit whose ref is the road being driven
 *  ([app.vela.core.nav.TurnCard.aheadRef]). */
internal fun aheadRef(type: ManeuverType?, ref: String?, currentRef: String?): String? = app.vela.core.nav.TurnCard.aheadRef(type, ref, currentRef)

/** One route however it is written ([app.vela.core.nav.TurnCard.routeKey]). */
internal fun routeKey(label: String): String = app.vela.core.nav.TurnCard.routeKey(label)

/** "This turn may not be allowed": OpenStreetMap bans the turn Google takes (TurnBans). */
@Composable
internal fun TurnBanWarning(color: Color, modifier: Modifier = Modifier) {
    Row(modifier.padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(app.vela.ui.icons.SymOutlined.Warning, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            stringResource(R.string.nav_turn_may_be_banned),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = color,
        )
    }
}

@Composable
internal fun SignChip(sign: Sign, onBanner: Boolean = false, exitLeft: Boolean = false) {
    // On the turn card the tab and the shield's direction take the card's own ink: white on the
    // live green card, dark on a previewed step's light card in the light theme.
    val bannerInk = LocalContentColor.current
    if (sign.isExit) {
        // Google's exit tab: the number in an outlined box with an arrow to the exit's side
        // ("4A" and an arrow up and to the right).
        val ink = if (onBanner) bannerInk else MaterialTheme.colorScheme.onPrimaryContainer
        Row(
            Modifier
                .border(1.5.dp, ink, RoundedCornerShape(4.dp))
                .padding(start = 6.dp, end = 3.dp, top = 1.dp, bottom = 1.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                sign.label.removePrefix("Exit ").trim(),
                color = ink,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
            Icon(
                Sym.NorthWest,
                contentDescription = null,
                tint = ink,
                modifier = Modifier.size(16.dp).graphicsLayer { if (!exitLeft) scaleX = -1f },
            )
        }
    } else {
        // Real highway-shield shapes (interstate / US-route / state marker), inferred from the
        // ref; falls back to the plain bordered chip for anything unrecognized. `onBanner`
        // carries the card's content color; elsewhere it defaults to the theme ink.
        RouteShield(
            sign.label,
            ink = if (onBanner) bannerInk else MaterialTheme.colorScheme.onPrimaryContainer,
            // On the card the direction word is as white as the rest, as on Google's.
            dim = if (onBanner) bannerInk else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
        )
    }
}

/** Lane-guidance strip from a hint like "Use the left 2 lanes": a row of
 *  turn-direction arrows for the lanes you want, plus the hint text. We don't
 *  get a per-lane diagram from Google's response, so this shows the count and
 *  direction rather than faking the full lane layout. */
/** Single-line text that SHRINKS to fit its width (never wraps, never ellipsizes) — for the
 *  nav card's trip time against the big driving buttons and Interface-size scaling. Steps down
 *  8% per layout pass while overflowing, floored at 55% of the base size. The fit starts over
 *  when the text's [fitShape] changes, not when only its figures do: started over on every
 *  distance tick, a line that did not fit drew full size and cut off for a frame each time. */
@Composable
private fun FitText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    resetKey: Any = fitShape(text), // what starts the fit over at full size
) {
    val scaleState = remember(resetKey) { androidx.compose.runtime.mutableStateOf(1f) }
    val scale = scaleState.value
    Text(
        text,
        style = style,
        color = color,
        maxLines = 1,
        softWrap = false,
        fontSize = style.fontSize * scale,
        onTextLayout = { if (it.hasVisualOverflow && scaleState.value > 0.55f) scaleState.value *= 0.92f },
        modifier = modifier,
    )
}

/** [text] with every digit as 0: "15.3 mi · 20:45" and "15.2 mi · 20:46" have one shape, and
 *  "900 ft · 20:46" another. A shrink-to-fit line starts over at full size when it changes. */
internal fun fitShape(text: String): String = buildString(text.length) { text.forEach { append(if (it.isDigit()) '0' else it) } }

/** [FitText] for the trip time: the numbers in semibold, the units in the regular weight. */
@Composable
private fun FitDuration(text: String, style: androidx.compose.ui.text.TextStyle, color: Color) {
    val scaleState = remember(fitShape(text)) { androidx.compose.runtime.mutableStateOf(1f) }
    val styled = remember(text) {
        androidx.compose.ui.text.buildAnnotatedString {
            text.forEach { ch ->
                pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = if (ch.isDigit() || ch == '<') FontWeight.SemiBold else FontWeight.Normal))
                append(ch); pop()
            }
        }
    }
    Text(
        styled, style = style, color = color, maxLines = 1, softWrap = false,
        fontSize = style.fontSize * scaleState.value,
        onTextLayout = { if (it.hasVisualOverflow && scaleState.value > 0.55f) scaleState.value *= 0.92f },
    )
}

@Composable
private fun LaneGuide(hint: String, type: ManeuverType, on: Color = MaterialTheme.colorScheme.onPrimaryContainer) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            color = on.copy(alpha = 0.14f),
            shape = RoundedCornerShape(6.dp),
        ) {
            Row(
                Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                repeat(laneArrowCount(hint)) {
                    Icon(maneuverIcon(type), contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
        Text(hint, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

private fun laneArrowCount(hint: String): Int {
    val n = Regex("\\d+").find(hint)?.value?.toIntOrNull()
    return (n ?: if (hint.contains("any", ignoreCase = true)) 2 else 1).coerceIn(1, 3)
}

/** Google-style lane diagram: one cell per approach lane, drawn in road order, each showing the
 *  arrow(s) that lane permits. Lanes that serve THIS maneuver ([Lane.valid]) are bright; the rest are
 *  dimmed, so you can see which lane to be in. Data is OSRM's per-lane `indications`/`valid`.
 *  Every lane is drawn: a row wider than the room it has draws smaller ([laneUnitToFit]). */
@Composable
internal fun LaneDiagram(
    lanes: List<Lane>,
    maneuver: ManeuverType = ManeuverType.STRAIGHT,
    on: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier,
    plain: Boolean = false, // no tile of its own: the turn card's lane strip is the background
    compact: Boolean = false, // the compact card on a short screen: smaller lanes, like its arrow
    dimInk: Color? = null, // the unlit arrows' color, when the card's own colors call for another
) {
    val bright = on
    // Flat mid-gray for the arrows you're NOT taking — a solid color (not a translucent tint of
    // `on`) so overlapping strokes don't build up into a muddy skeuomorphic blob.
    // On the turn card's strip it is Google's unlit arrow gray.
    val dim = dimInk ?: if (plain) Color(0xFF909090) else Color(0xFF80868B)
    // One unit of Google's lane glyph, which is 97 units tall: 37 dp on the turn card's strip, as
    // Google's, 24 dp on the compact card of a short screen (landscape), whose arrow and text are
    // smaller too, and 21 dp in the step list and the glance card.
    val fullUnit = when {
        plain && compact -> (24f / 97f).dp
        plain -> (1f / 2.625f).dp
        else -> (21f / 97f).dp
    }
    val laneSets = laneArrows(lanes, maneuver)
    androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
    val unit = if (constraints.hasBoundedWidth) laneUnitToFit(lanes.size, fullUnit.value, maxWidth.value).dp else fullUnit
    Surface(color = if (plain) Color.Transparent else on.copy(alpha = 0.10f), shape = RoundedCornerShape(8.dp)) {
        Row(
            Modifier.padding(start = LANE_ROW_END_DP.dp, end = LANE_ROW_END_DP.dp, top = if (plain) unit * LANE_TOP else 6.dp, bottom = if (plain) 0.dp else 2.dp),
            verticalAlignment = Alignment.Top,
        ) {
            lanes.forEachIndexed { i, _ ->
                val arrows = laneSets[i]
                fun lit(ind: String) = ind in arrows.lit
                // Every arrow the lane allows stands whole on the lane's center (laneGlyphs); dim
                // ones are drawn first so the lit one lies on top where they share the shaft. Glyphs
                // reach past the cell to the side, as Google's do; a short dash under the arrows
                // parts the lanes.
                Canvas(Modifier.size(width = unit * LANE_PITCH, height = unit * (LANE_GLYPH + LANE_FOOT))) {
                    val u = unit.toPx()
                    val foot = u * LANE_GLYPH
                    val body = Stroke(u * LANE_STROKE, cap = StrokeCap.Butt, join = StrokeJoin.Round)
                    laneGlyphs(arrows.kinds, size.width / 2f, foot, u).sortedBy { if (lit(it.indication)) 1 else 0 }.forEach { g ->
                        val color = if (lit(g.indication)) bright else dim
                        drawPath(lanePath(g.body), color, style = body)
                        drawPath(lanePath(laneHeadOutline(g, u)).apply { close() }, color)
                    }
                    if (i < lanes.lastIndex) drawLine(dim, Offset(size.width, foot + u * 2f), Offset(size.width, foot + u * LANE_FOOT), u * 5f)
                }
            }
        }
    }
    }
}

/** The lane row's margin at each end, where the end lanes' glyphs reach past their cells. */
private const val LANE_ROW_END_DP = 8f

/** The lane glyph's unit in dp: [unitDp] at most, and small enough that [count] lanes fit
 *  [maxWidthDp] with the row's ends. A road of more lanes than fit draws every lane smaller rather
 *  than leave some out; the car's host fits its lane image the same way. */
internal fun laneUnitToFit(count: Int, unitDp: Float, maxWidthDp: Float): Float {
    if (count <= 0 || !maxWidthDp.isFinite()) return unitDp
    val fit = (maxWidthDp - 2 * LANE_ROW_END_DP) / (count * LANE_PITCH)
    return if (fit > 0f) minOf(unitDp, fit) else unitDp
}

/** One lane's arrows and the ones lit for the turn ([app.vela.core.nav.TurnCard.LaneArrows]). */
internal typealias LaneArrows = app.vela.core.nav.TurnCard.LaneArrows

/** The arrows [lane] draws for [maneuver] ([app.vela.core.nav.TurnCard.laneArrows]). */
internal fun laneArrows(lane: Lane, maneuver: ManeuverType, unmarkedTurn: Boolean = false): LaneArrows =
    app.vela.core.nav.TurnCard.laneArrows(lane, maneuver, unmarkedTurn)

/** The arrows of each of [lanes] for [maneuver] ([app.vela.core.nav.TurnCard.laneArrows]). */
internal fun laneArrows(lanes: List<Lane>, maneuver: ManeuverType): List<LaneArrows> = app.vela.core.nav.TurnCard.laneArrows(lanes, maneuver)

/** The glyph an indication draws: anything unknown is straight. */
private fun laneKind(indication: String): String = app.vela.core.nav.TurnCard.laneKind(indication)

// Google's lane glyph, measured off its turn card, in units of a glyph 97 tall (its pixels at 2.625x).
internal const val LANE_GLYPH = 97f   // tip of a straight arrow above the lane's foot
internal const val LANE_STROKE = 10.1f
internal const val LANE_PITCH = 83f   // lane to lane
internal const val LANE_TOP = 26f     // strip above the tallest tip
internal const val LANE_FOOT = 25f    // strip under the foot, where the lane dashes are
internal const val LANE_BARB = 19.2f   // each side of the head, a 90 degree chevron
internal const val LANE_ROUND = 3.3f   // radius of the corners at the barbs' ends; the point is sharp

/** One arrow of a lane in canvas pixels: [body] runs from the lane's foot up through its bend to
 *  the head, and [head] is the chevron (barb end, point, barb end). */
internal class LaneGlyph(val indication: String, val body: List<Offset>, val head: List<Offset>)

/**
 * The arrows of one lane whose foot is at ([cx], [foot]), [u] pixels to the unit (a glyph is 97
 * units tall). They are Google's: every arrow the lane allows is its own whole glyph standing on
 * the lane's center, and a lane with several draws them over one another. So a straight-or-right
 * lane is a straight arrow with the right arrow's bend coming off its shaft, and that turn looks
 * the same as in the right-only lane beside it.
 *
 * In units, x out from the center and y up from the foot: a straight arrow's head is at 89.9. A
 * turn bends 90 degrees at 48.5 on a radius of 8 and its head is 49.4 out. A slight turn bends 45
 * degrees at 50.6 on a radius of 20, head 52.8 along. A sharp turn bends 135 degrees at 37.3 on a
 * radius of 4 and its head, pointing down and out, is 44.7 along. A U-turn goes to the left: up to
 * 52, over a half circle of radius 12.5, and down to a head at 10. Unknown indications are
 * straight.
 */
internal fun laneGlyphs(indications: List<String>, cx: Float, foot: Float, u: Float): List<LaneGlyph> {
    fun at(x: Double, y: Double) = Offset(cx + (x * u).toFloat(), foot - (y * u).toFloat())
    fun glyph(ind: String, pts: List<Pair<Double, Double>>, dx: Double, dy: Double): LaneGlyph {
        val (px, py) = pts.last()
        val barbs = listOf(135.0, -135.0).map { d ->
            val a = Math.toRadians(d)
            at(px + LANE_BARB * (dx * kotlin.math.cos(a) - dy * kotlin.math.sin(a)), py + LANE_BARB * (dx * kotlin.math.sin(a) + dy * kotlin.math.cos(a)))
        }
        return LaneGlyph(ind, pts.map { (x, y) -> at(x, y) }, listOf(barbs[0], at(px, py), barbs[1]))
    }
    // Up the shaft, a bend of [deg] (clockwise, so a right turn is positive) at [corner] on [radius],
    // and on [along] from the corner to the head.
    fun bent(ind: String, deg: Double, corner: Double, radius: Double, along: Double): LaneGlyph {
        val side = kotlin.math.sign(deg); val turn = Math.toRadians(kotlin.math.abs(deg))
        val tangent = radius * kotlin.math.tan(turn / 2)
        val ox = side * radius; val oy = corner - tangent
        val arc = (0..8).map { k -> val a = turn * k / 8; ox - side * radius * kotlin.math.cos(a) to oy + radius * kotlin.math.sin(a) }
        val dx = side * kotlin.math.sin(turn); val dy = kotlin.math.cos(turn)
        return glyph(ind, listOf(0.0 to 0.0) + arc + listOf(dx * along to corner + dy * along), dx, dy)
    }
    return indications.map(::laneKind).distinct().map { ind ->
        when (ind) {
            "right" -> bent(ind, 90.0, 48.5, 8.0, 49.4)
            "left" -> bent(ind, -90.0, 48.5, 8.0, 49.4)
            "slight right" -> bent(ind, 45.0, 50.6, 20.0, 52.8)
            "slight left" -> bent(ind, -45.0, 50.6, 20.0, 52.8)
            "sharp right" -> bent(ind, 135.0, 37.3, 4.0, 44.7)
            "sharp left" -> bent(ind, -135.0, 37.3, 4.0, 44.7)
            "uturn" -> {
                val over = (0..12).map { k -> val a = Math.PI * k / 12; -12.5 + 12.5 * kotlin.math.cos(a) to 52.0 + 12.5 * kotlin.math.sin(a) }
                glyph(ind, listOf(0.0 to 0.0) + over + listOf(-25.0 to 10.0), 0.0, -1.0)
            }
            else -> glyph(ind, listOf(0.0 to 0.0, 0.0 to 89.9), 0.0, 1.0)
        }
    }
}

/**
 * The outline of [g]'s head in canvas pixels, [u] to the unit: a chevron one stroke wide with a
 * sharp point and square barb ends whose four corners are rounded (radius [LANE_ROUND]), as on
 * Google's card. It runs point, outer and inner corner of one barb, the inner vertex the shaft
 * meets, then the other barb.
 */
internal fun laneHeadOutline(g: LaneGlyph, u: Float): List<Offset> {
    val h = LANE_STROKE / 2f * u
    val p = g.head[1]
    fun unit(o: Offset): Offset { val l = kotlin.math.hypot(o.x, o.y); return Offset(o.x / l, o.y / l) }
    val b = listOf(g.head[0], g.head[2]).map { unit(it - p) }
    val d = unit(-(b[0] + b[1]))
    val corners = listOf(0, 1).map { i ->
        val e = if (i == 0) g.head[0] else g.head[2]
        val other = if (i == 0) g.head[2] else g.head[0]
        val n = Offset(-b[i].y, b[i].x).let { if ((it.x * (other.x - e.x) + it.y * (other.y - e.y)) > 0f) -it else it }
        (e + n * h) to (e - n * h)
    }
    val miter = h * kotlin.math.sqrt(2f)
    val poly = listOf(p + d * miter, corners[0].first, corners[0].second, p - d * miter, corners[1].second, corners[1].first)
    val r = LANE_ROUND * u
    return poly.flatMapIndexed { i, c ->
        if (i == 0 || i == 3) return@flatMapIndexed listOf(c)
        val from = unit(c - poly[i - 1]); val to = unit(poly[(i + 1) % poly.size] - c)
        val a = c - from * r; val z = c + to * r
        (0..4).map { k -> val t = k / 4f; a * ((1 - t) * (1 - t)) + c * (2 * t * (1 - t)) + z * (t * t) }
    }
}

private fun lanePath(points: List<Offset>) = Path().apply {
    moveTo(points[0].x, points[0].y)
    points.drop(1).forEach { lineTo(it.x, it.y) }
}

/** Search the remainder of the trip. Leave the maneuver visible above the card
 * whenever the remaining height can hold the field and at least one category row. */
@Composable
fun NavSearchChips(
    bannerBottomPx: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    onPick: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    recents: List<app.vela.core.data.RecentQuery> = emptyList(),
) {
    val dark = isAppInDarkTheme()
    val amoled = isAppInAmoled()
    val cfg = LocalConfiguration.current
    val sidebar = app.vela.ui.map.usesMapSidebar(cfg)
    val autoFocus = app.vela.ui.rememberDpadAutoFocus()
    // The floating search card leaves a live map visible on every window size.
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.26f))
                .pointerInput(Unit) { detectTapGestures { onClose() } },
        )
        androidx.compose.foundation.layout.BoxWithConstraints(
            Modifier.align(Alignment.BottomStart).navigationBarsPadding().imePadding()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                .then(if (sidebar) Modifier.width(app.vela.ui.map.sidePanelWidth()) else Modifier.fillMaxWidth()),
        ) {
            val banner = with(LocalDensity.current) { bannerBottomPx.toDp() }
            val top = if (banner > 0.dp && maxHeight - banner >= 232.dp) Modifier.padding(top = banner)
                else Modifier.statusBarsPadding()
            AtlasGlassCard(
                modifier = Modifier.align(Alignment.BottomStart).then(top)
                    .padding(start = if (sidebar) 8.dp else 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp)
                    .coversMap(),
                shape = navBarShape(),
                contentColor = SheetPalette.ink(dark),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().background(SheetPalette.row(dark, amoled), androidx.compose.foundation.shape.CircleShape).padding(horizontal = 4.dp),
                    ) {
                        IconButton(onClick = onClose, modifier = Modifier.focusRequester(autoFocus).dpadHighlight(androidx.compose.foundation.shape.CircleShape)) {
                            Icon(Sym.ArrowBack, contentDescription = stringResource(R.string.place_back), tint = SheetPalette.ink(dark))
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = SheetPalette.ink(dark)),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { if (query.isNotBlank()) onPick(query.trim()) }),
                            decorationBox = { inner ->
                                if (query.isEmpty()) {
                                    Text(
                                        stringResource(R.string.place_search_along_route),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = SheetPalette.dim(dark),
                                    )
                                }
                                inner()
                            },
                            // dpadFieldEscape: UP/DOWN leave the field instead of being eaten as cursor
                            // moves, so the tiles below stay key-reachable (docs/dpad.md).
                            modifier = Modifier.weight(1f).padding(vertical = 14.dp).dpadFieldEscape(),
                        )
                    }
                    // The same categories as everywhere else (fuel and charging first), as large tiles: three to a row.
                    Column(
                        Modifier.padding(top = 12.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val tile = RoundedCornerShape(22.dp)
                        app.vela.ui.QuickCategories.forDrive().chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { chip ->
                                    Column(
                                        Modifier.weight(1f)
                                            .clip(tile)
                                            .background(SheetPalette.row(dark, amoled))
                                            .dpadHighlight(tile)
                                            .clickable { onPick(chip.query) }
                                            .padding(vertical = 14.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Box(
                                            Modifier.size(38.dp).background(app.vela.ui.map.categoryTint(chip.label), CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(chip.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        FitText(
                                            stringResource(chip.label), style = MaterialTheme.typography.labelLarge,
                                            color = SheetPalette.ink(dark),
                                        )
                                    }
                                }
                                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                        // Recent searches under the tiles, as on Google's page: a tap runs it along the route.
                        if (recents.isNotEmpty()) {
                            Text(
                                stringResource(R.string.mapscreen_section_recent), style = MaterialTheme.typography.titleSmall,
                                color = SheetPalette.dim(dark), modifier = Modifier.padding(top = 12.dp, start = 4.dp),
                            )
                            recents.take(6).forEach { r ->
                                Row(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).dpadHighlight(RoundedCornerShape(10.dp))
                                        .clickable { onPick(r.query) }.padding(horizontal = 4.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Sym.History, contentDescription = null, tint = SheetPalette.dim(dark), modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Text(r.query, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Bottom bar during navigation: remaining time/distance + an End button. */
@Composable
fun NavControls(
    remainingDistanceMeters: Double,
    remainingSeconds: Double,
    offRoute: Boolean,
    paused: Boolean = false,
    onStop: () -> Unit,
    onSteps: () -> Unit,
    traffic: app.vela.core.model.TrafficGrade? = null,
    showListButton: Boolean = true, // false = the chevron handle alone (a focusable button itself)
    // A drag that commits reports how far the bar's top edge had risen (px), so the step sheet
    // can take over from exactly there instead of sliding in from the screen bottom.
    onStepsFromDrag: ((liftPx: Float) -> Unit)? = null,
    // What shows UNDER the figures while the bar is being pulled up: the step rows, rendered by
    // the same composable the sheet uses, so a partial drag already reads the list (Google's one
    // continuous sheet). Null = the bar just grows blank.
    preview: (@Composable () -> Unit)? = null,
    // How far the drag may open the well: the same cap the sheet's list gets (null = half the
    // screen), so the bar never stands taller than the sheet that replaces it.
    maxLift: androidx.compose.ui.unit.Dp? = null,
    // The road you are on, shown in the handle row instead of the floating pill (issue #553).
    roadName: String? = null,
    // Pause in the bar's right slot; null leaves the slot as it was.
    onPause: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val lift = remember { Animatable(0f) }
    val liftScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val latestSteps by rememberUpdatedState(onSteps)
    val maxLiftPx = with(density) { (maxLift ?: (LocalConfiguration.current.screenHeightDp * NAV_BAR_LIFT_MAX_FRACTION).dp).toPx() }
    // The preview's natural height (set in the well's layout pass): the drag never opens the
    // well past the rows it has, or the card would stand taller than the sheet that replaces it.
    val previewNaturalPx = remember { floatArrayOf(0f) }
    AtlasGlassCard(
        modifier
            .coversMap() // docs/dpad.md, map keys
            .fillMaxWidth()
            // dpad-ok: OK on NavBarTop's handle opens the step list, the same as this drag.
            .pointerInput(Unit) {
                val commitPx = with(density) { NAV_BAR_LIFT_COMMIT_DP.dp.toPx() }
                val tracker = androidx.compose.ui.input.pointer.util.VelocityTracker()
                detectVerticalDragGestures(
                    onDragStart = { tracker.resetTracking() },
                    onVerticalDrag = { change, dy ->
                        change.consume()
                        tracker.addPosition(change.uptimeMillis, change.position)
                        val cap = if (previewNaturalPx[0] > 0f) minOf(maxLiftPx, previewNaturalPx[0]) else maxLiftPx
                        liftScope.launch { lift.snapTo((lift.value + dy).coerceIn(-cap, 0f)) }
                    },
                    onDragEnd = {
                        val vy = tracker.calculateVelocity().y
                        val commit = -lift.value > commitPx || vy < -NAV_BAR_FLING_PX_S
                        liftScope.launch {
                            if (commit) {
                                // Left lifted on purpose: the sheet replaces this bar on the next
                                // frame, starting from the edge the finger left it at.
                                val fromDrag = onStepsFromDrag
                                if (fromDrag != null) fromDrag(-lift.value) else latestSteps()
                            } else {
                                lift.animateTo(0f)
                            }
                        }
                    },
                    onDragCancel = { liftScope.launch { lift.animateTo(0f) } },
                )
            },
        shape = navBarShape(),
        contentColor = navBarLook().ink,
    ) {
        NavBarTop(
            remainingDistanceMeters = remainingDistanceMeters,
            remainingSeconds = remainingSeconds,
            offRoute = offRoute,
            paused = paused,
            onStop = onStop,
            onSteps = onSteps,
            traffic = traffic,
            showListButton = showListButton,
            handleUp = true,
            roadName = roadName,
            onPause = onPause,
        )
        // The well the drag opens under the figures: exactly the lift tall, clipped, holding the
        // step rows at the sheet's own list padding so they do not move at the handover. Read in
        // the layout phase, so the drag never recomposes the bar.
        if (preview != null) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clipToBounds()
                    .layout { measurable, constraints ->
                        val h = (-lift.value).roundToInt().coerceAtLeast(0)
                        val p = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
                        previewNaturalPx[0] = p.height.toFloat()
                        layout(p.width, h) { p.place(0, 0) }
                    }
                    .padding(start = 20.dp, end = 8.dp, bottom = 8.dp),
            ) { Column { preview() } }
        }
    }
}

@Composable
fun NavBarButton(onClick: () -> Unit, filled: Boolean = false, end: Boolean = false, content: @Composable () -> Unit) {
    val look = navBarLook()
    val bg = when {
        end -> app.vela.ui.theme.AtlasControls.end
        filled -> MaterialTheme.colorScheme.primary
        else -> look.ink.copy(alpha = 0.10f)
    }
    val ink = when {
        end -> Color.White
        filled -> MaterialTheme.colorScheme.onPrimary
        else -> look.ink
    }
    androidx.compose.material3.FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp).dpadHighlight(CircleShape),
        colors = androidx.compose.material3.IconButtonDefaults.filledIconButtonColors(containerColor = bg, contentColor = ink),
    ) { content() }
}

@Composable
fun NavFab(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier.size(48.dp).shadow(3.dp, CircleShape).clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        AtlasGlass(Modifier.matchParentSize(), shape = CircleShape) {}
        androidx.compose.runtime.CompositionLocalProvider(LocalContentColor provides navBarLook().ink) { content() }
    }
}

@Composable
fun NavRecenterPill(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.shadow(3.dp, CircleShape).clip(CircleShape).dpadHighlight(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        AtlasGlass(Modifier.matchParentSize(), shape = CircleShape) {}
        Row(
            Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(SymOutlined.Navigation, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(stringResource(R.string.mapscreen_recenter), color = navBarLook().ink, style = MaterialTheme.typography.titleMedium)
        }
    }
}

val NavBarColor = androidx.compose.ui.graphics.Color(0xFF101214)

/** What the drive's bottom bar wears: the theme's own surface and inks under wallpaper colors,
 *  white with dark inks in the light theme, near-black with light inks in the dark ones. It was
 *  near-black in every theme for a while (Google's bar), which sat badly under a light app
 *  (issue #679). [onDark] says which set of fixed inks sits on it. */
class NavBarLook(val bg: Color, val ink: Color, val dim: Color, val onDark: Boolean)

@Composable
fun navBarLook(): NavBarLook =
    if (app.vela.ui.theme.wallpaperColorsInUse()) NavBarLook(
        MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurface,
        MaterialTheme.colorScheme.onSurfaceVariant, isAppInDarkTheme(),
    ) else if (!isAppInDarkTheme()) NavBarLook(SheetPalette.bg(false, false), SheetPalette.InkLight, SheetPalette.DimLight, false)
    else NavBarLook(NavBarColor, SheetPalette.InkDark, SheetPalette.DimDark, true)

fun navBarShape(): androidx.compose.ui.graphics.Shape = RoundedCornerShape(30.dp)

@Composable
fun NavBarTop(
    remainingDistanceMeters: Double,
    remainingSeconds: Double,
    offRoute: Boolean,
    paused: Boolean = false,
    onStop: () -> Unit,
    onSteps: () -> Unit,
    traffic: app.vela.core.model.TrafficGrade?,
    showListButton: Boolean,
    handleUp: Boolean,
    roadName: String? = null,
    // Pause in the bar's right slot (user 2026-09-18). Null keeps the slot empty, which is what a
    // touch phone had there: a 54 dp spacer holding the figures centered against End. The list
    // button still wins the slot when it is asked for.
    onPause: (() -> Unit)? = null,
) {
    val look = navBarLook()
    val barInk = look.ink
    val barDim = look.dim
    // No-traffic-signal ETA: Google's bar reads white-on-black here, not the
    // sheet ink - the bar is a black pill in both themes (see NavControls).
    val etaColor = when (traffic) {
        null -> look.ink
        app.vela.core.model.TrafficGrade.HEAVY -> SheetPalette.statusRed(look.onDark)
        app.vela.core.model.TrafficGrade.MODERATE -> SheetPalette.statusAmber(look.onDark)
        // Good-traffic green on the black pill: Google's vivid green, not the deep
        // light-theme value. A themed light bar takes the deep one.
        app.vela.core.model.TrafficGrade.LIGHT -> if (look.onDark) androidx.compose.ui.graphics.Color(0xFF4CAF50) else androidx.compose.ui.graphics.Color(0xFF188038)
    }
    val handleCd = stringResource(if (handleUp) R.string.nav_steps_handle_cd else R.string.steps_close_cd)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Taps on the grip and the accessible figures button do the same thing.
        // A second clickable node here would grow to 48dp and overlap Pause and End.
        val tapGrip by rememberUpdatedState(onSteps)
        Box(
            Modifier.fillMaxWidth().pointerInput(Unit) { detectTapGestures { tapGrip() } }
                .padding(top = 8.dp, bottom = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(36.dp, 5.dp).background(barInk.copy(alpha = 0.26f), CircleShape))
        }
        if (!roadName.isNullOrBlank()) {
            Text(
                roadName,
                modifier = Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = barInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(start = 10.dp, end = 12.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // With a stop still ahead the main figures are the stop's, a line under them names it,
            // and the whole trip's time and arrival follow on a line of their own. The stop's name
            // needs its line to itself: on one line the two cut each other off.
            val leg = NavLegFigures.leg.value
            val shownSeconds = leg?.stop?.seconds ?: remainingSeconds
            val shownMeters = leg?.stop?.distanceM ?: remainingDistanceMeters
            val stopName = leg?.stop?.label?.takeIf { it.isNotBlank() } ?: stringResource(R.string.nav_bar_your_stop)
            // A screen reader hears both, in words: the stop's figures, then the whole trip's.
            val figuresCd = leg?.let {
                stringResource(
                    R.string.nav_bar_stop_cd,
                    formatDuration(it.stop.seconds), formatDistance(it.stop.distanceM), stopName, formatArrivalClock(it.stop.seconds),
                    formatDuration(it.tripSeconds), formatDistance(it.tripMeters), formatArrivalClock(it.tripSeconds),
                )
            }
            Column(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(18.dp))
                    .dpadHighlight(RoundedCornerShape(18.dp))
                    .clickable(role = Role.Button, onClickLabel = handleCd, onClick = onSteps)
                    .semantics { contentDescription = handleCd }
                    .then(
                    if (figuresCd != null) Modifier.clearAndSetSemantics { contentDescription = figuresCd } else Modifier,
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                var pausedTick by remember { mutableStateOf(0) }
                LaunchedEffect(paused) { while (paused) { kotlinx.coroutines.delay(30_000); pausedTick++ } }
                val arrival = formatArrivalClock(shownSeconds).also { pausedTick }
                androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                    // At a large font or in a short-width panel, trade columns for stacked facts.
                    if (maxWidth >= (186f * LocalDensity.current.fontScale).dp) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            NavFigure(arrival, stringResource(R.string.atlas_nav_arrival), barInk, barDim, Modifier.weight(1.15f))
                            NavFigure(formatDuration(shownSeconds), stringResource(R.string.nav_trip_time), etaColor, barDim, Modifier.weight(1f))
                            NavFigure(formatDistance(shownMeters), stringResource(R.string.nav_distance), barInk, barDim, Modifier.weight(1f))
                        }
                    } else Column(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        FitDuration(formatDuration(shownSeconds), style = MaterialTheme.typography.titleLarge, color = etaColor)
                        FitText(bidiIsolate(formatDistance(shownMeters)) + " · " + bidiIsolate(arrival),
                            style = MaterialTheme.typography.bodyMedium, color = barDim)
                    }
                }
                if (paused || offRoute) Text(stringResource(if (paused) R.string.nav_paused else R.string.nav_rerouting),
                    style = MaterialTheme.typography.labelMedium, color = barInk)
                // Which stop the figures above are for; a long name is cut, never the figures.
                if (leg != null) {
                    Text(
                        stringResource(R.string.nav_bar_to_stop, stopName),
                        style = MaterialTheme.typography.labelLarge,
                        color = barDim,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    FitText(
                        stringResource(R.string.nav_bar_trip, formatDuration(leg.tripSeconds), formatArrivalClock(leg.tripSeconds).also { pausedTick }),
                        style = MaterialTheme.typography.labelLarge,
                        color = barDim,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            // Bigger driving targets (user 2026-07-11, car-screen use): 54dp buttons, 26dp glyphs.
            // Both can want this slot: the step-list button is asked for by "Prefer buttons over
            // swipes", and pause is the default. Someone who asked for buttons gets both rather
            // than a silent choice between them; the figures column shrinks to fit (FitText).
            if (showListButton) {
                NavBarButton(onClick = onSteps) {
                    Icon(Sym.List, contentDescription = stringResource(R.string.nav_steps), modifier = Modifier.size(26.dp))
                }
            }
            if (showListButton && onPause != null) Spacer(Modifier.width(6.dp))
            if (onPause != null) {
                // Paused, it fills like End does: the bar already says "Paused" beside the figures,
                // and the control that put the drive on hold should look held.
                NavBarButton(onClick = onPause, filled = paused) {
                    Icon(
                        if (paused) Sym.PlayArrow else Sym.Pause,
                        contentDescription = stringResource(if (paused) R.string.nav_resume else R.string.nav_pause),
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            if (showListButton || onPause != null) Spacer(Modifier.width(6.dp))
            NavBarButton(onClick = onStop, end = true) {
                Icon(Sym.Close, contentDescription = stringResource(R.string.nav_end), modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
private fun NavFigure(value: String, label: String, ink: Color, secondary: Color, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        FitText(
            value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 22.sp, lineHeight = 26.sp, letterSpacing = (-0.6).sp,
                fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum",
            ),
            color = ink,
        )
        FitText(label, style = MaterialTheme.typography.labelMedium, color = secondary)
    }
}

/** Arrival/trip summary shown when nav reaches the destination: a "you've
 *  arrived" card with the trip's total time and distance, and a Done button to
 *  return to the map. */
@Composable
fun ArrivalSummary(
    destinationLabel: String,
    destinationAddress: String = "",
    tripSeconds: Double,
    tripDistanceMeters: Double,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    // "Save the way you drove" (issue #622): shown when the drive left the planned route.
    onSaveDriven: ((String) -> Unit)? = null,
    drivenDefaultName: String = "",
) {
    var naming by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    if (naming && onSaveDriven != null) {
        var draft by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(drivenDefaultName) }
        app.vela.ui.VelaDialog(
            onDismissRequest = { naming = false },
            title = stringResource(R.string.route_save_title),
            confirmText = stringResource(R.string.list_save),
            onConfirm = { naming = false; onSaveDriven(draft) },
            dismissText = stringResource(R.string.list_cancel),
            onDismiss = { naming = false },
        ) {
            androidx.compose.material3.OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.take(60) },
                singleLine = true,
                label = { Text(stringResource(R.string.route_save_hint)) },
                modifier = Modifier.fillMaxWidth().dpadFieldEscape(),
            )
        }
    }
    AtlasGlassCard(
        modifier = modifier.coversMap().fillMaxWidth(),
        shape = navBarShape(),
        contentColor = navBarLook().ink,
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Sym.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 12.dp).size(42.dp))
                Column {
                    Text(stringResource(R.string.nav_arrived), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (destinationLabel.isNotBlank()) {
                        Text(destinationLabel, style = MaterialTheme.typography.bodyLarge)
                    }
                    if (destinationAddress.isNotBlank() && !destinationAddress.equals(destinationLabel, ignoreCase = true)) {
                        Text(destinationAddress, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                Column {
                    Text(stringResource(R.string.nav_trip_time), style = MaterialTheme.typography.labelMedium)
                    Text(
                        formatDuration(tripSeconds),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Column {
                    Text(stringResource(R.string.nav_distance), style = MaterialTheme.typography.labelMedium)
                    Text(
                        formatDistance(tripDistanceMeters),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            // Where the drive ended is where the car is: one tap saves it, the same as the map's
            // parking button. Not offered after a walk or a ride, or with that button hidden.
            if (app.vela.ui.ParkingButton.on.value && app.vela.ui.ParkingActions.arrivedByCar?.invoke() == true) {
                var parked by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                val context = androidx.compose.ui.platform.LocalContext.current
                val noFix = stringResource(R.string.map_parking_no_fix)
                Spacer(Modifier.height(16.dp))
                androidx.compose.material3.FilledTonalButton(
                    onClick = {
                        if (app.vela.ui.ParkingActions.saveHere?.invoke() == true) parked = true
                        else android.widget.Toast.makeText(context, noFix, android.widget.Toast.LENGTH_SHORT).show()
                    },
                    enabled = !parked,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).dpadHighlight(CircleShape),
                ) {
                    Icon(Sym.LocalParking, contentDescription = null, modifier = Modifier.padding(end = 8.dp).size(18.dp))
                    Text(stringResource(if (parked) R.string.map_parking_saved else R.string.map_parking_save))
                }
            }
            if (onSaveDriven != null) {
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.driven_route_title), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                androidx.compose.material3.FilledTonalButton(
                    onClick = { naming = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).dpadHighlight(CircleShape),
                ) {
                    Text(stringResource(R.string.driven_route_save))
                }
            }
            Spacer(Modifier.height(16.dp))
            // Key-first devices: the card opens on Done, so OK ends the trip.
            val doneFocus = androidx.compose.runtime.remember { androidx.compose.ui.focus.FocusRequester() }
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).dpadAutoFocus(doneFocus).dpadHighlight(androidx.compose.material3.ButtonDefaults.shape),
            ) {
                Text(stringResource(R.string.nav_done))
            }
        }
    }
}

/**
 * The in-drive "add this as a stop?" card (Settings > Navigation, off by default). A tap on a place
 * while driving only OFFERS it; this card's button is the second tap that changes the drive, which
 * is the whole point: one stray touch at speed must not re-route you.
 *
 * The card takes itself away. [autoDismissMs] runs a shade across the Dismiss pill
 * ([app.vela.ui.TimedPromptButton]) and calls [onDismiss] at zero, so an offer the driver
 * ignores cannot sit over the map for the rest of the drive; the countdown restarts with
 * [offerKey], which changes on every tap. Key paths get a longer window from the caller, and the
 * countdown stops while focus is on the card.
 */
@Composable
fun NavStopOffer(
    name: String,
    meta: String,
    onAdd: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    // Issue #604: the tapped place is already a stop, so the card also offers to take it out.
    onRemove: (() -> Unit)? = null,
    autoDismissMs: Long = 10_000L,
    // Changes on every offer, so a second tap on the same place restarts the clock.
    offerKey: Any = name,
) {
    // Focus anywhere on the card stops the clock until it leaves, as on the faster-route card.
    var held by remember(offerKey) { mutableStateOf(false) }
    AtlasGlassCard(
        modifier = modifier.coversMap().fillMaxWidth().onFocusChanged { held = it.hasFocus },
        shape = navBarShape(),
        contentColor = navBarLook().ink,
    ) {
        Column(Modifier.padding(start = 18.dp, end = 16.dp, top = 14.dp, bottom = 16.dp)) {
            Text(
                name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
            if (meta.isNotBlank()) {
                Text(
                    meta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
            }
            // Google Maps' timed prompt under the name: the dismiss as an X pill carrying the clock,
            // then the action pills at the same width. Restarts on a new offer only: a recomposition while the same offer is up (a
            // speedo tick, the detour figure landing) must not give the driver back their ten seconds.
            val clock = app.vela.ui.rememberPromptCountdown(autoDismissMs, onDismiss, restartKey = offerKey, held = held)
            val card = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                app.vela.ui.TimedCloseButton(
                    label = stringResource(R.string.mapscreen_dismiss),
                    onClick = onDismiss,
                    countdown = clock,
                    card = card,
                )
                if (onRemove != null) {
                    Spacer(Modifier.width(8.dp))
                    app.vela.ui.TimedPromptButton(
                        label = stringResource(R.string.nav_stop_offer_remove),
                        onClick = onRemove,
                        countdown = null,
                        modifier = Modifier.weight(1f),
                        card = card,
                    )
                }
                Spacer(Modifier.width(8.dp))
                app.vela.ui.TimedPromptButton(
                    label = stringResource(R.string.nav_stop_offer_add),
                    onClick = onAdd,
                    countdown = null,
                    modifier = Modifier.weight(1f),
                    primary = true,
                    card = card,
                )
            }
        }
    }
}

/**
 * The drive's two "hold something" controls behind ONE button (user 2026-09-18).
 *
 * Pause and mute used to sit as a two-target pill in the nav stack, which is 112 dp of a small
 * phone's right edge for two things you touch rarely. Now there is one 56 dp button: on a running
 * drive the FIRST tap slides the three voice choices out beside it for [OPEN_MS], on, alerts only
 * and off with the current one filled, and a second tap on the same button pauses (pausing on the
 * first tap made holding the drive the only way to reach the voice); while paused, one tap resumes.
 * A LONG PRESS steps the voice through the three, for people who know where it is. The button
 * carries both states - the glyph is pause or resume, the accent fill says the drive is held, and a
 * muted drive wears a small crossed speaker (a bell in "Alerts only") - because one control
 * standing for two states has to show both.
 *
 * Long press is touch-only by nature; the slide-out is the key path to the voice, which is what
 * keeps this D-pad legal.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun NavHoldControls(
    paused: Boolean,
    muted: Boolean,
    onPause: () -> Unit,
    onVoice: (muted: Boolean, alertsOnly: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    var openedAt by remember { mutableStateOf(0L) }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    LaunchedEffect(open, openedAt) {
        if (open) {
            kotlinx.coroutines.delay(OPEN_MS)
            open = false
        }
    }
    // A pick by keypad removes the focused choice with the slide-out, so focus comes back to the
    // button instead of jumping to the turn card.
    val buttonFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        VoiceSlideOut(
            open = open,
            muted = muted,
            onVoice = onVoice,
        ) { open = false; runCatching { buttonFocus.requestFocus() } }
        Surface(
            shape = CircleShape,
            color = if (paused) MaterialTheme.colorScheme.primary else navBarLook().bg,
            contentColor = if (paused) MaterialTheme.colorScheme.onPrimary else navBarLook().ink,
            shadowElevation = 3.dp,
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .focusRequester(buttonFocus)
                    .dpadHighlight(CircleShape)
                    .combinedClickable(
                        // The FIRST tap only opens the pop-out (user 2026-09-18). Pausing on that
                        // tap meant the one way to reach mute was to hold the drive first, which
                        // is not what the reach was for; the second tap on the same target, which
                        // has not moved, pauses. Anyone who knows the long press never sees this.
                        onClick = {
                            // Paused, the glyph already says what a tap does, so resuming is never
                            // the two-tap case.
                            if (open || paused) onPause() else open = true
                            openedAt = System.currentTimeMillis()
                        },
                        onLongClick = {
                            haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            // Steps on, alerts only, off, for people who know where it is.
                            val alertsOnly = app.vela.ui.VoiceAlertsOnly.on.value
                            if (!muted) onVoice(true, true) else if (alertsOnly) onVoice(true, false) else onVoice(false, false)
                            open = false
                        },
                        onClickLabel = stringResource(
                            when {
                                paused -> R.string.nav_resume
                                open -> R.string.nav_pause
                                else -> R.string.nav_hold_controls
                            }
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (paused) Sym.PlayArrow else Sym.Pause,
                    contentDescription = stringResource(R.string.nav_hold_controls),
                )
                if (muted) {
                    // The second state, as a badge rather than a second button: a held drive and a
                    // silent one are different things and the button has to say which it is.
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .size(18.dp),
                    ) {
                        Icon(
                            if (app.vela.ui.VoiceAlertsOnly.on.value) Sym.NotificationsActive else Sym.VolumeOff,
                            contentDescription = null,
                            modifier = Modifier.padding(3.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * The drive's speaker button with Pause in the bar: the glyph is the current voice mode, and a
 * tap slides the three choices out beside it for [OPEN_MS] (issue 735). It wears what the other
 * floating buttons wear, and so does its slide-out.
 */
@Composable
fun NavVoiceButton(
    muted: Boolean,
    onVoice: (muted: Boolean, alertsOnly: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    var openedAt by remember { mutableStateOf(0L) }
    LaunchedEffect(open, openedAt) {
        if (open) {
            kotlinx.coroutines.delay(OPEN_MS)
            open = false
        }
    }
    val alertsOnly = app.vela.ui.VoiceAlertsOnly.on.value
    // A pick by keypad removes the focused choice with the slide-out, so focus comes back to the
    // button instead of jumping to the turn card.
    val buttonFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        VoiceSlideOut(
            open = open,
            muted = muted,
            onVoice = onVoice,
        ) { open = false; runCatching { buttonFocus.requestFocus() } }
        NavFab(
            onClick = { open = !open; openedAt = System.currentTimeMillis() },
            modifier = Modifier.focusRequester(buttonFocus).dpadHighlight(CircleShape),
        ) {
            Icon(
                if (!muted) Sym.VolumeUp else if (alertsOnly) Sym.NotificationsActive else Sym.VolumeOff,
                contentDescription = stringResource(R.string.nav_voice_button),
            )
        }
    }
}

/** Keep the choices beside the control rail, clear of the road and current position.
 * A separate window lets the list expand upward without moving the compass or search button. */
@Composable
private fun VoiceSlideOut(
    open: Boolean,
    muted: Boolean,
    onVoice: (muted: Boolean, alertsOnly: Boolean) -> Unit,
    close: () -> Unit,
) {
    androidx.compose.runtime.SideEffect { VoiceSlideOutOpen.value = open }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { VoiceSlideOutOpen.value = false } }
    if (!open) return
    val anchor = with(LocalDensity.current) { androidx.compose.ui.unit.IntOffset(-56.dp.roundToPx(), -42.dp.roundToPx()) }
    val look = navBarLook()
    androidx.compose.ui.window.Popup(
        alignment = Alignment.BottomEnd,
        offset = anchor,
        onDismissRequest = close,
        properties = androidx.compose.ui.window.PopupProperties(focusable = true),
    ) {
        // Popups have their own window coordinates, outside the map's blur sampler.
        Surface(
            modifier = Modifier.padding(4.dp),
            color = if (look.onDark) Color(0xFF27282D) else Color(0xFFF1F2F5),
            contentColor = look.ink,
            shadowElevation = 3.dp,
            shape = RoundedCornerShape(30.dp),
        ) {
            val alertsOnly = app.vela.ui.VoiceAlertsOnly.on.value
            Column(Modifier.padding(4.dp).verticalScroll(rememberScrollState())) {
                HoldChoice(
                    icon = Sym.VolumeUp,
                    label = stringResource(R.string.settings_voice_mode_on),
                    filled = !muted,
                ) { onVoice(false, false); close() }
                HoldChoice(
                    icon = Sym.NotificationsActive,
                    label = stringResource(R.string.settings_voice_mode_alerts),
                    filled = muted && alertsOnly,
                ) { onVoice(true, true); close() }
                HoldChoice(
                    icon = Sym.VolumeOff,
                    label = stringResource(R.string.settings_voice_mode_off),
                    filled = muted && !alertsOnly,
                ) { onVoice(true, false); close() }
            }
        }
    }
}

/** Whether the speaker's three voice choices are slid out: the map's OpenStreetMap credit
 *  (`OsmCredit` in MapScreen.kt during a drive, DrivingChrome's in driving mode) fades while they
 *  are, since they run across its strip (#840). */
internal val VoiceSlideOutOpen = androidx.compose.runtime.mutableStateOf(false)

/** One voice choice in the slide-out: the glyph over its name, filled when it is the current mode. */
@Composable
private fun HoldChoice(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    filled: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (filled) MaterialTheme.colorScheme.primary else LocalContentColor.current
    val selectedColor = if (isAppInDarkTheme()) Color.White.copy(alpha = 0.13f) else Color.White
    Column(
        Modifier
            .heightIn(min = 54.dp)
            .width(76.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(if (filled) selectedColor else Color.Transparent)
            .dpadHighlight(CircleShape)
            .semantics { selected = filled }
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        FitText(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** How long the pop-out waits before closing itself. Long enough to open it, look, and reach the
 *  second target from the wheel; short enough that it is never still there at the next junction. */
private const val OPEN_MS = 6_000L

