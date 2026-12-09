package com.ringlebell.signkorean.feature.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.designsystem.component.CatalogAssetImage
import com.ringlebell.signkorean.designsystem.component.FavoriteIconButton
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.designsystem.primaryLanguageCode
import com.ringlebell.signkorean.designsystem.SignKoreanColors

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
            val photoHeight = (LocalConfiguration.current.screenHeightDp.dp * .4f).coerceAtMost(340.dp)
            val meaning = uiState.card.meanings[LocaleTag.from(if (language == "ja") "ja" else "en")]
                ?: uiState.card.meanings[LocaleTag.from("en")] ?: uiState.card.meanings.values.first()
            Column(
                modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.favorite_detail_title), color = SignKoreanColors.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Box(Modifier.align(Alignment.CenterStart).size(48.dp).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                        Text("‹", color = SignKoreanColors.Ink, fontSize = 34.sp, lineHeight = 34.sp)
                    }
                    FavoriteIconButton(
                        isFavorite = uiState.isFavorite,
                        onClick = onToggleFavorite,
                        modifier = Modifier.align(Alignment.CenterEnd).testTag("favorite-detail-star"),
                    )
                }
                CatalogAssetImage(
                    path = uiState.card.image.reference,
                    contentDescription = uiState.card.image.altText,
                    modifier = Modifier.fillMaxWidth().height(photoHeight).clip(RoundedCornerShape(22.dp)).testTag("favorite-detail-image"),
                    focalX = uiState.card.image.focalX,
                    focalY = uiState.card.image.focalY,
                )
                Column(Modifier.fillMaxWidth().padding(horizontal = 2.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.learning_korean_label).uppercase(), color = SignKoreanColors.Muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.3.sp)
                    Text(uiState.card.koreanText, modifier = Modifier.testTag("favorite-detail-korean"), color = SignKoreanColors.Ink, fontSize = 36.sp, lineHeight = 42.sp, fontWeight = FontWeight.Black)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(stringResource(R.string.learning_pronunciation_label).uppercase(), color = SignKoreanColors.Muted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                        Text(uiState.card.romanizedPronunciation, Modifier.clip(CircleShape).background(SignKoreanColors.Lime).padding(horizontal = 11.dp, vertical = 4.dp), color = SignKoreanColors.OnLime, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(stringResource(R.string.learning_meaning_label).uppercase(), color = SignKoreanColors.TealDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.3.sp)
                        Text(meaning.label, modifier = Modifier.testTag("favorite-detail-meaning"), color = SignKoreanColors.Ink, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.3).sp)
                        Text(meaning.context, modifier = Modifier.testTag("favorite-detail-context"), color = SignKoreanColors.Muted, fontSize = 14.sp, lineHeight = 21.sp)
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(56.dp).padding(top = 8.dp).testTag("favorite-detail-play")
                            .clickable(enabled = !uiState.isPlaying, onClick = onPlayPronunciation),
                        shape = RoundedCornerShape(18.dp), color = SignKoreanColors.Surface,
                        border = BorderStroke(2.dp, SignKoreanColors.Line),
                    ) {
                        Row(Modifier.padding(horizontal = 15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(34.dp).clip(CircleShape).background(SignKoreanColors.Teal), contentAlignment = Alignment.Center) { Text("▶", color = Color.White, fontSize = 13.sp) }
                            Text(stringResource(if (uiState.isPlaying) R.string.pronunciation_playing else R.string.pronunciation_play), color = SignKoreanColors.Ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.weight(1f))
                            Text("›", color = SignKoreanColors.Muted, fontSize = 24.sp)
                        }
                    }
                    Text(stringResource(R.string.favorite_detail_source), modifier = Modifier.padding(top = 8.dp), color = SignKoreanColors.Muted, fontSize = 10.sp)
                    Text("${uiState.card.source.creator} · ${uiState.card.source.licenseId}", color = SignKoreanColors.Muted, fontSize = 11.sp)
                    Text(uiState.card.source.sourceUrl, color = SignKoreanColors.TealDark, fontSize = 10.sp)
                }
            }
        }
    }
}
