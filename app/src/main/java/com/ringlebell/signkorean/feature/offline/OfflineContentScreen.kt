package com.ringlebell.signkorean.feature.offline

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ringlebell.signkorean.R
import java.util.Locale
import com.ringlebell.signkorean.designsystem.primaryLanguageCode

@Composable
fun OfflineContentScreen(
    uiState: OfflineContentUiState,
    onBack: () -> Unit,
    onRemove: (com.ringlebell.signkorean.domain.ContentPackId) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onDownload: (com.ringlebell.signkorean.domain.ContentPackId) -> Unit = {},
    onCancelDownload: (com.ringlebell.signkorean.domain.ContentPackId) -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.learning_back)) }
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.offline_title), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
        }
        Text(stringResource(R.string.offline_intro), style = MaterialTheme.typography.bodyLarge)
        when (uiState) {
            OfflineContentUiState.Loading -> Text(stringResource(R.string.offline_loading), modifier = Modifier.testTag("offline-loading"))
            OfflineContentUiState.Empty -> Text(stringResource(R.string.offline_empty), modifier = Modifier.testTag("offline-empty"))
            OfflineContentUiState.Failed -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.offline_error), color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = onRetry) { Text(stringResource(R.string.home_retry)) }
            }
            is OfflineContentUiState.Ready -> uiState.items.forEach { item ->
                PackCard(item, onRemove, onDownload, onCancelDownload)
            }
        }
    }
}

@Composable
private fun PackCard(item: OfflinePackItem, onRemove: (com.ringlebell.signkorean.domain.ContentPackId) -> Unit, onDownload: (com.ringlebell.signkorean.domain.ContentPackId) -> Unit, onCancelDownload: (com.ringlebell.signkorean.domain.ContentPackId) -> Unit) {
    val locale = LocalConfiguration.current.primaryLanguageCode()
    val size = item.pack.sizeBytes?.let { bytes -> String.format(Locale.forLanguageTag(locale), "%.1f MB", bytes / 1_000_000.0) }
        ?: stringResource(R.string.offline_size_unknown)
    val status = when (item.status) {
        OfflinePackStatus.BUNDLED -> stringResource(R.string.offline_status_bundled)
        OfflinePackStatus.INSTALLED -> stringResource(R.string.offline_status_installed)
        OfflinePackStatus.NOT_INSTALLED -> stringResource(R.string.offline_status_available)
        OfflinePackStatus.DOWNLOADING -> stringResource(R.string.offline_status_downloading)
        OfflinePackStatus.FAILED -> stringResource(R.string.offline_status_failed)
        OfflinePackStatus.REMOVING -> stringResource(R.string.offline_status_removing)
        OfflinePackStatus.REMOVE_FAILED -> stringResource(R.string.offline_status_remove_failed)
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (item.isBundled) stringResource(R.string.offline_core_title)
                else item.downloadable?.titles?.get(com.ringlebell.signkorean.domain.LocaleTag.from(locale.substringBefore('-')))
                    ?: item.downloadable?.titles?.get(com.ringlebell.signkorean.domain.LocaleTag.from("en"))
                    ?: stringResource(R.string.offline_pack_title, item.pack.id.value),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(stringResource(R.string.offline_pack_details, item.pack.cardIds.size, size))
            Text(status, modifier = Modifier.testTag("pack-status-${item.pack.id.value}"), color = MaterialTheme.colorScheme.primary)
            item.progress?.let { Text("${(it * 100).toInt()}%", modifier = Modifier.testTag("pack-progress-${item.pack.id.value}")) }
            if (item.isBundled) {
                Text(stringResource(R.string.offline_bundled_note), style = MaterialTheme.typography.bodySmall)
            } else if (item.status == OfflinePackStatus.INSTALLED) {
                OutlinedButton(
                    onClick = { onRemove(item.pack.id) },
                    modifier = Modifier.fillMaxWidth().testTag("remove-pack-${item.pack.id.value}"),
                ) { Text(stringResource(R.string.offline_remove)) }
            } else if (item.status == OfflinePackStatus.NOT_INSTALLED) {
                OutlinedButton(enabled = item.downloadable != null, onClick = { onDownload(item.pack.id) }, modifier = Modifier.fillMaxWidth().testTag("download-pack-${item.pack.id.value}")) {
                    Text(stringResource(R.string.offline_download))
                }
            } else if (item.status == OfflinePackStatus.DOWNLOADING) {
                OutlinedButton(onClick = { onCancelDownload(item.pack.id) }, modifier = Modifier.fillMaxWidth().testTag("cancel-download-${item.pack.id.value}")) { Text(stringResource(R.string.offline_cancel_download)) }
            } else if (item.status == OfflinePackStatus.FAILED) {
                OutlinedButton(enabled = item.downloadable != null, onClick = { onDownload(item.pack.id) }, modifier = Modifier.fillMaxWidth().testTag("retry-download-${item.pack.id.value}")) {
                    Text(stringResource(R.string.offline_retry_download))
                }
            } else if (item.status == OfflinePackStatus.REMOVE_FAILED) {
                OutlinedButton(
                    onClick = { onRemove(item.pack.id) },
                    modifier = Modifier.fillMaxWidth().testTag("remove-pack-${item.pack.id.value}"),
                ) { Text(stringResource(R.string.offline_remove)) }
            }
        }
    }
}
