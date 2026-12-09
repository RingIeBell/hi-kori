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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.designsystem.component.CatalogAssetImage
import com.ringlebell.signkorean.designsystem.component.FavoriteIconButton
import com.ringlebell.signkorean.designsystem.SignKoreanColors
import com.ringlebell.signkorean.designsystem.SignKoreanFonts
import com.ringlebell.signkorean.domain.LearningChoice
import com.ringlebell.signkorean.domain.catalog.CatalogCard
import com.ringlebell.signkorean.designsystem.primaryLanguageCode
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
    Box(modifier.fillMaxSize()) {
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
            onToggleFavorite = onToggleFavorite,
            onPlayPronunciation = onPlayPronunciation,
            onAnswer = { choice ->
                if (shouldShowKnownConfetti(choice, uiState.reduceMotion)) showConfetti = true
                onAnswer(choice)
            },
            modifier,
        )
        is LearningUiState.WordGuide -> WordGuideContent(
            state = uiState,
            onClose = onCloseGuide,
            onContinue = onContinue,
            onToggleFavorite = onToggleFavorite,
            onPlayPronunciation = onPlayPronunciation,
            modifier = modifier,
        )
        is LearningUiState.Complete -> Column(
            modifier = modifier.fillMaxSize().background(
                Brush.radialGradient(listOf(Color(0x66D9F36B), SignKoreanColors.Paper), radius = 720f),
            ).padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val knownSummary = stringResource(R.string.learning_summary_known, uiState.summary.knownCount)
            Spacer(Modifier.height(48.dp))
            Box(Modifier.size(88.dp).clip(RoundedCornerShape(32.dp)).background(SignKoreanColors.Lime), contentAlignment = Alignment.Center) {
                Text("✓", color = SignKoreanColors.OnLime, fontSize = 44.sp, fontWeight = FontWeight.Black)
            }
            Text(stringResource(R.string.learning_complete, uiState.summary.totalCount), modifier = Modifier.padding(top = 8.dp), color = SignKoreanColors.Ink, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, letterSpacing = (-1.8).sp)
            Text(stringResource(R.string.home_hero_subtitle), color = SignKoreanColors.Muted, fontSize = 15.sp, textAlign = TextAlign.Center)
            Surface(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                shape = RoundedCornerShape(22.dp),
                color = SignKoreanColors.SoftYellow,
                border = androidx.compose.foundation.BorderStroke(2.dp, SignKoreanColors.Line),
            ) {
                Column(Modifier.padding(18.dp).clearAndSetSemantics {
                    this[SemanticsProperties.Text] = listOf(
                        AnnotatedString(knownSummary),
                    )
                }) {
                    Text(uiState.summary.knownCount.toString(), color = SignKoreanColors.Ink, fontSize = 42.sp, lineHeight = 44.sp, fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(R.string.learning_summary_known_label), color = SignKoreanColors.Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).testTag("learning-return-home").clickable(onClick = onBack),
                shape = RoundedCornerShape(18.dp), color = SignKoreanColors.Surface,
                border = androidx.compose.foundation.BorderStroke(2.dp, SignKoreanColors.Line),
            ) {
                Box(Modifier.height(56.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.learning_return_home), color = SignKoreanColors.Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
        if (showConfetti) ConfettiBurst(Modifier.fillMaxSize()) { showConfetti = false }
    }
}

@Composable
private fun WordGuideContent(
    state: LearningUiState.WordGuide,
    onClose: () -> Unit,
    onContinue: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayPronunciation: () -> Unit,
    modifier: Modifier,
) {
    val language = LocalConfiguration.current.primaryLanguageCode()
    val meaning = state.card.meanings.entries.firstOrNull { it.key.language == language }?.value
        ?: state.card.meanings.entries.firstOrNull { it.key.language == "en" }?.value
        ?: state.card.meanings.values.first()
    val favoriteDescription = stringResource(
        if (state.isFavorite) R.string.remove_favorite_for_word else R.string.add_favorite_for_word,
        state.card.koreanText,
    )

    Box(modifier.fillMaxSize()) {
      QuestionContent(
          state = LearningUiState.Question(
              sessionId = state.session.id,
              session = state.session,
              card = state.card,
              currentIndex = (state.session.currentIndex - 1).coerceAtLeast(0),
              totalCount = state.session.cardIds.size,
              nextCardId = state.session.cardIds.getOrNull(state.session.currentIndex),
              isFavorite = state.isFavorite,
          ),
          onBack = onClose,
          onToggleFavorite = {},
          onPlayPronunciation = {},
          onAnswer = {},
          modifier = Modifier.fillMaxSize().blur(6.dp).semantics { hideFromAccessibility() },
      )
      Box(Modifier.fillMaxSize().background(Color(0x99090A0E)).clickable(onClick = onClose))
      Column(
        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().wrapContentHeight()
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(com.ringlebell.signkorean.designsystem.SignKoreanColors.Paper)
            .padding(horizontal = 22.dp)
            .padding(top = 10.dp, bottom = 24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
        Box(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 1.dp).size(width = 42.dp, height = 5.dp).background(Color(0xFFD7CCB8), CircleShape))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.learning_word_guide).uppercase(), color = Color(0xFF99978E), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
            Box(Modifier.size(42.dp).clip(CircleShape).clickable(onClick = onClose).testTag("close-word-guide"), contentAlignment = Alignment.Center) {
                Text("×", color = SignKoreanColors.Ink, fontSize = 26.sp)
            }
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                .drawBehind {
                    drawRect(Brush.linearGradient(listOf(Color(0xFF17181C), Color(0xFF2C2F3A))))
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(Color(0x66FF5A3C), Color.Transparent),
                            center = Offset(size.width, 0f),
                            radius = size.width * .72f,
                        ),
                    )
                }
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.learning_korean_label).uppercase(), color = Color.White.copy(alpha = .52f), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
            Text(state.card.koreanText, modifier = Modifier.testTag("guide-korean-word"), color = Color.White, fontSize = 56.sp, lineHeight = 59.sp, fontWeight = FontWeight.Normal, fontFamily = SignKoreanFonts.KoreanDisplay)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.learning_pronunciation_label).uppercase(), color = Color.White.copy(alpha = .55f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(
                    state.card.romanizedPronunciation,
                    modifier = Modifier.clip(CircleShape).background(Color(0xFFD9F36B)).padding(horizontal = 12.dp, vertical = 5.dp).testTag("guide-pronunciation"),
                    color = SignKoreanColors.OnLime,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(stringResource(R.string.learning_meaning_label).uppercase(), color = SignKoreanColors.TealDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.3.sp)
                Text(meaning.label, modifier = Modifier.testTag("guide-meaning"), color = SignKoreanColors.Ink, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.3).sp)
            }
            FavoriteIconButton(
                isFavorite = state.isFavorite,
                onClick = onToggleFavorite,
                accessibilityLabel = favoriteDescription,
                modifier = Modifier.testTag("guide-favorite"),
            )
        }
        Text(meaning.context, modifier = Modifier.testTag("guide-context"), color = SignKoreanColors.Muted, fontSize = 14.sp, lineHeight = 21.sp)
        }
        Surface(
            modifier = Modifier.fillMaxWidth().height(60.dp).testTag("guide-play-pronunciation")
                .clickable(enabled = !state.isPronunciationPlaying, onClick = onPlayPronunciation),
            shape = RoundedCornerShape(18.dp), color = SignKoreanColors.Surface, border = androidx.compose.foundation.BorderStroke(2.dp, SignKoreanColors.Line), shadowElevation = 0.dp,
        ) {
            Row(Modifier.padding(horizontal = 15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(SignKoreanColors.Teal), contentAlignment = Alignment.Center) { Text("▶", color = Color.White, fontSize = 14.sp) }
                Text(stringResource(if (state.isPronunciationPlaying) R.string.pronunciation_playing else R.string.pronunciation_play), modifier = Modifier.weight(1f), color = SignKoreanColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                Text("›", color = SignKoreanColors.Muted, fontSize = 27.sp)
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("guide-next-word").clickable(onClick = onContinue),
            shape = RoundedCornerShape(18.dp), color = SignKoreanColors.Surface, border = androidx.compose.foundation.BorderStroke(2.dp, SignKoreanColors.Line), shadowElevation = 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) { Text(stringResource(R.string.learning_next_word), color = SignKoreanColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold) }
        }
        Spacer(Modifier.height(8.dp))
    }
    }
}

@Composable
private fun QuestionContent(
    state: LearningUiState.Question,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayPronunciation: () -> Unit,
    onAnswer: (LearningChoice) -> Unit,
    modifier: Modifier,
) {
    Box(modifier.fillMaxSize().background(SignKoreanColors.Paper).testTag("learning-question-screen")) {
        Column(Modifier.fillMaxSize().padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(Modifier.size(42.dp).background(SignKoreanColors.Surface, CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                    Text("×", color = SignKoreanColors.Ink, fontSize = 28.sp, fontWeight = FontWeight.Light)
                }
                val progressLabel = stringResource(R.string.learning_progress_description, state.currentIndex + 1, state.totalCount)
                Text(
                    stringResource(R.string.learning_progress, state.currentIndex + 1, state.totalCount),
                    modifier = Modifier.background(SignKoreanColors.Surface, CircleShape).padding(horizontal = 12.dp, vertical = 7.dp)
                        .semantics { contentDescription = progressLabel },
                    color = SignKoreanColors.Ink,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            LinearProgressIndicator(
                progress = { (state.currentIndex + 1).toFloat() / state.totalCount.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 19.dp).height(5.dp),
                color = SignKoreanColors.TealDark,
                trackColor = SignKoreanColors.Line,
            )
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp).padding(top = 6.dp, bottom = 38.dp)) {
                LearningCardStack(
                    currentCard = state.card,
                    nextCardId = state.nextCardId,
                    isFavorite = state.isFavorite,
                    onToggleFavorite = onToggleFavorite,
                    onPlayPronunciation = onPlayPronunciation,
                    onAnswer = onAnswer,
                    reduceMotion = state.reduceMotion,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Row(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, bottom = 17.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("←  ${stringResource(R.string.learning_not_sure)}", modifier = Modifier.testTag("answer-not-sure").clickable { onAnswer(LearningChoice.NOT_SURE) }, color = SignKoreanColors.TealDark, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                Text("${stringResource(R.string.learning_known)}  →", modifier = Modifier.testTag("answer-known").clickable { onAnswer(LearningChoice.KNOWN) }, color = SignKoreanColors.Known, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun LearningCardStack(
    currentCard: CatalogCard,
    nextCardId: com.ringlebell.signkorean.domain.SignCardId?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onPlayPronunciation: () -> Unit,
    onAnswer: (LearningChoice) -> Unit,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val latestOnAnswer by rememberUpdatedState(onAnswer)
    val pronunciationDescription = stringResource(R.string.pronunciation_play)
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
                    .padding(start = 30.dp, end = 1.dp, top = 20.dp, bottom = 8.dp)
                    .border(3.dp, SignKoreanColors.Line, RoundedCornerShape(27.dp))
                    .testTag("stack-back-2"),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = SignKoreanColors.Line),
            ) {}
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 22.dp, end = 8.dp, top = 10.dp, bottom = 20.dp)
                    .border(3.dp, SignKoreanColors.Line, RoundedCornerShape(27.dp))
                    .testTag("stack-back-1"),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = SignKoreanColors.Surface),
            ) {}
        }
        Card(
            modifier = Modifier
                .fillMaxSize()
                .border(4.dp, SignKoreanColors.Line, RoundedCornerShape(30.dp))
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
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = SignKoreanColors.Surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        ) {
            Box(Modifier.fillMaxSize()) {
                CatalogAssetImage(
                    path = currentCard.image.reference,
                    contentDescription = currentCard.image.altText,
                    modifier = Modifier.fillMaxSize().testTag("current-card-image"),
                    focalX = currentCard.image.focalX,
                    focalY = currentCard.image.focalY,
                )
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x30000000), Color.Transparent, Color(0xE6000000)))))
                FavoriteIconButton(
                    isFavorite = isFavorite,
                    onClick = onToggleFavorite,
                    modifier = Modifier.align(Alignment.TopEnd).padding(14.dp).background(SignKoreanColors.Surface, CircleShape).testTag("question-favorite"),
                )
                Box(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(17.dp).size(36.dp)
                        .clip(CircleShape).background(Color(0xFFFF5A45))
                        .semantics { contentDescription = pronunciationDescription }
                        .clickable(onClick = onPlayPronunciation)
                        .testTag("question-play-pronunciation"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("▶", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
                }
                Text(
                    text = currentCard.koreanText,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 76.dp)
                        .testTag("current-word"),
                    textAlign = TextAlign.Start,
                    fontSize = 48.sp,
                    lineHeight = 52.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontFamily = SignKoreanFonts.KoreanDisplay,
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
