package com.smartfood.app.navigation

import android.widget.Toast

import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.smartfood.app.data.model.Food
import com.smartfood.app.data.model.Meal
import com.smartfood.app.data.repository.SharedPreferencesMealRepository
import java.time.Instant
import java.util.UUID
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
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
import com.smartfood.app.screens.auth.LoginPage
import com.smartfood.app.screens.devices.DeviceManagementPage
import com.smartfood.app.screens.library.FoodLibraryPage
import com.smartfood.app.screens.meals.AddMealPage
import com.smartfood.app.screens.meals.MealHistoryPage
import com.smartfood.app.screens.meals.MealDetailPage
import com.smartfood.app.screens.overview.OverviewPage
import com.smartfood.app.screens.profile.ProfilePage
import com.smartfood.app.screens.settings.SettingsPage
private object NavPalette {
    val CanvasBg = Color(0xFFF6F2EA)
    val DockSurface = Color(0xFFFFFDF9)
    val DockBorder = Color(0xFFE6DEC9)
    val ForestDeep = Color(0xFF153326)
    val ForestRing = Color(0xFF285540)
    val LimeAccent = Color(0xFFA6E064)
    val Terracotta = Color(0xFFD65A47)
    val TerracottaBorder = Color(0x33FFFFFF)
    val InkMuted = Color(0xFF676E64)
}
private object Routes {
    const val Login = "login"
    const val Overview = "overview"
    const val Meals = "meals"
    const val Library = "library"
    const val Analytics = "analytics"
    const val Devices = "devices"
    const val Settings = "settings"
    const val Profile = "profile"
    const val MealDetailArg = "mealId"
    const val MealDetailPattern = "meal_detail/{$MealDetailArg}"
    fun mealDetail(id: String) = "meal_detail/$id"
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
private val tabIndexByRoute: Map<String, Int> =
    navTabs.mapIndexed { index, tab -> tab.route to index }.toMap()
@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val mealRepository = remember(context) { SharedPreferencesMealRepository(context) }
    var loggedMeals by remember { mutableStateOf(mealRepository.getMeals()) }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.Overview
    val showBottomChrome = currentRoute != Routes.Login && currentRoute != Routes.AddMealPattern && currentRoute != Routes.Profile && currentRoute != Routes.MealDetailPattern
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
            navController.currentBackStackEntry?.savedStateHandle?.set("prefill_food_name", null as String?)
            navController.navigate(Routes.addMeal(mealType)) {
                launchSingleTop = true
            }
        }
    }
    val openAddMealWithFood = remember(navController) {
        { mealType: String, foodName: String ->
            navController.currentBackStackEntry?.savedStateHandle?.set("prefill_food_name", foodName)
            navController.navigate(Routes.addMeal(mealType)) {
                launchSingleTop = true
            }
        }
    }
    val openMealDetail = remember(navController) {
        { mealId: String -> navController.navigate(Routes.mealDetail(mealId)) { launchSingleTop = true } }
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
                enter = fadeIn(tween(180)) + scaleIn(
                    initialScale = 0.86f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
                exit = fadeOut(tween(120)) + scaleOut(
                    targetScale = 0.88f,
                    animationSpec = tween(120)
                )
            ) {
                LogMealActionPill(onClick = { openAddMeal("Snack") })
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomChrome,
                enter = fadeIn(tween(200)) + slideInVertically(
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    initialOffsetY = { it / 2 }
                ),
                exit = fadeOut(tween(140)) + slideOutVertically(
                    animationSpec = tween(160, easing = FastOutSlowInEasing),
                    targetOffsetY = { it / 2 }
                )
            ) {
                FloatingNavDock(
                    tabs = navTabs,
                    currentRoute = currentRoute,
                    onTabSelected = navigateToTab
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Login,
            enterTransition = {
                val fromIndex = tabIndexByRoute[initialState.destination.route]
                val toIndex = tabIndexByRoute[targetState.destination.route]
                if (fromIndex != null && toIndex != null && fromIndex != toIndex) {
                    val direction = if (toIndex > fromIndex) 1 else -1
                    slideInHorizontally(
                        animationSpec = tween(240, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth -> (fullWidth * 0.06f * direction).toInt() }
                    ) + fadeIn(tween(200))
                } else {
                    fadeIn(tween(180))
                }
            },
            exitTransition = {
                val fromIndex = tabIndexByRoute[initialState.destination.route]
                val toIndex = tabIndexByRoute[targetState.destination.route]
                if (fromIndex != null && toIndex != null && fromIndex != toIndex) {
                    val direction = if (toIndex > fromIndex) -1 else 1
                    slideOutHorizontally(
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> (fullWidth * 0.06f * direction).toInt() }
                    ) + fadeOut(tween(150))
                } else {
                    fadeOut(tween(140))
                }
            },
            popEnterTransition = {
                val fromIndex = tabIndexByRoute[initialState.destination.route]
                val toIndex = tabIndexByRoute[targetState.destination.route]
                if (fromIndex != null && toIndex != null && fromIndex != toIndex) {
                    val direction = if (toIndex > fromIndex) 1 else -1
                    slideInHorizontally(
                        animationSpec = tween(240, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth -> (fullWidth * 0.06f * direction).toInt() }
                    ) + fadeIn(tween(200))
                } else {
                    fadeIn(tween(180))
                }
            },
            popExitTransition = {
                val fromIndex = tabIndexByRoute[initialState.destination.route]
                val toIndex = tabIndexByRoute[targetState.destination.route]
                if (fromIndex != null && toIndex != null && fromIndex != toIndex) {
                    val direction = if (toIndex > fromIndex) -1 else 1
                    slideOutHorizontally(
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> (fullWidth * 0.06f * direction).toInt() }
                    ) + fadeOut(tween(150))
                } else {
                    fadeOut(tween(140))
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.Login) {
                LoginPage(
                    onContinueAsGuest = {
                        navController.navigate(Routes.Overview) {
                            popUpTo(Routes.Login) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onAuthNotConfigured = {
                        Toast.makeText(
                            context,
                            "Authentication is not connected yet. You can continue as a guest.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                )
            }
            composable(Routes.Overview) {
                OverviewPage(
                    loggedMeals = loggedMeals,
                    onViewAllMeals = { navigateToTab(Routes.Meals) },
                    onMealClick = { value ->
                        if (loggedMeals.any { it.id == value }) openMealDetail(value) else openAddMeal(value)
                    }
                )
            }
            composable(Routes.Meals) {
                MealHistoryPage(
                    loggedMeals = loggedMeals,
                    onMealClick = openMealDetail,
                    onAddMeal = { openAddMeal("Breakfast") }
                )
            }
            composable(
                route = Routes.MealDetailPattern,
                arguments = listOf(navArgument(Routes.MealDetailArg) { type = NavType.StringType })
            ) { entry ->
                val mealId = entry.arguments?.getString(Routes.MealDetailArg)
                val meal = loggedMeals.firstOrNull { it.id == mealId }
                MealDetailPage(
                    meal = meal,
                    onBack = { navController.popBackStack() },
                    onDelete = {
                        if (mealId != null) {
                            mealRepository.deleteMeal(mealId)
                            loggedMeals = mealRepository.getMeals()
                        }
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.Library) {
                FoodLibraryPage(
                    onLogFood = { food -> openAddMealWithFood("Breakfast", food.name) }
                )
            }
            composable(Routes.Analytics) {
                AnalyticsPage()
            }
            composable(Routes.Devices) {
                DeviceManagementPage()
            }
            composable(Routes.Settings) {
                SettingsPage(
                    onOpenProfile = openProfile,
                    onLogout = {
                        navController.navigate(Routes.Login) {
                            popUpTo(Routes.Overview) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(
                route = Routes.Profile,
                enterTransition = {
                    slideInHorizontally(
                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth -> fullWidth / 5 }
                    ) + fadeIn(tween(200))
                },
                exitTransition = {
                    slideOutHorizontally(
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> -fullWidth / 12 }
                    ) + fadeOut(tween(150))
                },
                popEnterTransition = {
                    slideInHorizontally(
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        initialOffsetX = { fullWidth -> -fullWidth / 12 }
                    ) + fadeIn(tween(180))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> fullWidth / 5 }
                    ) + fadeOut(tween(180))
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
                    slideInVertically(
                        animationSpec = tween(280, easing = FastOutSlowInEasing),
                        initialOffsetY = { fullHeight -> fullHeight / 5 }
                    ) + fadeIn(tween(220))
                },
                exitTransition = {
                    fadeOut(tween(160))
                },
                popEnterTransition = {
                    fadeIn(tween(180))
                },
                popExitTransition = {
                    slideOutVertically(
                        animationSpec = tween(240, easing = FastOutSlowInEasing),
                        targetOffsetY = { fullHeight -> fullHeight / 5 }
                    ) + fadeOut(tween(180))
                }
            ) { entry ->
                val initialMealType = entry.arguments?.getString(Routes.AddMealArg) ?: "Breakfast"
                val initialFoodName = navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.get<String>("prefill_food_name")
                AddMealPage(
                    initialMealType = initialMealType,
                    initialFoodName = initialFoodName,
                    onBack = { navController.popBackStack() },
                    onSaveMeal = { draft ->
                        val food = Food(
                            id = UUID.randomUUID().toString(),
                            name = draft.food.name,
                            caloriesPerServing = draft.food.calories,
                            proteinGrams = draft.food.protein.toDouble(),
                            carbsGrams = draft.food.carbs.toDouble(),
                            fatGrams = draft.food.fat.toDouble(),
                            servings = draft.servings
                        )
                        mealRepository.addMeal(
                            Meal(
                                id = UUID.randomUUID().toString(),
                                name = draft.mealType,
                                foods = listOf(food),
                                loggedAt = Instant.now()
                            )
                        )
                        loggedMeals = mealRepository.getMeals()
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
@Composable
private fun LogMealActionPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "fab_press_scale"
    )
    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        shape = CircleShape,
        color = NavPalette.Terracotta,
        border = BorderStroke(1.dp, NavPalette.TerracottaBorder),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Log Meal",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.15.sp
            )
        }
    }
}
@Composable
private fun FloatingNavDock(
    tabs: List<NavTab>,
    currentRoute: String,
    onTabSelected: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val fadeBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                NavPalette.CanvasBg.copy(alpha = 0.88f),
                NavPalette.CanvasBg
            )
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(fadeBrush)
            .navigationBarsPadding()
            .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            color = NavPalette.DockSurface,
            border = BorderStroke(1.dp, NavPalette.DockBorder),
            shadowElevation = 10.dp,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    key(tab.route) {
                        val isSelected = currentRoute == tab.route
                        val onClick = remember(tab.route, onTabSelected) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTabSelected(tab.route)
                            }
                        }
                        DockNavItem(
                            tab = tab,
                            isSelected = isSelected,
                            onClick = onClick
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun DockNavItem(
    tab: NavTab,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) NavPalette.ForestDeep else Color.Transparent,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "dock_container"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) NavPalette.ForestRing else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "dock_border"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) NavPalette.LimeAccent else NavPalette.InkMuted,
        animationSpec = tween(durationMillis = 180),
        label = "dock_icon"
    )
    val pressScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.92f
            isSelected -> 1.02f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_scale"
    )
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .semantics {
                role = Role.Tab
                selected = isSelected
                contentDescription = tab.label
            }
            .clip(CircleShape)
            .background(containerColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .defaultMinSize(minWidth = 40.dp, minHeight = 42.dp)
            .padding(
                horizontal = if (isSelected) 14.dp else 10.dp,
                vertical = 10.dp
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(tween(180)) + expandHorizontally(
                animationSpec = tween(200, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Start
            ),
            exit = fadeOut(tween(100)) + shrinkHorizontally(
                animationSpec = tween(160, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Start
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = tab.label,
                    color = Color.White,
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 0.1.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
