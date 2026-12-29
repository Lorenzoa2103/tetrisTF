package com.lorenzoa2103.tecnoblocks.advanced.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lorenzoa2103.tecnoblocks.advanced.model.ArenaThemeId
import com.lorenzoa2103.tecnoblocks.advanced.model.BlockSkinId
import com.lorenzoa2103.tecnoblocks.advanced.model.MusicTrackId
import com.lorenzoa2103.tecnoblocks.advanced.model.PlayerProgressState
import com.lorenzoa2103.tecnoblocks.advanced.model.SpawnerId
import com.lorenzoa2103.tecnoblocks.advanced.ui.theme.ArenaPalette

/**
 * Shared Settings & Quick Loadout modal used from BOTH the Home top bar
 * and the in-game Pause button. Allows switching audio/haptics and ANY owned
 * Music Track, Block Skin, Spawner, or Arena on the fly.
 */
@Composable
fun SettingsLoadoutOverlay(
    isInGame: Boolean,
    isCampaignMatch: Boolean,
    progress: PlayerProgressState,
    musicEnabled: Boolean,
    sfxEnabled: Boolean,
    hapticsEnabled: Boolean,
    onToggleMusic: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onEquipMusic: (MusicTrackId) -> Unit,
    onEquipSkin: (BlockSkinId) -> Unit,
    onEquipSpawner: (SpawnerId) -> Unit,
    onEquipArena: (ArenaThemeId) -> Unit,
    onPrimaryAction: () -> Unit, // Close (in Home) or Resume (in Game)
    onRestart: (() -> Unit)? = null,
    onReturnHome: (() -> Unit)? = null,
    onExitApp: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .padding(16.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ArenaPalette.CardBg,
            border = BorderStroke(2.dp, ArenaPalette.CardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 390.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.32f)
                        .height(4.dp)
                        .background(ArenaPalette.CrimsonBright, RoundedCornerShape(2.dp)),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isInGame) "PAUSA & IMPOSTAZIONI" else "IMPOSTAZIONI & EQUIP.",
                    color = ArenaPalette.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(10.dp))
                ToggleRow("Musica", musicEnabled, onToggleMusic)
                ToggleRow("Effetti sonori", sfxEnabled, onToggleSfx)
                ToggleRow("Vibrazione", hapticsEnabled, onToggleHaptics)

                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = ArenaPalette.Divider)
                Spacer(modifier = Modifier.height(8.dp))

                // Quick Loadout pickers (owned items only)
                LoadoutChipSection(
                    title = "MUSICA ACQUISTATA",
                    items = MusicTrackId.entries.filter { it in progress.ownedMusic },
                    selected = progress.loadout.musicTrack,
                    labelOf = { it.displayName },
                    onSelect = onEquipMusic,
                )
                Spacer(modifier = Modifier.height(8.dp))
                LoadoutChipSection(
                    title = "SKIN PEZZI TETRAMINI",
                    items = BlockSkinId.entries.filter { it in progress.ownedSkins },
                    selected = progress.loadout.blockSkin,
                    labelOf = { it.displayName },
                    onSelect = onEquipSkin,
                )
                Spacer(modifier = Modifier.height(8.dp))
                LoadoutChipSection(
                    title = if (isCampaignMatch) "MACCHINARIO (SOLO PARTITA LIBERA)" else "MACCHINARIO SPAWN",
                    items = SpawnerId.entries.filter { it in progress.ownedSpawners },
                    selected = progress.loadout.spawner,
                    labelOf = { it.displayName },
                    onSelect = onEquipSpawner,
                )
                Spacer(modifier = Modifier.height(8.dp))
                LoadoutChipSection(
                    title = if (isCampaignMatch) "ARENA / SFONDO (SOLO PARTITA LIBERA)" else "ARENA / SFONDO",
                    items = ArenaThemeId.entries.filter { it in progress.ownedArenas },
                    selected = progress.loadout.arena,
                    labelOf = { it.displayName },
                    onSelect = onEquipArena,
                )

                if (isInGame) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = ArenaPalette.Divider)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "◀ ▶ Sposta · TAP Ruota · ▼ Soft drop · ▼▼ Flick Hard drop",
                        color = ArenaPalette.TextSecondary,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onPrimaryAction,
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaPalette.Crimson),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                ) {
                    Text(
                        text = if (isInGame) "RIPRENDI" else "CHIUDI",
                        color = ArenaPalette.White,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                    )
                }
                if (onRestart != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onRestart,
                        border = BorderStroke(1.5.dp, ArenaPalette.CardBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                    ) {
                        Text("RICOMINCIA PARTITA", color = ArenaPalette.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                if (onReturnHome != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onReturnHome,
                        border = BorderStroke(1.5.dp, ArenaPalette.CyanUv.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                    ) {
                        Text("TORNA ALLA HOME", color = ArenaPalette.CyanUv, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onExitApp,
                    border = BorderStroke(1.5.dp, ArenaPalette.CrimsonBright),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                ) {
                    Text("ESCI DALL'APP", color = ArenaPalette.CrimsonSoft, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(label, color = ArenaPalette.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ArenaPalette.White,
                checkedTrackColor = ArenaPalette.CrimsonBright,
                uncheckedThumbColor = ArenaPalette.TextSecondary,
                uncheckedTrackColor = ArenaPalette.CardBorder,
            ),
        )
    }
}

@Composable
private fun <T> LoadoutChipSection(
    title: String,
    items: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = ArenaPalette.TextMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
            items.forEach { item ->
                val active = item == selected
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) ArenaPalette.Crimson else ArenaPalette.Obsidian,
                    border = BorderStroke(1.dp, if (active) ArenaPalette.Gold else ArenaPalette.CardBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelect(item) },
                ) {
                    Text(
                        text = labelOf(item),
                        color = if (active) ArenaPalette.White else ArenaPalette.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}
