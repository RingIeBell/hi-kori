package com.ringlebell.signkorean.app

import android.app.Activity
import android.content.ContextWrapper
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID
import android.graphics.Color as AndroidColor
import androidx.core.graphics.toColorInt
import androidx.core.view.WindowCompat
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHostState
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import android.view.ContextThemeWrapper
import java.util.Locale
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.domain.ThemeMode
import com.ringlebell.signkorean.domain.LearningRegion
import com.ringlebell.signkorean.designsystem.SignKoreanTheme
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
import com.ringlebell.signkorean.feature.onboarding.OnboardingScreen
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.feature.offline.OfflineContentScreen
import com.ringlebell.signkorean.feature.offline.OfflineContentViewModel
import com.ringlebell.signkorean.feature.issue.IssueReportViewModel
import com.ringlebell.signkorean.feature.issue.IssueReportScreen
import com.ringlebell.signkorean.feature.collection.CollectionScreen
import com.ringlebell.signkorean.feature.collection.CollectionViewModel

@Composable
fun SignKoreanApp() {
    val appViewModel: AppViewModel = hiltViewModel()
    val appState by appViewModel.uiState.collectAsState()
    when (val state = appState) {
        AppUiState.Loading -> androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            androidx.compose.material3.CircularProgressIndicator()
        }
        AppUiState.Failed -> Text(stringResource(R.string.settings_error))
        is AppUiState.Ready -> {
            val baseContext = LocalContext.current
            val baseConfiguration = LocalConfiguration.current
            val configuration = remember(baseConfiguration, state.settings.language) {
                Configuration(baseConfiguration).apply {
                    setLocale(Locale.forLanguageTag(state.settings.language.value))
                }
            }
            val localizedContext = remember(baseContext, configuration) {
                ContextThemeWrapper(baseContext, baseContext.theme).apply {
                    applyOverrideConfiguration(configuration)
                }
            }
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val darkTheme = state.settings.themeMode == ThemeMode.DARK
            AppSystemBars(backStackEntry?.destination?.route, darkTheme)
            SignKoreanTheme(darkTheme = darkTheme) {
              CompositionLocalProvider(
                  LocalConfiguration provides configuration,
                  LocalContext provides localizedContext,
              ) {
            NavHost(
                navController = navController,
                startDestination = "app-start",
            ) {
        composable("app-start") {
            val destination = if (state.settings.hasCompletedOnboarding) "home" else "onboarding"
            androidx.compose.runtime.LaunchedEffect(destination) {
                navController.navigate(destination) {
                    popUpTo("app-start") { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
        composable("onboarding") {
            var selectedLanguageValue by rememberSaveable(state.settings.language.value) {
                mutableStateOf(state.settings.language.value)
            }
            OnboardingScreen(
                selectedLanguage = LocaleTag.from(selectedLanguageValue),
                onLanguageSelected = { selectedLanguageValue = it.value },
                onContinue = {
                    appViewModel.completeOnboarding(LocaleTag.from(selectedLanguageValue)) {
                        navController.navigate("home") {
                            popUpTo("onboarding") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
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
                onStartRegion = { region ->
                    viewModel.startLearning(region) { id ->
                        navController.navigate("learning/${id.value}") { launchSingleTop = true }
                    }
                },
                onContinue = {
                    viewModel.continueLearning { id ->
                        navController.navigate("learning/${id.value}") { launchSingleTop = true }
                    }
                },
                onFavorites = { navController.navigate("favorites") { launchSingleTop = true } },
                onPhotoReady = { photoUri ->
                    navController.navigate("capture-review/${Uri.encode(photoUri)}") { launchSingleTop = true }
                },
                onCollection = { navController.navigate("collection") { launchSingleTop = true } },
                onSettings = { navController.navigate("settings") { launchSingleTop = true } },
                onOfflineContent = { navController.navigate("offline") { launchSingleTop = true } },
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
        composable("collection") {
            val viewModel: CollectionViewModel = hiltViewModel()
            val items by viewModel.items.collectAsState()
            val gridColumns by viewModel.gridColumns.collectAsState()
            CollectionDestination(items, gridColumns, viewModel::setGridColumns, viewModel::updateNote, viewModel::remove, onBack = { navController.popBackStack() })
        }
        composable("capture-review/{photoUri}") { entry ->
            val viewModel: CollectionViewModel = hiltViewModel()
            val photoUri = entry.arguments?.getString("photoUri")?.let(Uri::decode)
            if (photoUri != null) CaptureReviewDestination(
                initialPhotoUri = photoUri,
                onSave = { path ->
                    viewModel.savePhoto(path) {
                        navController.navigate("collection") {
                            popUpTo("capture-review/{photoUri}") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onBack = { navController.popBackStack() },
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
                onLanguageChanged = viewModel::setLanguage,
                onThemeModeChanged = viewModel::setThemeMode,
                onReportProblem = { navController.navigate("report") { launchSingleTop = true } },
                onManageOfflineContent = { navController.navigate("offline") { launchSingleTop = true } },
            )
        }
        composable("report") {
            val viewModel: IssueReportViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            IssueReportDestination(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onSelectCategory = viewModel::selectCategory,
                onDetailsChanged = viewModel::setDetails,
                onSubmit = { viewModel.submit() },
            )
        }
        composable("offline") {
            val viewModel: OfflineContentViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            OfflineContentDestination(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onRemove = viewModel::remove,
                onDownload = viewModel::download,
                onCancelDownload = viewModel::cancelDownload,
                onRetry = viewModel::refresh,
            )
        }
    }
            }
        }
    }
    }
}

@Composable
private fun AppSystemBars(route: String?, darkTheme: Boolean) {
    val view = LocalView.current
    val isLearning = route?.startsWith("learning/") == true
    SideEffect {
        var context = view.context
        while (context is ContextWrapper && context !is Activity) context = context.baseContext
        val window = (context as? Activity)?.window ?: return@SideEffect
        val barColor = if (isLearning) AndroidColor.rgb(11, 12, 16) else if (darkTheme) "#15161A".toColorInt() else "#F7F2E8".toColorInt()
        WindowCompat.setDecorFitsSystemWindows(window, !isLearning)
        window.statusBarColor = if (isLearning) AndroidColor.TRANSPARENT else barColor
        window.navigationBarColor = if (isLearning) AndroidColor.TRANSPARENT else barColor
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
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
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
            LearningScreen(
                uiState = uiState,
                onBack = onBack,
                onAnswer = onAnswer,
                onContinue = onContinue,
                onToggleFavorite = onToggleFavorite,
                onPlayPronunciation = onPlayPronunciation,
                onCloseGuide = onCloseGuide,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun HomeDestination(
    uiState: HomeUiState,
    onStart: () -> Unit,
    onStartRegion: (LearningRegion) -> Unit,
    onContinue: () -> Unit,
    onFavorites: () -> Unit,
    onPhotoReady: (String) -> Unit,
    onCollection: () -> Unit,
    onSettings: () -> Unit,
    onOfflineContent: () -> Unit,
    onRetry: () -> Unit,
    onScreenResume: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    var pendingUri by rememberSaveable { mutableStateOf<String?>(null) }
    var editingUri by rememberSaveable { mutableStateOf<String?>(null) }
    var editedOutputUri by rememberSaveable { mutableStateOf<String?>(null) }
    var editedOutputPath by rememberSaveable { mutableStateOf<String?>(null) }
    val editLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        val output = editedOutputUri
        val readyPhoto = output?.takeIf { File(editedOutputPath.orEmpty()).length() > 0 } ?: editingUri
        editingUri = null
        editedOutputUri = null
        editedOutputPath = null
        readyPhoto?.let(onPhotoReady)
    }
    fun editPhoto(uri: Uri) {
        val outputFile = File(context.filesDir, "collection/edits").apply { mkdirs() }.resolve("edited-${UUID.randomUUID()}.jpg")
        val outputUri = FileProvider.getUriForFile(context, "${context.packageName}.files", outputFile)
        val intent = Intent("com.android.camera.action.CROP").setDataAndType(uri, "image/*")
            .putExtra("crop", "true")
            .putExtra(MediaStore.EXTRA_OUTPUT, outputUri)
            .putExtra("return-data", false)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        intent.clipData = ClipData.newRawUri("edited-sign", outputUri)
        if (intent.resolveActivity(context.packageManager) != null) {
            editingUri = uri.toString()
            editedOutputUri = outputUri.toString()
            editedOutputPath = outputFile.absolutePath
            runCatching { editLauncher.launch(intent) }
                .onFailure {
                    editingUri = null
                    editedOutputUri = null
                    editedOutputPath = null
                }
        } else onPhotoReady(uri.toString())
    }
    val captureLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
        if (captured) pendingUri?.let { editPhoto(Uri.parse(it)) }
        else pendingUri?.let { runCatching { File(Uri.parse(it).path.orEmpty()).delete() } }
        pendingUri = null
    }
    fun captureSign() {
        val captureDirectory = File(context.filesDir, "collection/captures").apply { mkdirs() }
        val photo = File(captureDirectory, "sign-${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", photo)
        pendingUri = uri.toString()
        captureLauncher.launch(uri)
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) onScreenResume()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding), topPadding = 0.dp) {
            HomeScreen(
                uiState = uiState,
                onStartLearning = onStart,
                onContinueLearning = onContinue,
                onOpenFavorites = onFavorites,
                onCaptureCollection = ::captureSign,
                onOpenCollection = onCollection,
                onOpenSettings = onSettings,
                onManageOffline = onOfflineContent,
                onRetry = onRetry,
                onStartRegion = onStartRegion,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CollectionDestination(items: List<com.ringlebell.signkorean.domain.CollectedSign>, gridColumns: Int, onGridColumnsChange: (Int) -> Unit, onUpdateNote: (com.ringlebell.signkorean.domain.CollectedSign, String) -> Unit, onRemove: (String) -> Unit, onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding)) {
            CollectionScreen(
                capturedPhoto = null,
                items = items,
                gridColumns = gridColumns,
                onGridColumnsChange = onGridColumnsChange,
                isCaptureMode = false,
                onCapture = {},
                onSave = {},
                onUpdateNote = onUpdateNote,
                onRemove = onRemove,
                onBack = onBack,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CaptureReviewDestination(initialPhotoUri: String, onSave: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var pendingUri by rememberSaveable { mutableStateOf<String?>(null) }
    var capturedUri by rememberSaveable(initialPhotoUri) { mutableStateOf(initialPhotoUri) }
    var editingUri by rememberSaveable { mutableStateOf<String?>(null) }
    var editedOutputUri by rememberSaveable { mutableStateOf<String?>(null) }
    var editedOutputPath by rememberSaveable { mutableStateOf<String?>(null) }
    val editLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        val output = editedOutputUri
        capturedUri = output?.takeIf { File(editedOutputPath.orEmpty()).length() > 0 } ?: editingUri ?: capturedUri
        editingUri = null
        editedOutputUri = null
        editedOutputPath = null
    }
    fun editPhoto(uri: Uri) {
        val outputFile = File(context.filesDir, "collection/edits").apply { mkdirs() }.resolve("edited-${UUID.randomUUID()}.jpg")
        val outputUri = FileProvider.getUriForFile(context, "${context.packageName}.files", outputFile)
        val intent = Intent("com.android.camera.action.CROP").setDataAndType(uri, "image/*")
            .putExtra("crop", "true")
            .putExtra(MediaStore.EXTRA_OUTPUT, outputUri)
            .putExtra("return-data", false)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        intent.clipData = ClipData.newRawUri("edited-sign", outputUri)
        if (intent.resolveActivity(context.packageManager) != null) {
            editingUri = uri.toString()
            editedOutputUri = outputUri.toString()
            editedOutputPath = outputFile.absolutePath
            runCatching { editLauncher.launch(intent) }
                .onFailure {
                    capturedUri = uri.toString()
                    editingUri = null
                    editedOutputUri = null
                    editedOutputPath = null
                }
        }
    }
    val captureLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
        if (captured) pendingUri?.let {
            capturedUri = it
            editPhoto(Uri.parse(it))
        }
        else pendingUri?.let { runCatching { File(Uri.parse(it).path.orEmpty()).delete() } }
        pendingUri = null
    }
    fun captureSign() {
        val captureDirectory = File(context.filesDir, "collection/captures").apply { mkdirs() }
        val photo = File(captureDirectory, "sign-${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", photo)
        pendingUri = uri.toString()
        captureLauncher.launch(uri)
    }
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding)) {
            CollectionScreen(
                capturedPhoto = capturedUri?.let(Uri::parse),
                items = emptyList(),
                gridColumns = 3,
                onGridColumnsChange = {},
                isCaptureMode = true,
                onCapture = ::captureSign,
                onSave = { uri -> onSave(uri.toString()) },
                onUpdateNote = { _, _ -> },
                onRemove = {},
                onBack = onBack,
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
        ResponsiveScreen(modifier = Modifier.padding(contentPadding), scrollable = false) {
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
        ResponsiveScreen(modifier = Modifier.padding(contentPadding), scrollable = false) {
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
    onLanguageChanged: (LocaleTag) -> Unit,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onReportProblem: () -> Unit,
    onManageOfflineContent: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding), scrollable = false) {
            SettingsScreen(
                uiState, onBack, onAutoPlayChanged, onSoundEffectsChanged, onReduceMotionChanged,
                onLanguageChanged,
                Modifier.fillMaxWidth(),
                onReportProblem,
                onThemeModeChanged,
                onManageOfflineContent,
            )
        }
    }
}

@Composable
private fun IssueReportDestination(
    uiState: com.ringlebell.signkorean.feature.issue.IssueReportUiState,
    onBack: () -> Unit,
    onSelectCategory: (com.ringlebell.signkorean.domain.IssueCategory) -> Unit,
    onDetailsChanged: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding)) {
            IssueReportScreen(uiState, onBack, onSelectCategory, onDetailsChanged, onSubmit, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun OfflineContentDestination(
    uiState: com.ringlebell.signkorean.feature.offline.OfflineContentUiState,
    onBack: () -> Unit,
    onRemove: (com.ringlebell.signkorean.domain.ContentPackId) -> Unit,
    onDownload: (com.ringlebell.signkorean.domain.ContentPackId) -> Unit,
    onCancelDownload: (com.ringlebell.signkorean.domain.ContentPackId) -> Unit,
    onRetry: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding), scrollable = false) {
            OfflineContentScreen(
                uiState = uiState,
                onBack = onBack,
                onRemove = onRemove,
                onRetry = onRetry,
                modifier = Modifier.fillMaxWidth(),
                onDownload = onDownload,
                onCancelDownload = onCancelDownload,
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
