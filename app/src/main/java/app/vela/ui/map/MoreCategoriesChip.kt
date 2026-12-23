package app.vela.ui.map

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.vela.R
import app.vela.ui.QuickCategories
import app.vela.ui.VelaMenu
import app.vela.ui.dpadHighlight
import app.vela.ui.icons.Sym
import app.vela.ui.item
import app.vela.ui.theme.LocalAtlasHighContrast

/** Fade just the overflow, letting the actual glass underneath show through. Reuse the
 * carousel's clip layer so scrolling never needs to sample the map a second time. */
internal fun Modifier.atlasCategoryEdges(scroll: ScrollState) = graphicsLayer {
    shape = RoundedCornerShape(14.dp)
    clip = true
    compositingStrategy = if (scroll.canScrollForward || scroll.canScrollBackward)
        CompositingStrategy.Offscreen else CompositingStrategy.Auto
}.drawWithCache {
    val width = minOf(18.dp.toPx(), size.width / 2f)
    val strip = Size(width, size.height)
    val left = Brush.horizontalGradient(listOf(Color.Transparent, Color.Black), endX = width)
    val right = Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = size.width - width, endX = size.width)
    onDrawWithContent {
        drawContent()
        val rtl = layoutDirection == LayoutDirection.Rtl
        val fadeLeft = if (rtl) scroll.canScrollForward else scroll.canScrollBackward
        val fadeRight = if (rtl) scroll.canScrollBackward else scroll.canScrollForward
        if (fadeLeft) drawRect(left, size = strip, blendMode = BlendMode.DstIn)
        if (fadeRight) drawRect(right, topLeft = Offset(size.width - width, 0f), size = strip, blendMode = BlendMode.DstIn)
    }
}

@Composable
internal fun AtlasCategoryButton(label: String, icon: ImageVector, tint: Color, expanded: Boolean,
    modifier: Modifier = Modifier, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val palette = MaterialTheme.colorScheme
    val fill = when {
        pressed -> palette.surfaceContainerHighest
        expanded -> palette.surfaceContainerLow
        else -> palette.surfaceContainerHigh
    }
    // Keep the feedback inside the pill. No outline, even as the row scrolls under a curved edge.
    Box(modifier.heightIn(min = 48.dp).dpadHighlight(CircleShape).clip(CircleShape)
        .clickable(role = Role.Button, interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.CenterStart) {
        Row(Modifier.then(if (expanded) Modifier.widthIn(min = 148.dp) else Modifier)
            .background(fill.copy(alpha = if (LocalAtlasHighContrast.current || pressed) 1f else .86f), CircleShape)
            .padding(start = if (expanded) 8.dp else 7.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (expanded) 10.dp else 7.dp)) {
            Box(Modifier.size(if (expanded) 31.dp else 25.dp).background(tint, CircleShape),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = if (tint.luminance() > .29f) Color(0xFF152239) else Color.White,
                    modifier = Modifier.size(if (expanded) 18.dp else 15.dp))
            }
            Text(label, style = if (expanded) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium, color = palette.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
