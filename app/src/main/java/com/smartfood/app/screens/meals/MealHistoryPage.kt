package com.smartfood.app.screens.meals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Matching warm editorial kitchen palette
private object MealsPalette {
    val CanvasTop = Color(0xFFF9F4EC)
    val CanvasBg = Color(0xFFF5EFE6)
    val CardLinen = Color(0xFFFFFCF7)
    val CardBorder = Color(0xFFE7DEC9)

    val ForestDeep = Color(0xFF17382B)
    val ForestMid = Color(0xFF2B5B46)
    val LimeGlow = Color(0xFFA8E063)
    val SageSoft = Color(0xFFE4EFE6)

    val InkPrimary = Color(0xFF1E241F)
    val InkSecondary = Color(0xFF6B7066)

    val ProteinAccent = Color(0xFF346A8E)
    val ProteinTint = Color(0xFFE3EFF7)

    val CarbsAccent = Color(0xFFD9822B)
    val CarbsTint = Color(0xFFFCF0DF)

    val FatAccent = Color(0xFFD65A47)
    val FatTint = Color(0xFFFCE8E4)

    val TerracottaCta = Color(0xFFD65A47)
}

private data class MealEntry(
    val emoji: String,
    val name: String,
    val description: String,
    val time: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val iconBg: Color,
    val accentColor: Color
)

private val sampleMeals = listOf(
    MealEntry(
        emoji = "🌅",
        name = "Breakfast",
        description = "Oats, banana & milk",
        time = "8:30 AM",
        calories = 320,
        protein = 14,
        carbs = 48,
        fat = 9,
        iconBg = Color(0xFFFFEED6),
        accentColor = MealsPalette.CarbsAccent
    ),
    MealEntry(
        emoji = "☀️",
        name = "Lunch",
        description = "Roti, dal & mixed vegetables",
        time = "1:15 PM",
        calories = 520,
        protein = 22,
        carbs = 68,
        fat = 16,
        iconBg = Color(0xFFE3F1E5),
        accentColor = MealsPalette.ForestMid
    ),
    MealEntry(
        emoji = "🍎",
        name = "Snack",
        description = "Apple & handful of almonds",
        time = "4:30 PM",
        calories = 180,
        protein = 5,
        carbs = 24,
        fat = 8,
        iconBg = Color(0xFFFCE8E4),
        accentColor = MealsPalette.TerracottaCta
    )
)

private data class DayChip(val day: String, val date: String)

private val weekDays = listOf(
    DayChip("Mon", "21"),
    DayChip("Tue", "22"),
    DayChip("Wed", "23"),
    DayChip("Thu", "24"),
    DayChip("Fri", "25"),
    DayChip("Sat", "26"),
    DayChip("Sun", "27")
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

    val totalCalories = sampleMeals.sumOf { it.calories }
    val totalProtein = sampleMeals.sumOf { it.protein }
    val totalCarbs = sampleMeals.sumOf { it.carbs }
    val totalFat = sampleMeals.sumOf { it.fat }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MealsPalette.CanvasTop, MealsPalette.CanvasBg)
                )
            )
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))

        // Header with compact Add Meal pill CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(MealsPalette.TerracottaCta, CircleShape)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "MEAL JOURNAL",
                        color = MealsPalette.ForestMid,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.4.sp
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Meal history",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MealsPalette.InkPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Every plate you logged today",
                    color = MealsPalette.InkSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MealsPalette.TerracottaCta,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onAddMeal() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add meal",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Add",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Scrollable Week Day Strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(weekDays) { item ->
                val isSelected = item.date == selectedDate
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MealsPalette.ForestDeep else MealsPalette.CardLinen,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MealsPalette.ForestDeep else MealsPalette.CardBorder
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selectedDate = item.date }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = item.day,
                            color = if (isSelected) Color.White.copy(alpha = 0.72f) else MealsPalette.InkSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = item.date,
                            color = if (isSelected) MealsPalette.LimeGlow else MealsPalette.InkPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Daily Intake Hero Banner
        DailyIntakeBanner(
            totalCalories = totalCalories,
            mealCount = sampleMeals.size,
            protein = totalProtein,
            carbs = totalCarbs,
            fat = totalFat
        )

        Spacer(Modifier.height(20.dp))

        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Logged meals",
                color = MealsPalette.InkPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = MealsPalette.SageSoft,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "$selectedDate Dec",
                    color = MealsPalette.ForestDeep,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(filterOptions) { option ->
                val active = option == selectedFilter
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) MealsPalette.ForestMid else MealsPalette.CardLinen,
                    border = BorderStroke(
                        1.dp,
                        if (active) MealsPalette.ForestMid else MealsPalette.CardBorder
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedFilter = option }
                ) {
                    Text(
                        text = option,
                        color = if (active) Color.White else MealsPalette.InkSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Meals List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredMeals, key = { it.name }) { meal ->
                MealHistoryCard(
                    meal = meal,
                    onClick = { onMealClick(meal.name) }
                )
            }
            item {
                Text(
                    text = "Sample entries shown for layout preview. Meal logging will be connected next.",
                    color = MealsPalette.InkSecondary.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyIntakeBanner(
    totalCalories: Int,
    mealCount: Int,
    protein: Int,
    carbs: Int,
    fat: Int
) {
    val totalMacroKcal = ((protein * 4) + (carbs * 4) + (fat * 9)).coerceAtLeast(1)
    val cWeight = (carbs * 4f) / totalMacroKcal
    val pWeight = (protein * 4f) / totalMacroKcal
    val fWeight = (fat * 9f) / totalMacroKcal

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MealsPalette.ForestDeep,
                            MealsPalette.ForestMid,
                            Color(0xFF4A6B4A)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "TODAY'S INTAKE",
                                color = MealsPalette.LimeGlow,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.4.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "%,d".format(totalCalories),
                                color = Color.White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = " kcal",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(start = 4.dp, bottom = 5.dp)
                            )
                        }
                        Text(
                            text = "$mealCount meals logged",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🥗", fontSize = 29.sp)
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Stacked macro ratio bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .weight(cWeight.coerceAtLeast(0.01f))
                            .fillMaxHeight()
                            .background(MealsPalette.CarbsAccent)
                    )
                    Box(
                        modifier = Modifier
                            .weight(pWeight.coerceAtLeast(0.01f))
                            .fillMaxHeight()
                            .background(Color(0xFF63A4D6))
                    )
                    Box(
                        modifier = Modifier
                            .weight(fWeight.coerceAtLeast(0.01f))
                            .fillMaxHeight()
                            .background(MealsPalette.TerracottaCta)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BannerMacroLabel(MealsPalette.CarbsAccent, "Carbs ${carbs}g")
                    BannerMacroLabel(Color(0xFF63A4D6), "Protein ${protein}g")
                    BannerMacroLabel(MealsPalette.TerracottaCta, "Fat ${fat}g")
                }
            }
        }
    }
}

@Composable
private fun BannerMacroLabel(dotColor: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(dotColor, CircleShape)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.84f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun MealHistoryCard(
    meal: MealEntry,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MealsPalette.CardLinen),
        border = BorderStroke(1.dp, MealsPalette.CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val barWidth = 4.dp.toPx()
                    val verticalInset = 18.dp.toPx()
                    drawRoundRect(
                        color = meal.accentColor,
                        topLeft = Offset(0f, verticalInset),
                        size = Size(barWidth, (size.height - verticalInset * 2).coerceAtLeast(0f)),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
                .padding(start = 18.dp, end = 15.dp, top = 15.dp, bottom = 15.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(meal.iconBg, RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(meal.emoji, fontSize = 23.sp)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp, end = 8.dp)
                ) {
                    Text(
                        text = meal.name,
                        color = MealsPalette.InkPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = meal.description,
                        color = MealsPalette.InkSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = meal.time,
                        color = MealsPalette.InkSecondary.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MealsPalette.SageSoft
                ) {
                    Text(
                        text = "${meal.calories} kcal",
                        color = MealsPalette.ForestDeep,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MacroChip(
                    label = "Protein",
                    grams = meal.protein,
                    accent = MealsPalette.ProteinAccent,
                    bg = MealsPalette.ProteinTint,
                    modifier = Modifier.weight(1f)
                )
                MacroChip(
                    label = "Carbs",
                    grams = meal.carbs,
                    accent = MealsPalette.CarbsAccent,
                    bg = MealsPalette.CarbsTint,
                    modifier = Modifier.weight(1f)
                )
                MacroChip(
                    label = "Fat",
                    grams = meal.fat,
                    accent = MealsPalette.FatAccent,
                    bg = MealsPalette.FatTint,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MacroChip(
    label: String,
    grams: Int,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color = MealsPalette.InkSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${grams}g",
                color = accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}