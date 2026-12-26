package com.smartfood.app.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.InsertChart
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.InsertChart
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smartfood.app.screens.analytics.AnalyticsPage
import com.smartfood.app.screens.devices.DeviceManagementPage
import com.smartfood.app.screens.library.FoodLibraryPage
import com.smartfood.app.screens.meals.AddMealPage
import com.smartfood.app.screens.meals.MealHistoryPage
import com.smartfood.app.screens.overview.OverviewPage
import com.smartfood.app.screens.profile.ProfilePage
import com.smartfood.app.screens.settings.SettingsPage

private object NavPalette {
    val CanvasBg = Color(0xFFF5EFE6)
    val BarLinen = Color(0xFFFFFCF7)
    val BarBorder = Color(0xFFE7DEC9)
    val ForestDeep = Color(0xFF17382B)
    val ForestPillBorder = Color(0xFF2B5B46)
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
    const val Settings = "settings"
    const val Profile = "profile"
    const val AddMealArg = "mealType"
    const val AddMealPattern = "add_meal/{$AddMealArg}"
    fun addMeal(mealType: String = "Breakfast") = "add_meal/$mealType"
}

@Immutable
private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navTabs = listOf(
    NavTab(
        route = Routes.Overview,
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    NavTab(
        route = Routes.Meals,
        label = "Meals",
        selectedIcon = Icons.Rounded.RestaurantMenu,
        unselectedIcon = Icons.Outlined.RestaurantMenu
    ),
    NavTab(
        route = Routes.Library,
        label = "Library",
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook
    ),
    NavTab(
        route = Routes.Analytics,
        label = "Stats",
        selectedIcon = Icons.Rounded.InsertChart,
        unselectedIcon = Icons.Outlined.InsertChart
    ),
    NavTab(
        route = Routes.Devices,
        label = "Device",
        selectedIcon = Icons.Rounded.CameraAlt,
        unselectedIcon = Icons.Outlined.CameraAlt
    ),
    NavTab(
        route = Routes.Settings,
        label = "Settings",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.Overview
    val showBottomChrome = currentRoute != Routes.AddMealPattern && currentRoute != Routes.Profile

    val navigateToTab = remember(navController) {
        { route: String ->
            if (navController.currentDestination?.route != route) {
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }

    val openAddMeal = remember(navController) {
        { mealType: String ->
            navController.navigate(Routes.addMeal(mealType)) {
                launchSingleTop = true
            }
        }
    }

    val openProfile = remember(navController) {
        {
            navController.navigate(Routes.Profile) {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        containerColor = NavPalette.CanvasBg,
        floatingActionButton = {
            AnimatedVisibility(
                visible = currentRoute == Routes.Meals,
                enter = fadeIn(tween(150)) + scaleIn(
                    initialScale = 0.88f,
                    animationSpec = tween(180, easing = FastOutSlowInEasing)
                ),
                exit = fadeOut(tween(110)) + scaleOut(
                    targetScale = 0.88f,
                    animationSpec = tween(110)
                )
            ) {
                ExtendedFloatingActionButton(
                    onClick = { openAddMeal("Snack") },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    text = {
                        Text(
                            text = "Log Meal",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.2.sp
                        )
                    },
                    containerColor = NavPalette.Terracotta,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(18.dp),
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 2.dp
                    )
                )
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomChrome,
                enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 2 },
                exit = fadeOut(tween(140)) + slideOutVertically(tween(140)) { it / 2 }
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
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.Overview) {
                OverviewPage(
                    onViewAllMeals = { navigateToTab(Routes.Meals) },
                    onMealClick = openAddMeal
                )
            }
            composable(Routes.Meals) {
                MealHistoryPage(
                    onMealClick = openAddMeal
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
            composable(Routes.Settings) {
                SettingsPage(onOpenProfile = openProfile)
            }
            composable(
                route = Routes.Profile,
                enterTransition = {
                    slideInHorizontally(
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth -> fullWidth / 6 }
                    ) + fadeIn(tween(180))
                },
                exitTransition = {
                    slideOutHorizontally(
                        animationSpec = tween(180, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> -fullWidth / 16 }
                    ) + fadeOut(tween(140))
                },
                popEnterTransition = {
                    slideInHorizontally(
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth -> -fullWidth / 16 }
                    ) + fadeIn(tween(160))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> fullWidth / 6 }
                    ) + fadeOut(tween(160))
                }
            ) {
                ProfilePage(onBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.AddMealPattern,
                arguments = listOf(
                    navArgument(Routes.AddMealArg) {
                        type = NavType.StringType
                        defaultValue = "Breakfast"
                    }
                ),
                enterTransition = {
                    slideInHorizontally(
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth -> fullWidth / 6 }
                    ) + fadeIn(tween(180))
                },
                exitTransition = {
                    slideOutHorizontally(
                        animationSpec = tween(180, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> -fullWidth / 16 }
                    ) + fadeOut(tween(140))
                },
                popEnterTransition = {
                    slideInHorizontally(
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth -> -fullWidth / 16 }
                    ) + fadeIn(tween(160))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> fullWidth / 6 }
                    ) + fadeOut(tween(160))
                }
            ) { entry ->
                val initialMealType = entry.arguments?.getString(Routes.AddMealArg) ?: "Breakfast"
                AddMealPage(
                    initialMealType = initialMealType,
                    onBack = { navController.popBackStack() },
                    onSaveMeal = { _ ->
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
    val fadeBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                NavPalette.CanvasBg.copy(alpha = 0.92f),
                NavPalette.CanvasBg
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(fadeBrush)
            .navigationBarsPadding()
            .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = NavPalette.BarLinen,
            border = BorderStroke(1.dp, NavPalette.BarBorder),
            shadowElevation = 8.dp,
            tonalElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    key(tab.route) {
                        val isSelected = currentRoute == tab.route
                        val onClick = remember(tab.route, onTabSelected) {
                            { onTabSelected(tab.route) }
                        }
                        FloatingNavItem(
                            tab = tab,
                            isSelected = isSelected,
                            onClick = onClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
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
    val pillShape = RoundedCornerShape(22.dp)
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) NavPalette.ForestDeep else Color.Transparent,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "nav_container"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) NavPalette.ForestPillBorder else Color.Transparent,
        animationSpec = tween(durationMillis = 150),
        label = "nav_border"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) NavPalette.LimeGlow else NavPalette.InkMuted,
        animationSpec = tween(durationMillis = 150),
        label = "nav_icon"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else NavPalette.InkMuted,
        animationSpec = tween(durationMillis = 150),
        label = "nav_label"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_icon_scale"
    )

    Column(
        modifier = modifier
            .clip(pillShape)
            .background(containerColor)
            .border(1.dp, borderColor, pillShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 9.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
            tint = iconColor,
            modifier = Modifier
                .size(19.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = tab.label,
            color = labelColor,
            fontSize = 9.sp,
            lineHeight = 11.sp,
            letterSpacing = 0.1.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}