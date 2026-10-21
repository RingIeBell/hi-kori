package com.ringlebell.signkorean.feature.favorites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.ringlebell.signkorean.designsystem.component.CatalogAssetImage
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.SignCardId

@Composable
fun FavoritesScreen(
    uiState: FavoritesUiState,
    onBack: () -> Unit,
    onOpen: (SignCardId) -> Unit,
    onRemove: (SignCardId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.learning_back)) }
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.favorites_title), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
        }
        when (uiState) {
            FavoritesUiState.Loading -> Text(stringResource(R.string.favorites_loading), modifier = Modifier.testTag("favorites-loading"))
            FavoritesUiState.Empty -> Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("☆", style = MaterialTheme.typography.displaySmall)
                Text(stringResource(R.string.favorites_empty_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.favorites_empty_body), style = MaterialTheme.typography.bodyLarge)
            }
            FavoritesUiState.Failed -> Text(stringResource(R.string.favorites_error), color = MaterialTheme.colorScheme.error)
            is FavoritesUiState.Ready -> {
                Text(stringResource(R.string.favorites_count, uiState.items.size), style = MaterialTheme.typography.bodyMedium)
                uiState.items.forEach { item ->
                    FavoriteRow(
                        item = item,
                        onOpen = { onOpen(item.card.id) },
                        onRemove = { onRemove(item.card.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteRow(item: FavoriteListItem, onOpen: () -> Unit, onRemove: () -> Unit) {
    val language = androidx.compose.ui.platform.LocalConfiguration.current.locales.get(0)?.language ?: "en"
    val removeLabel = stringResource(R.string.favorites_remove)
    val meaning = item.card.meanings[LocaleTag.from(if (language == "ja") "ja" else "en")]
        ?: item.card.meanings[LocaleTag.from("en")]
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen).testTag("favorite-${item.card.id.value}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            CatalogAssetImage(
                path = item.card.image.reference.removePrefix("images/"),
                contentDescription = item.card.image.altText,
                modifier = Modifier.size(width = 92.dp, height = 80.dp),
                focalX = item.card.image.focalX,
                focalY = item.card.image.focalY,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.card.koreanText, style = MaterialTheme.typography.titleMedium)
                Text(item.card.romanizedPronunciation, style = MaterialTheme.typography.bodyMedium)
                if (meaning != null) Text(meaning.label, style = MaterialTheme.typography.bodySmall)
            }
            Surface(
                onClick = onRemove,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(48.dp).semantics {
                    contentDescription = "$removeLabel: ${item.card.koreanText}"
                },
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Text("★", color = androidx.compose.ui.graphics.Color(0xFFF0CF38))
                }
            }
        }
    }
}
