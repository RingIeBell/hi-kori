package com.ringlebell.signkorean.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.domain.LocaleTag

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
) {
    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.learning_back)) }
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
        }
        when (uiState) {
            SettingsUiState.Loading -> Text(stringResource(R.string.settings_loading))
            SettingsUiState.Failed -> Text(stringResource(R.string.settings_error), color = MaterialTheme.colorScheme.error)
            is SettingsUiState.Ready -> {
                Text(stringResource(R.string.settings_language_title), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = uiState.settings.language.value == "en",
                        onClick = { onLanguageChanged(LocaleTag.from("en")) },
                        label = { Text("English") },
                        modifier = Modifier.testTag("setting-language-en"),
                    )
                    FilterChip(
                        selected = uiState.settings.language.value == "ja",
                        onClick = { onLanguageChanged(LocaleTag.from("ja")) },
                        label = { Text("日本語") },
                        modifier = Modifier.testTag("setting-language-ja"),
                    )
                }
                SettingsToggle(
                    title = stringResource(R.string.settings_autoplay_title),
                    body = stringResource(R.string.settings_autoplay_body),
                    checked = uiState.settings.autoPlayPronunciation,
                    tag = "setting-autoplay",
                    onCheckedChange = onAutoPlayChanged,
                )
                SettingsToggle(
                    title = stringResource(R.string.settings_sound_title),
                    body = stringResource(R.string.settings_sound_body),
                    checked = uiState.settings.soundEffects,
                    tag = "setting-sound",
                    onCheckedChange = onSoundEffectsChanged,
                )
                SettingsToggle(
                    title = stringResource(R.string.settings_motion_title),
                    body = stringResource(R.string.settings_motion_body),
                    checked = uiState.settings.reduceMotion,
                    tag = "setting-reduce-motion",
                    onCheckedChange = onReduceMotionChanged,
                )
                if (uiState.saveFailed) Text(stringResource(R.string.settings_save_error), color = MaterialTheme.colorScheme.error)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.settings_about_title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.settings_free_app), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.settings_privacy_title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.settings_privacy_body), style = MaterialTheme.typography.bodyMedium)
            }
        }
        OutlinedButton(onClick = onReportProblem, modifier = Modifier.fillMaxWidth().testTag("settings-report-problem")) {
            Text(stringResource(R.string.report_open))
        }
    }
}

@Composable
private fun SettingsToggle(
    title: String,
    body: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(tag).semantics { contentDescription = title },
            )
        }
    }
}
