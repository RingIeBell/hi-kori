package com.ringlebell.signkorean.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.designsystem.SignKoreanColors
import com.ringlebell.signkorean.designsystem.SignKoreanFonts
import com.ringlebell.signkorean.designsystem.component.CatalogAssetImage
import com.ringlebell.signkorean.domain.LearningRegion

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onStartLearning: () -> Unit,
    onContinueLearning: () -> Unit,
    onOpenFavorites: () -> Unit,
    onCaptureCollection: () -> Unit = {},
    onOpenCollection: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onManageOffline: () -> Unit,
    onRetry: () -> Unit,
    onStartRegion: (LearningRegion) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val ready = uiState as? HomeUiState.Ready
    val heroShadowColor = SignKoreanColors.Ink
    val titleAccentColor = SignKoreanColors.Teal
    Column(
        modifier = modifier.fillMaxWidth().background(
            Brush.radialGradient(listOf(Color(0x40FFC83D), SignKoreanColors.Paper), radius = 800f),
        ).padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(
                    Modifier.size(34.dp).clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp, bottomStart = 4.dp))
                        .background(SignKoreanColors.Teal),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("가", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Normal, fontFamily = SignKoreanFonts.KoreanDisplay)
                }
                Text(stringResource(R.string.home_brand), color = SignKoreanColors.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                val favoriteCount = ready?.favoriteCount ?: 0
                val favoritesDescription = stringResource(R.string.home_favorites_description, favoriteCount)
                val settingsDescription = stringResource(R.string.home_settings_description)
                HomeRoundAction("★", favoritesDescription, onOpenFavorites, favoriteCount.toString())
                HomeRoundAction("⚙", settingsDescription, onOpenSettings)
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 23.dp, start = 1.dp, end = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.home_eyebrow), color = SignKoreanColors.TealDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
            Text("01 / ${((ready?.cardCount ?: 0).toString().padStart(2, '0'))}", color = SignKoreanColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        val homeTitleLines = stringResource(R.string.home_title).split('\n', limit = 2)
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = titleAccentColor)) { append(homeTitleLines.first()) }
                if (homeTitleLines.size > 1) append("\n${homeTitleLines[1]}")
            },
            modifier = Modifier.padding(top = 12.dp).testTag("home-title"),
            color = SignKoreanColors.Ink,
            fontSize = 42.sp,
            lineHeight = 42.sp,
            letterSpacing = (-2.94).sp,
            fontWeight = FontWeight.ExtraBold,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
        )
        Text(stringResource(R.string.home_hero_subtitle), modifier = Modifier.padding(top = 8.dp), color = SignKoreanColors.Muted, fontSize = 14.sp)

        Box(
            modifier = Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 17.dp).height(228.dp)
                .drawBehind {
                    drawRoundRect(
                        color = heroShadowColor,
                        topLeft = androidx.compose.ui.geometry.Offset(0f, 6.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(size.width, size.height),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(30.dp.toPx()),
                    )
                }
                .clip(RoundedCornerShape(30.dp))
                .background(Brush.linearGradient(listOf(SignKoreanColors.Teal, Color(0xFFFFA13D), Color(0xFFFFC83D))))
                .border(BorderStroke(2.5.dp, SignKoreanColors.Ink), RoundedCornerShape(30.dp))
                .clickable(enabled = ready != null && ready?.isStarting != true, role = Role.Button, onClickLabel = stringResource(R.string.home_start), onClick = onStartLearning)
                .testTag("home-start"),
        ) {
            CatalogAssetImage(
                path = "images/phase63-market.png",
                contentDescription = stringResource(R.string.home_hero_description),
                modifier = Modifier.fillMaxWidth().height(228.dp).testTag("home-hero-image"),
            )
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color(0x50000000), Color.Transparent, Color(0xD9000000)))))
            Row(Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(horizontal = 16.dp, vertical = 15.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.home_hero_mode), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                Text(ready?.cardCount?.let { stringResource(R.string.home_hero_card_count, it) } ?: "…", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            }
            Row(Modifier.fillMaxWidth().align(Alignment.BottomStart).padding(17.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.home_start), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.7).sp)
                    Text(stringResource(R.string.home_hero_caption), color = Color.White.copy(alpha = .84f), fontSize = 11.sp)
                }
                Surface(shape = CircleShape, color = SignKoreanColors.Lime, modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("→", color = SignKoreanColors.OnLime, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HomeCaptureAction(Modifier.weight(1f), onCaptureCollection)
            HomeCollectionAction(Modifier.weight(1f), ready?.collectedSignCount ?: 0, onOpenCollection)
        }

        when (uiState) {
            HomeUiState.Loading -> Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(32.dp)) }
            HomeUiState.Failed -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.home_load_error), color = MaterialTheme.colorScheme.error)
                Text(stringResource(R.string.home_retry), Modifier.clip(CircleShape).clickable(onClick = onRetry).padding(10.dp))
                Text(stringResource(R.string.home_start_fresh), Modifier.testTag("home-start-fresh").clip(CircleShape).clickable(onClick = onStartLearning).padding(10.dp))
            }
            is HomeUiState.Ready -> {
                if (uiState.canResume) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onContinueLearning).padding(bottom = 12.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = SignKoreanColors.Surface,
                        border = BorderStroke(2.dp, SignKoreanColors.Line),
                        shadowElevation = 2.dp,
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                            Surface(shape = RoundedCornerShape(11.dp), color = SignKoreanColors.SoftTeal, modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) { Text("↗", color = SignKoreanColors.TealDark, fontSize = 18.sp) }
                            }
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.home_continue), color = SignKoreanColors.Ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                Text(stringResource(R.string.home_resume_progress, uiState.resumePosition.coerceAtMost(uiState.resumeTotal), uiState.resumeTotal), color = SignKoreanColors.Muted, fontSize = 11.sp)
                            }
                            Text("›", color = SignKoreanColors.Muted, fontSize = 24.sp)
                        }
                    }
                }
                Text(stringResource(R.string.home_offline_note), modifier = Modifier.fillMaxWidth().padding(top = 4.dp), color = SignKoreanColors.Muted, fontSize = 10.sp, textAlign = TextAlign.Center)
                Text(stringResource(R.string.home_footnote), modifier = Modifier.fillMaxWidth().padding(top = 4.dp), color = SignKoreanColors.Muted, fontSize = 11.sp, textAlign = TextAlign.Center)
                Text(stringResource(R.string.home_regions_title), modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp), color = SignKoreanColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LearningRegion.values().toList().chunked(2).forEach { rowRegions ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowRegions.forEach { region ->
                                RegionLearningCard(
                                    region = region,
                                    cardCount = uiState.regionCardCounts[region],
                                    modifier = Modifier.weight(1f),
                                    onClick = { onStartRegion(region) },
                                )
                            }
                            if (rowRegions.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeCollectionAction(modifier: Modifier, savedCount: Int, onClick: () -> Unit) {
    val label = stringResource(R.string.home_collection_open)
    Surface(
        modifier = modifier.height(58.dp).testTag("home-collection")
            .semantics { contentDescription = label }
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick),
        shape = RoundedCornerShape(29.dp),
        color = SignKoreanColors.Surface,
        border = BorderStroke(1.dp, SignKoreanColors.Line),
    ) {
        Row(Modifier.padding(start = 8.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(SignKoreanColors.SoftYellow), contentAlignment = Alignment.Center) {
                CollectionGridMark()
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(stringResource(R.string.home_collection_action), color = SignKoreanColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(R.string.home_collection_saved, savedCount), color = SignKoreanColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
            Text("›", color = SignKoreanColors.Muted, fontSize = 25.sp, fontWeight = FontWeight.Normal)
        }
    }
}

@Composable
private fun HomeCaptureAction(modifier: Modifier, onClick: () -> Unit) {
    val label = stringResource(R.string.home_capture_open)
    Surface(
        modifier = modifier.height(58.dp).testTag("home-capture")
            .semantics { contentDescription = label }
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick),
        shape = RoundedCornerShape(29.dp),
        color = Color(0xFF17181C),
    ) {
        Row(Modifier.padding(start = 8.dp, end = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(SignKoreanColors.Lime), contentAlignment = Alignment.Center) {
                CaptureMark()
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(stringResource(R.string.home_capture_action), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                Text(stringResource(R.string.home_capture_subtitle), color = Color.White.copy(alpha = .72f), fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun CaptureMark() {
    Box(Modifier.size(24.dp)) {
        Box(
            Modifier.align(Alignment.BottomCenter).size(22.dp, 15.dp)
                .border(2.dp, SignKoreanColors.OnLime, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(SignKoreanColors.OnLime))
        }
        Box(
            Modifier.align(Alignment.TopStart).padding(start = 5.dp).size(8.dp, 5.dp)
                .background(SignKoreanColors.OnLime, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)),
        )
    }
}

@Composable
private fun CollectionGridMark() {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(2) {
                    Box(Modifier.size(7.dp).clip(RoundedCornerShape(2.dp)).background(SignKoreanColors.Ink))
                }
            }
        }
    }
}

@Composable
private fun RegionLearningCard(
    region: LearningRegion,
    cardCount: Int?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val title = stringResource(
        when (region) {
            LearningRegion.SEOUL -> R.string.home_region_seoul
            LearningRegion.BUSAN -> R.string.home_region_busan
            LearningRegion.JEJU -> R.string.home_region_jeju
            LearningRegion.JEONJU -> R.string.home_region_jeonju
            LearningRegion.DAEJEON -> R.string.home_region_daejeon
        },
    )
    val imagePath = when (region) {
        LearningRegion.SEOUL -> "images/region-seoul-scenery.png"
        LearningRegion.BUSAN -> "images/phase67-busan-gwangalli.jpg"
        LearningRegion.JEJU -> "images/region-jeju-scenery.png"
        LearningRegion.JEONJU -> "images/phase67-jeonju-hanok-village.jpg"
        LearningRegion.DAEJEON -> "images/phase67-daejeon-sungsimdang.jpg"
    }
    Surface(
        modifier = modifier.height(96.dp).testTag("home-region-${region.catalogId}")
            .clickable(role = Role.Button, onClickLabel = title, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = SignKoreanColors.Ink,
        border = BorderStroke(2.dp, SignKoreanColors.Line),
        shadowElevation = 2.dp,
    ) {
        Box(Modifier.fillMaxSize()) {
            CatalogAssetImage(
                path = imagePath,
                contentDescription = title,
                modifier = Modifier.matchParentSize().testTag("home-region-image-${region.catalogId}"),
            )
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(listOf(Color(0x40000000), Color(0xC9000000))),
                ),
            )
            Column(
                Modifier.align(Alignment.BottomStart).padding(horizontal = 13.dp, vertical = 12.dp),
            ) {
                Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                if (cardCount != null) {
                    Text(
                        stringResource(R.string.home_region_count, cardCount),
                        color = Color.White.copy(alpha = .88f),
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeRoundAction(glyph: String, label: String, onClick: () -> Unit, badge: String? = null) {
    Box(Modifier.size(44.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(44.dp).semantics { contentDescription = label }
                .clickable(role = Role.Button, onClickLabel = label, onClick = onClick),
            shape = CircleShape,
            color = SignKoreanColors.Surface,
            border = androidx.compose.foundation.BorderStroke(2.dp, SignKoreanColors.Line),
            shadowElevation = 3.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(glyph, color = if (glyph == "★") Color(0xFFFFC83D) else SignKoreanColors.Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (badge != null) Surface(Modifier.align(Alignment.TopEnd), shape = CircleShape, color = SignKoreanColors.Lime) {
            Text(badge, Modifier.padding(horizontal = 4.dp, vertical = 1.dp), color = SignKoreanColors.OnLime, fontSize = 9.sp, fontWeight = FontWeight.Black)
        }
    }
}
