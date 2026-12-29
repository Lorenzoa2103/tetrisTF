package com.lorenzoa2103.tecnoblocks.advanced.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object ArenaPalette {
    // Clash Royale Ceramic Royal Blue-Steel Lobby Palette
    val RoyaleBlueDeep = Color(0xFF0E2744)
    val RoyaleBlueMid = Color(0xFF153B66)
    val RoyaleBlueTileLight = Color(0xFF1C4C80)
    val RoyaleBlueTileDark = Color(0xFF123257)
    val RoyaleHeaderTop = Color(0xFF112640)
    val RoyaleHeaderBar = Color(0xFF0B1A2E)

    // Core Industrial & Accents
    val Obsidian = Color(0xFF141419)
    val SteelBg = Color(0xFF1C1D24)
    val CardBg = Color(0xFF1B2E48)
    val CardBorder = Color(0xFF395980)
    val CardHighlight = Color(0xFF254266)
    val Divider = Color(0xFF2E496B)
    val Crimson = Color(0xFFA4002A)
    val CrimsonBright = Color(0xFFD91E4E)
    val CrimsonSoft = Color(0xFFFF6B8B)
    val Gold = Color(0xFFFFB300)
    val GoldBright = Color(0xFFFFE066)
    val GoldLight = Color(0xFFFFECB3)
    val GoldDark = Color(0xFFC67100)
    val CyanUv = Color(0xFF29D4FF)
    val CyanDeep = Color(0xFF0277BD)
    val Emerald = Color(0xFF2ED573)
    val EmeraldDeep = Color(0xFF008F44)
    val ElectricPurple = Color(0xFFD500F9)
    val LavaOrange = Color(0xFFFF5722)
    val LavaBright = Color(0xFFFFAB40)
    val White = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFFF7F9FC)
    val TextSecondary = Color(0xFFBBD0E8)
    val TextMuted = Color(0xFF7B95B5)
    val LogoPlate = Color(0xFFF4F6FA)
    val HazardYellow = Color(0xFFE0A800)
    val HazardBlack = Color(0xFF161920)
    val OutlineDark = Color(0xFF091322)
}

private val ArenaDarkColorScheme = darkColorScheme(
    primary = ArenaPalette.Gold,
    onPrimary = ArenaPalette.OutlineDark,
    secondary = ArenaPalette.CyanUv,
    onSecondary = ArenaPalette.OutlineDark,
    tertiary = ArenaPalette.CrimsonBright,
    background = ArenaPalette.RoyaleBlueDeep,
    onBackground = ArenaPalette.TextPrimary,
    surface = ArenaPalette.CardBg,
    onSurface = ArenaPalette.TextPrimary,
    surfaceVariant = ArenaPalette.RoyaleHeaderTop,
    onSurfaceVariant = ArenaPalette.TextSecondary,
    outline = ArenaPalette.CardBorder,
)

@Composable
fun TecnoBlocksArenaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ArenaDarkColorScheme,
        content = content,
    )
}
