package com.ringlebell.signkorean.designsystem

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.ringlebell.signkorean.R

internal object SignKoreanFonts {
    val Body = FontFamily(
        Font(R.font.plus_jakarta_sans, weight = FontWeight.Normal),
        Font(R.font.plus_jakarta_sans, weight = FontWeight.Medium),
        Font(R.font.plus_jakarta_sans, weight = FontWeight.SemiBold),
        Font(R.font.plus_jakarta_sans, weight = FontWeight.Bold),
        Font(R.font.plus_jakarta_sans, weight = FontWeight.ExtraBold),
    )
    val KoreanDisplay = FontFamily(Font(R.font.black_han_sans))
}
