package com.lorenzoa2103.tecnoblocks.advanced.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object ArenaPalette {
    val Obsidian = Color(0xFF141419)
    val SteelBg = Color(0xFF1C1D24)
    val CardBg = Color(0xFF23252E)
    val CardBorder = Color(0xFF393D4B)
    val CardHighlight = Color(0xFF2D303C)
    val Divider = Color(0xFF333642)
    val Crimson = Color(0xFFA4002A)
    val CrimsonBright = Color(0xFFD41E4C)
    val CrimsonSoft = Color(0xFFEA5C79)
    val Gold = Color(0xFFFFB300)
    val GoldLight = Color(0xFFFFE082)
    val GoldDark = Color(0xFFB27B00)
    val CyanUv = Color(0xFF00E5FF)
    val Emerald = Color(0xFF2ED573)
    val LavaOrange = Color(0xFFFF5722)
    val LavaBright = Color(0xFFFFAB40)
    val White = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFFF5F6FA)
    val TextSecondary = Color(0xFFB4B8C5)
    val TextMuted = Color(0xFF7D8294)
    val LogoPlate = Color(0xFFF2F2F2)
    val HazardYellow = Color(0xFFE0A800)
    val HazardBlack = Color(0xFF1D1E22)
}

private val ArenaDarkColorScheme = darkColorScheme(
    primary = ArenaPalette.Crimson,
    onPrimary = ArenaPalette.White,
    secondary = ArenaPalette.Gold,
    onSecondary = ArenaPalette.Obsidian,
    tertiary = ArenaPalette.CyanUv,
    background = ArenaPalette.Obsidian,
    onBackground = ArenaPalette.TextPrimary,
    surface = ArenaPalette.CardBg,
    onSurface = ArenaPalette.TextPrimary,
    surfaceVariant = ArenaPalette.SteelBg,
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
