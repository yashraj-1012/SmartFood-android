package com.smartfood.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.smartfood.app.screens.overview.OverviewPage

private object Routes {
    const val Overview = "overview"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.Overview) {
        composable(Routes.Overview) { OverviewPage() }
    }
}
