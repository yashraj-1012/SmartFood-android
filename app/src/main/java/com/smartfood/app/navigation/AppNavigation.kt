package com.smartfood.app.navigation

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.smartfood.app.screens.meals.MealHistoryPage
import com.smartfood.app.screens.overview.OverviewPage

private object Routes {
    const val Overview = "overview"
    const val Meals = "meals"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == Routes.Overview,
                    onClick = {
                        navController.navigate(Routes.Overview) {
                            popUpTo(Routes.Overview) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    icon = { Text("⌂") },
                    label = { Text("Overview") }
                )
                NavigationBarItem(
                    selected = currentRoute == Routes.Meals,
                    onClick = {
                        navController.navigate(Routes.Meals) {
                            launchSingleTop = true
                        }
                    },
                    icon = { Text("🍽") },
                    label = { Text("Meals") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Overview,
            modifier = androidx.compose.ui.Modifier.padding(innerPadding)
        ) {
            composable(Routes.Overview) { OverviewPage() }
            composable(Routes.Meals) { MealHistoryPage() }
        }
    }
}
