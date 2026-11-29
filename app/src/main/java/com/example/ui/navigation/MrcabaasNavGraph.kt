package com.example.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.PlatformRepository
import com.example.ui.components.CorporateNavigator
import com.example.ui.components.HimiloNavTab
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdminControlCenterScreen
import com.example.ui.screens.CareersScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DevBlogScreen
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.FaqScreen
import com.example.ui.screens.FounderScreen
import com.example.ui.screens.GameDetailsScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HimiloRoleplayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LegalDocumentScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.ProductsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.ServicesDivisionsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VisionMissionScreen
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AuthRepositoryViewModelFactory
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.DashboardViewModel
import com.example.ui.viewmodel.PlatformViewModel
import com.example.ui.viewmodel.PlatformViewModelFactory
import com.example.ui.viewmodel.ProfileViewModel
import com.example.ui.viewmodel.SplashViewModel

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val ABOUT = "about"
    const val VISION_MISSION = "vision_mission"
    const val FOUNDER = "founder"
    const val SERVICES = "services"
    const val PRODUCTS = "products"
    const val GAMES = "games"
    const val GAME_DETAILS = "game_details/{gameId}"
    const val HIMILO_ROLEPLAY = "himilo_roleplay"
    const val NEWS = "news"
    const val DEV_BLOG = "dev_blog"
    const val COMMUNITY = "community"
    const val CAREERS = "careers"
    const val CONTACT = "contact"
    const val FAQ = "faq"
    const val PRIVACY = "privacy"
    const val TERMS = "terms"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val ADMIN = "admin"

    fun gameDetails(gameId: String): String = "game_details/$gameId"
}

@Composable
fun MrcabaasNavGraph(
    authRepository: AuthRepository,
    platformRepository: PlatformRepository,
    navController: NavHostController = rememberNavController()
) {
    val authFactory = remember(authRepository) { AuthRepositoryViewModelFactory(authRepository) }
    val platformFactory = remember(authRepository, platformRepository) {
        PlatformViewModelFactory(authRepository, platformRepository)
    }
    val platformViewModel: PlatformViewModel = viewModel(factory = platformFactory)
    val platformUiState by platformViewModel.uiState.collectAsStateWithLifecycle()
    val currentSession by authRepository.currentSession.collectAsStateWithLifecycle(initialValue = null)
    val currentUser = platformUiState.currentUser

    val navigateToAccount: () -> Unit = {
        val target = if (currentSession != null) Routes.DASHBOARD else Routes.LOGIN
        navController.navigate(target) { launchSingleTop = true }
    }

    val handleBottomTab: (HimiloNavTab) -> Unit = { tab ->
        val destination = when (tab) {
            HimiloNavTab.HOME -> Routes.HOME
            HimiloNavTab.GAMES -> Routes.GAMES
            HimiloNavTab.NEWS -> Routes.NEWS
            HimiloNavTab.COMMUNITY -> Routes.COMMUNITY
            HimiloNavTab.ACCOUNT -> if (currentSession != null) Routes.DASHBOARD else Routes.LOGIN
        }
        navController.navigate(destination) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateToHome: () -> Unit = {
        navController.navigate(Routes.HOME) {
            popUpTo(Routes.HOME) { inclusive = false }
            launchSingleTop = true
        }
    }
    val navigateToAbout: () -> Unit = { navController.navigate(Routes.ABOUT) { launchSingleTop = true } }
    val navigateToVisionMission: () -> Unit = { navController.navigate(Routes.VISION_MISSION) { launchSingleTop = true } }
    val navigateToFounder: () -> Unit = { navController.navigate(Routes.FOUNDER) { launchSingleTop = true } }
    val navigateToServices: () -> Unit = { navController.navigate(Routes.SERVICES) { launchSingleTop = true } }
    val navigateToProducts: () -> Unit = { navController.navigate(Routes.PRODUCTS) { launchSingleTop = true } }
    val navigateToGames: () -> Unit = { navController.navigate(Routes.GAMES) { launchSingleTop = true } }
    val navigateToRoleplay: () -> Unit = { navController.navigate(Routes.HIMILO_ROLEPLAY) { launchSingleTop = true } }
    val navigateToNews: () -> Unit = { navController.navigate(Routes.NEWS) { launchSingleTop = true } }
    val navigateToDevBlog: () -> Unit = { navController.navigate(Routes.DEV_BLOG) { launchSingleTop = true } }
    val navigateToCommunity: () -> Unit = { navController.navigate(Routes.COMMUNITY) { launchSingleTop = true } }
    val navigateToCareers: () -> Unit = { navController.navigate(Routes.CAREERS) { launchSingleTop = true } }
    val navigateToContact: () -> Unit = { navController.navigate(Routes.CONTACT) { launchSingleTop = true } }
    val navigateToFaq: () -> Unit = { navController.navigate(Routes.FAQ) { launchSingleTop = true } }
    val navigateToPrivacy: () -> Unit = { navController.navigate(Routes.PRIVACY) { launchSingleTop = true } }
    val navigateToTerms: () -> Unit = { navController.navigate(Routes.TERMS) { launchSingleTop = true } }
    val navigateToAdmin: () -> Unit = { navController.navigate(Routes.ADMIN) { launchSingleTop = true } }

    val corporateNavigator = remember(currentUser?.role, currentSession != null) {
        CorporateNavigator(
            onHome = navigateToHome,
            onAbout = navigateToAbout,
            onVisionMission = navigateToVisionMission,
            onFounder = navigateToFounder,
            onServices = navigateToServices,
            onProducts = navigateToProducts,
            onGames = navigateToGames,
            onRoleplay = navigateToRoleplay,
            onNews = navigateToNews,
            onDevBlog = navigateToDevBlog,
            onCommunity = navigateToCommunity,
            onCareers = navigateToCareers,
            onContact = navigateToContact,
            onFaq = navigateToFaq,
            onPrivacy = navigateToPrivacy,
            onTerms = navigateToTerms,
            onAccount = navigateToAccount,
            onAdmin = if (currentUser?.role?.canAccessAdminCenter == true) navigateToAdmin else null
        )
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        enterTransition = {
            fadeIn(animationSpec = tween(240)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(260)
            )
        },
        exitTransition = { fadeOut(animationSpec = tween(200)) },
        popEnterTransition = {
            fadeIn(animationSpec = tween(240)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(260)
            )
        },
        popExitTransition = { fadeOut(animationSpec = tween(200)) }
    ) {
        composable(Routes.SPLASH) {
            val splashViewModel: SplashViewModel = viewModel(factory = authFactory)
            SplashScreen(
                viewModel = splashViewModel,
                onNavigateToLogin = {
                    navController.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
                onNavigateToDashboard = {
                    navController.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                viewModel = platformViewModel,
                onSelectNavTab = handleBottomTab,
                onNavigateToAbout = navigateToAbout,
                onNavigateToGames = navigateToGames,
                onNavigateToRoleplay = navigateToRoleplay,
                onNavigateToNews = navigateToNews,
                onNavigateToCommunity = navigateToCommunity,
                onNavigateToContact = navigateToContact,
                onNavigateToAccount = navigateToAccount,
                navigator = corporateNavigator
            )
        }

        composable(Routes.ABOUT) {
            AboutScreen(
                viewModel = platformViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                onNavigateToHome = navigateToHome,
                onNavigateToGames = navigateToGames,
                onNavigateToRoleplay = navigateToRoleplay,
                onNavigateToNews = navigateToNews,
                onNavigateToCommunity = navigateToCommunity,
                onNavigateToContact = navigateToContact,
                navigator = corporateNavigator
            )
        }

        composable(Routes.VISION_MISSION) {
            VisionMissionScreen(
                viewModel = platformViewModel,
                onBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                navigator = corporateNavigator
            )
        }

        composable(Routes.FOUNDER) {
            FounderScreen(
                viewModel = platformViewModel,
                onBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                navigator = corporateNavigator
            )
        }

        composable(Routes.SERVICES) {
            ServicesDivisionsScreen(
                viewModel = platformViewModel,
                onBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                navigator = corporateNavigator
            )
        }

        composable(Routes.PRODUCTS) {
            ProductsScreen(
                viewModel = platformViewModel,
                onBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                navigator = corporateNavigator
            )
        }

        composable(Routes.GAMES) {
            GamesScreen(
                viewModel = platformViewModel,
                onSelectNavTab = handleBottomTab,
                onNavigateToHome = navigateToHome,
                onNavigateToAbout = navigateToAbout,
                onNavigateToRoleplay = navigateToRoleplay,
                onNavigateToNews = navigateToNews,
                onNavigateToCommunity = navigateToCommunity,
                onNavigateToContact = navigateToContact,
                onNavigateToGameDetails = { gameId ->
                    navController.navigate(Routes.gameDetails(gameId)) { launchSingleTop = true }
                },
                navigator = corporateNavigator
            )
        }

        composable(
            route = Routes.GAME_DETAILS,
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId").orEmpty()
            GameDetailsScreen(
                gameId = gameId,
                viewModel = platformViewModel,
                onBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                navigator = corporateNavigator
            )
        }

        composable(Routes.HIMILO_ROLEPLAY) {
            HimiloRoleplayScreen(
                viewModel = platformViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                onNavigateToHome = navigateToHome,
                onNavigateToAbout = navigateToAbout,
                onNavigateToGames = navigateToGames,
                onNavigateToNews = navigateToNews,
                onNavigateToCommunity = navigateToCommunity,
                onNavigateToContact = navigateToContact,
                navigator = corporateNavigator
            )
        }

        composable(Routes.NEWS) {
            NewsScreen(
                viewModel = platformViewModel,
                onSelectNavTab = handleBottomTab,
                onNavigateToHome = navigateToHome,
                onNavigateToAbout = navigateToAbout,
                onNavigateToGames = navigateToGames,
                onNavigateToRoleplay = navigateToRoleplay,
                onNavigateToCommunity = navigateToCommunity,
                onNavigateToContact = navigateToContact,
                navigator = corporateNavigator
            )
        }

        composable(Routes.DEV_BLOG) {
            DevBlogScreen(
                viewModel = platformViewModel,
                onBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                navigator = corporateNavigator
            )
        }

        composable(Routes.COMMUNITY) {
            CommunityScreen(
                viewModel = platformViewModel,
                onSelectNavTab = handleBottomTab,
                onNavigateToHome = navigateToHome,
                onNavigateToAbout = navigateToAbout,
                onNavigateToGames = navigateToGames,
                onNavigateToRoleplay = navigateToRoleplay,
                onNavigateToNews = navigateToNews,
                onNavigateToContact = navigateToContact,
                onNavigateToAccount = navigateToAccount,
                navigator = corporateNavigator
            )
        }

        composable(Routes.CAREERS) {
            CareersScreen(
                viewModel = platformViewModel,
                onBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                navigator = corporateNavigator
            )
        }

        composable(Routes.CONTACT) {
            ContactScreen(
                viewModel = platformViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                onNavigateToHome = navigateToHome,
                onNavigateToAbout = navigateToAbout,
                onNavigateToGames = navigateToGames,
                onNavigateToRoleplay = navigateToRoleplay,
                onNavigateToNews = navigateToNews,
                onNavigateToCommunity = navigateToCommunity,
                navigator = corporateNavigator
            )
        }

        composable(Routes.FAQ) {
            FaqScreen(
                viewModel = platformViewModel,
                onBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                navigator = corporateNavigator
            )
        }

        composable(Routes.PRIVACY) {
            LegalDocumentScreen(
                slug = "privacy_policy",
                fallbackTitle = "Privacy Policy",
                viewModel = platformViewModel,
                onBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                navigator = corporateNavigator
            )
        }

        composable(Routes.TERMS) {
            LegalDocumentScreen(
                slug = "terms_of_service",
                fallbackTitle = "Terms of Service",
                viewModel = platformViewModel,
                onBack = { navController.popBackStack() },
                onSelectNavTab = handleBottomTab,
                navigator = corporateNavigator
            )
        }

        composable(Routes.LOGIN) {
            val authViewModel: AuthViewModel = viewModel(factory = authFactory)
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToHome = navigateToHome,
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            val authViewModel: AuthViewModel = viewModel(factory = authFactory)
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateBackToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.DASHBOARD) {
            LaunchedEffect(currentSession) {
                if (currentSession == null) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                    }
                }
            }
            val dashboardViewModel: DashboardViewModel = viewModel(factory = platformFactory)
            DashboardScreen(
                viewModel = dashboardViewModel,
                onSelectNavTab = handleBottomTab,
                onNavigateToHome = navigateToHome,
                onNavigateToProfile = {
                    navController.navigate(Routes.PROFILE) { launchSingleTop = true }
                },
                onNavigateToEditProfile = {
                    navController.navigate(Routes.EDIT_PROFILE) { launchSingleTop = true }
                },
                onNavigateToContact = navigateToContact,
                onNavigateToAdmin = navigateToAdmin,
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) { launchSingleTop = true }
                },
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                navigator = corporateNavigator
            )
        }

        composable(Routes.PROFILE) {
            LaunchedEffect(currentSession) {
                if (currentSession == null) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.PROFILE) { inclusive = true }
                    }
                }
            }
            val profileViewModel: ProfileViewModel = viewModel(factory = authFactory)
            ProfileScreen(
                viewModel = profileViewModel,
                onSelectNavTab = handleBottomTab,
                onNavigateBackToDashboard = {
                    navController.popBackStack(Routes.DASHBOARD, inclusive = false)
                },
                onNavigateToEditProfile = {
                    navController.navigate(Routes.EDIT_PROFILE) { launchSingleTop = true }
                },
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.EDIT_PROFILE) {
            LaunchedEffect(currentSession) {
                if (currentSession == null) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.EDIT_PROFILE) { inclusive = true }
                    }
                }
            }
            val profileViewModel: ProfileViewModel = viewModel(factory = authFactory)
            EditProfileScreen(
                viewModel = profileViewModel,
                onSelectNavTab = handleBottomTab,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN) {
            val adminViewModel: AdminViewModel = viewModel(factory = platformFactory)
            AdminControlCenterScreen(
                viewModel = adminViewModel,
                darkModeOverride = platformUiState.darkModeOverride,
                onToggleTheme = { platformViewModel.setDarkModeOverride(it) },
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) { launchSingleTop = true }
                },
                navigator = corporateNavigator
            )
        }
    }
}
