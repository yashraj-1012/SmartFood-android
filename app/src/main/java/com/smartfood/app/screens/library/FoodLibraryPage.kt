package com.smartfood.app.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object LibraryPalette {
    val Background = Color(0xFFF5EFE6)
    val Card = Color(0xFFFFFCF7)
    val Forest = Color(0xFF17382B)
    val Green = Color(0xFF2B5B46)
    val Lime = Color(0xFFA8E063)
    val Sage = Color(0xFFE4EFE6)
    val Ink = Color(0xFF1E241F)
    val Muted = Color(0xFF6B7066)
    val Border = Color(0xFFE7DEC9)
}

private data class LibraryFood(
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
fun FoodLibraryPage() {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Grains", "Protein", "Dairy", "Fruits", "Vegetables", "Nuts")
    val filteredFoods = libraryFoods.filter { food ->
        (selectedCategory == "All" || food.category == selectedCategory) &&
            (food.name.contains(search, ignoreCase = true) || food.category.contains(search, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LibraryPalette.Background)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text("SMARTFOOD LIBRARY", color = LibraryPalette.Green, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        Spacer(Modifier.height(6.dp))
        Text("Know your food.", color = LibraryPalette.Ink, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        Text("Explore everyday foods and their nutrition.", color = LibraryPalette.Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))

        Surface(color = LibraryPalette.Card, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 15.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⌕", color = LibraryPalette.Muted, fontSize = 22.sp)
                Spacer(Modifier.size(9.dp))
                BasicTextField(
                    value = search,
                    onValueChange = { search = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = LibraryPalette.Ink, fontSize = 14.sp),
                    decorationBox = { inner ->
                        if (search.isEmpty()) Text("Search food or category...", color = LibraryPalette.Muted, fontSize = 13.sp)
                        inner()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("Categories", color = LibraryPalette.Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(9.dp))
        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { category ->
                val selected = selectedCategory == category
                Surface(
                    modifier = Modifier.clickable { selectedCategory = category },
                    color = if (selected) LibraryPalette.Forest else LibraryPalette.Card,
                    shape = RoundedCornerShape(30.dp),
                    border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, LibraryPalette.Border)
                ) {
                    Text(
                        category,
                        color = if (selected) Color.White else LibraryPalette.Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Food directory", color = LibraryPalette.Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("${filteredFoods.size} foods", color = LibraryPalette.Muted, fontSize = 11.sp)
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            items(filteredFoods) { food ->
                FoodLibraryCard(food)
            }
            if (filteredFoods.isEmpty()) {
                item {
                    Text("No foods found. Try a different search.", color = LibraryPalette.Muted, modifier = Modifier.padding(12.dp))
                }
            }
        }
        Text("Nutrition values are estimates and may vary by preparation.", color = LibraryPalette.Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun FoodLibraryCard(food: LibraryFood) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = LibraryPalette.Card),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(46.dp).background(LibraryPalette.Sage, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) { Text(food.emoji, fontSize = 23.sp) }
            Column(Modifier.weight(1f).padding(start = 11.dp)) {
                Text(food.name, color = LibraryPalette.Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("${food.category} · ${food.serving}", color = LibraryPalette.Muted, fontSize = 10.sp)
                Spacer(Modifier.height(5.dp))
                Text("P ${food.protein}g  ·  C ${food.carbs}g  ·  F ${food.fat}g", color = LibraryPalette.Green, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${food.calories}", color = LibraryPalette.Forest, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Text("kcal", color = LibraryPalette.Muted, fontSize = 10.sp)
            }
        }
    }
}
