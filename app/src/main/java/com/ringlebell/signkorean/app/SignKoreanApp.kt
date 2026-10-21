package com.ringlebell.signkorean.app

import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHostState
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.feature.home.HomeUiState
import com.ringlebell.signkorean.feature.home.HomeViewModel
import com.ringlebell.signkorean.designsystem.component.ResponsiveScreen
import com.ringlebell.signkorean.designsystem.component.SignKoreanScaffold
import com.ringlebell.signkorean.feature.home.HomeScreen
import com.ringlebell.signkorean.feature.learning.LearningScreen
import com.ringlebell.signkorean.feature.learning.LearningUiState
import com.ringlebell.signkorean.feature.learning.LearningViewModel
import com.ringlebell.signkorean.feature.favorites.FavoritesScreen
import com.ringlebell.signkorean.feature.favorites.FavoritesViewModel
import com.ringlebell.signkorean.feature.favorites.FavoriteDetailScreen
import com.ringlebell.signkorean.feature.favorites.FavoriteDetailViewModel
import com.ringlebell.signkorean.feature.settings.SettingsScreen
import com.ringlebell.signkorean.feature.settings.SettingsViewModel

@Composable
fun SignKoreanApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            val viewModel: HomeViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            HomeDestination(
                uiState = uiState,
                onStart = {
                    viewModel.startLearning { id ->
                        navController.navigate("learning/${id.value}") { launchSingleTop = true }
                    }
                },
                onContinue = {
                    viewModel.continueLearning { id ->
                        navController.navigate("learning/${id.value}") { launchSingleTop = true }
                    }
                },
                onFavorites = { navController.navigate("favorites") { launchSingleTop = true } },
                onSettings = { navController.navigate("settings") { launchSingleTop = true } },
                onRetry = viewModel::refresh,
                onScreenResume = viewModel::refresh,
            )
        }
        composable("learning/{sessionId}") {
            val viewModel: LearningViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            LearningDestination(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onAnswer = viewModel::answer,
                onContinue = viewModel::continueFromGuide,
                onToggleFavorite = viewModel::toggleGuideFavorite,
                onPlayPronunciation = viewModel::playGuidePronunciation,
                onCloseGuide = viewModel::closeGuide,
            )
        }
        composable("favorites") {
            val viewModel: FavoritesViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            FavoritesDestination(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onOpen = { id -> navController.navigate("favorite-detail/${id.value}") { launchSingleTop = true } },
                onRemove = viewModel::remove,
                onScreenResume = viewModel::refresh,
            )
        }
        composable("favorite-detail/{cardId}") {
            val viewModel: FavoriteDetailViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            FavoriteDetailDestination(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onToggleFavorite = viewModel::toggleFavorite,
                onPlayPronunciation = viewModel::playPronunciation,
            )
        }
        composable("settings") {
            val viewModel: SettingsViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            SettingsDestination(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onAutoPlayChanged = viewModel::setAutoPlay,
                onSoundEffectsChanged = viewModel::setSoundEffects,
                onReduceMotionChanged = viewModel::setReduceMotion,
            )
        }
    }
}

@Composable
private fun LearningDestination(
    uiState: LearningUiState,
    onBack: () -> Unit,
    onAnswer: (com.ringlebell.signkorean.domain.LearningChoice) -> Unit,
    onContinue: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayPronunciation: () -> Unit,
    onCloseGuide: () -> Unit,
) {
    BackHandler(enabled = uiState is LearningUiState.WordGuide) { onCloseGuide() }
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding)) {
            LearningScreen(
                uiState = uiState,
                onBack = onBack,
                onAnswer = onAnswer,
                onContinue = onContinue,
                onToggleFavorite = onToggleFavorite,
                onPlayPronunciation = onPlayPronunciation,
                onCloseGuide = onCloseGuide,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun HomeDestination(
    uiState: HomeUiState,
    onStart: () -> Unit,
    onContinue: () -> Unit,
    onFavorites: () -> Unit,
    onSettings: () -> Unit,
    onRetry: () -> Unit,
    onScreenResume: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        var hasResumedOnce = false
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (hasResumedOnce) onScreenResume()
                hasResumedOnce = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding)) {
            HomeScreen(
                uiState = uiState,
                onStartLearning = onStart,
                onContinueLearning = onContinue,
                onOpenFavorites = onFavorites,
                onOpenSettings = onSettings,
                onRetry = onRetry,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun FavoritesDestination(
    uiState: com.ringlebell.signkorean.feature.favorites.FavoritesUiState,
    onBack: () -> Unit,
    onOpen: (com.ringlebell.signkorean.domain.SignCardId) -> Unit,
    onRemove: (com.ringlebell.signkorean.domain.SignCardId) -> Unit,
    onScreenResume: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        var hasResumedOnce = false
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (hasResumedOnce) onScreenResume()
                hasResumedOnce = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding)) {
            FavoritesScreen(uiState, onBack, onOpen, onRemove, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun FavoriteDetailDestination(
    uiState: com.ringlebell.signkorean.feature.favorites.FavoriteDetailUiState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayPronunciation: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding)) {
            FavoriteDetailScreen(
                uiState, onBack, onToggleFavorite, onPlayPronunciation, Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SettingsDestination(
    uiState: com.ringlebell.signkorean.feature.settings.SettingsUiState,
    onBack: () -> Unit,
    onAutoPlayChanged: (Boolean) -> Unit,
    onSoundEffectsChanged: (Boolean) -> Unit,
    onReduceMotionChanged: (Boolean) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding)) {
            SettingsScreen(
                uiState, onBack, onAutoPlayChanged, onSoundEffectsChanged, onReduceMotionChanged,
                Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PlaceholderDestination(title: String, onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding)) {
            Text(title)
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.back_home))
            }
        }
    }
}
