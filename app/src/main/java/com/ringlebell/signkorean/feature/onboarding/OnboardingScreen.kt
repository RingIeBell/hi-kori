package com.ringlebell.signkorean.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.domain.LocaleTag

@Composable
fun OnboardingScreen(
    selectedLanguage: LocaleTag,
    onLanguageSelected: (LocaleTag) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 36.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.onboarding_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.onboarding_subtitle), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.onboarding_language_title), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(
                selected = selectedLanguage.value == "en",
                onClick = { onLanguageSelected(LocaleTag.from("en")) },
                label = { Text("English") },
                modifier = Modifier.testTag("onboarding-language-en"),
            )
            FilterChip(
                selected = selectedLanguage.value == "ja",
                onClick = { onLanguageSelected(LocaleTag.from("ja")) },
                label = { Text("日本語") },
                modifier = Modifier.testTag("onboarding-language-ja"),
            )
        }
        Spacer(Modifier.height(4.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().testTag("onboarding-continue")) {
            Text(stringResource(R.string.onboarding_continue))
        }
    }
}
