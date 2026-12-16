package com.marrdev.fracasometro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch

sealed interface UiState {
    data object Form : UiState
    data object Loading : UiState
    data class Result(val verdict: Verdict) : UiState
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FracasometroTheme {
                App()
            }
        }
    }
}

@Composable
fun App() {
    var state by remember { mutableStateOf<UiState>(UiState.Form) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Box(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .systemBarsPadding()
            .imePadding()
    ) {
        AnimatedContent(
            targetState = state,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screens"
        ) { s ->
            when (s) {
                is UiState.Form -> FormScreen(error) { profile ->
                    error = null
                    state = UiState.Loading
                    scope.launch {
                        try {
                            state = UiState.Result(OpenAiClient.evaluate(profile))
                        } catch (e: Exception) {
                            error = e.message ?: "Algo salió mal"
                            state = UiState.Form
                        }
                    }
                }
                is UiState.Loading -> LoadingScreen()
                is UiState.Result -> ResultScreen(s.verdict) { state = UiState.Form }
            }
        }
    }
}
