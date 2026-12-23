package app.vela.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext

private val AtlasShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

// All map overlays share the same platform listener, even during screen transitions.
internal val LocalAtlasHighContrast = compositionLocalOf { false }

private val LightColors = lightColorScheme(
    background = Color(0xFFF2F2F7), onBackground = Color(0xFF1C1C1E),
    surface = Color(0xFFFCFCFD), onSurface = Color(0xFF1C1C1E),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF7F7FA),
    surfaceContainer = Color(0xFFF0F0F4), surfaceContainerHigh = Color(0xFFEAEAEF),
    surfaceContainerHighest = Color(0xFFE4E4EA),
    surfaceVariant = Color(0xFFEDEDF2), onSurfaceVariant = Color(0xFF42424A),
    outline = Color(0xFF777780), outlineVariant = Color(0xFFCDCDD3),
    primary = AtlasBlue, onPrimary = Color.White,
    primaryContainer = Color(0xFFE0EEFF), onPrimaryContainer = Color(0xFF003D7A),
    secondary = Color(0xFF4E617A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAEDF2), onSecondaryContainer = Color(0xFF273749),
    tertiary = Color(0xFF884700), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE7C7), onTertiaryContainer = Color(0xFF492800),
    surfaceTint = Color.Transparent,
)

private val DarkColors = darkColorScheme(
    background = Color(0xFF111114), onBackground = Color(0xFFF6F6F8),
    surface = Color(0xFF1C1C1E), onSurface = Color(0xFFF6F6F8),
    surfaceContainerLowest = Color(0xFF161619), surfaceContainerLow = Color(0xFF202023),
    surfaceContainer = Color(0xFF28282B), surfaceContainerHigh = Color(0xFF323236),
    surfaceContainerHighest = Color(0xFF3C3C41),
    surfaceVariant = Color(0xFF343438), onSurfaceVariant = Color(0xFFCDCDD5),
    outline = Color(0xFF97979F), outlineVariant = Color(0xFF505056),
    primary = AtlasBlueNight, onPrimary = Color(0xFF001E40),
    primaryContainer = Color(0xFF173A62), onPrimaryContainer = Color(0xFFD9EAFF),
    secondary = Color(0xFFBAC7D7), onSecondary = Color(0xFF172737),
    secondaryContainer = Color(0xFF323840), onSecondaryContainer = Color(0xFFEBEDF1),
    tertiary = Color(0xFFFFB867), onTertiary = Color(0xFF482700),
    tertiaryContainer = Color(0xFF55370E), onTertiaryContainer = Color(0xFFFFE6BE),
    surfaceTint = Color.Transparent,
)

// AMOLED: the dark scheme on TRUE BLACK surfaces (every lit pixel costs battery on OLED, and
// pure black is its own look). Container roles step up in near-blacks so cards and the title bar
// still read as layers; the thin borders on Settings cards carry the structure.
private val AmoledColors = DarkColors.onTrueBlack()

/** A dark scheme on true black surfaces, its accents kept: Vela's own, or the wallpaper's. */
private fun androidx.compose.material3.ColorScheme.onTrueBlack() = copy(
    background = androidx.compose.ui.graphics.Color(0xFF000000),
    surface = androidx.compose.ui.graphics.Color(0xFF000000),
    surfaceDim = androidx.compose.ui.graphics.Color(0xFF000000),
    surfaceContainerLowest = androidx.compose.ui.graphics.Color(0xFF000000),
    surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFF060809),
    surfaceContainer = androidx.compose.ui.graphics.Color(0xFF0B0E0F),
    surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFF121617),
    surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFF191E1F),
)

/**
 * App theme. Orestro Maps’ light and dark schemes by default; Material You dynamic
 * color (issue #15) when the user opts in via Settings -> Appearance ([DynamicColor]).
 *
 * The dynamic scheme is sanity-checked before use: on some ROMs (observed on GrapheneOS)
 * `dynamicDarkColorScheme` handed back a *light* background, which broke "Dark" for every
 * MaterialTheme surface (Settings etc.). If the scheme's background luminance contradicts
 * the requested theme, Vela falls back to its own colors - the Light/Dark switch is the
 * contract and always wins. Accent legibility comes from using the scheme's PAIRED slots
 * everywhere (primary with onPrimary, container with onContainer), which the system
 * generates at accessible contrast in both themes.
 */
@Composable
fun VelaTheme(
    darkTheme: Boolean = isAppInDarkTheme(),
    dynamicColor: Boolean = DynamicColor.on.value,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val dyn = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            val saneBackground = if (darkTheme) dyn.background.luminance() < 0.4f else dyn.background.luminance() > 0.6f
            val scheme = if (saneBackground) dyn else if (darkTheme) DarkColors else LightColors
            // AMOLED with the wallpaper's colors: its accents on the same true black surfaces.
            // The wallpaper's own dark surfaces are a tinted gray, which made the two settings
            // together look like plain Dark on every menu screen (issue 709).
            if (darkTheme && isAppInAmoled()) scheme.onTrueBlack() else scheme
        }
        // AMOLED is a flavor of DARK, so it must yield when something resolves the app to light -
        // the day/night-while-navigating override (issue #262) does exactly that, and without the
        // darkTheme guard a daylight drive got a black UI over a light map.
        isAppInAmoled() && darkTheme -> AmoledColors
        darkTheme -> DarkColors
        else -> LightColors
    }
    val family = app.vela.ui.AppFont.family.value
    val typography = androidx.compose.runtime.remember(family) { velaTypography(family) }
    val contrast = rememberAtlasContrast()
    val accessibleColors = if (contrast) colorScheme.copy(
        onSurfaceVariant = colorScheme.onSurface, outline = colorScheme.onSurface,
        outlineVariant = colorScheme.outline,
    ) else colorScheme
    CompositionLocalProvider(LocalAtlasHighContrast provides contrast) {
        MaterialTheme(colorScheme = accessibleColors, typography = typography, shapes = AtlasShapes, content = content)
    }
}

/** True only while the wallpaper's colors are really in use: the setting is on AND the phone's
 *  scheme passed the check above. Where it fell back to Vela's own scheme, a "wallpaper colored"
 *  button would come out teal. */
@Composable
fun wallpaperColorsInUse(): Boolean =
    DynamicColor.on.value && MaterialTheme.colorScheme.primary.let { it != AtlasBlue && it != AtlasBlueNight }
