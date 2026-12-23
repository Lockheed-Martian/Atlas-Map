package app.vela.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.vela.R
import app.vela.ui.SheetPalette
import app.vela.ui.dpadHighlight
import app.vela.ui.theme.AtlasControls
import app.vela.ui.theme.isAppInDarkTheme

/** Offer the interrupted trip in the dock's nearby slot, leaving the map controls and field usable. */
@Composable
internal fun ResumeNavCard(label: String, vm: MapViewModel) {
    val dark = isAppInDarkTheme()
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(4.dp)) {
        Text(
            stringResource(R.string.mapscreen_resume_nav, label.ifBlank { stringResource(R.string.mapscreen_your_destination) }),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
            style = MaterialTheme.typography.titleMedium,
            color = SheetPalette.ink(dark),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RecoveryAction(Modifier.weight(1f), stringResource(R.string.mapscreen_dismiss),
                AtlasControls.secondary(dark), AtlasControls.onSecondary(dark), vm::dismissResume)
            RecoveryAction(Modifier.weight(1f), stringResource(R.string.mapscreen_resume),
                AtlasControls.go, Color.White, vm::resumeNav)
        }
    }
}

@Composable
private fun RecoveryAction(modifier: Modifier, label: String, fill: Color, ink: Color, action: () -> Unit) {
    Box(
        modifier.heightIn(min = 48.dp).clip(CircleShape).background(fill)
            .dpadHighlight(CircleShape).clickable(role = Role.Button, onClick = action)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = ink, style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}
