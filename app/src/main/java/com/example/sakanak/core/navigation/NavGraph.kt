package com.example.sakanak.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sakanak.core.datastore.UserPreferencesRepository
import com.example.sakanak.core.di.StudentViewModelFactory
import com.example.sakanak.data.repository.OwnerRepositoryImpl
import com.example.sakanak.data.repository.StudentRepositoryImpl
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
import com.example.sakanak.feature.student.bookings.BookingsScreen
import com.example.sakanak.feature.student.bookings.BookingsViewModel
import com.example.sakanak.feature.student.chats.ChatDetailScreen
import com.example.sakanak.feature.student.chats.ChatsScreen
import com.example.sakanak.feature.student.chats.ChatsViewModel
import com.example.sakanak.feature.student.community.CommunityScreen
import com.example.sakanak.feature.student.community.CommunityViewModel
import com.example.sakanak.feature.student.explore.ExploreScreen
import com.example.sakanak.feature.student.explore.ExploreViewModel
import com.example.sakanak.feature.student.home.StudentHomeViewModel
import com.example.sakanak.feature.student.notifications.NotificationsScreen
import com.example.sakanak.feature.student.notifications.NotificationsViewModel
import com.example.sakanak.feature.student.profile.ProfileScreen
import com.example.sakanak.feature.student.profile.ProfileViewModel
import com.example.sakanak.feature.student.propertydetails.PropertyDetailsScreen
import com.example.sakanak.feature.student.propertydetails.PropertyDetailsViewModel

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
    val userPreferencesRepository = remember { UserPreferencesRepository(context) }
    val studentRepository = remember { StudentRepositoryImpl() }
    val ownerRepository = remember { OwnerRepositoryImpl() }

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
            val homeViewModel: StudentHomeViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            StudentHomeScreen(
                viewModel = homeViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToPropertyDetails = { id ->
                    navController.navigate(Screen.PropertyDetails.createRoute(id))
                },
                onNavigateToNotifications = {
                    navController.safeNavigate(Screen.Notifications.route)
                },
                onNavigateToProfile = {
                    navController.safeNavigate(Screen.Profile.route)
                }
            )
        }

        composable(Screen.Explore.route) {
            val exploreViewModel: ExploreViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            ExploreScreen(
                viewModel = exploreViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToPropertyDetails = { id ->
                    navController.navigate(Screen.PropertyDetails.createRoute(id))
                },
                onNavigateToNotifications = {
                    navController.safeNavigate(Screen.Notifications.route)
                },
                onNavigateToProfile = {
                    navController.safeNavigate(Screen.Profile.route)
                }
            )
        }

        composable(
            route = Screen.PropertyDetails.route,
            arguments = listOf(navArgument("propertyId") { type = NavType.StringType })
        ) { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getString("propertyId") ?: "p1"
            val detailsViewModel: PropertyDetailsViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository, propertyId = propertyId)
            )
            PropertyDetailsScreen(
                viewModel = detailsViewModel,
                onNavigateBack = { navController.safePopBackStack() },
                onNavigateToProfile = { navController.safeNavigate(Screen.Profile.route) }
            )
        }

        composable(Screen.Community.route) {
            val communityViewModel: CommunityViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            CommunityScreen(
                viewModel = communityViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToNotifications = { navController.safeNavigate(Screen.Notifications.route) },
                onNavigateToProfile = { navController.safeNavigate(Screen.Profile.route) }
            )
        }

        composable(Screen.Bookings.route) {
            val bookingsViewModel: BookingsViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            BookingsScreen(
                viewModel = bookingsViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToNotifications = { navController.safeNavigate(Screen.Notifications.route) },
                onNavigateToProfile = { navController.safeNavigate(Screen.Profile.route) },
                onNavigateToChat = { chatId ->
                    navController.navigate(Screen.ChatDetail.createRoute(chatId))
                }
            )
        }

        composable(Screen.Chats.route) {
            val chatsViewModel: ChatsViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            ChatsScreen(
                viewModel = chatsViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToChatDetail = { chatId ->
                    navController.navigate(Screen.ChatDetail.createRoute(chatId))
                },
                onNavigateToNotifications = { navController.safeNavigate(Screen.Notifications.route) },
                onNavigateToProfile = { navController.safeNavigate(Screen.Profile.route) }
            )
        }

        composable(
            route = Screen.ChatDetail.route,
            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: "c1"
            val chatsViewModel: ChatsViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            ChatDetailScreen(
                chatId = chatId,
                viewModel = chatsViewModel,
                onNavigateBack = { navController.safePopBackStack() }
            )
        }

        composable(Screen.Notifications.route) {
            val notificationsViewModel: NotificationsViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            NotificationsScreen(
                viewModel = notificationsViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateBack = { navController.safePopBackStack() },
                onNavigateToProfile = { navController.safeNavigate(Screen.Profile.route) },
                onActionClick = { }
            )
        }

        composable(Screen.Profile.route) {
            val profileViewModel: ProfileViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            ProfileScreen(
                viewModel = profileViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToNotifications = { navController.safeNavigate(Screen.Notifications.route) },
                onNavigateToBookings = { navController.safeNavigate(Screen.Bookings.route) },
                onNavigateToFavorites = { navController.safeNavigate(Screen.Explore.route) },
                onNavigateToLogin = {
                    navController.safeNavigate(Screen.Login.route, popUpToRoute = Screen.Profile.route)
                },
                onSwitchToOwner = {
                    navController.safeNavigate(Screen.OwnerHome.route)
                }
            )
        }

        composable(Screen.Favorites.route) {
            val exploreViewModel: ExploreViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            ExploreScreen(
                viewModel = exploreViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToPropertyDetails = { id ->
                    navController.navigate(Screen.PropertyDetails.createRoute(id))
                },
                onNavigateToNotifications = { navController.safeNavigate(Screen.Notifications.route) },
                onNavigateToProfile = { navController.safeNavigate(Screen.Profile.route) }
            )
        }

        composable(Screen.OwnerHome.route) {
            OwnerHomeScreen(
                ownerRepository = ownerRepository,
                onNavigateToStudentHome = {
                    navController.safeNavigate(Screen.StudentHome.route)
                },
                onNavigateToLogin = {
                    navController.safeNavigate(Screen.Login.route, popUpToRoute = Screen.OwnerHome.route)
                }
            )
        }
    }
}
