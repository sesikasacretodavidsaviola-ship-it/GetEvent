package com.ourapp.unievents.ui.navigation


import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ourapp.unievents.UniEventsApplication
import com.ourapp.unievents.ui.screens.*
import com.ourapp.unievents.viewmodel.*

@Composable
fun NavGraph(
    startDestination: String = Screen.Splash.route,
    themeViewModel: ThemeViewModel
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as UniEventsApplication
    val repository = app.repository

    val eventViewModel: EventViewModel = viewModel(factory = EventViewModelFactory(repository))
    val reviewViewModel: ReviewViewModel = viewModel(factory = ReviewViewModelFactory(repository))
    val adminViewModel: AdminViewModel = viewModel(factory = AdminViewModelFactory(repository))

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Splash.route) { SplashScreen(navController) }
        composable(Screen.Login.route) { LoginScreen(navController) }
        composable(Screen.UserHome.route) { UserHomeScreen(navController, eventViewModel) }
        composable(Screen.EventList.route) { EventListScreen(navController, eventViewModel, adminViewModel) }

        composable(
            route = Screen.EventDetail.route,
            arguments = listOf(navArgument("eventId") { type = NavType.IntType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getInt("eventId") ?: 0
            EventDetailScreen(navController, eventId, eventViewModel, reviewViewModel)
        }

        composable(
            route = Screen.ReviewForm.route,
            arguments = listOf(navArgument("eventId") { type = NavType.IntType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getInt("eventId") ?: 0
            ReviewFormScreen(navController, eventId, reviewViewModel)
        }

        composable(Screen.ReviewSuccess.route) { ReviewSuccessScreen(navController) }
        composable(Screen.Settings.route) { SettingsScreen(navController, themeViewModel) }
        composable(Screen.AdminDashboard.route) { AdminDashboardScreen(navController, eventViewModel, adminViewModel) }
        composable(Screen.AdminEventList.route) { AdminEventListScreen(navController, eventViewModel) }

        composable(
            route = Screen.EventForm.route,
            arguments = listOf(navArgument("eventId") { type = NavType.IntType; defaultValue = 0 })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getInt("eventId") ?: 0
            EventFormScreen(navController, eventId, eventViewModel, adminViewModel)
        }

        composable(Screen.CategoryList.route) { CategoryListScreen(navController, adminViewModel, eventViewModel) }
        composable(Screen.AdminReviews.route) {
            AdminReviewsScreen(navController, adminViewModel, eventViewModel)
        }
    }
}