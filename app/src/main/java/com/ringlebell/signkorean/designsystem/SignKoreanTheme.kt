package com.ringlebell.signkorean.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontFamily = SignKoreanFonts.Body, fontWeight = FontWeight.Bold, fontSize = SignKoreanTypeScale.PageTitle),
    titleLarge = TextStyle(fontFamily = SignKoreanFonts.Body, fontWeight = FontWeight.SemiBold, fontSize = SignKoreanTypeScale.SectionTitle),
    bodyLarge = TextStyle(fontFamily = SignKoreanFonts.Body, fontSize = SignKoreanTypeScale.Body),
    bodyMedium = TextStyle(fontFamily = SignKoreanFonts.Body, fontSize = SignKoreanTypeScale.Supporting),
    labelMedium = TextStyle(fontFamily = SignKoreanFonts.Body, fontWeight = FontWeight.SemiBold, fontSize = SignKoreanTypeScale.Label),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
)

@Composable
fun SignKoreanTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val palette = if (darkTheme) DarkSignKoreanPalette else LightSignKoreanPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.tealDark,
            onPrimary = palette.ink,
            secondary = palette.lime,
            onSecondary = Color(0xFF17181C),
            background = palette.paper,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.softTeal,
            onSurfaceVariant = palette.muted,
            outline = palette.line,
            outlineVariant = palette.line,
            inverseSurface = palette.ink,
            inverseOnSurface = palette.paper,
        )
    } else {
        lightColorScheme(
            primary = palette.tealDark,
            onPrimary = palette.surface,
            secondary = palette.lime,
            onSecondary = palette.navy,
            background = palette.paper,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.softTeal,
            onSurfaceVariant = palette.muted,
            outline = palette.line,
            outlineVariant = palette.line,
            inverseSurface = palette.ink,
            inverseOnSurface = palette.paper,
        )
    }
    CompositionLocalProvider(LocalSignKoreanPalette provides palette) {
        MaterialTheme(colorScheme = colorScheme, typography = AppTypography, shapes = AppShapes) {
            CompositionLocalProvider(
                LocalTextStyle provides MaterialTheme.typography.bodyLarge.copy(fontFamily = SignKoreanFonts.Body),
                content = content,
            )
        }
    }
}
