package app.vela.ui.settings

import app.vela.ui.icons.Sym

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.vela.R
import androidx.compose.ui.graphics.Color
import app.vela.ui.dpadClickable // D-pad-only operation (docs/dpad.md)
import app.vela.ui.dpadHighlight
import androidx.compose.foundation.shape.RoundedCornerShape as DpadShape

// The shared row/heading vocabulary for every Settings page (the hub and each sub-screen).

/** The row label a settings-search result asked for (issue #426). A section reads it through
 *  [settingsAnchor]: the matching row scrolls into view and glows for a moment, then the glow
 *  fades. Null when the spoke was opened from the hub rows. */
internal val LocalSettingsHighlight = androidx.compose.runtime.compositionLocalOf<String?> { null }

/** Marks a row or title by its visible [label]. When that label is the search result the user
 *  tapped, the element is brought into view (the scaffold's scroll column honors the request)
 *  and painted with a primary tint that fades after a beat. A no-op for every other row. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun Modifier.settingsAnchor(label: String, glow: Boolean = true): Modifier {
    val target = LocalSettingsHighlight.current
    if (target == null || !target.equals(label, ignoreCase = true)) return this
    if (!glow) {
        // Scroll only: a titled group brings its WHOLE card into view (a title alone would
        // land on the bottom edge with the rows below the fold); the title paints the glow.
        val req = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
        androidx.compose.runtime.LaunchedEffect(label) {
            kotlinx.coroutines.delay(150)
            runCatching { req.bringIntoView() }
        }
        return this.bringIntoViewRequester(req)
    }
    val requester = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val glow = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(label) {
        kotlinx.coroutines.delay(150)
        runCatching { requester.bringIntoView() }
        kotlinx.coroutines.delay(250)
        glow.snapTo(1f)
        kotlinx.coroutines.delay(1400)
        glow.animateTo(0f, androidx.compose.animation.core.tween(900))
    }
    val tint = MaterialTheme.colorScheme.primary
    return this
        .bringIntoViewRequester(requester)
        .drawBehind {
            if (glow.value > 0f) drawRoundRect(
                color = tint.copy(alpha = 0.18f * glow.value),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()),
            )
        }
}

@Composable
internal fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.settingsAnchor(text).semantics { heading() }.padding(vertical = 8.dp),
    )
}

/** A [SectionTitle] that toggles a collapsible body - tap the whole row; a chevron shows the state. */
@Composable
internal fun CollapsibleSectionTitle(text: String, expanded: Boolean, modifier: Modifier = Modifier, onToggle: () -> Unit) {
    Row(
        modifier.fillMaxWidth().settingsAnchor(text).dpadHighlight(DpadShape(6.dp)).dpadClickable(onClick = onToggle).heightIn(min = 48.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Icon(
            if (expanded) Sym.ExpandLess else Sym.ExpandMore,
            contentDescription = if (expanded) stringResource(R.string.settings_collapse) else stringResource(R.string.settings_expand),
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
internal fun SelectableRow(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Row(
        modifier.fillMaxWidth().settingsAnchor(label).dpadHighlight(DpadShape(12.dp))
            .semantics { this.selected = selected; role = Role.RadioButton }
            .dpadClickable(enabled = enabled, onClick = onClick).heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f),
            color = if (enabled) androidx.compose.ui.graphics.Color.Unspecified else MaterialTheme.colorScheme.onSurface.copy(alpha = .38f))
        if (selected) Icon(Sym.Check, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
    }
}

/** Grouped content uses one filled surface and inset separators between related rows. */
@Composable
internal fun SettingsGroup(
    title: String? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    androidx.compose.foundation.layout.Column(
        if (title != null) Modifier.settingsAnchor(title, glow = false) else Modifier,
    ) {
        if (title != null) SubHead(title)
        val colors = MaterialTheme.colorScheme
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            shape = MaterialTheme.shapes.medium,
            color = if (colors.background == colors.surface) colors.surfaceContainer else colors.surface,
        ) {
            androidx.compose.foundation.layout.Column(Modifier.fillMaxWidth(), content = content)
        }
    }
}

/** A quieter heading for subgroups, inset to align with the row labels. */
@Composable
internal fun SubHead(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.settingsAnchor(text).semantics { heading() }
            .padding(top = 10.dp, bottom = 4.dp, start = 16.dp),
    )
}

/** The page-level "what this page is" caption. Plain small text (standard layout, no container). */
@Composable
internal fun PageIntro(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
    )
}

@Composable
internal fun Hint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    )
}

@Composable
internal fun GroupDivider(startInset: androidx.compose.ui.unit.Dp = 16.dp) {
    androidx.compose.material3.HorizontalDivider(
        modifier = Modifier.fillMaxWidth().padding(start = startInset),
        thickness = androidx.compose.ui.unit.Dp.Hairline,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

/**
 * A "label + switch" settings row, hub-styled: the hint renders as a supporting line UNDER the
 * label inside the row (the old page drew it as a separate full-width paragraph below). One focus
 * stop for the full row and its switch. [switchModifier] carries the page’s focus bridge.
 */
@Composable
internal fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    hint: String? = null,
    switchModifier: Modifier = Modifier,
    /** A marker the row stands for, drawn before the label: the map badge a camera setting turns on. */
    leading: (@Composable () -> Unit)? = null,
) {
    Row(
        switchModifier.fillMaxWidth().settingsAnchor(label).dpadHighlight(DpadShape(12.dp))
            .semantics { role = Role.Switch; toggleableState = ToggleableState(checked) }
            .dpadClickable { onCheckedChange(!checked) }.heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            androidx.compose.foundation.layout.Box(Modifier.padding(end = 12.dp)) { leading() }
        }
        androidx.compose.foundation.layout.Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (hint != null) {
                Text(
                    hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        SettingsSwitch(checked)
    }
}

/** The parent row owns the switch role, tap, and keyboard actions. Offset follows layout direction. */
@Composable
internal fun SettingsSwitch(checked: Boolean) {
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(180),
        label = "Switch position",
    )
    // Both tracks contrast with the white thumb and with the light and dark group surfaces.
    val track = lerp(Color(0xFF87878F), Color(0xFF11934B), progress)
    Box(
        Modifier.size(52.dp, 30.dp).background(track, CircleShape).padding(3.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Spacer(Modifier.offset(x = 16.dp * progress).size(30.dp, 24.dp)
            .shadow(2.dp, CircleShape).background(Color.White, CircleShape))
    }
}

/**
 * The Settings filled-field look: no outline, soft container, matching the hub search pill (an
 * outlined field reads dated - user 2026-07-23). Token colors so every theme and Material You
 * tint it. Pass with `shape = CircleShape` for single-line fields, a 20dp round rect for
 * multi-line ones.
 */
@Composable
internal fun settingsFieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color.Transparent,
    unfocusedBorderColor = Color.Transparent,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
)
