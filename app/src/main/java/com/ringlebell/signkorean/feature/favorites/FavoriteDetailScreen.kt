package com.ringlebell.signkorean.feature.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.ringlebell.signkorean.designsystem.component.CatalogAssetImage
import com.ringlebell.signkorean.designsystem.component.FavoriteIconButton
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.designsystem.primaryLanguageCode

@Composable
fun FavoriteDetailScreen(
    uiState: FavoriteDetailUiState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayPronunciation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        FavoriteDetailUiState.Loading -> androidx.compose.foundation.layout.Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            androidx.compose.material3.CircularProgressIndicator(Modifier.size(36.dp))
        }
        FavoriteDetailUiState.Failed -> Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.favorite_detail_error), color = MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.learning_back)) }
        }
        is FavoriteDetailUiState.Ready -> {
            val language = LocalConfiguration.current.primaryLanguageCode()
            val meaning = uiState.card.meanings[LocaleTag.from(if (language == "ja") "ja" else "en")]
                ?: uiState.card.meanings[LocaleTag.from("en")] ?: uiState.card.meanings.values.first()
            Column(
                modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = onBack) { Text(stringResource(R.string.learning_back)) }
                    Spacer(Modifier.weight(1f))
                    Text(stringResource(R.string.favorite_detail_title), style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.weight(1f))
                    FavoriteIconButton(
                        isFavorite = uiState.isFavorite,
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("favorite-detail-star"),
                    )
                }
                CatalogAssetImage(
                    path = uiState.card.image.reference,
                    contentDescription = uiState.card.image.altText,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.2f).testTag("favorite-detail-image"),
                    focalX = uiState.card.image.focalX,
                    focalY = uiState.card.image.focalY,
                )
                Text(stringResource(R.string.learning_korean_label), style = MaterialTheme.typography.labelMedium)
                Text(uiState.card.koreanText, modifier = Modifier.testTag("favorite-detail-korean"), style = MaterialTheme.typography.headlineLarge)
                Text(stringResource(R.string.learning_pronunciation_label), style = MaterialTheme.typography.labelMedium)
                Text(uiState.card.romanizedPronunciation, style = MaterialTheme.typography.titleLarge)
                OutlinedButton(
                    onClick = onPlayPronunciation,
                    enabled = !uiState.isPlaying,
                    modifier = Modifier.fillMaxWidth().testTag("favorite-detail-play"),
                ) { Text(stringResource(if (uiState.isPlaying) R.string.pronunciation_playing else R.string.pronunciation_play)) }
                Text(stringResource(R.string.learning_meaning_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(meaning.label, modifier = Modifier.testTag("favorite-detail-meaning"), style = MaterialTheme.typography.headlineSmall)
                Text(meaning.context, modifier = Modifier.testTag("favorite-detail-context"), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.favorite_detail_source), style = MaterialTheme.typography.titleMedium)
                Text("${uiState.card.source.creator} · ${uiState.card.source.licenseId}", style = MaterialTheme.typography.bodyMedium)
                Text(uiState.card.source.sourceUrl, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
