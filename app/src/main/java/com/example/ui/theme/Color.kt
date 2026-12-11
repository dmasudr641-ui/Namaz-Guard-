package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class AppThemeVariation(val id: String, val displayName: String) {
    DEFAULT_GREEN("default_green", "Default (Green)"),
    DARK_PURPLE("dark_purple", "Dark Purple"),
    ROYAL_BLUE("royal_blue", "Royal Blue"),
    CLASSIC_GOLD("classic_gold", "Classic Gold")
}

@Immutable
data class NamazColorTokens(
    val bgDeep: Color,
    val bgGradientTop: Color,
    val bgGradientMid: Color,
    val bgGradientBottom: Color,
    val cardSurface: Color,
    val cardSurfaceElevated: Color,
    val glassBorder: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentGlow: Color,
    val goldAccent: Color,
    val goldSoft: Color,
    val infoBlue: Color,
    val infoBg: Color,
    val dangerRed: Color,
    val dangerBg: Color,
    val dangerBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val switchTrackOff: Color,
    val navBarBg: Color
)

val EmeraldTokens = NamazColorTokens(
    bgDeep = Color(0xFF041012),
    bgGradientTop = Color(0xFF072323),
    bgGradientMid = Color(0xFF051518),
    bgGradientBottom = Color(0xFF030C0E),
    cardSurface = Color(0xCC0A1E22),
    cardSurfaceElevated = Color(0xE60E272C),
    glassBorder = Color(0x55226A5F),
    accentPrimary = Color(0xFF0AE486),
    accentSecondary = Color(0xFF0EB76E),
    accentGlow = Color(0x660AE486),
    goldAccent = Color(0xFFF5C451),
    goldSoft = Color(0xFFFDE08D),
    infoBlue = Color(0xFF38A3FF),
    infoBg = Color(0xCC0A223B),
    dangerRed = Color(0xFFFF4D67),
    dangerBg = Color(0x992D121D),
    dangerBorder = Color(0x66B8324F),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFC0D4D2),
    textMuted = Color(0xFF7D9996),
    switchTrackOff = Color(0xFF23383C),
    navBarBg = Color(0xF2061417)
)

val DarkPurpleTokens = NamazColorTokens(
    bgDeep = Color(0xFF0C0716),
    bgGradientTop = Color(0xFF1D1038),
    bgGradientMid = Color(0xFF120A24),
    bgGradientBottom = Color(0xFF080410),
    cardSurface = Color(0xCC160E2A),
    cardSurfaceElevated = Color(0xE61F153B),
    glassBorder = Color(0x666D42C7),
    accentPrimary = Color(0xFFB46BFF),
    accentSecondary = Color(0xFF8338EC),
    accentGlow = Color(0x66B46BFF),
    goldAccent = Color(0xFFF5C451),
    goldSoft = Color(0xFFFDE08D),
    infoBlue = Color(0xFF60A5FA),
    infoBg = Color(0xCC161B3B),
    dangerRed = Color(0xFFFF4D67),
    dangerBg = Color(0x992D121D),
    dangerBorder = Color(0x66B8324F),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFD2C8E8),
    textMuted = Color(0xFF8E82AA),
    switchTrackOff = Color(0xFF2B2242),
    navBarBg = Color(0xF20D0819)
)

val RoyalBlueTokens = NamazColorTokens(
    bgDeep = Color(0xFF050E1D),
    bgGradientTop = Color(0xFF0B254B),
    bgGradientMid = Color(0xFF071630),
    bgGradientBottom = Color(0xFF040A15),
    cardSurface = Color(0xCC0B1C38),
    cardSurfaceElevated = Color(0xE6102549),
    glassBorder = Color(0x662D6CDF),
    accentPrimary = Color(0xFF3498FF),
    accentSecondary = Color(0xFF1B64D9),
    accentGlow = Color(0x663498FF),
    goldAccent = Color(0xFFF5C451),
    goldSoft = Color(0xFFFDE08D),
    infoBlue = Color(0xFF56CCF2),
    infoBg = Color(0xCC0D284D),
    dangerRed = Color(0xFFFF4D67),
    dangerBg = Color(0x992D121D),
    dangerBorder = Color(0x66B8324F),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFC2D7F2),
    textMuted = Color(0xFF7B97BE),
    switchTrackOff = Color(0xFF1C2F4F),
    navBarBg = Color(0xF2061124)
)

val ClassicGoldTokens = NamazColorTokens(
    bgDeep = Color(0xFF120D05),
    bgGradientTop = Color(0xFF2E200B),
    bgGradientMid = Color(0xFF1C1407),
    bgGradientBottom = Color(0xFF0D0903),
    cardSurface = Color(0xCC21180B),
    cardSurfaceElevated = Color(0xE62C200F),
    glassBorder = Color(0x66B58932),
    accentPrimary = Color(0xFFF5C451),
    accentSecondary = Color(0xFFD99B26),
    accentGlow = Color(0x66F5C451),
    goldAccent = Color(0xFFFFD875),
    goldSoft = Color(0xFFFFE7A8),
    infoBlue = Color(0xFF60A5FA),
    infoBg = Color(0xCC1E1D2F),
    dangerRed = Color(0xFFFF5C6C),
    dangerBg = Color(0x99301418),
    dangerBorder = Color(0x66B8324F),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFE8DAC0),
    textMuted = Color(0xFFA69473),
    switchTrackOff = Color(0xFF3B2F1D),
    navBarBg = Color(0xF2150F06)
)

fun tokensForVariation(variation: AppThemeVariation): NamazColorTokens = when (variation) {
    AppThemeVariation.DEFAULT_GREEN -> EmeraldTokens
    AppThemeVariation.DARK_PURPLE -> DarkPurpleTokens
    AppThemeVariation.ROYAL_BLUE -> RoyalBlueTokens
    AppThemeVariation.CLASSIC_GOLD -> ClassicGoldTokens
}
