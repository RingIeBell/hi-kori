package com.ringlebell.signkorean.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.feature.home.HomeUiState
import com.ringlebell.signkorean.feature.home.HomeViewModel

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
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (uiState) {
            HomeUiState.Ready -> Text(text = stringResource(R.string.home_title))
        }
    }
}
