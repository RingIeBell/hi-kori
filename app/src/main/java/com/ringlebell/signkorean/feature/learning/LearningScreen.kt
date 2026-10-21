package com.ringlebell.signkorean.feature.learning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.designsystem.component.CatalogAssetImage
import com.ringlebell.signkorean.domain.LearningChoice
import com.ringlebell.signkorean.domain.catalog.CatalogCard
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LearningScreen(
    uiState: LearningUiState,
    onBack: () -> Unit,
    onAnswer: (LearningChoice) -> Unit = {},
    onContinue: () -> Unit = {},
    onToggleFavorite: () -> Unit = {},
    onPlayPronunciation: () -> Unit = {},
    onCloseGuide: () -> Unit = onBack,
    modifier: Modifier = Modifier,
) {
    var showConfetti by remember { mutableStateOf(false) }
    Box(modifier.fillMaxWidth()) {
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
        is LearningUiState.Question -> QuestionContent(
            uiState,
            onBack,
            onAnswer = { choice ->
                if (shouldShowKnownConfetti(choice, uiState.reduceMotion)) showConfetti = true
                onAnswer(choice)
            },
            modifier,
        )
        is LearningUiState.WordGuide -> WordGuideContent(
            state = uiState,
            onHome = onBack,
            onClose = onCloseGuide,
            onContinue = onContinue,
            onToggleFavorite = onToggleFavorite,
            onPlayPronunciation = onPlayPronunciation,
            modifier = modifier,
        )
        is LearningUiState.Complete -> Column(
            modifier = modifier.fillMaxWidth().padding(top = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(stringResource(R.string.learning_complete, uiState.summary.totalCount), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.learning_summary_known, uiState.summary.knownCount))
            Text(stringResource(R.string.learning_summary_not_sure, uiState.summary.notSureCount))
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.learning_back))
            }
        }
    }
        if (showConfetti) ConfettiBurst(Modifier.fillMaxSize()) { showConfetti = false }
    }
}

@Composable
private fun WordGuideContent(
    state: LearningUiState.WordGuide,
    onHome: () -> Unit,
    onClose: () -> Unit,
    onContinue: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayPronunciation: () -> Unit,
    modifier: Modifier,
) {
    val language = LocalConfiguration.current.locales.get(0)?.language ?: "en"
    val meaning = state.card.meanings.entries.firstOrNull { it.key.language == language }?.value
        ?: state.card.meanings.entries.firstOrNull { it.key.language == "en" }?.value
        ?: state.card.meanings.values.first()
    val favoriteDescription = stringResource(
        if (state.isFavorite) R.string.remove_favorite else R.string.add_favorite,
    )

    Column(
        modifier = modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OutlinedButton(onClick = onClose, modifier = Modifier.testTag("close-word-guide")) {
                Text(stringResource(R.string.learning_close_guide))
            }
            Text(stringResource(R.string.learning_word_guide), style = MaterialTheme.typography.titleLarge)
            Surface(
                onClick = onToggleFavorite,
                shape = CircleShape,
                color = Color(0xFFFFF2B2),
                modifier = Modifier
                    .size(52.dp)
                    .semantics {
                        contentDescription = favoriteDescription
                    }
                    .testTag("guide-favorite"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        if (state.isFavorite) "★" else "☆",
                        color = if (state.isFavorite) Color(0xFFFFC928) else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 30.sp,
                    )
                }
            }
        }
        androidx.compose.material3.Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            CatalogAssetImage(
                path = state.card.image.reference.removePrefix("images/"),
                contentDescription = state.card.image.altText,
                modifier = Modifier.fillMaxWidth().aspectRatio(1.2f).testTag("guide-image"),
                focalX = state.card.image.focalX,
                focalY = state.card.image.focalY,
            )
        }
        Text(stringResource(R.string.learning_korean_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            state.card.koreanText,
            modifier = Modifier.testTag("guide-korean-word"),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.learning_pronunciation_label), style = MaterialTheme.typography.labelMedium)
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.secondary) {
                Text(
                    state.card.romanizedPronunciation,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp).testTag("guide-pronunciation"),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        OutlinedButton(
            onClick = onPlayPronunciation,
            modifier = Modifier.fillMaxWidth().testTag("guide-play-pronunciation"),
            enabled = !state.isPronunciationPlaying,
        ) { Text(stringResource(if (state.isPronunciationPlaying) R.string.pronunciation_playing else R.string.pronunciation_play)) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.learning_meaning_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(meaning.label, modifier = Modifier.testTag("guide-meaning"), style = MaterialTheme.typography.headlineSmall)
            Text(meaning.context, modifier = Modifier.testTag("guide-context"), style = MaterialTheme.typography.bodyLarge)
        }
        OutlinedButton(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().testTag("guide-next-word"),
        ) { Text(stringResource(R.string.learning_next_word)) }
        OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth().testTag("guide-home")) {
            Text(stringResource(R.string.back_home))
        }
    }
}

@Composable
private fun QuestionContent(
    state: LearningUiState.Question,
    onBack: () -> Unit,
    onAnswer: (LearningChoice) -> Unit,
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
            onAnswer = onAnswer,
            reduceMotion = state.reduceMotion,
            modifier = Modifier.fillMaxWidth().height(440.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = { onAnswer(LearningChoice.NOT_SURE) },
                modifier = Modifier.weight(1f).testTag("answer-not-sure"),
            ) { Text(stringResource(R.string.learning_not_sure)) }
            androidx.compose.material3.Button(
                onClick = { onAnswer(LearningChoice.KNOWN) },
                modifier = Modifier.weight(1f).testTag("answer-known"),
            ) { Text(stringResource(R.string.learning_known)) }
        }
    }
}

@Composable
private fun LearningCardStack(
    currentCard: CatalogCard,
    nextCardId: com.ringlebell.signkorean.domain.SignCardId?,
    onAnswer: (LearningChoice) -> Unit,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val latestOnAnswer by rememberUpdatedState(onAnswer)
    val offsetX = remember(currentCard.id) { Animatable(0f) }
    var dragOffsetX by remember(currentCard.id) { mutableFloatStateOf(0f) }
    var isDragging by remember(currentCard.id) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val thresholdPx = with(LocalDensity.current) { 120.dp.toPx() }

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
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val currentOffset = if (isDragging) dragOffsetX else offsetX.value
                    translationX = currentOffset
                    rotationZ = (currentOffset / size.width.coerceAtLeast(1f)) * 8f
                }
                .pointerInput(currentCard.id, thresholdPx) {
                    var dragX = 0f
                    var dragY = 0f
                    detectDragGestures(
                        onDragStart = { dragX = 0f; dragY = 0f; isDragging = true },
                        onDragEnd = {
                            val choice = resolveLearningSwipe(dragX, dragY, thresholdPx)
                            val releasedX = dragX
                            isDragging = false
                            if (choice == null) {
                                scope.launch {
                                    offsetX.snapTo(releasedX)
                                    if (reduceMotion) offsetX.snapTo(0f) else offsetX.animateTo(0f, tween(180))
                                }
                            } else {
                                val direction = if (choice == LearningChoice.NOT_SURE) -1f else 1f
                                scope.launch {
                                    if (reduceMotion) {
                                        offsetX.snapTo(0f)
                                    } else {
                                        offsetX.snapTo(releasedX)
                                        offsetX.animateTo(direction * size.width * 1.3f, tween(170))
                                    }
                                    latestOnAnswer(choice)
                                    offsetX.snapTo(0f)
                                }
                            }
                        },
                        onDragCancel = {
                            val releasedX = dragX
                            isDragging = false
                            scope.launch {
                                offsetX.snapTo(releasedX)
                                if (reduceMotion) offsetX.snapTo(0f) else offsetX.animateTo(0f, tween(140))
                            }
                        },
                        onDrag = { change, delta ->
                            change.consume()
                            dragX += delta.x
                            dragY += delta.y
                            dragOffsetX = dragX
                        },
                    )
                }
                .testTag("current-card-${currentCard.id.value}"),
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
        val currentOffset = if (isDragging) dragOffsetX else offsetX.value
        if (currentOffset < 0f) {
            Text(
                stringResource(R.string.learning_not_sure),
                modifier = Modifier.align(Alignment.CenterStart).padding(20.dp)
                    .alpha((-currentOffset / thresholdPx).coerceIn(0f, 1f))
                    .testTag("swipe-not-sure-cue"),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        } else if (currentOffset > 0f) {
            Text(
                stringResource(R.string.learning_known),
                modifier = Modifier.align(Alignment.CenterEnd).padding(20.dp)
                    .alpha((currentOffset / thresholdPx).coerceIn(0f, 1f))
                    .testTag("swipe-known-cue"),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ConfettiBurst(modifier: Modifier = Modifier, onFinished: () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(850))
        onFinished()
    }
    Canvas(modifier.testTag("answer-confetti")) {
        val center = Offset(size.width / 2f, size.height * 0.46f)
        val colors = listOf(Color(0xFFE96549), Color(0xFFFFCF40), Color(0xFF9CCD50), Color(0xFF679CEB))
        repeat(24) { index ->
            val angle = index * (2.0 * PI / 24.0)
            val distance = progress.value * size.minDimension * (0.18f + (index % 4) * 0.035f)
            val x = center.x + cos(angle).toFloat() * distance
            val y = center.y + sin(angle).toFloat() * distance + progress.value * progress.value * 70f
            drawCircle(
                color = colors[index % colors.size].copy(alpha = (1f - progress.value).coerceIn(0f, 1f)),
                radius = 4f + (index % 3) * 1.5f,
                center = Offset(x, y),
            )
        }
    }
}
