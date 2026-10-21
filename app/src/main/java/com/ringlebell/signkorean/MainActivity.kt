package com.ringlebell.signkorean

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import com.ringlebell.signkorean.designsystem.SignKoreanTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SignKoreanTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    com.ringlebell.signkorean.app.SignKoreanApp()
                }
            }
        }
    }
}
