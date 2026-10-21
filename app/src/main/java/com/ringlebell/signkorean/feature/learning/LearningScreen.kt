package com.ringlebell.signkorean.feature.learning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.designsystem.component.CatalogAssetImage
import com.ringlebell.signkorean.domain.catalog.CatalogCard

@Composable
fun LearningScreen(
    uiState: LearningUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        LearningUiState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            androidx.compose.material3.CircularProgressIndicator(Modifier.size(36.dp))
        }
        LearningUiState.Failed -> Column(
            modifier = modifier.fillMaxWidth().padding(top = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(stringResource(R.string.learning_load_error), color = MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.learning_back)) }
        }
        is LearningUiState.Question -> QuestionContent(uiState, onBack, modifier)
    }
}

@Composable
private fun QuestionContent(
    state: LearningUiState.Question,
    onBack: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.learning_back)) }
            Text(
                stringResource(R.string.learning_progress, state.currentIndex + 1, state.totalCount),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics {
                    contentDescription = "${state.currentIndex + 1} of ${state.totalCount}"
                },
            )
        }
        LinearProgressIndicator(
            progress = { (state.currentIndex + 1).toFloat() / state.totalCount.coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth().height(6.dp),
        )
        LearningCardStack(
            currentCard = state.card,
            nextCardId = state.nextCardId,
            modifier = Modifier.fillMaxWidth().height(440.dp),
        )
    }
}

@Composable
private fun LearningCardStack(
    currentCard: CatalogCard,
    nextCardId: com.ringlebell.signkorean.domain.SignCardId?,
    modifier: Modifier = Modifier,
) {
    Box(modifier.testTag("card-stack"), contentAlignment = Alignment.TopCenter) {
        if (nextCardId != null) {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 14.dp)
                    .graphicsLayer(scaleX = 0.94f, scaleY = 0.96f)
                    .testTag("stack-back-2"),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {}
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 7.dp)
                    .graphicsLayer(scaleX = 0.97f, scaleY = 0.98f)
                    .testTag("stack-back-1"),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {}
        }
        Card(
            modifier = Modifier.fillMaxSize().testTag("current-card-${currentCard.id.value}"),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        ) {
            Column(Modifier.fillMaxSize()) {
                CatalogAssetImage(
                    path = currentCard.image.reference.removePrefix("images/"),
                    contentDescription = currentCard.image.altText,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.2f).testTag("current-card-image"),
                    focalX = currentCard.image.focalX,
                    focalY = currentCard.image.focalY,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = currentCard.koreanText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .testTag("current-word"),
                    textAlign = TextAlign.Center,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
