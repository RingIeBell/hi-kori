package com.ringlebell.signkorean.feature.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.designsystem.SignKoreanColors
import com.ringlebell.signkorean.designsystem.SignKoreanFonts
import com.ringlebell.signkorean.domain.LocaleTag

@Composable
fun OnboardingScreen(
    selectedLanguage: LocaleTag,
    onLanguageSelected: (LocaleTag) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Column(
        modifier = modifier.fillMaxSize().background(SignKoreanColors.Paper)
            .padding(start = 21.dp, end = 21.dp, top = topInset + 27.dp, bottom = bottomInset + 14.dp),
    ) {
        OnboardingBrand()
        Text(stringResource(R.string.onboarding_eyebrow), Modifier.padding(top = 37.dp), color = SignKoreanColors.TealDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.35.sp)
        val titleLines = stringResource(R.string.onboarding_title).split('\n', limit = 2)
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = SignKoreanColors.Teal)) { append(titleLines.first()) }
                if (titleLines.size > 1) append("\n${titleLines[1]}")
            },
            Modifier.padding(top = 15.dp), color = SignKoreanColors.Ink, fontSize = 40.sp, lineHeight = 42.sp,
            letterSpacing = (-2.2).sp, fontWeight = FontWeight.ExtraBold,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Text(stringResource(R.string.onboarding_subtitle), Modifier.padding(top = 14.dp), color = SignKoreanColors.Muted, fontSize = 14.sp)
        Text(stringResource(R.string.onboarding_language_title).uppercase(), Modifier.padding(top = 37.dp, bottom = 12.dp), color = SignKoreanColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.25.sp)
        LanguageChoice(LocaleTag.from("en"), "A", stringResource(R.string.onboarding_english_title), stringResource(R.string.onboarding_english_subtitle), selectedLanguage.value == "en") { onLanguageSelected(LocaleTag.from("en")) }
        Spacer(Modifier.height(12.dp))
        LanguageChoice(LocaleTag.from("ja"), "あ", stringResource(R.string.onboarding_japanese_title), stringResource(R.string.onboarding_japanese_subtitle), selectedLanguage.value == "ja") { onLanguageSelected(LocaleTag.from("ja")) }
        Spacer(Modifier.weight(1f))
        Surface(
            Modifier.fillMaxWidth().height(58.dp).testTag("onboarding-continue").clickable(role = Role.Button, onClickLabel = stringResource(R.string.onboarding_continue), onClick = onContinue),
            shape = RoundedCornerShape(30.dp), color = SignKoreanColors.Ink,
        ) {
            Row(Modifier.fillMaxSize().padding(start = 25.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.onboarding_continue), color = SignKoreanColors.Paper, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Surface(shape = CircleShape, color = SignKoreanColors.Lime, modifier = Modifier.size(43.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("→", color = SignKoreanColors.OnLime, fontSize = 22.sp, fontWeight = FontWeight.Black) }
                }
            }
        }
        Text(stringResource(R.string.onboarding_settings_note), Modifier.fillMaxWidth().padding(top = 14.dp), color = SignKoreanColors.Muted, fontSize = 10.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun OnboardingBrand() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(37.dp).clip(RoundedCornerShape(topStart = 13.dp, topEnd = 13.dp, bottomEnd = 13.dp, bottomStart = 5.dp)).background(SignKoreanColors.Teal), contentAlignment = Alignment.Center) {
            Text("가", color = SignKoreanColors.Surface, fontSize = 18.sp, fontWeight = FontWeight.Normal, fontFamily = SignKoreanFonts.KoreanDisplay)
        }
        Text(stringResource(R.string.home_brand), color = SignKoreanColors.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun LanguageChoice(locale: LocaleTag, symbol: String, title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        Modifier.fillMaxWidth().height(78.dp).testTag("onboarding-language-${locale.value}").semantics { this.selected = selected; contentDescription = title }
            .clickable(role = Role.RadioButton, onClickLabel = title, onClick = onClick),
        shape = RoundedCornerShape(27.dp), color = SignKoreanColors.Surface,
        border = if (selected) BorderStroke(2.dp, SignKoreanColors.Ink) else BorderStroke(1.dp, SignKoreanColors.Line),
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(17.dp), color = if (selected) SignKoreanColors.Teal else SignKoreanColors.SoftYellow, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(symbol, color = if (selected) SignKoreanColors.Surface else SignKoreanColors.Ink, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold) }
            }
            Column(Modifier.padding(start = 14.dp).weight(1f)) {
                Text(title, color = SignKoreanColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, color = SignKoreanColors.Muted, fontSize = 12.sp)
            }
            if (selected) {
                Surface(shape = CircleShape, color = SignKoreanColors.Lime, modifier = Modifier.size(29.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("✓", color = SignKoreanColors.OnLime, fontSize = 17.sp, fontWeight = FontWeight.Black) }
                }
            } else {
                Surface(shape = CircleShape, color = SignKoreanColors.Surface, border = BorderStroke(2.dp, SignKoreanColors.Muted), modifier = Modifier.size(29.dp)) {}
            }
        }
    }
}
