package com.example.sakanak.core.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Auth : Screen("auth")
    data object StudentHome : Screen("student_home")
    data object OwnerHome : Screen("owner_home")
    data object Notifications : Screen("notifications")
}
