package com.smartfood.app.screens.meals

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object AddMealPalette {
    val Background = Color(0xFFF5EFE6)
    val Card = Color(0xFFFFFCF7)
    val Border = Color(0xFFE7DEC9)
    val Forest = Color(0xFF17382B)
    val Green = Color(0xFF2B5B46)
    val Lime = Color(0xFFA8E063)
    val Sage = Color(0xFFE4EFE6)
    val Ink = Color(0xFF1E241F)
    val Muted = Color(0xFF6B7066)
    val Accent = Color(0xFFD65A47)
}

private data class FoodChoice(
    val emoji: String,
    val name: String,
    val detail: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

private val foodChoices = listOf(
    FoodChoice("🥣", "Oats", "1 bowl · 40 g", 150, 5, 27, 3),
    FoodChoice("🍌", "Banana", "1 medium · 118 g", 105, 1, 27, 0),
    FoodChoice("🥛", "Milk", "1 glass · 250 ml", 122, 8, 12, 5),
    FoodChoice("🫓", "Roti", "1 medium · 40 g", 120, 3, 22, 3),
    FoodChoice("🍲", "Dal", "1 bowl · 150 g", 180, 11, 27, 4),
    FoodChoice("🥗", "Mixed vegetables", "1 bowl · 150 g", 110, 4, 16, 4),
    FoodChoice("🍎", "Apple", "1 medium · 180 g", 95, 0, 25, 0),
    FoodChoice("🥜", "Almonds", "10 pieces · 12 g", 70, 3, 3, 6)
)

@Composable
fun AddMealPage(
    onBack: () -> Unit = {},
    onSaveMeal: () -> Unit = {}
) {
    var search by remember { mutableStateOf("") }
    var selectedMealType by remember { mutableStateOf("Breakfast") }
    var selectedFood by remember { mutableStateOf<FoodChoice?>(null) }
    var servings by remember { mutableIntStateOf(1) }

    val visibleFoods = foodChoices.filter {
        it.name.contains(search, ignoreCase = true)
    }
    val food = selectedFood
    val calories = (food?.calories ?: 0) * servings
    val protein = (food?.protein ?: 0) * servings
    val carbs = (food?.carbs ?: 0) * servings
    val fat = (food?.fat ?: 0) * servings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AddMealPalette.Background)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(42.dp).clickable { onBack() },
                shape = RoundedCornerShape(14.dp),
                color = AddMealPalette.Card
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("‹", color = AddMealPalette.Forest, fontSize = 30.sp)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("MEAL JOURNAL", color = AddMealPalette.Green, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                Text("Add a meal", color = AddMealPalette.Ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Meal type", color = AddMealPalette.Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Breakfast", "Lunch", "Dinner", "Snack").forEach { type ->
                val selected = selectedMealType == type
                Surface(
                    modifier = Modifier.weight(1f).clickable { selectedMealType = type },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) AddMealPalette.Forest else AddMealPalette.Card
                ) {
                    Text(
                        type,
                        color = if (selected) Color.White else AddMealPalette.Muted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 3.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Find food", color = AddMealPalette.Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(9.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AddMealPalette.Card
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 15.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⌕", color = AddMealPalette.Muted, fontSize = 22.sp)
                Spacer(Modifier.width(9.dp))
                BasicTextField(
                    value = search,
                    onValueChange = { search = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = AddMealPalette.Ink, fontSize = 14.sp),
                    decorationBox = { inner ->
                        if (search.isEmpty()) Text("Search foods...", color = AddMealPalette.Muted, fontSize = 14.sp)
                        inner()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(visibleFoods) { item ->
                val isSelected = selectedFood?.name == item.name
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedFood = item
                        servings = 1
                    },
                    shape = RoundedCornerShape(17.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) AddMealPalette.Sage else AddMealPalette.Card
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(42.dp).background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) { Text(item.emoji, fontSize = 22.sp) }
                        Column(Modifier.weight(1f).padding(start = 11.dp)) {
                            Text(item.name, color = AddMealPalette.Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(item.detail, color = AddMealPalette.Muted, fontSize = 11.sp)
                        }
                        Text("${item.calories} kcal", color = AddMealPalette.Green, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        if (isSelected) {
                            Spacer(Modifier.width(7.dp))
                            Text("✓", color = AddMealPalette.Green, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (visibleFoods.isEmpty()) {
                item {
                    Text("No matching foods. Try another search.", color = AddMealPalette.Muted, modifier = Modifier.padding(12.dp))
                }
            }
        }

        if (food != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AddMealPalette.Forest)
            ) {
                Column(Modifier.padding(15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("SELECTED FOOD", color = AddMealPalette.Lime, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                            Text(food.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { if (servings > 1) servings-- },
                                enabled = servings > 1,
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                                modifier = Modifier.size(34.dp)
                            ) { Text("−") }
                            Text("$servings", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp))
                            OutlinedButton(
                                onClick = { servings++ },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                                modifier = Modifier.size(34.dp)
                            ) { Text("+") }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$calories kcal", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text("P $protein g  ·  C $carbs g  ·  F $fat g", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Button(
            onClick = onSaveMeal,
            enabled = food != null,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(17.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AddMealPalette.Accent,
                disabledContainerColor = AddMealPalette.Border
            )
        ) {
            Text("Add to meal journal", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
