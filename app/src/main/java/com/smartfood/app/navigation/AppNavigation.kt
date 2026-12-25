package com.smartfood.app.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.smartfood.app.screens.meals.AddMealPage
import com.smartfood.app.screens.meals.MealHistoryPage
import com.smartfood.app.screens.overview.OverviewPage

private object NavPalette {
    val CanvasBg = Color(0xFFF5EFE6)
    val BarLinen = Color(0xFFFFFCF7)
    val BarBorder = Color(0xFFE7DEC9)
    val ForestDeep = Color(0xFF17382B)
    val LimeGlow = Color(0xFFA8E063)
    val InkMuted = Color(0xFF6B7066)
}

private object Routes {
    const val Overview = "overview"
    const val Meals = "meals"
    const val AddMeal = "add_meal"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navTabs = listOf(
    NavTab(
        route = Routes.Overview,
        label = "Overview",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    NavTab(
        route = Routes.Meals,
        label = "Meals",
        selectedIcon = Icons.Rounded.RestaurantMenu,
        unselectedIcon = Icons.Outlined.RestaurantMenu
    )
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.Overview

    val navigateTo: (String) -> Unit = { route ->
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        containerColor = NavPalette.CanvasBg,
        bottomBar = {
            FloatingBottomBar(
                tabs = navTabs,
                currentRoute = currentRoute,
                onTabSelected = navigateTo
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Overview,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.Overview) {
                OverviewPage(
                    onViewAllMeals = { navigateTo(Routes.Meals) }
                )
            }
            composable(Routes.Meals) {
                MealHistoryPage(onAddMeal = { navigateTo(Routes.AddMeal) })
            }
            composable(Routes.AddMeal) {
                AddMealPage(
                    onBack = { navController.popBackStack() },
                    onSaveMeal = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun FloatingBottomBar(
    tabs: List<NavTab>,
    currentRoute: String,
    onTabSelected: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = NavPalette.BarLinen,
            border = BorderStroke(1.dp, NavPalette.BarBorder),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = currentRoute == tab.route
                    FloatingNavItem(
                        tab = tab,
                        isSelected = isSelected,
                        onClick = { onTabSelected(tab.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingNavItem(
    tab: NavTab,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) NavPalette.ForestDeep else Color.Transparent,
        animationSpec = tween(durationMillis = 220),
        label = "nav_container"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) NavPalette.LimeGlow else NavPalette.InkMuted,
        animationSpec = tween(durationMillis = 220),
        label = "nav_icon"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else NavPalette.InkMuted,
        animationSpec = tween(durationMillis = 220),
        label = "nav_label"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(containerColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 12.dp, horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
            tint = iconColor,
            modifier = Modifier.size(21.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = tab.label,
            color = labelColor,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}