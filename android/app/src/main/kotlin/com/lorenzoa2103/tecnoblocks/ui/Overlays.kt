package com.lorenzoa2103.tecnoblocks.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun IndustrialOverlayCard(
    title: String,
    accentColor: Color = TecnoPalette.Accent,
    content: @Composable () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.74f))
            .padding(20.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = TecnoPalette.CardBg,
            border = BorderStroke(2.dp, TecnoPalette.CardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 18.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.32f)
                        .height(4.dp)
                        .background(accentColor, RoundedCornerShape(2.dp)),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = title,
                    color = TecnoPalette.ValueText,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(12.dp))
                content()
            }
        }
    }
}

@Composable
private fun GestureLegend() {
    Column(
        verticalArrangement = Arrangement.spacedBy(7.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        GestureRow(badge = "◀ ▶", label = "Trascina per spostare")
        GestureRow(badge = "TAP", label = "Tocca per ruotare")
        GestureRow(badge = "▼", label = "Trascina giù lento: soft drop")
        GestureRow(badge = "▼▼", label = "Flick veloce giù: hard drop")
    }
}

@Composable
private fun GestureRow(
    badge: String,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            color = TecnoPalette.CardBorder,
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.widthIn(min = 52.dp),
        ) {
            Text(
                text = badge,
                color = TecnoPalette.ValueText,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Text(
            text = label,
            color = TecnoPalette.SubtleText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            color = TecnoPalette.ValueText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TecnoPalette.ValueText,
                checkedTrackColor = TecnoPalette.Accent,
                uncheckedThumbColor = TecnoPalette.SubtleText,
                uncheckedTrackColor = TecnoPalette.CardBorder,
            ),
        )
    }
}

@Composable
private fun ExitAppButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.5.dp, TecnoPalette.Accent),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
    ) {
        Text(
            text = "ESCI DALL'APP",
            color = TecnoPalette.LevelText,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp,
        )
    }
}

@Composable
fun GestureGuideOverlay(
    onStart: () -> Unit,
) {
    IndustrialOverlayCard(title = "COMANDI TOUCH") {
        GestureLegend()
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onStart,
            colors = ButtonDefaults.buttonColors(
                containerColor = TecnoPalette.Accent,
                contentColor = TecnoPalette.ValueText,
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text("INIZIA", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        }
    }
}

@Composable
fun PauseOverlay(
    musicEnabled: Boolean,
    onToggleMusic: (Boolean) -> Unit,
    sfxEnabled: Boolean,
    onToggleSfx: (Boolean) -> Unit,
    hapticsEnabled: Boolean,
    onToggleHaptics: (Boolean) -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onExitApp: () -> Unit,
) {
    IndustrialOverlayCard(title = "PAUSA") {
        GestureLegend()
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = TecnoPalette.Divider)
        Spacer(modifier = Modifier.height(4.dp))
        SettingToggleRow(
            label = "Musica",
            checked = musicEnabled,
            onCheckedChange = onToggleMusic,
        )
        SettingToggleRow(
            label = "Effetti sonori",
            checked = sfxEnabled,
            onCheckedChange = onToggleSfx,
        )
        SettingToggleRow(
            label = "Vibrazione",
            checked = hapticsEnabled,
            onCheckedChange = onToggleHaptics,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onResume,
            colors = ButtonDefaults.buttonColors(
                containerColor = TecnoPalette.Accent,
                contentColor = TecnoPalette.ValueText,
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
        ) {
            Text("RIPRENDI", fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onRestart,
            border = BorderStroke(1.5.dp, TecnoPalette.CardBorder),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
        ) {
            Text("RICOMINCIA", color = TecnoPalette.SubtleText, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        ExitAppButton(onClick = onExitApp)
    }
}

@Composable
fun GameOverOverlay(
    score: Int,
    highScore: Int,
    lines: Int,
    level: Int,
    isNewHighScore: Boolean,
    onRestart: () -> Unit,
    onExitApp: () -> Unit,
) {
    IndustrialOverlayCard(
        title = "GAME OVER",
        accentColor = if (isNewHighScore) TecnoPalette.HazardYellow else TecnoPalette.Accent,
    ) {
        if (isNewHighScore) {
            Surface(
                color = TecnoPalette.HazardYellow,
                shape = RoundedCornerShape(20.dp),
            ) {
                Text(
                    text = "NUOVO RECORD!",
                    color = TecnoPalette.HazardBlack,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Text(
            text = score.toString().padStart(6, '0'),
            color = TecnoPalette.ValueText,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "RECORD $highScore  ·  RIGHE $lines  ·  LIV. $level",
            color = TecnoPalette.LabelText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onRestart,
            colors = ButtonDefaults.buttonColors(
                containerColor = TecnoPalette.Accent,
                contentColor = TecnoPalette.ValueText,
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text("RIGIOCA", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        ExitAppButton(onClick = onExitApp)
    }
}
