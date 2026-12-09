package com.ringlebell.signkorean.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.ThemeMode
import com.ringlebell.signkorean.designsystem.SignKoreanColors

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onAutoPlayChanged: (Boolean) -> Unit,
    onSoundEffectsChanged: (Boolean) -> Unit,
    onReduceMotionChanged: (Boolean) -> Unit,
    onLanguageChanged: (LocaleTag) -> Unit,
    modifier: Modifier = Modifier,
    onReportProblem: () -> Unit = {},
    onThemeModeChanged: (ThemeMode) -> Unit = {},
    onManageOfflineContent: () -> Unit = {},
) {
    val backLabel = stringResource(R.string.learning_back)
    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.settings_title), color = SignKoreanColors.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            androidx.compose.foundation.layout.Box(Modifier.align(Alignment.CenterStart).size(48.dp).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                Text("‹", modifier = Modifier.clearAndSetSemantics {
                    this[SemanticsProperties.Text] = listOf(AnnotatedString(backLabel))
                }, color = SignKoreanColors.Ink, fontSize = 34.sp, lineHeight = 34.sp)
            }
        }
        Text(stringResource(R.string.settings_eyebrow), modifier = Modifier.padding(top = 4.dp), color = SignKoreanColors.TealDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
        Text(stringResource(R.string.settings_page_heading), color = SignKoreanColors.Ink, fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.8).sp)
        when (uiState) {
            SettingsUiState.Loading -> Text(stringResource(R.string.settings_loading))
            SettingsUiState.Failed -> Text(stringResource(R.string.settings_error), color = MaterialTheme.colorScheme.error)
            is SettingsUiState.Ready -> {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = SignKoreanColors.Surface), border = androidx.compose.foundation.BorderStroke(2.dp, SignKoreanColors.Line)) {
                    Column {
                        SettingsToggle("▶", stringResource(R.string.settings_autoplay_title), stringResource(R.string.settings_autoplay_body), uiState.settings.autoPlayPronunciation, "setting-autoplay", onAutoPlayChanged)
                        SettingsDivider()
                        SettingsToggle("♫", stringResource(R.string.settings_sound_title), stringResource(R.string.settings_sound_body), uiState.settings.soundEffects, "setting-sound", onSoundEffectsChanged)
                        SettingsDivider()
                        SettingsToggle("◌", stringResource(R.string.settings_motion_title), stringResource(R.string.settings_motion_body), uiState.settings.reduceMotion, "setting-reduce-motion", onReduceMotionChanged)
                    }
                }
                Text(stringResource(R.string.settings_language_title).uppercase(), modifier = Modifier.padding(top = 4.dp), color = SignKoreanColors.TealDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = uiState.settings.language.value == "en",
                        onClick = { onLanguageChanged(LocaleTag.from("en")) },
                        label = { Text("English") },
                        modifier = Modifier.testTag("setting-language-en"),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SignKoreanColors.Lime, selectedLabelColor = SignKoreanColors.OnLime),
                    )
                    FilterChip(
                        selected = uiState.settings.language.value == "ja",
                        onClick = { onLanguageChanged(LocaleTag.from("ja")) },
                        label = { Text("日本語") },
                        modifier = Modifier.testTag("setting-language-ja"),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SignKoreanColors.Lime, selectedLabelColor = SignKoreanColors.OnLime),
                    )
                }
                Text(stringResource(R.string.settings_theme_title).uppercase(), modifier = Modifier.padding(top = 4.dp), color = SignKoreanColors.TealDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = uiState.settings.themeMode == ThemeMode.LIGHT,
                        onClick = { onThemeModeChanged(ThemeMode.LIGHT) },
                        label = { Text(stringResource(R.string.settings_theme_light)) },
                        modifier = Modifier.testTag("setting-theme-light"),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SignKoreanColors.Lime, selectedLabelColor = SignKoreanColors.OnLime),
                    )
                    FilterChip(
                        selected = uiState.settings.themeMode == ThemeMode.DARK,
                        onClick = { onThemeModeChanged(ThemeMode.DARK) },
                        label = { Text(stringResource(R.string.settings_theme_dark)) },
                        modifier = Modifier.testTag("setting-theme-dark"),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SignKoreanColors.Lime, selectedLabelColor = SignKoreanColors.OnLime),
                    )
                }
                if (uiState.saveFailed) Text(stringResource(R.string.settings_save_error), color = MaterialTheme.colorScheme.error)
            }
        }
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = SignKoreanColors.Surface), border = androidx.compose.foundation.BorderStroke(2.dp, SignKoreanColors.Line)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.settings_about_title), color = SignKoreanColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(R.string.settings_free_app), color = SignKoreanColors.Muted, fontSize = 12.sp)
                Text(stringResource(R.string.settings_privacy_title), modifier = Modifier.padding(top = 8.dp), color = SignKoreanColors.Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.settings_privacy_body), color = SignKoreanColors.Muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
        OutlinedButton(onClick = onManageOfflineContent, modifier = Modifier.fillMaxWidth().testTag("settings-offline-content"), shape = RoundedCornerShape(18.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.settings_offline_content), color = SignKoreanColors.TealDark, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.settings_offline_content_body), color = SignKoreanColors.Muted, fontSize = 11.sp)
            }
        }
        OutlinedButton(onClick = onReportProblem, modifier = Modifier.fillMaxWidth().testTag("settings-report-problem"), shape = RoundedCornerShape(18.dp)) {
            Text(stringResource(R.string.report_open), color = SignKoreanColors.TealDark, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SettingsToggle(
    icon: String,
    title: String,
    body: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.layout.Box(Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(SignKoreanColors.SoftTeal), contentAlignment = Alignment.Center) {
                Text(icon, color = SignKoreanColors.TealDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = SignKoreanColors.Ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                Text(body, color = SignKoreanColors.Muted, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(tag).semantics { contentDescription = title },
                colors = androidx.compose.material3.SwitchDefaults.colors(
                    checkedTrackColor = Color(0xFF27B98A), checkedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFD9D0BF), uncheckedThumbColor = Color.White,
                ),
            )
        }
}

@Composable
private fun SettingsDivider() {
    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().padding(start = 65.dp).height(1.dp).background(SignKoreanColors.Line))
}
