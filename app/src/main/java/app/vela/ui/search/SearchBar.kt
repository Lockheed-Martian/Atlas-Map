package app.vela.ui.search

import app.vela.ui.icons.Sym
import app.vela.ui.icons.SymOutlined

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
// D-pad-only operation (docs/dpad.md) — one import block so upstream merges stay clean.
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape as DpadRoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import app.vela.ui.dpadHighlight
import app.vela.ui.map.coversMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import app.vela.R
import app.vela.ui.theme.AtlasControls
import app.vela.ui.theme.LocalAtlasHighContrast
import app.vela.ui.theme.isAppInDarkTheme

/** The bar's height. The layers button and the compass hang under it when the chips are gone
 *  (`TopButtons`). */
internal val SEARCH_BAR_HEIGHT = 52.dp

@Composable
fun SearchBar(
    query: String,
    searching: Boolean,
    onQueryChange: (String) -> Unit,
    /** Bumped whenever [query] was set from outside the keyboard (fill-in arrow, voice): the cursor moves to the end. */
    fillTick: Int = 0,
    onSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onClear: () -> Unit = {},
    onFocusChange: (Boolean) -> Unit = {},
    onBack: (() -> Unit)? = null,
    onCloseResults: (() -> Unit)? = null,
    requestEditing: Boolean = false,
    onEditingRequested: () -> Unit = {},
    offline: Boolean = false,
    /** Tapping the offline marker re-checks the connection (user 2026-10-03). */
    onOfflineTap: (() -> Unit)? = null,
    dpadMode: Boolean = false,
    // Voice search: shown only when there's a way to service it (a voice-input app, and later an
    // on-device model). Null = no mic. Sits at the right when the field is empty, Google-style.
    onMic: (() -> Unit)? = null,
    /** Opens Your lists. Null hides the button (issue #290 moved it here from the chip row). */
    onOpenLists: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    // D-pad (docs/dpad.md): mere focus traversal must NOT fall into the text field (its
    // focus opens the full-screen search overlay — a trap when you're just walking the
    // chrome). In dpadMode the whole bar is ONE focus stop; pressing OK "arms" the field
    // and focuses it. We deliberately do NOT raise the soft IME: on a keypad device the
    // user types on hardware keys (which reach the focused field directly), and a shown
    // soft IME holds an active InputConnection that SWALLOWS the BACK key — reproduced
    // on-device as the "can't get out of search" trap. Hiding it lets BACK reach the app
    // and close the overlay in one press.
    var fieldArmed by remember { mutableStateOf(false) }
    // Android 8.x (API 26 and 27) hands focus to the first focusable view when the window opens and
    // whenever focus is cleared, in touch mode too, and on the map this field is the only one: every
    // way out of search refocused it, so search could not be closed (#744, #956). There a tap arms
    // the field first, as a D-pad OK does, and it cannot take focus until then.
    val armFirst = dpadMode || android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.P
    val fieldFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val inputMode = LocalInputModeManager.current
    // Moving the field out of a results card and into the typing sheet creates a new focus
    // node. Explicitly transfer editing once so the keyboard, hardware keys and suggestions
    // keep working on the first tap.
    LaunchedEffect(requestEditing) {
        if (requestEditing) {
            fieldArmed = true
            onEditingRequested()
        }
    }
    LaunchedEffect(fieldArmed) {
        if (fieldArmed) {
            runCatching { fieldFocus.requestFocus() }
            // Show/hide the soft keyboard by HOW the field was armed, not the static device type.
            // On a hybrid touch+keypad phone (e.g. Qin F21) dpadMode is always true, so keying off
            // it hid the keyboard even when the user TAPPED the bar — they couldn't type by touch
            // (alltechdev tester report 2026-07-08). Keying off the live input mode shows the
            // keyboard for a touch tap and hides it for a D-pad OK, which is what each wants.
            if (inputMode.inputMode == InputMode.Keyboard) keyboard?.hide() else keyboard?.show()
        }
    }
    // The inset field and the adjacent buttons share one material. Only their parent sheet
    // samples the map, so typing and loading never create additional blur surfaces.
    val fieldColor = AtlasControls.field(isAppInDarkTheme())
    val highContrast = LocalAtlasHighContrast.current
    val inset = remember(fieldColor, highContrast) {
        Brush.verticalGradient(listOf(fieldColor, fieldColor.copy(alpha = if (highContrast) 1f else .84f)))
    }
    val searchLabel = stringResource(R.string.search_placeholder)
    val close = onBack ?: onCloseResults
    val canSubmit = query.isNotBlank() && onBack != null
    val palette = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().coversMap(withOthersOnly = true), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).heightIn(min = SEARCH_BAR_HEIGHT).clip(CircleShape)
            .background(inset).padding(end = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            // Even with an existing query the offline marker remains a recheck action.
            // Reuse the magnifier's slot so a connection change doesn't push the text aside.
            when {
                offline -> IconButton(
                    onClick = { onOfflineTap?.invoke() }, enabled = onOfflineTap != null,
                    modifier = Modifier.size(44.dp).dpadHighlight(CircleShape),
                ) {
                    Icon(Sym.PublicOff, stringResource(if (onOfflineTap != null) R.string.search_offline_recheck else R.string.search_offline),
                        Modifier.size(21.dp), tint = palette.onSurfaceVariant)
                }
                canSubmit -> SearchSubmit(searching, onSearch)
                // Extend the field's touch area through the decorative magnifier, without
                // adding a redundant focus stop beside the editable text.
                else -> Box(
                    Modifier.size(44.dp).pointerInput(keyboard) {
                        detectTapGestures {
                            if (fieldArmed) keyboard?.show() else fieldArmed = true
                        }
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    if (searching) CircularProgressIndicator(Modifier.size(19.dp), strokeWidth = 2.dp)
                    else Icon(Sym.Search, null, Modifier.size(21.dp), tint = palette.onSurfaceVariant)
                }
            }
            // Placeholder and input share one centered Box so they line up exactly.
            // In dpadMode this text region is the "arm the field" focus stop (OK arms +
            // focuses the field); the gear / clear / back stay independently focusable.
            Box(
                Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
                    .then(
                        if (dpadMode) {
                            Modifier
                                .dpadHighlight(DpadRoundedCornerShape(20.dp))
                                .clickable { fieldArmed = true }
                                // Inset the text INSIDE the focus ring - with none, the first
                                // letter started at the Box edge and the 2dp ring stroke drew
                                // straight through it (keypad phones see this on every search).
                                .padding(horizontal = 10.dp)
                        } else if (armFirst) {
                            // Touch on Android 8.x: the tap arms the field (see [armFirst]). No
                            // inset, so the bar looks as it does everywhere else; the ring shows
                            // only if keys are used later.
                            Modifier.dpadHighlight(DpadRoundedCornerShape(20.dp)).clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null,
                            ) { fieldArmed = true }
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        searchLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                // The TEXT stays controlled by [query] (the shown value is always the caller's;
                // the field keeps only the selection), so a frame where the view model's echo has
                // not landed yet cannot wipe what was just typed. The cursor jumps to the END only
                // on [fillTick]: a suggestion's fill-in arrow or voice input set the text from
                // outside, and typing continues after it rather than in the middle (2026-09-22).
                var field by remember {
                    val cursor = if (onCloseResults == null) query.length else 0
                    mutableStateOf(TextFieldValue(query, TextRange(cursor)))
                }
                LaunchedEffect(fillTick) {
                    if (fillTick > 0 && onCloseResults == null) field = TextFieldValue(query, TextRange(query.length))
                }
                BasicTextField(
                    value = field.copy(text = query, selection = field.selection.let {
                        // A shorter outside text (the X clearing it) must not leave the cursor past the end.
                        TextRange(it.start.coerceIn(0, query.length), it.end.coerceIn(0, query.length))
                    }),
                    onValueChange = { v ->
                        field = v
                        if (v.text != query) onQueryChange(v.text)
                    },
                    // Until armed in dpadMode the field is DISABLED, so it doesn't swallow a TOUCH tap
                    // (a live but unfocusable field ate the tap and did nothing — the "can't tap the
                    // search bar" bug on hybrid touch+keypad phones, Qin F21). Disabled lets the tap
                    // reach the Box's arm-clickable, which arms it; the field stays MOUNTED (only the
                    // enabled flag flips), so arming focuses it cleanly with no remount race.
                    enabled = !armFirst || fieldArmed,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                    decorationBox = { input ->
                        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.CenterStart) { input() }
                    },
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = searchLabel }
                        .focusRequester(fieldFocus)
                        // Unfocusable until armed in dpadMode and on Android 8.x; untouched otherwise.
                        .focusProperties { canFocus = !armFirst || fieldArmed }
                        // Deterministic escape (docs/dpad.md): catch BACK on the focused
                        // field via onPreviewKeyEvent (root→leaf) + KeyDown, so it fires
                        // BEFORE BasicTextField's built-in "BACK clears focus" — which
                        // otherwise blurred the field on the down event and left the KeyUp
                        // with nothing focused, taking a 3rd press to escape (measured).
                        // With the IME up, its window still eats the first BACK to hide
                        // itself; the next BACK reaches here and closes — platform-standard
                        // two-press behavior, now deterministic.
                        .onPreviewKeyEvent { ev ->
                            when {
                                // BACK/ESC closes the overlay (see comment above).
                                dpadMode && onBack != null &&
                                    (ev.key == Key.Back || ev.key == Key.Escape) -> {
                                    if (ev.type == KeyEventType.KeyDown) onBack()
                                    true
                                }
                                // DOWN moves focus OUT of the field into the entry rows /
                                // suggestions below. A single-line BasicTextField otherwise
                                // swallows DOWN (cursor move), trapping focus on the field so
                                // the Home/Work/recent/suggestion rows were unreachable by
                                // D-pad (measured). Explicitly hand focus downward instead.
                                dpadMode && ev.key == Key.DirectionDown -> {
                                    if (ev.type == KeyEventType.KeyDown) {
                                        focusManager.moveFocus(FocusDirection.Down)
                                    }
                                    true
                                }
                                else -> false
                            }
                        }
                        .onFocusChanged {
                            // A focused field is an armed one, however it got its focus. A tap
                            // focuses it with no arming, and the first key typed on a physical
                            // keyboard then turns dpadMode on: unarmed, the field was disabled
                            // under the cursor, focus fell to the back arrow and the rest of
                            // the word was lost.
                            fieldArmed = it.isFocused
                            onFocusChange(it.isFocused)
                        },
                )
            }
            if (offline && canSubmit) {
                SearchSubmit(searching, onSearch)
            } else if (offline && searching) {
                CircularProgressIndicator(Modifier.padding(horizontal = 6.dp).size(18.dp), strokeWidth = 2.dp)
            }
            if (query.isNotEmpty() && onCloseResults == null) {
                IconButton(onClick = onClear, modifier = Modifier.size(44.dp).dpadHighlight(CircleShape)) {
                    Icon(
                        Sym.Close,
                        contentDescription = stringResource(R.string.search_clear_cd),
                        modifier = Modifier.size(20.dp).background(palette.onSurfaceVariant, CircleShape).padding(3.dp),
                        tint = fieldColor,
                    )
                }
            }
            if (onMic != null && query.isEmpty()) {
                IconButton(onClick = onMic, modifier = Modifier.size(44.dp).dpadHighlight(CircleShape)) {
                    Icon(
                        Sym.Mic,
                        contentDescription = stringResource(R.string.search_voice_cd),
                        modifier = Modifier.size(21.dp),
                        tint = palette.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Row(Modifier.clip(CircleShape).background(inset), verticalAlignment = Alignment.CenterVertically) {
            val button = Modifier.size(48.dp).dpadHighlight(CircleShape)
            if (close == null && onOpenLists != null && query.isEmpty()) {
                IconButton(onClick = onOpenLists, modifier = button) {
                    Icon(SymOutlined.Bookmarks, stringResource(R.string.mapscreen_section_lists), Modifier.size(21.dp),
                        tint = palette.onSurface)
                }
            }
            // Keep Settings reachable even if a lookup stalls while a results card is open.
            if (close == null || searching) {
                IconButton(onClick = onOpenSettings, modifier = button) {
                    Icon(SymOutlined.Settings, stringResource(R.string.search_settings_cd),
                        Modifier.size(22.dp), tint = palette.onSurface)
                }
            }
            if (close != null) {
                IconButton(onClick = close, modifier = button) {
                    Icon(Sym.Close, stringResource(if (onCloseResults != null) R.string.mapscreen_close_results else R.string.search_close_cd),
                        Modifier.size(21.dp), tint = palette.onSurface)
                }
            }
        }
    }
}

@Composable
private fun SearchSubmit(searching: Boolean, onSearch: () -> Unit) {
    val label = stringResource(R.string.atlas_submit_search)
    IconButton(onClick = onSearch, modifier = Modifier.size(44.dp).dpadHighlight(CircleShape)
        .semantics { contentDescription = label }) {
        if (searching) CircularProgressIndicator(Modifier.size(19.dp), strokeWidth = 2.dp)
        else Icon(Sym.Search, null, Modifier.size(21.dp), tint = MaterialTheme.colorScheme.primary)
    }
}
