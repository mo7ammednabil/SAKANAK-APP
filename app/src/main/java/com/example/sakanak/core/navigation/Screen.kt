package com.example.sakanak.core.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object Signup : Screen("signup")
    data object ForgotPassword : Screen("forgot_password")
    data object StudentHome : Screen("student_home")
    data object OwnerHome : Screen("owner_home")
    data object Notifications : Screen("notifications")
}
