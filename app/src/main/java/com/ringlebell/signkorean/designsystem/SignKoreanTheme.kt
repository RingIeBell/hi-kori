package com.ringlebell.signkorean.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = SignKoreanColors.TealDark,
    onPrimary = SignKoreanColors.Surface,
    secondary = SignKoreanColors.Lime,
    onSecondary = SignKoreanColors.Navy,
    background = SignKoreanColors.Paper,
    onBackground = SignKoreanColors.Ink,
    surface = SignKoreanColors.Surface,
    onSurface = SignKoreanColors.Ink,
    outline = SignKoreanColors.Line,
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = SignKoreanTypeScale.PageTitle),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = SignKoreanTypeScale.SectionTitle),
    bodyLarge = TextStyle(fontSize = SignKoreanTypeScale.Body),
    bodyMedium = TextStyle(fontSize = SignKoreanTypeScale.Supporting),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = SignKoreanTypeScale.Label),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
)

@Composable
fun SignKoreanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
