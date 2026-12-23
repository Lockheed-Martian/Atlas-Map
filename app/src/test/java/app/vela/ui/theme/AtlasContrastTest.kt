package app.vela.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import app.vela.ui.SheetPalette
import org.junit.Assert.assertTrue
import org.junit.Test

class AtlasContrastTest {
    private fun checkInk(ink: Color, background: Color) {
        val a = ink.luminance()
        val b = background.luminance()
        val ratio = (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
        assertTrue("$ink on $background is only $ratio:1", ratio >= 4.5f)
    }

    @Test fun actionLabels() {
        checkInk(Color.White, AtlasControls.direction)
        checkInk(Color.White, AtlasControls.go)
        checkInk(Color.White, AtlasControls.end)
        // The brightest possible Street View photo is white, even before the tile loads.
        checkInk(Color.White, AtlasControls.previewScrim.compositeOver(Color.White))
        for (dark in listOf(false, true)) {
            checkInk(AtlasControls.onSecondary(dark), AtlasControls.secondary(dark))
            checkInk(SheetPalette.ink(dark), AtlasControls.field(dark))
            checkInk(SheetPalette.dim(dark), AtlasControls.field(dark))
            checkInk(if (dark) AtlasBlueNight else AtlasBlue, AtlasControls.field(dark))
        }
    }

    @Test fun guidancePanelAndSecondaryInstructions() {
        for (dark in listOf(false, true)) {
            val panel = AtlasControls.turnPanel(dark)
            checkInk(Color.White, panel)
            checkInk(Color.White.copy(alpha = .8f).compositeOver(panel), panel)
        }
    }

    @Test fun glassLabelsAtWorstMapBrightness() {
        // Lighten and Darken set a lower or upper bound per channel before the blur.
        // The limit gray is therefore the least favorable tile for each theme.
        for (dark in listOf(false, true)) {
            val surface = if (dark) Color(0xFF1C1C1E) else SheetPalette.Light
            for (panel in listOf(false, true)) {
                val glass = surface.copy(alpha = AtlasControls.tint(dark, panel))
                    .compositeOver(AtlasControls.mapLimit)
                checkInk(SheetPalette.ink(dark), glass)
                checkInk(SheetPalette.dim(dark), glass)
                checkInk(if (dark) AtlasBlueNight else AtlasBlue, glass)
                checkInk(SheetPalette.statusGreen(dark), glass)
                checkInk(SheetPalette.statusAmber(dark), glass)
                checkInk(SheetPalette.statusRed(dark), glass)
            }
        }
    }
}
