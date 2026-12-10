package com.amalkphilip.scrollbane.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

object ScrollbanePalette {
    val Primary = Color(0xFF0A3DFF)
    val PrimaryDarkEdge = Color(0xFF0628B0)
    val PrimaryDisabled = Color(0xFF6E8EFF)
    val PrimaryContainerLight = Color(0xFFE8ECFF)
    val PrimaryContainerDark = Color(0xFF1A2959)

    val HeaderBlueStart = Color(0xFF0033F5)
    val HeaderBlueMid = Color(0xFF4DA6FF)
    val HeaderBlueEnd = Color(0xFFA8D8FF)

    val HeaderBlueStartDark = Color(0xFF001C8C)
    val HeaderBlueMidDark = Color(0xFF1A4B99)
    val HeaderBlueEndDark = Color(0xFF0D1117)

    val SunburstOrangeStart = Color(0xFFFF9800)
    val SunburstOrangeEnd = Color(0xFFFFB74D)

    val Success = Color(0xFF22B04B)
    val StreakOrange = Color(0xFFFF7A1A)
    val StreakBgLight = Color(0xFFFFE9D6)
    val StreakBgDark = Color(0xFF3A2110)

    val XpGold = Color(0xFFE0A800)
    val XpBgLight = Color(0xFFFFF6D6)
    val XpBgDark = Color(0xFF332908)

    val Danger = Color(0xFFD32F2F)
    val DangerBgLight = Color(0xFFFFEBEE)
    val DangerBgDark = Color(0xFF3B1215)

    val SurfaceLight = Color(0xFFF7F7F8)
    val CardLight = Color(0xFFFFFFFF)
    val InnerCardLight = Color(0xFFF2F3F5)
    val TextPrimaryLight = Color(0xFF0B0B0F)
    val TextSecondaryLight = Color(0xFF6B6F7A)
    val BorderLight = Color(0xFFE5E7EB)

    val SurfaceDark = Color(0xFF0D1117)
    val CardDark = Color(0xFF161B22)
    val InnerCardDark = Color(0xFF21262D)
    val TextPrimaryDark = Color(0xFFF0F6FC)
    val TextSecondaryDark = Color(0xFF8B949E)
    val BorderDark = Color(0xFF30363D)
}

@Immutable
data class ScrollbaneColors(
    val primary: Color,
    val primaryDarkEdge: Color,
    val primaryDisabled: Color,
    val primaryContainer: Color,
    val headerGradientStart: Color,
    val headerGradientMid: Color,
    val headerGradientEnd: Color,
    val sunburstStart: Color,
    val sunburstEnd: Color,
    val success: Color,
    val streakOrange: Color,
    val streakBg: Color,
    val xpGold: Color,
    val xpBg: Color,
    val danger: Color,
    val dangerBg: Color,
    val surface: Color,
    val card: Color,
    val innerCard: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val isDark: Boolean,
)

val LightScrollbaneColors =
    ScrollbaneColors(
        primary = ScrollbanePalette.Primary,
        primaryDarkEdge = ScrollbanePalette.PrimaryDarkEdge,
        primaryDisabled = ScrollbanePalette.PrimaryDisabled,
        primaryContainer = ScrollbanePalette.PrimaryContainerLight,
        headerGradientStart = ScrollbanePalette.HeaderBlueStart,
        headerGradientMid = ScrollbanePalette.HeaderBlueMid,
        headerGradientEnd = ScrollbanePalette.HeaderBlueEnd,
        sunburstStart = ScrollbanePalette.SunburstOrangeStart,
        sunburstEnd = ScrollbanePalette.SunburstOrangeEnd,
        success = ScrollbanePalette.Success,
        streakOrange = ScrollbanePalette.StreakOrange,
        streakBg = ScrollbanePalette.StreakBgLight,
        xpGold = ScrollbanePalette.XpGold,
        xpBg = ScrollbanePalette.XpBgLight,
        danger = ScrollbanePalette.Danger,
        dangerBg = ScrollbanePalette.DangerBgLight,
        surface = ScrollbanePalette.SurfaceLight,
        card = ScrollbanePalette.CardLight,
        innerCard = ScrollbanePalette.InnerCardLight,
        textPrimary = ScrollbanePalette.TextPrimaryLight,
        textSecondary = ScrollbanePalette.TextSecondaryLight,
        border = ScrollbanePalette.BorderLight,
        isDark = false,
    )

val DarkScrollbaneColors =
    ScrollbaneColors(
        primary = Color(0xFF4D73FF),
        primaryDarkEdge = Color(0xFF2848C4),
        primaryDisabled = Color(0xFF2A3B7A),
        primaryContainer = ScrollbanePalette.PrimaryContainerDark,
        headerGradientStart = ScrollbanePalette.HeaderBlueStartDark,
        headerGradientMid = ScrollbanePalette.HeaderBlueMidDark,
        headerGradientEnd = ScrollbanePalette.HeaderBlueEndDark,
        sunburstStart = Color(0xFFC76A00),
        sunburstEnd = Color(0xFFE08C1A),
        success = Color(0xFF2ECC5E),
        streakOrange = Color(0xFFFF8F3D),
        streakBg = ScrollbanePalette.StreakBgDark,
        xpGold = Color(0xFFF5C431),
        xpBg = ScrollbanePalette.XpBgDark,
        danger = Color(0xFFEF5350),
        dangerBg = ScrollbanePalette.DangerBgDark,
        surface = ScrollbanePalette.SurfaceDark,
        card = ScrollbanePalette.CardDark,
        innerCard = ScrollbanePalette.InnerCardDark,
        textPrimary = ScrollbanePalette.TextPrimaryDark,
        textSecondary = ScrollbanePalette.TextSecondaryDark,
        border = ScrollbanePalette.BorderDark,
        isDark = true,
    )

val LocalScrollbaneColors = staticCompositionLocalOf { LightScrollbaneColors }
