package com.smartfood.app.screens.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object LibraryPalette {
    val CanvasTop = Color(0xFFF9F4EC)
    val Background = Color(0xFFF5EFE6)
    val Card = Color(0xFFFFFCF7)
    val Forest = Color(0xFF17382B)
    val Green = Color(0xFF2B5B46)
    val Lime = Color(0xFFA8E063)
    val Sage = Color(0xFFE4EFE6)
    val Ink = Color(0xFF1E241F)
    val Muted = Color(0xFF6B7066)
    val Border = Color(0xFFE7DEC9)
    val Accent = Color(0xFFD65A47)

    val ProteinAccent = Color(0xFF346A8E)
    val ProteinTint = Color(0xFFE3EFF7)
    val CarbsAccent = Color(0xFFD9822B)
    val CarbsTint = Color(0xFFFCF0DF)
    val FatAccent = Color(0xFFD65A47)
    val FatTint = Color(0xFFFCE8E4)
}

private data class CategoryStyle(val bg: Color, val fg: Color)

private fun categoryStyle(category: String): CategoryStyle = when (category) {
    "Grains" -> CategoryStyle(Color(0xFFFCF0DF), Color(0xFFB5691C))
    "Protein" -> CategoryStyle(Color(0xFFE3EFF7), Color(0xFF2B5D80))
    "Dairy" -> CategoryStyle(Color(0xFFE6F4F3), Color(0xFF1F7A76))
    "Fruits" -> CategoryStyle(Color(0xFFFCE8E4), Color(0xFFC24D3B))
    "Vegetables" -> CategoryStyle(Color(0xFFE4EFE6), Color(0xFF24573E))
    "Nuts" -> CategoryStyle(Color(0xFFF3ECE4), Color(0xFF6E4B32))
    else -> CategoryStyle(LibraryPalette.Sage, LibraryPalette.Forest)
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

private val libraryFoods = listOf(
    LibraryFood("🥣", "Rolled oats", "Grains", "40 g · dry", 150, 5, 27, 3),
    LibraryFood("🍚", "Cooked rice", "Grains", "1 cup · 158 g", 205, 4, 45, 0),
    LibraryFood("🫓", "Whole wheat roti", "Grains", "1 medium · 40 g", 120, 3, 22, 3),
    LibraryFood("🍲", "Moong dal", "Protein", "1 bowl · 150 g", 165, 11, 26, 2),
    LibraryFood("🥛", "Cow milk", "Dairy", "250 ml", 122, 8, 12, 5),
    LibraryFood("🧀", "Paneer", "Protein", "100 g", 265, 18, 4, 20),
    LibraryFood("🍌", "Banana", "Fruits", "1 medium · 118 g", 105, 1, 27, 0),
    LibraryFood("🍎", "Apple", "Fruits", "1 medium · 180 g", 95, 0, 25, 0),
    LibraryFood("🥦", "Broccoli", "Vegetables", "100 g", 34, 3, 7, 0),
    LibraryFood("🥜", "Almonds", "Nuts", "10 pieces · 12 g", 70, 3, 3, 6)
)

@Composable
fun FoodLibraryPage(
    onFoodClick: (LibraryFood) -> Unit = {}
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = remember {
        listOf("All", "Grains", "Protein", "Dairy", "Fruits", "Vegetables", "Nuts")
    }

    val filteredFoods = remember(search, selectedCategory) {
        libraryFoods.filter { food ->
            (selectedCategory == "All" || food.category == selectedCategory) &&
                    (food.name.contains(search, ignoreCase = true) ||
                            food.category.contains(search, ignoreCase = true))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(LibraryPalette.CanvasTop, LibraryPalette.Background)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(18.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(LibraryPalette.Accent, CircleShape)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "SMARTFOOD LIBRARY",
                        color = LibraryPalette.Green,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.2.sp
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Know your food",
                    style = MaterialTheme.typography.headlineSmall,
                    color = LibraryPalette.Ink,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Explore everyday foods and their macros.",
                    color = LibraryPalette.Muted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(16.dp),
                color = LibraryPalette.Card,
                border = BorderStroke(1.dp, LibraryPalette.Border),
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("🥬", fontSize = 23.sp)
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Search Bar
        Surface(
            color = LibraryPalette.Card,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, LibraryPalette.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = LibraryPalette.Muted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (search.isEmpty()) {
                        Text(
                            text = "Search oats, paneer, dal...",
                            color = LibraryPalette.Muted,
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = search,
                        onValueChange = { search = it },
                        singleLine = true,
                        cursorBrush = SolidColor(LibraryPalette.Forest),
                        textStyle = TextStyle(color = LibraryPalette.Ink, fontSize = 14.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (search.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = LibraryPalette.Muted,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { search = "" }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Categories Strip
        Text(
            text = "Categories",
            color = LibraryPalette.Ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { category ->
                val selected = selectedCategory == category
                val style = categoryStyle(category)
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedCategory = category },
                    color = if (selected) LibraryPalette.Forest else LibraryPalette.Card,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        if (selected) LibraryPalette.Forest else LibraryPalette.Border
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (category != "All") {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(
                                        if (selected) LibraryPalette.Lime else style.fg,
                                        CircleShape
                                    )
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = category,
                            color = if (selected) Color.White else LibraryPalette.Ink,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Directory Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Food directory",
                color = LibraryPalette.Ink,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = LibraryPalette.Sage,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "${filteredFoods.size} foods",
                    color = LibraryPalette.Forest,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(Modifier.height(11.dp))

        // Food Cards
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(filteredFoods, key = { it.name }) { food ->
                FoodLibraryCard(
                    food = food,
                    onClick = { onFoodClick(food) }
                )
            }
            if (filteredFoods.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = LibraryPalette.Card),
                        border = BorderStroke(1.dp, LibraryPalette.Border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🥕", fontSize = 28.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "No foods found",
                                color = LibraryPalette.Ink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Try clearing your search or switching categories.",
                                color = LibraryPalette.Muted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
            item {
                Text(
                    text = "Nutrition values are estimates and may vary by preparation.",
                    color = LibraryPalette.Muted.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun FoodLibraryCard(
    food: LibraryFood,
    onClick: () -> Unit
) {
    val style = categoryStyle(food.category)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LibraryPalette.Card),
        border = BorderStroke(1.dp, LibraryPalette.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(style.bg, RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(food.emoji, fontSize = 24.sp)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = food.name,
                        color = LibraryPalette.Ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = style.bg
                    ) {
                        Text(
                            text = food.category,
                            color = style.fg,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = food.serving,
                    color = LibraryPalette.Muted,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LibraryMacroPill("P ${food.protein}g", LibraryPalette.ProteinTint, LibraryPalette.ProteinAccent)
                    LibraryMacroPill("C ${food.carbs}g", LibraryPalette.CarbsTint, LibraryPalette.CarbsAccent)
                    LibraryMacroPill("F ${food.fat}g", LibraryPalette.FatTint, LibraryPalette.FatAccent)
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LibraryPalette.Sage
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${food.calories}",
                        color = LibraryPalette.Forest,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "kcal",
                        color = LibraryPalette.Green,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryMacroPill(text: String, bg: Color, fg: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}