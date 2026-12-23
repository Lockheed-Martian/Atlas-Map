package app.vela.ui.nav

import app.vela.ui.icons.atlasSymbol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class AtlasGuidanceTest {
    @Test fun roadSuffixStaysWithTheName() {
        assertEquals("Clay\u00A0St", roadNames("Clay St"))
        assertEquals("Drumm\u00A0St / Market\u00A0St", roadNames("Drumm St / Market St"))
        assertEquals("Broadway", roadNames("Broadway"))
        assertEquals("東京", roadNames("東京"))
    }

    @Test fun routeGlyphsHaveFixedBearings() {
        val turns = listOf("Straight", "TurnRight", "TurnLeft", "TurnSlightLeft", "TurnSlightRight",
            "TurnSharpLeft", "TurnSharpRight", "UTurnLeft", "ZoomOutMap")
        for (name in turns) {
            val glyph = atlasSymbol(name, autoMirror = false, outlined = false)
            assertNotNull(name, glyph)
            assertEquals(name, false, glyph!!.autoMirror)
        }
    }
}
