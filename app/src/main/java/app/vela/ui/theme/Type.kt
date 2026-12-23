package app.vela.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.vela.R

// One bundled variable font. Pin the real weight of each face to avoid synthetic bold.
// Compact captions keep their full counters. Use progressively closer fitting faces
// for the search field, route totals and place names, without scaling a rendered glyph.
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun openSans(width: Float) = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(
            R.font.open_sans_variable,
            weight = weight,
            variationSettings = FontVariation.Settings(
                FontVariation.weight(weight.weight),
                FontVariation.width(width),
            ),
        )
    },
)

private val openSansCaption = openSans(100f)
private val openSansText = openSans(98f)
private val openSansDisplay = openSans(96f)

/**
 * An explicit [app.vela.ui.AppFont] choice replaces all widths and keeps its own spacing.
 * Android supplies missing glyphs from the system fallback chain. All metrics scale with text size.
 */
fun velaTypography(family: FontFamily? = null): Typography = Typography().run {
    fun TextStyle.sized(size: Int, leading: Int, weight: FontWeight, tracking: Float = 0f) = copy(
        fontFamily = family ?: when {
            size >= 22 -> openSansDisplay
            size >= 15 -> openSansText
            else -> openSansCaption
        },
        fontSize = size.sp,
        lineHeight = leading.sp,
        fontWeight = weight,
        letterSpacing = if (family == null) tracking.sp else 0.sp,
    )

    copy(
        displayLarge = displayLarge.sized(44, 52, FontWeight.Bold, -0.8f),
        displayMedium = displayMedium.sized(38, 45, FontWeight.Bold, -0.7f),
        displaySmall = displaySmall.sized(34, 41, FontWeight.Bold, -0.6f),
        headlineLarge = headlineLarge.sized(34, 41, FontWeight.Bold, -0.6f),
        headlineMedium = headlineMedium.sized(28, 34, FontWeight.Bold, -0.5f),
        headlineSmall = headlineSmall.sized(22, 28, FontWeight.Bold, -0.35f),
        titleLarge = titleLarge.sized(22, 28, FontWeight.Bold, -0.35f),
        titleMedium = titleMedium.sized(17, 22, FontWeight.SemiBold, -0.32f),
        titleSmall = titleSmall.sized(15, 20, FontWeight.SemiBold, -0.15f),
        bodyLarge = bodyLarge.sized(17, 22, FontWeight.Normal, -0.3f),
        bodyMedium = bodyMedium.sized(15, 20, FontWeight.Normal, -0.15f),
        bodySmall = bodySmall.sized(13, 18, FontWeight.Normal),
        labelLarge = labelLarge.sized(16, 21, FontWeight.SemiBold, -0.2f),
        labelMedium = labelMedium.sized(14, 19, FontWeight.Medium, -0.1f),
        labelSmall = labelSmall.sized(12, 16, FontWeight.Medium),
    )
}
