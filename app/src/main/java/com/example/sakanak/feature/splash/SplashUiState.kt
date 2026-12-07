package com.example.sakanak.feature.splash

sealed interface SplashUiState {
    data object Loading : SplashUiState
    data object NavigateToOnboarding : SplashUiState
    data object NavigateToLogin : SplashUiState
}
