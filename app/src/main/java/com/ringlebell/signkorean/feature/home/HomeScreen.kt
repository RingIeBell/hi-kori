package com.ringlebell.signkorean.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.designsystem.SignKoreanColors
import com.ringlebell.signkorean.designsystem.component.CatalogAssetImage

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onStartLearning: () -> Unit,
    onContinueLearning: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenSettings: () -> Unit,
    onManageOffline: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ready = uiState as? HomeUiState.Ready
    Column(
        modifier = modifier.fillMaxWidth().background(
            Brush.radialGradient(listOf(Color(0x40FFC83D), SignKoreanColors.Paper), radius = 800f),
        ).padding(top = 8.dp, bottom = 20.dp),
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
                    Text("가", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                }
                Text(stringResource(R.string.home_brand), color = SignKoreanColors.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                val favoriteCount = ready?.favoriteCount ?: 0
                val favoritesDescription = stringResource(R.string.home_favorites_description, favoriteCount)
                val settingsDescription = stringResource(R.string.home_settings_description)
                HomeRoundAction("★", favoritesDescription, onOpenFavorites, favoriteCount.takeIf { it > 0 }?.toString())
                HomeRoundAction("⚙", settingsDescription, onOpenSettings)
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 23.dp, start = 1.dp, end = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("YOUR KOREAN FIELD GUIDE", color = SignKoreanColors.TealDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
            Text("01 / ${((ready?.cardCount ?: 0).toString().padStart(2, '0'))}", color = SignKoreanColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        val homeTitleLines = stringResource(R.string.home_title).split('\n', limit = 2)
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = SignKoreanColors.Teal)) { append(homeTitleLines.first()) }
                if (homeTitleLines.size > 1) append("\n${homeTitleLines[1]}")
            },
            modifier = Modifier.padding(top = 12.dp),
            color = SignKoreanColors.Ink,
            fontSize = 42.sp,
            lineHeight = 44.sp,
            letterSpacing = (-2.7).sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(stringResource(R.string.home_hero_subtitle), modifier = Modifier.padding(top = 8.dp), color = SignKoreanColors.Muted, fontSize = 14.sp)

        Box(
            modifier = Modifier.fillMaxWidth().height(228.dp).padding(top = 22.dp, bottom = 17.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(SignKoreanColors.Teal, Color(0xFFFFA13D), Color(0xFFFFC83D))))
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
                Text("FULL ROUND", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                Text("${ready?.cardCount ?: "…"} SIGNS", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            }
            Row(Modifier.fillMaxWidth().align(Alignment.BottomStart).padding(17.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.home_start), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.7).sp)
                    Text(stringResource(R.string.home_card_count, ready?.cardCount ?: 0), color = Color.White.copy(alpha = .84f), fontSize = 11.sp)
                }
                Surface(shape = CircleShape, color = SignKoreanColors.Lime, modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("→", color = SignKoreanColors.Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                }
            }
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
                        color = Color.Transparent,
                    ) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                            Surface(shape = RoundedCornerShape(11.dp), color = Color(0xFFFCE4DC), modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) { Text("↗", color = SignKoreanColors.TealDark, fontSize = 18.sp) }
                            }
                            Text(stringResource(R.string.home_continue), Modifier.weight(1f), color = SignKoreanColors.Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("›", color = SignKoreanColors.Muted, fontSize = 24.sp)
                        }
                    }
                }
                Text(stringResource(R.string.home_offline_note), modifier = Modifier.fillMaxWidth().padding(top = 4.dp), color = SignKoreanColors.Muted, fontSize = 11.sp, textAlign = TextAlign.Center)
                Text(stringResource(R.string.home_offline_content), modifier = Modifier.fillMaxWidth().testTag("home-offline-content").clickable(onClick = onManageOffline).padding(12.dp), color = SignKoreanColors.TealDark, fontSize = 12.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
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
            Text(badge, Modifier.padding(horizontal = 4.dp, vertical = 1.dp), color = SignKoreanColors.Ink, fontSize = 9.sp, fontWeight = FontWeight.Black)
        }
    }
}
