package com.smartfood.app.screens.library

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private object LibraryTokens {
    val CanvasBg = Color(0xFFF6F3EC)
    val SurfacePaper = Color(0xFFFFFFFF)
    val SurfaceWarm = Color(0xFFF0EBE1)
    val Hairline = Color(0xFFE4DDD0)
    val ForestInk = Color(0xFF13261F)
    val LimeSignal = Color(0xFFB5E66E)
    val SageTint = Color(0xFFE6EFE8)
    val InkPrimary = Color(0xFF161A17)
    val InkSecondary = Color(0xFF626860)
    val InkTertiary = Color(0xFF91968D)
    val GoldStar = Color(0xFFD99124)

    // Macro palette
    val Carbs = Color(0xFFC78328)
    val CarbsTint = Color(0xFFFCF3E6)
    val Protein = Color(0xFF2E5E7E)
    val ProteinTint = Color(0xFFEAF2F7)
    val Fat = Color(0xFFC85A32)
    val FatTint = Color(0xFFFBECE7)
}

private val TabularStyle = TextStyle(fontFeatureSettings = "tnum")

private fun categoryAccent(category: String): Color = when (category) {
    "Grains" -> LibraryTokens.Carbs
    "Protein" -> LibraryTokens.Protein
    "Dairy" -> Color(0xFF1C7E80)
    "Fruits" -> LibraryTokens.Fat
    "Vegetables" -> Color(0xFF2A6247)
    "Nuts" -> Color(0xFF7A5638)
    "Beverages" -> Color(0xFF5B6B92)
    "Seafood" -> Color(0xFF1D6A8A)
    else -> LibraryTokens.ForestInk
}

data class LibraryFood(
    val emoji: String,
    val name: String,
    val category: String,
    val serving: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

private val libraryFoods = FoodCatalog.foods

private val categories = listOf(
    "All", "Grains", "Protein", "Dairy", "Fruits", "Vegetables",
    "Nuts", "Beverages", "Seafood", "Other"
)

private val sortModes = listOf("Default", "High Protein", "Low Cal")

private enum class LibraryScope(val label: String) {
    ALL("All"),
    FAVOURITES("Saved"),
    RECENT("Recent")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodLibraryPage(
    onFoodClick: (LibraryFood) -> Unit = {},
    onLogFood: (LibraryFood) -> Unit = {}
) {
    var search by remember { mutableStateOf("") }
    var searchFocused by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("All") }
    var sortIndex by remember { mutableIntStateOf(0) }
    var activeScope by remember { mutableStateOf(LibraryScope.ALL) }
    var selectedFood by remember { mutableStateOf<LibraryFood?>(null) }
    var selectedServings by remember { mutableIntStateOf(1) }

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var favoriteNames by remember(context) {
        mutableStateOf(FoodLibraryPreferences.favorites(context))
    }
    var recentNames by remember(context) {
        mutableStateOf(FoodLibraryPreferences.recentlyViewed(context))
    }

    val sortMode = sortModes[sortIndex]

    val filteredFoods = remember(
        search, selectedCategory, sortMode, activeScope, favoriteNames, recentNames
    ) {
        val base = libraryFoods.filter { food ->
            (selectedCategory == "All" || food.category == selectedCategory) &&
                    (search.isBlank() ||
                            food.name.contains(search, ignoreCase = true) ||
                            food.category.contains(search, ignoreCase = true)) &&
                    when (activeScope) {
                        LibraryScope.FAVOURITES -> food.name in favoriteNames
                        LibraryScope.RECENT -> food.name in recentNames
                        LibraryScope.ALL -> true
                    }
        }
        when (sortMode) {
            "High Protein" -> base.sortedByDescending { it.protein }
            "Low Cal" -> base.sortedBy { it.calories }
            else -> if (activeScope == LibraryScope.RECENT) {
                base.sortedBy { recentNames.indexOf(it.name) }
            } else {
                base
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LibraryTokens.CanvasBg)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // 1. Editorial Header + Sort Pill
            LibraryHeader(
                resultCount = filteredFoods.size,
                sortMode = sortMode,
                isCustomSort = sortIndex != 0,
                onCycleSort = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    sortIndex = (sortIndex + 1) % sortModes.size
                }
            )

            // 2. Focus-Aware Search Bar
            LibrarySearchBar(
                query = search,
                isFocused = searchFocused,
                onFocusChange = { searchFocused = it },
                onQueryChange = { search = it },
                onClear = { search = "" }
            )

            // 3. Segmented Personal Scope Control (All / Saved / Recent)
            ScopeSegmentedControl(
                activeScope = activeScope,
                savedCount = favoriteNames.size,
                recentCount = recentNames.size,
                onSelect = { scope ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    activeScope = scope
                }
            )

            // 4. Category Filter Strip
            CategoryFilterStrip(
                selectedCategory = selectedCategory,
                onSelectCategory = { category ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    selectedCategory = category
                }
            )

            // 5. Food Directory List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 2.dp, bottom = 104.dp)
            ) {
                items(filteredFoods, key = { it.name }) { food ->
                    FoodSpecCard(
                        food = food,
                        isFavorite = food.name in favoriteNames,
                        onClick = {
                            selectedFood = food
                            selectedServings = 1
                            recentNames = FoodLibraryPreferences.recordViewed(context, food.name)
                            onFoodClick(food)
                        },
                        onFavoriteClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            favoriteNames = FoodLibraryPreferences.toggleFavorite(context, food.name)
                        }
                    )
                }

                if (filteredFoods.isEmpty()) {
                    item(key = "empty_state") {
                        EmptyLibraryState(
                            scope = activeScope,
                            hasActiveQuery = search.isNotBlank() || selectedCategory != "All",
                            onReset = {
                                search = ""
                                selectedCategory = "All"
                                activeScope = LibraryScope.ALL
                                sortIndex = 0
                            }
                        )
                    }
                }
            }
        }

        // 6. Nutrition Detail Bottom Sheet
        selectedFood?.let { food ->
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { selectedFood = null },
                sheetState = sheetState,
                containerColor = LibraryTokens.SurfacePaper,
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp, bottom = 6.dp)
                            .width(38.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(LibraryTokens.Hairline)
                    )
                },
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                FoodDetailSheetContent(
                    food = food,
                    servings = selectedServings,
                    isFavorite = food.name in favoriteNames,
                    onServingsChange = { next ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedServings = next.coerceIn(1, 20)
                    },
                    onToggleFavorite = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        favoriteNames = FoodLibraryPreferences.toggleFavorite(context, food.name)
                    },
                    onLog = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLogFood(food)
                        selectedFood = null
                    },
                    onDismiss = { selectedFood = null }
                )
            }
        }
    }
}

@Composable
private fun LibraryHeader(
    resultCount: Int,
    sortMode: String,
    isCustomSort: Boolean,
    onCycleSort: () -> Unit
) {
    val sortBg by animateColorAsState(
        targetValue = if (isCustomSort) LibraryTokens.ForestInk else LibraryTokens.SurfacePaper,
        label = "sortBg"
    )
    val sortText by animateColorAsState(
        targetValue = if (isCustomSort) LibraryTokens.LimeSignal else LibraryTokens.InkPrimary,
        label = "sortText"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Food Library",
                color = LibraryTokens.InkPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp
            )
            Spacer(Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(LibraryTokens.ForestInk)
                )
                Text(
                    text = "$resultCount everyday foods · per serving",
                    style = TabularStyle,
                    color = LibraryTokens.InkSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Surface(
            onClick = onCycleSort,
            shape = RoundedCornerShape(14.dp),
            color = sortBg,
            border = BorderStroke(
                width = 1.dp,
                color = if (isCustomSort) LibraryTokens.ForestInk else LibraryTokens.Hairline
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SortGlyph(color = sortText)
                Text(
                    text = sortMode,
                    color = sortText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun LibrarySearchBar(
    query: String,
    isFocused: Boolean,
    onFocusChange: (Boolean) -> Unit,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) LibraryTokens.ForestInk else LibraryTokens.Hairline,
        label = "searchBorder"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = LibraryTokens.SurfacePaper,
        border = BorderStroke(if (isFocused) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SearchGlyph(
                color = if (isFocused) LibraryTokens.ForestInk else LibraryTokens.InkTertiary
            )
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search oats, paneer, dal, eggs...",
                        color = LibraryTokens.InkTertiary,
                        fontSize = 14.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    cursorBrush = SolidColor(LibraryTokens.ForestInk),
                    textStyle = TextStyle(
                        color = LibraryTokens.InkPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { onFocusChange(it.isFocused) }
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(LibraryTokens.SurfaceWarm)
                        .clickable(role = Role.Button, onClick = onClear)
                        .semantics { contentDescription = "Clear search" },
                    contentAlignment = Alignment.Center
                ) {
                    CloseGlyph(LibraryTokens.InkSecondary)
                }
            }
        }
    }
}

@Composable
private fun ScopeSegmentedControl(
    activeScope: LibraryScope,
    savedCount: Int,
    recentCount: Int,
    onSelect: (LibraryScope) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = LibraryTokens.SurfaceWarm,
        border = BorderStroke(1.dp, LibraryTokens.Hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            LibraryScope.entries.forEach { scope ->
                val selected = activeScope == scope
                val bg by animateColorAsState(
                    targetValue = if (selected) LibraryTokens.SurfacePaper else Color.Transparent,
                    label = "scopeBg_${scope.name}"
                )
                val badgeCount = when (scope) {
                    LibraryScope.FAVOURITES -> savedCount
                    LibraryScope.RECENT -> recentCount
                    LibraryScope.ALL -> null
                }

                Surface(
                    onClick = { onSelect(scope) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    shadowElevation = if (selected) 1.dp else 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (scope == LibraryScope.FAVOURITES) {
                            StarGlyph(
                                filled = selected,
                                color = if (selected) LibraryTokens.GoldStar else LibraryTokens.InkSecondary,
                                size = 12.dp
                            )
                            Spacer(Modifier.width(5.dp))
                        } else if (scope == LibraryScope.RECENT) {
                            ClockGlyph(
                                color = if (selected) LibraryTokens.ForestInk else LibraryTokens.InkSecondary,
                                size = 12.dp
                            )
                            Spacer(Modifier.width(5.dp))
                        }

                        Text(
                            text = scope.label,
                            color = if (selected) LibraryTokens.ForestInk else LibraryTokens.InkSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )

                        if (badgeCount != null && badgeCount > 0) {
                            Spacer(Modifier.width(5.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) LibraryTokens.SageTint
                                        else LibraryTokens.Hairline.copy(alpha = 0.7f)
                                    )
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "$badgeCount",
                                    style = TabularStyle,
                                    color = if (selected) LibraryTokens.ForestInk else LibraryTokens.InkSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterStrip(
    selectedCategory: String,
    onSelectCategory: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        items(categories, key = { it }) { category ->
            val selected = selectedCategory == category
            val accent = categoryAccent(category)
            val bg by animateColorAsState(
                targetValue = if (selected) LibraryTokens.ForestInk else LibraryTokens.SurfacePaper,
                label = "catBg_$category"
            )
            val border by animateColorAsState(
                targetValue = if (selected) LibraryTokens.ForestInk else LibraryTokens.Hairline,
                label = "catBorder_$category"
            )

            Surface(
                onClick = { onSelectCategory(category) },
                shape = CircleShape,
                color = bg,
                border = BorderStroke(1.dp, border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (category != "All") {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (selected) LibraryTokens.LimeSignal else accent)
                        )
                    }
                    Text(
                        text = category,
                        color = if (selected) LibraryTokens.LimeSignal else LibraryTokens.InkSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun FoodSpecCard(
    food: LibraryFood,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val accent = categoryAccent(food.category)
    val totalMacroKcal = ((food.protein * 4) + (food.carbs * 4) + (food.fat * 9)).coerceAtLeast(1)
    val starScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.12f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "starScale"
    )

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = LibraryTokens.SurfacePaper,
        border = BorderStroke(1.dp, LibraryTokens.Hairline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = food.emoji.ifBlank { "🍽️" },
                        fontSize = 22.sp
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = food.name,
                        color = LibraryTokens.InkPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = food.category,
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "·",
                            color = LibraryTokens.InkTertiary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = food.serving,
                            color = LibraryTokens.InkSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${food.calories}",
                            style = TabularStyle,
                            color = LibraryTokens.ForestInk,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 18.sp
                        )
                        Text(
                            text = "kcal",
                            color = LibraryTokens.InkTertiary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (isFavorite) LibraryTokens.GoldStar.copy(alpha = 0.14f)
                                else LibraryTokens.CanvasBg
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Button,
                                onClick = onFavoriteClick
                            )
                            .semantics {
                                contentDescription = if (isFavorite) "Remove from saved" else "Save food"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.scale(starScale)) {
                            StarGlyph(
                                filled = isFavorite,
                                color = if (isFavorite) LibraryTokens.GoldStar else LibraryTokens.InkTertiary,
                                size = 16.dp
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        Modifier
                            .weight((food.protein * 4f / totalMacroKcal).coerceAtLeast(0.04f))
                            .fillMaxHeight()
                            .background(LibraryTokens.Protein)
                    )
                    Box(
                        Modifier
                            .weight((food.carbs * 4f / totalMacroKcal).coerceAtLeast(0.04f))
                            .fillMaxHeight()
                            .background(LibraryTokens.Carbs)
                    )
                    Box(
                        Modifier
                            .weight((food.fat * 9f / totalMacroKcal).coerceAtLeast(0.04f))
                            .fillMaxHeight()
                            .background(LibraryTokens.Fat)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MacroInlineTag("P", "${food.protein}g", LibraryTokens.Protein)
                        MacroInlineTag("C", "${food.carbs}g", LibraryTokens.Carbs)
                        MacroInlineTag("F", "${food.fat}g", LibraryTokens.Fat)
                    }
                    Text(
                        text = "Inspect →",
                        color = LibraryTokens.InkTertiary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroInlineTag(label: String, value: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$label $value",
            style = TabularStyle,
            color = LibraryTokens.InkSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun FoodDetailSheetContent(
    food: LibraryFood,
    servings: Int,
    isFavorite: Boolean,
    onServingsChange: (Int) -> Unit,
    onToggleFavorite: () -> Unit,
    onLog: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = categoryAccent(food.category)

    val animatedCalories by animateIntAsState(
        targetValue = food.calories * servings,
        animationSpec = tween(220),
        label = "animCal"
    )
    val animatedProtein by animateIntAsState(
        targetValue = food.protein * servings,
        animationSpec = tween(220),
        label = "animPro"
    )
    val animatedCarbs by animateIntAsState(
        targetValue = food.carbs * servings,
        animationSpec = tween(220),
        label = "animCarb"
    )
    val animatedFat by animateIntAsState(
        targetValue = food.fat * servings,
        animationSpec = tween(220),
        label = "animFat"
    )

    val proteinKcal = food.protein * 4f
    val carbsKcal = food.carbs * 4f
    val fatKcal = food.fat * 9f
    val totalMacroKcal = (proteinKcal + carbsKcal + fatKcal).coerceAtLeast(1f)

    val proteinPct = ((proteinKcal / totalMacroKcal) * 100).toInt()
    val carbsPct = ((carbsKcal / totalMacroKcal) * 100).toInt()
    val fatPct = (100 - proteinPct - carbsPct).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Sheet Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = food.emoji.ifBlank { "🍽️" }, fontSize = 26.sp)
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = food.name,
                    color = LibraryTokens.InkPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = food.category,
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = food.serving,
                        color = LibraryTokens.InkSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Surface(
                onClick = onToggleFavorite,
                shape = CircleShape,
                color = if (isFavorite) LibraryTokens.GoldStar.copy(alpha = 0.15f) else LibraryTokens.CanvasBg,
                border = BorderStroke(1.dp, if (isFavorite) LibraryTokens.GoldStar.copy(alpha = 0.35f) else LibraryTokens.Hairline)
            ) {
                Box(
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    StarGlyph(
                        filled = isFavorite,
                        color = if (isFavorite) LibraryTokens.GoldStar else LibraryTokens.InkSecondary,
                        size = 18.dp
                    )
                }
            }
        }

        // Visual Energy & Macro Split Panel
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = LibraryTokens.CanvasBg,
            border = BorderStroke(1.dp, LibraryTokens.Hairline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                Box(
                    modifier = Modifier.size(96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MacroDonutChart(
                        proteinFraction = proteinKcal / totalMacroKcal,
                        carbsFraction = carbsKcal / totalMacroKcal,
                        fatFraction = fatKcal / totalMacroKcal,
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$animatedCalories",
                            style = TabularStyle,
                            color = LibraryTokens.ForestInk,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp
                        )
                        Text(
                            text = "kcal",
                            color = LibraryTokens.InkSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MacroBreakdownRow(
                        label = "Protein",
                        grams = animatedProtein,
                        percent = proteinPct,
                        color = LibraryTokens.Protein,
                        tint = LibraryTokens.ProteinTint
                    )
                    MacroBreakdownRow(
                        label = "Carbs",
                        grams = animatedCarbs,
                        percent = carbsPct,
                        color = LibraryTokens.Carbs,
                        tint = LibraryTokens.CarbsTint
                    )
                    MacroBreakdownRow(
                        label = "Fat",
                        grams = animatedFat,
                        percent = fatPct,
                        color = LibraryTokens.Fat,
                        tint = LibraryTokens.FatTint
                    )
                }
            }
        }

        // Serving Selector Row + Quick Presets
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Servings",
                    color = LibraryTokens.InkPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1, 2, 3).forEach { preset ->
                        val active = servings == preset
                        Surface(
                            onClick = { onServingsChange(preset) },
                            shape = CircleShape,
                            color = if (active) LibraryTokens.ForestInk else LibraryTokens.CanvasBg,
                            border = BorderStroke(
                                1.dp,
                                if (active) LibraryTokens.ForestInk else LibraryTokens.Hairline
                            )
                        ) {
                            Text(
                                text = "${preset}×",
                                style = TabularStyle,
                                color = if (active) LibraryTokens.LimeSignal else LibraryTokens.InkSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LibraryTokens.CanvasBg,
                border = BorderStroke(1.dp, LibraryTokens.Hairline)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = { onServingsChange(servings - 1) },
                        enabled = servings > 1,
                        shape = RoundedCornerShape(10.dp),
                        color = if (servings > 1) LibraryTokens.SurfacePaper else Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            MinusGlyph(
                                color = if (servings > 1) LibraryTokens.ForestInk else LibraryTokens.InkTertiary
                            )
                        }
                    }

                    Text(
                        text = "$servings",
                        style = TabularStyle,
                        color = LibraryTokens.InkPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.widthIn(min = 24.dp),
                    )

                    Surface(
                        onClick = { onServingsChange(servings + 1) },
                        enabled = servings < 20,
                        shape = RoundedCornerShape(10.dp),
                        color = LibraryTokens.SurfacePaper
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            PlusGlyph(color = LibraryTokens.ForestInk)
                        }
                    }
                }
            }
        }

        // Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onDismiss,
                shape = RoundedCornerShape(16.dp),
                color = LibraryTokens.CanvasBg,
                border = BorderStroke(1.dp, LibraryTokens.Hairline)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Close",
                        color = LibraryTokens.InkSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Surface(
                onClick = onLog,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = LibraryTokens.ForestInk
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Log this food · $animatedCalories kcal",
                        style = TabularStyle,
                        color = LibraryTokens.LimeSignal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Text(
            text = "Nutrition values are approximate per standard serving.",
            color = LibraryTokens.InkTertiary,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun MacroBreakdownRow(
    label: String,
    grams: Int,
    percent: Int,
    color: Color,
    tint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                color = LibraryTokens.InkPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${grams}g",
                style = TabularStyle,
                color = LibraryTokens.InkPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(tint)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "$percent%",
                    style = TabularStyle,
                    color = color,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MacroDonutChart(
    proteinFraction: Float,
    carbsFraction: Float,
    fatFraction: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 10.dp.toPx()
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)
        val gapDegrees = 5f

        val segments = listOf(
            proteinFraction to LibraryTokens.Protein,
            carbsFraction to LibraryTokens.Carbs,
            fatFraction to LibraryTokens.Fat
        ).filter { it.first > 0.01f }

        val totalGap = gapDegrees * segments.size
        val usableSweep = (360f - totalGap).coerceAtLeast(180f)
        var startAngle = -90f

        segments.forEach { (fraction, color) ->
            val sweep = (fraction * usableSweep).coerceAtLeast(4f)
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            startAngle += sweep + gapDegrees
        }
    }
}

@Composable
private fun EmptyLibraryState(
    scope: LibraryScope,
    hasActiveQuery: Boolean,
    onReset: () -> Unit
) {
    val (title, subtitle) = when {
        hasActiveQuery -> "No matching foods" to "Try a different keyword or clear your active filters."
        scope == LibraryScope.FAVOURITES -> "No saved foods yet" to "Tap the star on any item to keep your go-to foods pinned here."
        scope == LibraryScope.RECENT -> "No recently viewed foods" to "Foods you inspect will appear here for quick logging."
        else -> "Library is empty" to "Reset filters to browse all available foods."
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(LibraryTokens.SurfacePaper.copy(alpha = 0.72f))
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRoundRect(
                color = LibraryTokens.Hairline,
                cornerRadius = CornerRadius(20.dp.toPx()),
                style = Stroke(
                    width = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                )
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                color = LibraryTokens.InkPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = LibraryTokens.InkSecondary,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                onClick = onReset,
                shape = RoundedCornerShape(12.dp),
                color = LibraryTokens.ForestInk
            ) {
                Text(
                    text = "Show all foods",
                    color = LibraryTokens.LimeSignal,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchGlyph(color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val stroke = 1.8.dp.toPx()
        val r = size.minDimension * 0.34f
        val c = Offset(size.width * 0.42f, size.height * 0.42f)
        drawCircle(color, r, c, style = Stroke(stroke))
        drawLine(
            color = color,
            start = Offset(c.x + r * 0.72f, c.y + r * 0.72f),
            end = Offset(size.width * 0.9f, size.height * 0.9f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun CloseGlyph(color: Color) {
    Canvas(Modifier.size(9.dp)) {
        val stroke = 1.6.dp.toPx()
        drawLine(color, Offset(0f, 0f), Offset(size.width, size.height), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width, 0f), Offset(0f, size.height), stroke, StrokeCap.Round)
    }
}

@Composable
private fun SortGlyph(color: Color) {
    Canvas(Modifier.size(14.dp)) {
        val stroke = 1.6.dp.toPx()
        drawLine(color, Offset(1f, size.height * 0.22f), Offset(size.width - 1f, size.height * 0.22f), stroke, StrokeCap.Round)
        drawLine(color, Offset(3f, size.height * 0.52f), Offset(size.width * 0.72f, size.height * 0.52f), stroke, StrokeCap.Round)
        drawLine(color, Offset(5f, size.height * 0.82f), Offset(size.width * 0.48f, size.height * 0.82f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun StarGlyph(filled: Boolean, color: Color, size: Dp) {
    Canvas(Modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension * 0.46f
        val innerR = outerR * 0.44f
        val path = Path()
        for (i in 0 until 10) {
            val angle = (-90.0 + i * 36.0) * PI / 180.0
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        if (filled) {
            drawPath(path, color = color, style = Fill)
        } else {
            drawPath(path, color = color, style = Stroke(width = 1.5.dp.toPx()))
        }
    }
}

@Composable
private fun ClockGlyph(color: Color, size: Dp) {
    Canvas(Modifier.size(size)) {
        val stroke = 1.4.dp.toPx()
        val r = this.size.minDimension * 0.42f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(color, r, c, style = Stroke(stroke))
        drawLine(color, c, Offset(c.x, c.y - r * 0.55f), stroke, StrokeCap.Round)
        drawLine(color, c, Offset(c.x + r * 0.45f, c.y + r * 0.15f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun PlusGlyph(color: Color) {
    Canvas(Modifier.size(12.dp)) {
        val stroke = 1.8.dp.toPx()
        val midX = size.width / 2f
        val midY = size.height / 2f
        drawLine(color, Offset(midX, 1f), Offset(midX, size.height - 1f), stroke, StrokeCap.Round)
        drawLine(color, Offset(1f, midY), Offset(size.width - 1f, midY), stroke, StrokeCap.Round)
    }
}

@Composable
private fun MinusGlyph(color: Color) {
    Canvas(Modifier.size(12.dp)) {
        val stroke = 1.8.dp.toPx()
        val midY = size.height / 2f
        drawLine(color, Offset(1f, midY), Offset(size.width - 1f, midY), stroke, StrokeCap.Round)
    }
}
