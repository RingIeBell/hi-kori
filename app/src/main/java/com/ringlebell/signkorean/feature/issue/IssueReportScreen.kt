package com.ringlebell.signkorean.feature.issue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.domain.IssueCategory

@Composable
fun IssueReportScreen(
    uiState: IssueReportUiState,
    onBack: () -> Unit,
    onSelectCategory: (IssueCategory) -> Unit,
    onDetailsChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().padding(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.learning_back)) }
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.report_title), style = MaterialTheme.typography.titleLarge)
        }
        if (uiState.submitted) {
            Text(stringResource(R.string.report_confirmation), modifier = Modifier.testTag("report-confirmation"), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.report_queued_note))
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.learning_back)) }
        } else {
            Text(stringResource(R.string.report_prompt))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                IssueCategory.entries.forEach { category ->
                    FilterChip(
                        selected = uiState.selectedCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = { Text(categoryLabel(category)) },
                        modifier = Modifier.fillMaxWidth().testTag("report-category-${category.name.lowercase()}"),
                    )
                }
            }
            OutlinedTextField(
                value = uiState.details,
                onValueChange = onDetailsChanged,
                label = { Text(stringResource(R.string.report_details_label)) },
                supportingText = { Text("${uiState.details.length}/500") },
                modifier = Modifier.fillMaxWidth().testTag("report-details"),
                minLines = 3,
                maxLines = 6,
            )
            Text(stringResource(R.string.report_privacy_note), style = MaterialTheme.typography.bodySmall)
            if (uiState.saveFailed) Text(stringResource(R.string.report_save_error), color = MaterialTheme.colorScheme.error)
            Button(
                onClick = onSubmit,
                enabled = uiState.selectedCategory != null && !uiState.isSubmitting,
                modifier = Modifier.fillMaxWidth().testTag("report-submit"),
            ) { Text(if (uiState.isSubmitting) stringResource(R.string.report_saving) else stringResource(R.string.report_submit)) }
        }
    }
}

@Composable
private fun categoryLabel(category: IssueCategory): String = when (category) {
    IssueCategory.TRANSLATION -> stringResource(R.string.report_category_translation)
    IssueCategory.KOREAN_TEXT -> stringResource(R.string.report_category_korean)
    IssueCategory.IMAGE_OR_SOURCE -> stringResource(R.string.report_category_image)
    IssueCategory.AUDIO -> stringResource(R.string.report_category_audio)
    IssueCategory.OTHER -> stringResource(R.string.report_category_other)
}
