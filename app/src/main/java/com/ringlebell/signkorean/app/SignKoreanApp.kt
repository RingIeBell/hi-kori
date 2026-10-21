package com.ringlebell.signkorean.app

import androidx.compose.material3.Text
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.padding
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

@Composable
fun SignKoreanApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            val viewModel: HomeViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            HomeDestination(uiState)
        }
    }
}

@Composable
private fun HomeDestination(uiState: HomeUiState) {
    val snackbarHostState = remember { SnackbarHostState() }
    SignKoreanScaffold(snackbarHostState = snackbarHostState) { contentPadding ->
        ResponsiveScreen(modifier = Modifier.padding(contentPadding)) {
            when (uiState) {
                HomeUiState.Ready -> Text(text = stringResource(R.string.home_title))
            }
        }
    }
}
