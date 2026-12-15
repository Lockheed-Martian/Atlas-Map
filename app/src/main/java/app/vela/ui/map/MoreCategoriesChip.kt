package app.vela.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vela.R
import app.vela.ui.QuickCategories
import app.vela.ui.VelaMenu
import app.vela.ui.dpadHighlight
import app.vela.ui.icons.Sym
import app.vela.ui.item

@Composable
internal fun AtlasCategoryButton(label: String, icon: ImageVector, tint: Color, expanded: Boolean,
    modifier: Modifier = Modifier, onClick: () -> Unit) {
    // A wider, left-aligned capsule sits in the two-row Find Nearby carousel. Browsing keeps
    // a single row of short category pills; neither presentation uses a stroke or shadow.
    Box(modifier.heightIn(min = 48.dp).dpadHighlight(CircleShape).clip(CircleShape)
        .clickable(role = Role.Button, onClick = onClick), contentAlignment = Alignment.CenterStart) {
        Row(Modifier.then(if (expanded) Modifier.widthIn(min = 148.dp) else Modifier)
            .background(if (expanded) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
            .padding(horizontal = if (expanded) 12.dp else 11.dp, vertical = if (expanded) 9.dp else 7.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (expanded) 9.dp else 6.dp)) {
            Box(Modifier.size(if (expanded) 28.dp else 22.dp).background(tint, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = if (tint.luminance() > .29f) Color(0xFF152239) else Color.White,
                    modifier = Modifier.size(if (expanded) 17.dp else 14.dp))
            }
            Text(label, style = if (expanded) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Includes disabled categories and respects the user's configured order. */
@Composable
internal fun MoreCategoriesChip(onPick: (String) -> Unit, expanded: Boolean = false) {
    var open by remember { mutableStateOf(false) }
    Box {
        AtlasCategoryButton(stringResource(R.string.cat_more), Sym.MoreHoriz, MaterialTheme.colorScheme.primary,
            expanded, onClick = { open = true })
        VelaMenu(expanded = open, onDismissRequest = { open = false }) {
            QuickCategories.arranged().forEach { chip ->
                item(stringResource(chip.label), chip.icon) { open = false; onPick(chip.query) }
            }
        }
    }
}
