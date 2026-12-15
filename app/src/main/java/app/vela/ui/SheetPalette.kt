package app.vela.ui

import androidx.compose.ui.graphics.Color

/** Colors shared by the floating map sheets, inset controls and navigation surfaces. */
object SheetPalette {
    val Amoled = Color.Black
    val Dark = Color(0xFF242427)
    val Light = Color(0xFFFCFCFD)
    val InkDark = Color(0xFFF6F6F8)
    val InkLight = Color(0xFF1C1C1E)
    val DimDark = Color(0xFFCDCDD5)
    val DimLight = Color(0xFF42424A)
    val RowAmoled = Color(0xFF141416)
    val RowDark = Color(0xFF353539)
    val RowLight = Color(0xFFEEEEF2)
    val BorderAmoled = Color(0xFF3A3A3C)

    // Shared traffic-coded colors (route ETAs, the route line, the steps header).
    val TrafficGreen = Color(0xFF1E8E3E)
    val TrafficAmber = Color(0xFFE8923D)
    val TrafficRed = Color(0xFFD93838)

    // Semantic text appears directly on the glass. Keep line and marker colors independent.
    fun statusGreen(dark: Boolean) = if (dark) Color(0xFF7FE4A1) else Color(0xFF07582A)
    fun statusAmber(dark: Boolean) = if (dark) Color(0xFFFFCA78) else Color(0xFF754300)
    fun statusRed(dark: Boolean) = if (dark) Color(0xFFFFA69F) else Color(0xFF971C19)

    fun bg(dark: Boolean, amoled: Boolean = false) = when {
        amoled && dark -> Amoled
        dark -> Dark
        else -> Light
    }
    fun ink(dark: Boolean) = if (dark) InkDark else InkLight
    fun dim(dark: Boolean) = if (dark) DimDark else DimLight
    fun row(dark: Boolean, amoled: Boolean = false) = when {
        amoled && dark -> RowAmoled
        dark -> RowDark
        else -> RowLight
    }
}
