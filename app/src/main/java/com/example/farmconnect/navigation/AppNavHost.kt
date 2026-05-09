package com.example.farmconnect.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.farmconnect.screens.farmer.*
import com.example.farmconnect.screens.login.*
import com.example.farmconnect.screens.register.*
import com.example.farmconnect.screens.splash.*
import com.example.farmconnect.screens.vet.*

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String = ROUTE_SPLASH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(ROUTE_SPLASH) { SplashScreen(navController) }
        composable(ROUTE_REGISTER) { RegisterScreen(navController) }
        composable(ROUTE_LOGIN) { LoginScreen(navController) }
        composable(ROUTE_FARMER_DASHBOARD) { FarmerDashboard(navController) }
        composable(ROUTE_VET_DASHBOARD) { VetDashboard(navController) }
        composable(ROUTE_ADD_PROBLEM) { AddProblemScreen(navController) }
        composable(ROUTE_PROBLEM_LIST) { ProblemListScreen(navController) }
        composable(ROUTE_PROFILE) { ProfileScreen(navController) }
        composable(ROUTE_INBOX) { InboxScreen(navController) }

        composable(ROUTE_CHAT) { backStackEntry ->
            val problemId = backStackEntry.arguments?.getString("problemId") ?: ""
            val receiverId = backStackEntry.arguments?.getString("receiverId") ?: ""

            if (problemId.isNotBlank() && receiverId.isNotBlank()) {
                ChatScreen(navController, problemId, receiverId)
            } else {
                LaunchedEffect(Unit) { navController.navigateUp() }
            }
        }

        composable(ROUTE_BROWSE_PROBLEMS) { BrowseProblemsScreen(navController) }
        composable(ROUTE_MY_JOBS) { MyJobsScreen(navController) }

        composable(ROUTE_EDIT_PROBLEM) { backStackEntry ->
            val problemId = backStackEntry.arguments?.getString("problemId") ?: ""
            EditProblemScreen(navController, problemId)
        }
    }
}