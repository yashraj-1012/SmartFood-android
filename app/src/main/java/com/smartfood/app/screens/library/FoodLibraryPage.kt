package com.smartfood.app.screens.library

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object LibraryTokens {
    val CanvasBg = Color(0xFFF6F3EC)
    val SurfacePaper = Color(0xFFFFFFFF)
    val Hairline = Color(0xFFE4DDD0)
    val ForestInk = Color(0xFF13261F)
    val LimeSignal = Color(0xFFB5E66E)
    val SageTint = Color(0xFFE6EFE8)
    val InkPrimary = Color(0xFF161A17)
    val InkSecondary = Color(0xFF666B63)
    val InkTertiary = Color(0xFF91968D)
    val Carbs = Color(0xFFC78328)
    val Protein = Color(0xFF2E5E7E)
    val Fat = Color(0xFFC85A32)
}

private val TabularStyle = TextStyle(fontFeatureSettings = "tnum")

private fun categoryAccent(category: String): Color = when (category) {
    "Grains" -> LibraryTokens.Carbs
    "Protein" -> LibraryTokens.Protein
    "Dairy" -> Color(0xFF1C7E80)
    "Fruits" -> LibraryTokens.Fat
    "Vegetables" -> Color(0xFF2A6247)
    "Nuts" -> Color(0xFF7A5638)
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

@Composable
fun FoodLibraryPage(
    onFoodClick: (LibraryFood) -> Unit = {},
    onLogFood: (LibraryFood) -> Unit = {}
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var sortIndex by remember { mutableIntStateOf(0) }
    var selectedFood by remember { mutableStateOf<LibraryFood?>(null) }
    var selectedServings by remember { mutableIntStateOf(1) }
    var libraryFilter by remember { mutableStateOf("All foods") }
    val context = LocalContext.current
    var favoriteNames by remember(context) {
        mutableStateOf(FoodLibraryPreferences.favorites(context))
    }
    var recentNames by remember(context) {
        mutableStateOf(FoodLibraryPreferences.recentlyViewed(context))
    }

    val sortMode = sortModes[sortIndex]

    val filteredFoods = remember(search, selectedCategory, sortMode, libraryFilter, favoriteNames, recentNames) {
        val base = libraryFoods.filter { food ->
            (selectedCategory == "All" || food.category == selectedCategory) &&
                    (search.isBlank() ||
                            food.name.contains(search, ignoreCase = true) ||
                            food.category.contains(search, ignoreCase = true)) &&
                    when (libraryFilter) {
                        "Favourites" -> food.name in favoriteNames
                        "Recently viewed" -> food.name in recentNames
                        else -> true
                    }
        }
        when (sortMode) {
            "High Protein" -> base.sortedByDescending { it.protein }
            "Low Cal" -> base.sortedBy { it.calories }
            else -> if (libraryFilter == "Recently viewed") {
                base.sortedBy { recentNames.indexOf(it.name) }
            } else base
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
            Spacer(Modifier.height(2.dp))

            // 1. Compact Header + Sort Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Food Library",
                        color = LibraryTokens.InkPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.6).sp
                    )
                    Text(
                        text = "${filteredFoods.size} everyday foods · Per serving",
                        style = TabularStyle,
                        color = LibraryTokens.InkSecondary,
                        fontSize = 12.sp
                    )
                }

                Surface(
                    onClick = { sortIndex = (sortIndex + 1) % sortModes.size },
                    shape = RoundedCornerShape(12.dp),
                    color = if (sortIndex == 0) LibraryTokens.SurfacePaper else LibraryTokens.ForestInk,
                    border = BorderStroke(1.dp, if (sortIndex == 0) LibraryTokens.Hairline else LibraryTokens.ForestInk)
                ) {
                    Text(
                        text = "Sort: $sortMode",
                        color = if (sortIndex == 0) LibraryTokens.InkPrimary else LibraryTokens.LimeSignal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // 2. Minimal Search Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = LibraryTokens.SurfacePaper,
                border = BorderStroke(1.dp, LibraryTokens.Hairline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SearchGlyph(LibraryTokens.InkTertiary)
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (search.isEmpty()) {
                            Text(
                                text = "Search oats, paneer, dal...",
                                color = LibraryTokens.InkTertiary,
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = search,
                            onValueChange = { search = it },
                            singleLine = true,
                            cursorBrush = SolidColor(LibraryTokens.ForestInk),
                            textStyle = TextStyle(color = LibraryTokens.InkPrimary, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (search.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(LibraryTokens.CanvasBg)
                                .clickable(role = Role.Button) { search = "" },
                            contentAlignment = Alignment.Center
                        ) {
                            CloseGlyph(LibraryTokens.InkSecondary)
                        }
                    }
                }
            }

            // 3. Category Filter Strip
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    val selected = selectedCategory == category
                    val accent = categoryAccent(category)
                    val bg by animateColorAsState(
                        targetValue = if (selected) LibraryTokens.ForestInk else LibraryTokens.SurfacePaper,
                        label = "cat_$category"
                    )
                    Surface(
                        onClick = { selectedCategory = category },
                        shape = CircleShape,
                        color = bg,
                        border = BorderStroke(1.dp, if (selected) LibraryTokens.ForestInk else LibraryTokens.Hairline)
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
                                        .background(if (selected) LibraryTokens.LimeSignal else accent, CircleShape)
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

            // Personal lists: all foods, favourites and recent views.
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All foods", "Favourites", "Recently viewed")) { filter ->
                    val selected = libraryFilter == filter
                    Surface(
                        onClick = { libraryFilter = filter },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) LibraryTokens.SageTint else LibraryTokens.SurfacePaper,
                        border = BorderStroke(1.dp, if (selected) LibraryTokens.ForestInk else LibraryTokens.Hairline)
                    ) {
                        Text(
                            text = when (filter) {
                                "Favourites" -> "★ Favourites"
                                "Recently viewed" -> "◷ Recently viewed"
                                else -> "All foods"
                            },
                            color = if (selected) LibraryTokens.ForestInk else LibraryTokens.InkSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // 4. Food Directory List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                items(filteredFoods, key = { it.name }) { food ->
                    FoodLedgerCard(
                        food = food,
                        isFavorite = food.name in favoriteNames,
                        onClick = {
                            selectedFood = food
                            selectedServings = 1
                            recentNames = FoodLibraryPreferences.recordViewed(context, food.name)
                            onFoodClick(food)
                        },
                        onFavoriteClick = {
                            favoriteNames = FoodLibraryPreferences.toggleFavorite(context, food.name)
                        }
                    )
                }

                if (filteredFoods.isEmpty()) {
                    item {
                        EmptyLibraryState(
                            onReset = {
                                search = ""
                                selectedCategory = "All"
                                libraryFilter = "All foods"
                                sortIndex = 0
                            }
                        )
                    }
                }
            }
        }
        selectedFood?.let { food ->
            AlertDialog(
                onDismissRequest = { selectedFood = null },
                title = {
                    Text(text = food.name, color = LibraryTokens.InkPrimary, fontWeight = FontWeight.Bold)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Serving size: ${food.serving}", color = LibraryTokens.InkSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Servings", fontWeight = FontWeight.SemiBold)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(
                                    onClick = { selectedServings = (selectedServings - 1).coerceAtLeast(1) },
                                    shape = CircleShape,
                                    color = LibraryTokens.SageTint
                                ) {
                                    Text("−", modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), fontSize = 18.sp)
                                }
                                Text("$selectedServings", style = TabularStyle, fontWeight = FontWeight.Bold)
                                Surface(
                                    onClick = { selectedServings = (selectedServings + 1).coerceAtMost(20) },
                                    shape = CircleShape,
                                    color = LibraryTokens.SageTint
                                ) {
                                    Text("+", modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), fontSize = 18.sp)
                                }
                            }
                        }
                        Text(
                            text = "${food.calories * selectedServings} kcal",
                            color = LibraryTokens.ForestInk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text("Protein: ${food.protein * selectedServings} g")
                        Text("Carbohydrates: ${food.carbs * selectedServings} g")
                        Text("Fat: ${food.fat * selectedServings} g")
                        Text("Nutrition values are approximate.", color = LibraryTokens.InkTertiary, fontSize = 11.sp)
                    }
                },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { selectedFood = null }) { Text("Close") }
                        TextButton(onClick = {
                            onLogFood(food)
                            selectedFood = null
                        }) { Text("Log this food") }
                    }
                },
                containerColor = LibraryTokens.SurfacePaper
            )
        }
    }
}

@Composable
private fun FoodLedgerCard(
    food: LibraryFood,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val accent = categoryAccent(food.category)
    val totalMacroKcal = ((food.protein * 4) + (food.carbs * 4) + (food.fat * 9)).coerceAtLeast(1)

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = LibraryTokens.SurfacePaper,
        border = BorderStroke(1.dp, LibraryTokens.Hairline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = food.name,
                            color = LibraryTokens.InkPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = food.category,
                                color = accent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = food.serving,
                        color = LibraryTokens.InkSecondary,
                        fontSize = 11.sp
                    )
                }

                Spacer(Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isFavorite) "★" else "☆",
                        color = if (isFavorite) Color(0xFFD18B22) else LibraryTokens.InkTertiary,
                        fontSize = 23.sp,
                        modifier = Modifier
                            .clickable(role = Role.Button, onClick = onFavoriteClick)
                            .padding(horizontal = 7.dp, vertical = 1.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = LibraryTokens.SageTint
                    ) {
                        Text(
                            text = "${food.calories} kcal",
                            style = TabularStyle,
                            color = LibraryTokens.ForestInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Proportional Macro Bar + Inline Grams
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(Modifier.weight((food.carbs * 4f / totalMacroKcal).coerceAtLeast(0.05f)).fillMaxHeight().background(LibraryTokens.Carbs))
                    Box(Modifier.weight((food.protein * 4f / totalMacroKcal).coerceAtLeast(0.05f)).fillMaxHeight().background(LibraryTokens.Protein))
                    Box(Modifier.weight((food.fat * 9f / totalMacroKcal).coerceAtLeast(0.05f)).fillMaxHeight().background(LibraryTokens.Fat))
                }
                Text(
                    text = "C ${food.carbs}g · P ${food.protein}g · F ${food.fat}g",
                    style = TabularStyle,
                    color = LibraryTokens.InkTertiary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun EmptyLibraryState(onReset: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(LibraryTokens.SurfacePaper.copy(alpha = 0.65f))
            .clickable(role = Role.Button, onClick = onReset)
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRoundRect(
                color = LibraryTokens.Fat.copy(alpha = 0.45f),
                cornerRadius = CornerRadius(18.dp.toPx()),
                style = Stroke(1.25.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("No matching foods", color = LibraryTokens.InkPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Try clearing your search or category filter.", color = LibraryTokens.InkSecondary, fontSize = 12.sp)
            }
            Spacer(Modifier.width(10.dp))
            Surface(shape = RoundedCornerShape(9.dp), color = LibraryTokens.Fat) {
                Text("Reset", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
    }
}

// ── Lightweight Vector Glyphs ────────────────────────────────────────────────

@Composable
private fun SearchGlyph(color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val stroke = 1.8.dp.toPx()
        val r = size.minDimension * 0.34f
        val c = Offset(size.width * 0.42f, size.height * 0.42f)
        drawCircle(color, r, c, style = Stroke(stroke))
        drawLine(color, Offset(c.x + r * 0.72f, c.y + r * 0.72f), Offset(size.width * 0.9f, size.height * 0.9f), stroke, StrokeCap.Round)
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