package com.example.sakanak.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sakanak.core.datastore.UserPreferencesRepository
import com.example.sakanak.feature.auth.forgotpassword.ForgotPasswordScreen
import com.example.sakanak.feature.auth.forgotpassword.ForgotPasswordViewModel
import com.example.sakanak.feature.auth.login.LoginScreen
import com.example.sakanak.feature.auth.login.LoginViewModel
import com.example.sakanak.feature.auth.signup.SignupScreen
import com.example.sakanak.feature.auth.signup.SignupViewModel
import com.example.sakanak.feature.onboarding.OnboardingScreen
import com.example.sakanak.feature.onboarding.OnboardingViewModel
import com.example.sakanak.feature.owner.OwnerHomeScreen
import com.example.sakanak.feature.splash.SplashScreen
import com.example.sakanak.feature.splash.SplashViewModel
import com.example.sakanak.feature.student.StudentHomeScreen

fun NavHostController.safeNavigate(
    route: String,
    popUpToRoute: String? = null,
    inclusive: Boolean = true
) {
    if (this.currentDestination?.route == route) return
    this.navigate(route) {
        popUpToRoute?.let { popRoute ->
            popUpTo(popRoute) { this.inclusive = inclusive }
        }
        launchSingleTop = true
    }
}

fun NavHostController.safePopBackStack() {
    if (this.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
        this.popBackStack()
    }
}

@Composable
fun NavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val userPreferencesRepository = UserPreferencesRepository(context)

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            val splashViewModel = SplashViewModel(userPreferencesRepository)
            SplashScreen(
                viewModel = splashViewModel,
                onNavigateToOnboarding = {
                    navController.safeNavigate(Screen.Onboarding.route, popUpToRoute = Screen.Splash.route)
                },
                onNavigateToLogin = {
                    navController.safeNavigate(Screen.Login.route, popUpToRoute = Screen.Splash.route)
                }
            )
        }

        composable(Screen.Onboarding.route) {
            val onboardingViewModel = OnboardingViewModel(userPreferencesRepository)
            OnboardingScreen(
                viewModel = onboardingViewModel,
                onNavigateToLogin = {
                    navController.safeNavigate(Screen.Login.route, popUpToRoute = Screen.Onboarding.route)
                }
            )
        }

        composable(Screen.Login.route) {
            val loginViewModel: LoginViewModel = viewModel()
            LoginScreen(
                viewModel = loginViewModel,
                onNavigateToSignup = {
                    navController.safeNavigate(Screen.Signup.route)
                },
                onNavigateToForgotPassword = {
                    navController.safeNavigate(Screen.ForgotPassword.route)
                },
                onLoginSuccess = {
                    navController.safeNavigate(Screen.StudentHome.route, popUpToRoute = Screen.Login.route)
                }
            )
        }

        composable(Screen.Signup.route) {
            val signupViewModel: SignupViewModel = viewModel()
            SignupScreen(
                viewModel = signupViewModel,
                onNavigateToLogin = {
                    navController.safePopBackStack()
                },
                onSignupSuccess = {
                    navController.safeNavigate(Screen.StudentHome.route, popUpToRoute = Screen.Signup.route)
                }
            )
        }

        composable(Screen.ForgotPassword.route) {
            val forgotPasswordViewModel: ForgotPasswordViewModel = viewModel()
            ForgotPasswordScreen(
                viewModel = forgotPasswordViewModel,
                onNavigateBackToLogin = {
                    navController.safePopBackStack()
                },
                onResetCodeSent = {
                    navController.safePopBackStack()
                }
            )
        }

        composable(Screen.StudentHome.route) {
            StudentHomeScreen()
        }

        composable(Screen.OwnerHome.route) {
            OwnerHomeScreen()
        }
    }
}
