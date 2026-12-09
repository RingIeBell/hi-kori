package com.ringlebell.signkorean.feature.favorites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.designsystem.component.CatalogAssetImage
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.designsystem.primaryLanguageCode
import com.ringlebell.signkorean.designsystem.SignKoreanColors
import com.ringlebell.signkorean.designsystem.component.FavoriteIconButton

@Composable
fun FavoritesScreen(
    uiState: FavoritesUiState,
    onBack: () -> Unit,
    onOpen: (SignCardId) -> Unit,
    onRemove: (SignCardId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val backLabel = stringResource(R.string.learning_back)
    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.favorites_title), color = SignKoreanColors.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Box(Modifier.align(Alignment.CenterStart).size(48.dp).clip(CircleShape).clickable(onClick = onBack).testTag("favorites-back"), contentAlignment = Alignment.Center) {
                Text("‹", modifier = Modifier.clearAndSetSemantics {
                    this[SemanticsProperties.Text] = listOf(AnnotatedString(backLabel))
                }, color = SignKoreanColors.Ink, fontSize = 34.sp, lineHeight = 34.sp)
            }
            val count = (uiState as? FavoritesUiState.Ready)?.items?.size ?: 0
            val countDescription = stringResource(R.string.favorites_count, count)
            Text(count.toString(), Modifier.align(Alignment.CenterEnd).width(36.dp).clearAndSetSemantics {
                this[SemanticsProperties.Text] = listOf(AnnotatedString(countDescription))
            }, color = SignKoreanColors.Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        when (uiState) {
            FavoritesUiState.Loading -> Text(stringResource(R.string.favorites_loading), modifier = Modifier.testTag("favorites-loading"))
            FavoritesUiState.Empty -> Column(Modifier.fillMaxWidth().padding(top = 110.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(64.dp).clip(RoundedCornerShape(22.dp)).background(SignKoreanColors.SoftYellow), contentAlignment = Alignment.Center) {
                    Text("★", color = Color(0xFFB5A51C), fontSize = 30.sp)
                }
                Text(stringResource(R.string.favorites_empty_title), color = SignKoreanColors.Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 8.dp))
                Text(stringResource(R.string.favorites_empty_body), color = SignKoreanColors.Muted, fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center)
            }
            FavoritesUiState.Failed -> Text(stringResource(R.string.favorites_error), color = MaterialTheme.colorScheme.error)
            is FavoritesUiState.Ready -> {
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
    val language = androidx.compose.ui.platform.LocalConfiguration.current.primaryLanguageCode()
    val removeLabel = stringResource(R.string.remove_favorite_for_word, item.card.koreanText)
    val meaning = item.card.meanings[LocaleTag.from(if (language == "ja") "ja" else "en")]
        ?: item.card.meanings[LocaleTag.from("en")]
    Card(
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = stringResource(R.string.favorites_open_word, item.card.koreanText), onClick = onOpen).testTag("favorite-${item.card.id.value}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(2.dp, SignKoreanColors.Line),
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp).heightIn(min = 70.dp), verticalAlignment = Alignment.CenterVertically) {
            CatalogAssetImage(
                path = item.card.image.reference,
                contentDescription = item.card.image.altText,
                modifier = Modifier.size(66.dp).clip(RoundedCornerShape(13.dp)),
                focalX = item.card.image.focalX,
                focalY = item.card.image.focalY,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.card.koreanText, color = SignKoreanColors.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                if (meaning != null) Text(meaning.label, color = SignKoreanColors.Muted, fontSize = 12.sp, maxLines = 1)
            }
            FavoriteIconButton(
                isFavorite = true,
                onClick = onRemove,
                accessibilityLabel = removeLabel,
            )
        }
    }
}
