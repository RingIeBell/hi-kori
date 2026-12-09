package com.ringlebell.signkorean.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal data class SignKoreanPalette(
    val navy: Color,
    val navyVariant: Color,
    val teal: Color,
    val tealDark: Color,
    val lime: Color,
    val onLime: Color,
    val known: Color,
    val paper: Color,
    val surface: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val softTeal: Color,
    val softYellow: Color,
)

internal val LightSignKoreanPalette = SignKoreanPalette(
    navy = Color(0xFF17181C), navyVariant = Color(0xFF2A2C33), teal = Color(0xFFFF5A3C),
    tealDark = Color(0xFFD93F24), lime = Color(0xFFD9F36B), onLime = Color(0xFF17181C), known = Color(0xFF456B1F), paper = Color(0xFFF7F2E8),
    surface = Color(0xFFFFFDF8), ink = Color(0xFF17181C), muted = Color(0xFF8A8274),
    line = Color(0xFFE8DFCF), softTeal = Color(0xFFFFEFE8), softYellow = Color(0xFFFFF3C2),
)

internal val DarkSignKoreanPalette = SignKoreanPalette(
    navy = Color(0xFFF3EFE7), navyVariant = Color(0xFFD0C9BD), teal = Color(0xFFFF8067),
    tealDark = Color(0xFFFF9A84), lime = Color(0xFFD9F36B), onLime = Color(0xFF17181C), known = Color(0xFFD9F36B), paper = Color(0xFF15161A),
    surface = Color(0xFF222328), ink = Color(0xFFF3EFE7), muted = Color(0xFFAAA69E),
    line = Color(0xFF3B3C42), softTeal = Color(0xFF3A2723), softYellow = Color(0xFF3E371F),
)

internal val LocalSignKoreanPalette = staticCompositionLocalOf { LightSignKoreanPalette }

internal object SignKoreanColors {
    val Navy: Color @Composable get() = LocalSignKoreanPalette.current.navy
    val NavyVariant: Color @Composable get() = LocalSignKoreanPalette.current.navyVariant
    val Teal: Color @Composable get() = LocalSignKoreanPalette.current.teal
    val TealDark: Color @Composable get() = LocalSignKoreanPalette.current.tealDark
    val Lime: Color @Composable get() = LocalSignKoreanPalette.current.lime
    val OnLime: Color @Composable get() = LocalSignKoreanPalette.current.onLime
    val Known: Color @Composable get() = LocalSignKoreanPalette.current.known
    val Paper: Color @Composable get() = LocalSignKoreanPalette.current.paper
    val Surface: Color @Composable get() = LocalSignKoreanPalette.current.surface
    val Ink: Color @Composable get() = LocalSignKoreanPalette.current.ink
    val Muted: Color @Composable get() = LocalSignKoreanPalette.current.muted
    val Line: Color @Composable get() = LocalSignKoreanPalette.current.line
    val SoftTeal: Color @Composable get() = LocalSignKoreanPalette.current.softTeal
    val SoftYellow: Color @Composable get() = LocalSignKoreanPalette.current.softYellow
}

internal object SignKoreanDimensions {
    val TouchTarget = 48.dp
    val ScreenPadding = 22.dp
    val CardRadius = 22.dp
    val ComponentGap = 12.dp
}

internal object SignKoreanTypeScale {
    val PageTitle = 28.sp
    val SectionTitle = 18.sp
    val Body = 16.sp
    val Supporting = 14.sp
    val Label = 12.sp
}
