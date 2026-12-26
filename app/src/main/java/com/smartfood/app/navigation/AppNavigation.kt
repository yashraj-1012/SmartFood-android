package com.smartfood.app.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.InsertChart
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smartfood.app.screens.meals.AddMealPage
import com.smartfood.app.screens.meals.MealHistoryPage
import com.smartfood.app.screens.library.FoodLibraryPage
import com.smartfood.app.screens.analytics.AnalyticsPage
import com.smartfood.app.screens.devices.DeviceManagementPage
import com.smartfood.app.screens.overview.OverviewPage

private object NavPalette {
    val CanvasBg = Color(0xFFF5EFE6)
    val BarLinen = Color(0xFFFFFCF7)
    val BarBorder = Color(0xFFE7DEC9)
    val ForestDeep = Color(0xFF17382B)
    val LimeGlow = Color(0xFFA8E063)
    val Terracotta = Color(0xFFD65A47)
    val InkMuted = Color(0xFF6B7066)
}

private object Routes {
    const val Overview = "overview"
    const val Meals = "meals"
    const val Library = "library"
    const val Analytics = "analytics"
    const val Devices = "devices"
    const val AddMealArg = "mealType"
    const val AddMealPattern = "add_meal/{$AddMealArg}"
    fun addMeal(mealType: String = "Breakfast") = "add_meal/$mealType"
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
,
    NavTab(
        route = Routes.Library,
        label = "Library",
        selectedIcon = Icons.Outlined.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook
    ),
    NavTab(
        route = Routes.Analytics,
        label = "Analytics",
        selectedIcon = Icons.Outlined.InsertChart,
        unselectedIcon = Icons.Outlined.InsertChart
    ),
    NavTab(
        route = Routes.Devices,
        label = "Device",
        selectedIcon = Icons.Outlined.CameraAlt,
        unselectedIcon = Icons.Outlined.CameraAlt
    )
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.Overview
    val showBottomChrome = currentRoute != Routes.AddMealPattern

    val navigateToTab: (String) -> Unit = { route ->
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

    val openAddMeal: (String) -> Unit = { mealType ->
        navController.navigate(Routes.addMeal(mealType)) {
            launchSingleTop = true
        }
    }

    Scaffold(
        containerColor = NavPalette.CanvasBg,
        floatingActionButton = {
            AnimatedVisibility(
                visible = currentRoute == Routes.Meals,
                enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 2 },
                exit = fadeOut(tween(150)) + slideOutVertically(tween(150)) { it / 2 }
            ) {
                FloatingActionButton(
                    onClick = { openAddMeal("Snack") },
                    containerColor = NavPalette.Terracotta,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add meal",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomChrome,
                enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { it },
                exit = fadeOut(tween(160)) + slideOutVertically(tween(160)) { it }
            ) {
                FloatingBottomBar(
                    tabs = navTabs,
                    currentRoute = currentRoute,
                    onTabSelected = navigateToTab
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Overview,
            enterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideInHorizontally(
                        animationSpec = tween(260),
                        initialOffsetX = { fullWidth -> fullWidth / 14 }
                    )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutHorizontally(
                        animationSpec = tween(180),
                        targetOffsetX = { fullWidth -> -fullWidth / 24 }
                    )
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(260)) +
                    slideInHorizontally(
                        animationSpec = tween(260),
                        initialOffsetX = { fullWidth -> -fullWidth / 24 }
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(180)) +
                    slideOutHorizontally(
                        animationSpec = tween(180),
                        targetOffsetX = { fullWidth -> fullWidth / 14 }
                    )
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.Overview) {
                OverviewPage(
                    onViewAllMeals = { navigateToTab(Routes.Meals) },
                    onMealClick = { mealTitle -> openAddMeal(mealTitle) }
                )
            }
            composable(Routes.Meals) {
                MealHistoryPage(
                    onMealClick = { mealTitle -> openAddMeal(mealTitle) }
                )
            }
            composable(Routes.Library) {
                FoodLibraryPage()
            }
            composable(Routes.Analytics) {
                AnalyticsPage()
            }
            composable(Routes.Devices) {
                DeviceManagementPage()
            }
            composable(
                route = Routes.AddMealPattern,
                arguments = listOf(
                    navArgument(Routes.AddMealArg) {
                        type = NavType.StringType
                        defaultValue = "Breakfast"
                    }
                )
            ) { entry ->
                val initialMealType = entry.arguments?.getString(Routes.AddMealArg) ?: "Breakfast"
                AddMealPage(
                    initialMealType = initialMealType,
                    onBack = { navController.popBackStack() },
                    onSaveMeal = { _ ->
                        // TODO: Persist draft in ViewModel / Room before popping
                        navController.popBackStack()
                    }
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
            .padding(horizontal = 12.dp, vertical = 12.dp),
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
                    .padding(horizontal = 5.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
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

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(containerColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = NavPalette.ForestDeep),
                onClick = onClick
            )
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
            tint = iconColor,
            modifier = Modifier.size(19.dp)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = tab.label,
            color = labelColor,
            fontSize = 9.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}