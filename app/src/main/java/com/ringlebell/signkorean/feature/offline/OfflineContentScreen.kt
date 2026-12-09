package com.ringlebell.signkorean.feature.offline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.ringlebell.signkorean.designsystem.SignKoreanColors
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
    val backLabel = stringResource(R.string.learning_back)
    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.offline_title), color = SignKoreanColors.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Box(Modifier.align(Alignment.CenterStart).size(48.dp).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                Text("‹", modifier = Modifier.clearAndSetSemantics {
                    this[SemanticsProperties.Text] = listOf(AnnotatedString(backLabel))
                }, color = SignKoreanColors.Ink, fontSize = 34.sp, lineHeight = 34.sp)
            }
        }
        Text(stringResource(R.string.offline_eyebrow), modifier = Modifier.padding(top = 4.dp), color = SignKoreanColors.TealDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
        Text(stringResource(R.string.offline_page_heading), color = SignKoreanColors.Ink, fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.8).sp)
        Text(stringResource(R.string.offline_intro), color = SignKoreanColors.Muted, fontSize = 14.sp, lineHeight = 20.sp)
        when (uiState) {
            OfflineContentUiState.Loading -> Text(stringResource(R.string.offline_loading), modifier = Modifier.testTag("offline-loading"))
            OfflineContentUiState.Empty -> Text(stringResource(R.string.offline_empty), modifier = Modifier.testTag("offline-empty"))
            OfflineContentUiState.Failed -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.offline_error), color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = onRetry) { Text(stringResource(R.string.home_retry)) }
            }
            is OfflineContentUiState.Ready -> {
                Text(stringResource(R.string.offline_always_included), modifier = Modifier.padding(top = 4.dp), color = SignKoreanColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                uiState.items.filter { it.isBundled }.forEach { item -> PackCard(item, onRemove, onDownload, onCancelDownload) }
                Text(stringResource(R.string.offline_topic_downloads), modifier = Modifier.padding(top = 4.dp), color = SignKoreanColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                val optionalItems = uiState.items.filterNot { it.isBundled }
                when {
                    optionalItems.isNotEmpty() -> optionalItems.forEach { item -> PackCard(item, onRemove, onDownload, onCancelDownload) }
                    uiState.optionalPacksUnavailable -> {
                        Text(stringResource(R.string.offline_topic_error), color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                        OutlinedButton(onClick = onRetry) { Text(stringResource(R.string.home_retry)) }
                    }
                    else -> Text(stringResource(R.string.offline_topic_empty), modifier = Modifier.testTag("offline-topic-empty"), color = SignKoreanColors.Muted, fontSize = 13.sp)
                }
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
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = SignKoreanColors.Surface), border = androidx.compose.foundation.BorderStroke(2.dp, SignKoreanColors.Line)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(15.dp)).background(SignKoreanColors.SoftYellow), contentAlignment = Alignment.Center) {
                Text(if (item.isBundled) "✦" else "⬇", color = Color(0xFF966D17), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                text = if (item.isBundled) stringResource(R.string.offline_core_title)
                else item.downloadable?.titles?.get(com.ringlebell.signkorean.domain.LocaleTag.from(locale.substringBefore('-')))
                    ?: item.downloadable?.titles?.get(com.ringlebell.signkorean.domain.LocaleTag.from("en"))
                    ?: stringResource(R.string.offline_pack_title, item.pack.id.value),
                color = SignKoreanColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold,
            )
                Text(stringResource(R.string.offline_pack_details, item.pack.cardIds.size, size), color = SignKoreanColors.Muted, fontSize = 11.sp)
            }
            }
            Text(status, modifier = Modifier.testTag("pack-status-${item.pack.id.value}"), color = SignKoreanColors.Muted, fontSize = 11.sp)
            item.progress?.let { Text("${(it * 100).toInt()}%", modifier = Modifier.testTag("pack-progress-${item.pack.id.value}"), color = SignKoreanColors.TealDark, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            if (item.isBundled) {
                Text(stringResource(R.string.offline_bundled_note), color = SignKoreanColors.Muted, fontSize = 10.sp)
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    when {
                        item.status == OfflinePackStatus.INSTALLED || item.status == OfflinePackStatus.REMOVE_FAILED -> OfflineAction("×", stringResource(R.string.offline_remove), "remove-pack-${item.pack.id.value}") { onRemove(item.pack.id) }
                        item.status == OfflinePackStatus.DOWNLOADING -> OfflineAction("×", stringResource(R.string.offline_cancel_download), "cancel-download-${item.pack.id.value}") { onCancelDownload(item.pack.id) }
                        item.status == OfflinePackStatus.NOT_INSTALLED || item.status == OfflinePackStatus.FAILED -> OfflineAction("↓", stringResource(if (item.status == OfflinePackStatus.FAILED) R.string.offline_retry_download else R.string.offline_download), if (item.status == OfflinePackStatus.FAILED) "retry-download-${item.pack.id.value}" else "download-pack-${item.pack.id.value}", enabled = item.downloadable != null) { onDownload(item.pack.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineAction(glyph: String, label: String, tag: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(SignKoreanColors.SoftTeal).clickable(enabled = enabled, onClickLabel = label, onClick = onClick).testTag(tag), contentAlignment = Alignment.Center) {
        Text(glyph, modifier = Modifier.clearAndSetSemantics {
            this[SemanticsProperties.Text] = listOf(AnnotatedString(label))
        }, color = if (enabled) SignKoreanColors.TealDark else SignKoreanColors.Muted, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}
