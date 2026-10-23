package com.ringlebell.signkorean.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ringlebell.signkorean.R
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
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.home_brand), style = MaterialTheme.typography.labelMedium)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val favoriteCount = (uiState as? HomeUiState.Ready)?.favoriteCount ?: 0
                val favoritesDescription = stringResource(R.string.home_favorites_description, favoriteCount)
                val settingsDescription = stringResource(R.string.home_settings_description)
                OutlinedButton(
                    onClick = onOpenFavorites,
                    modifier = Modifier.semantics {
                        contentDescription = favoritesDescription
                    },
                ) {
                    Text("★  $favoriteCount", color = Color(0xFFF0CF38))
                }
                Button(
                    onClick = onOpenSettings,
                    modifier = Modifier.semantics { contentDescription = settingsDescription },
                ) {
                    Text(settingsDescription)
                }
            }
        }
        Text(stringResource(R.string.home_title), style = MaterialTheme.typography.headlineMedium)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Box {
                CatalogAssetImage(
                    path = "images/phase63-market.png",
                    contentDescription = stringResource(R.string.home_hero_description),
                    modifier = Modifier.fillMaxWidth().height(250.dp).testTag("home-hero-image"),
                )
                Surface(
                    modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                        Text(stringResource(R.string.home_hero_title), style = MaterialTheme.typography.titleLarge)
                        Text(stringResource(R.string.home_hero_subtitle), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        when (uiState) {
            HomeUiState.Loading -> Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(32.dp))
            }
            HomeUiState.Failed -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.home_load_error), color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = onRetry) { Text(stringResource(R.string.home_retry)) }
                Button(onClick = onStartLearning, modifier = Modifier.fillMaxWidth().testTag("home-start-fresh")) {
                    Text(stringResource(R.string.home_start_fresh))
                }
            }
            is HomeUiState.Ready -> {
                Text(
                    text = stringResource(R.string.home_card_count, uiState.cardCount),
                    style = MaterialTheme.typography.titleLarge,
                )
                Button(
                    onClick = onStartLearning,
                    enabled = !uiState.isStarting,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Text(stringResource(if (uiState.isStarting) R.string.home_starting else R.string.home_start))
                }
                if (uiState.canResume) {
                    OutlinedButton(
                        onClick = onContinueLearning,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) { Text(stringResource(R.string.home_continue)) }
                }
                Text(
                    stringResource(R.string.home_offline_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onManageOffline,
                    modifier = Modifier.fillMaxWidth().testTag("home-offline-content"),
                ) { Text(stringResource(R.string.home_offline_content)) }
            }
        }
    }
}
