package com.smartfood.app.screens.meals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object MealsPalette {
    val CanvasTop = Color(0xFFF9F4EC)
    val CanvasBg = Color(0xFFF5EFE6)
    val CardLinen = Color(0xFFFFFCF7)
    val Border = Color(0xFFE7DEC9)
    val ForestDeep = Color(0xFF17382B)
    val ForestMid = Color(0xFF2B5B46)
    val LimeGlow = Color(0xFFA8E063)
    val SageSoft = Color(0xFFE4EFE6)
    val InkPrimary = Color(0xFF1E241F)
    val InkSecondary = Color(0xFF6B7066)
    val Carbs = Color(0xFFD9822B)
    val Protein = Color(0xFF346A8E)
    val Fat = Color(0xFFD65A47)
}

private data class MealEntry(
    val id: String,
    val emoji: String,
    val name: String,
    val description: String,
    val time: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val accent: Color
)

private val sampleMeals = listOf(
    MealEntry("b", "🌅", "Breakfast", "Oats, banana & milk", "8:30 AM", 320, 14, 48, 9, MealsPalette.Carbs),
    MealEntry("l", "☀️", "Lunch", "Roti, dal & mixed vegetables", "1:15 PM", 520, 22, 68, 16, MealsPalette.ForestMid),
    MealEntry("s", "🍎", "Snack", "Apple & almonds", "4:30 PM", 180, 5, 24, 8, MealsPalette.Fat)
)

private val weekDays = listOf(
    "Mon" to "21", "Tue" to "22", "Wed" to "23", "Thu" to "24",
    "Fri" to "25", "Sat" to "26", "Sun" to "27"
)

private val filterOptions = listOf("All", "Breakfast", "Lunch", "Snack")

@Composable
fun MealHistoryPage(
    onMealClick: (String) -> Unit = {},
    onAddMeal: () -> Unit = {}
) {
    var selectedDate by remember { mutableStateOf("25") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filteredMeals = remember(selectedFilter) {
        if (selectedFilter == "All") sampleMeals
        else sampleMeals.filter { it.name.equals(selectedFilter, ignoreCase = true) }
    }

    val totalCalories = remember { sampleMeals.sumOf { it.calories } }
    val totalProtein = remember { sampleMeals.sumOf { it.protein } }
    val totalCarbs = remember { sampleMeals.sumOf { it.carbs } }
    val totalFat = remember { sampleMeals.sumOf { it.fat } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MealsPalette.CanvasTop, MealsPalette.CanvasBg))),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MEAL JOURNAL",
                        color = MealsPalette.ForestMid,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Meal history",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MealsPalette.InkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MealsPalette.Fat,
                    onClick = onAddMeal
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(weekDays, key = { it.second }) { (day, date) ->
                    val selected = date == selectedDate
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MealsPalette.ForestDeep else MealsPalette.CardLinen,
                        border = BorderStroke(1.dp, if (selected) MealsPalette.ForestDeep else MealsPalette.Border),
                        onClick = { selectedDate = date }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = day,
                                color = if (selected) Color.White.copy(alpha = 0.72f) else MealsPalette.InkSecondary,
                                fontSize = 10.sp
                            )
                            Text(
                                text = date,
                                color = if (selected) MealsPalette.LimeGlow else MealsPalette.InkPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        item {
            DailyIntakeBanner(totalCalories, sampleMeals.size, totalProtein, totalCarbs, totalFat)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Logged meals",
                    color = MealsPalette.InkPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
                Surface(color = MealsPalette.SageSoft, shape = RoundedCornerShape(50)) {
                    Text(
                        text = "$selectedDate Dec · Sample",
                        color = MealsPalette.ForestDeep,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filterOptions) { option ->
                    val active = option == selectedFilter
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) MealsPalette.ForestMid else MealsPalette.CardLinen,
                        border = BorderStroke(1.dp, if (active) MealsPalette.ForestMid else MealsPalette.Border),
                        onClick = { selectedFilter = option }
                    ) {
                        Text(
                            text = option,
                            color = if (active) Color.White else MealsPalette.InkSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        items(filteredMeals, key = { it.id }) { meal ->
            MealHistoryCard(meal = meal, onClick = { onMealClick(meal.name) })
        }
    }
}

@Composable
private fun DailyIntakeBanner(
    calories: Int,
    meals: Int,
    protein: Int,
    carbs: Int,
    fat: Int
) {
    val totalKcal = ((protein * 4) + (carbs * 4) + (fat * 9)).coerceAtLeast(1)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MealsPalette.ForestDeep
    ) {
        Column(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(MealsPalette.ForestDeep, MealsPalette.ForestMid)))
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TODAY'S INTAKE",
                        color = MealsPalette.LimeGlow,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("%,d".format(calories), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = " kcal · $meals meals",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 5.dp, start = 4.dp)
                        )
                    }
                }
                Text("🥗", fontSize = 28.sp)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Box(Modifier.weight((carbs * 4f / totalKcal).coerceAtLeast(0.05f)).fillMaxHeight().background(MealsPalette.Carbs))
                Box(Modifier.weight((protein * 4f / totalKcal).coerceAtLeast(0.05f)).fillMaxHeight().background(MealsPalette.Protein))
                Box(Modifier.weight((fat * 9f / totalKcal).coerceAtLeast(0.05f)).fillMaxHeight().background(MealsPalette.Fat))
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MacroDot(MealsPalette.Carbs, "Carbs ${carbs}g")
                MacroDot(MealsPalette.Protein, "Protein ${protein}g")
                MacroDot(MealsPalette.Fat, "Fat ${fat}g")
            }
        }
    }
}

@Composable
private fun MacroDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).background(color, CircleShape))
        Spacer(Modifier.width(5.dp))
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
    }
}

@Composable
private fun MealHistoryCard(meal: MealEntry, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MealsPalette.CardLinen,
        border = BorderStroke(1.dp, MealsPalette.Border),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(meal.accent.copy(alpha = 0.14f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(meal.emoji, fontSize = 21.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(meal.name, color = MealsPalette.InkPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = meal.description,
                    color = MealsPalette.InkSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${meal.time} · P ${meal.protein}g · C ${meal.carbs}g · F ${meal.fat}g",
                    color = MealsPalette.InkSecondary,
                    fontSize = 10.sp
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(color = MealsPalette.SageSoft, shape = RoundedCornerShape(50)) {
                Text(
                    text = "${meal.calories} kcal",
                    color = MealsPalette.ForestDeep,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}