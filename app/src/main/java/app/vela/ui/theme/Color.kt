package app.vela.ui.theme

import androidx.compose.ui.graphics.Color

// Links have to work directly on frosted map pixels. Filled controls have their own ink.
internal val AtlasBlue = Color(0xFF0051AC)
internal val AtlasBlueNight = Color(0xFF98CBFF)

internal object AtlasControls {
    val direction = Color(0xFF005EC9)
    val go = Color(0xFF008342)
    val end = Color(0xFFD92836)
    fun turnPanel(dark: Boolean) = if (dark) Color(0xFF181A20) else Color(0xFF25272C)
    val previewScrim = Color(0xAE000000)

    fun secondary(dark: Boolean) = if (dark) Color(0xFF394456) else Color(0xFFE1EAF8)
    fun onSecondary(dark: Boolean) = if (dark) Color(0xFFB1D9FF) else Color(0xFF004692)
    fun field(dark: Boolean) = if (dark) Color(0xFF38383E) else Color(0xFFE7E7ED)

    // Bound the incoming map channels before blur, retaining texture in the normal range.
    // Even a black tile under a light panel or white tile under a dark panel stays legible.
    val mapLimit = Color(0xFF949494)
    fun tint(dark: Boolean, panel: Boolean) = when {
        panel && dark -> .68f
        panel -> .62f
        dark -> .75f
        else -> .73f
    }
}
