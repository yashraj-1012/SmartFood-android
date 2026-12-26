package com.smartfood.app.screens.meals

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.smartfood.app.data.model.Meal
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private object MealsTokens {
    val CanvasBg = Color(0xFFF6F3EC)
    val SurfacePaper = Color(0xFFFFFFFF)
    val Hairline = Color(0xFFE4DDD0)
    val ForestInk = Color(0xFF13261F)
    val ForestElevated = Color(0xFF1D382E)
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

private data class MealEntry(
    val id: String,
    val name: String,
    val description: String,
    val time: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val accent: Color,
    val localDate: LocalDate
)

private val filterOptions = listOf("All", "Breakfast", "Lunch", "Dinner", "Snack")

@Composable
fun MealHistoryPage(
    loggedMeals: List<Meal> = emptyList(),
    onMealClick: (String) -> Unit = {},
    onAddMeal: () -> Unit = {}
) {
    val today = remember { LocalDate.now() }
    val weekDays = remember(today) {
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        (0..6).map { offset -> monday.plusDays(offset.toLong()) }
    }
    var selectedDate by remember { mutableStateOf(today.dayOfMonth.toString()) }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedMacro by remember { mutableStateOf<String?>(null) }

    val selectedDay = remember(selectedDate, weekDays) {
        weekDays.firstOrNull { it.dayOfMonth.toString() == selectedDate } ?: today
    }
    val selectedDayName = selectedDay.format(DateTimeFormatter.ofPattern("EEE", Locale.getDefault()))

    val mealEntries = remember(loggedMeals) {
        loggedMeals.sortedBy { it.loggedAt }.map { meal ->
            val calories = meal.foods.sumOf { it.caloriesPerServing * it.servings }
            val protein = meal.foods.sumOf { it.proteinGrams * it.servings }.roundToInt()
            val carbs = meal.foods.sumOf { it.carbsGrams * it.servings }.roundToInt()
            val fat = meal.foods.sumOf { it.fatGrams * it.servings }.roundToInt()
            val time = meal.loggedAt.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault()))
            val localDate = meal.loggedAt.atZone(ZoneId.systemDefault()).toLocalDate()
            MealEntry(meal.id, meal.name, meal.foods.joinToString { it.name }, time, calories, protein, carbs, fat,
                when (meal.name.lowercase()) {
                    "breakfast" -> MealsTokens.Carbs
                    "lunch" -> MealsTokens.ForestInk
                    "dinner" -> MealsTokens.Protein
                    else -> MealsTokens.Fat
                }, localDate)
        }
    }
    val filteredMeals = remember(selectedFilter, selectedDate, mealEntries) {
        mealEntries.filter { it.localDate == selectedDay }
            .filter { selectedFilter == "All" || it.name.equals(selectedFilter, ignoreCase = true) }
    }

    val totalCalories = remember(filteredMeals) { filteredMeals.sumOf { it.calories } }
    val totalProtein = remember(filteredMeals) { filteredMeals.sumOf { it.protein } }
    val totalCarbs = remember(filteredMeals) { filteredMeals.sumOf { it.carbs } }
    val totalFat = remember(filteredMeals) { filteredMeals.sumOf { it.fat } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MealsTokens.CanvasBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Compact Editorial Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Meal Journal",
                            color = MealsTokens.InkPrimary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.6).sp
                        )
                        Text(
                            text = "$selectedDayName, $selectedDate · ${filteredMeals.size} logged",
                            color = MealsTokens.InkSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Surface(
                        onClick = onAddMeal,
                        shape = RoundedCornerShape(12.dp),
                        color = MealsTokens.ForestInk
                    ) {
                        Text(
                            text = "+ Log",
                            color = MealsTokens.LimeSignal,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // 2. Full-Width 7-Day Calendar Strip
            item {
                WeekCalendarStrip(
                    weekDays = weekDays,
                    selectedDate = selectedDate,
                    loggedDates = loggedMeals.map { it.loggedAt.atZone(ZoneId.systemDefault()).toLocalDate() }.toSet(),
                    onSelectDate = { selectedDate = it }
                )
            }

            // 3. Interactive Daily Intake Ledger
            item {
                DailyIntakeLedger(
                    calories = totalCalories,
                    mealCount = filteredMeals.size,
                    protein = totalProtein,
                    carbs = totalCarbs,
                    fat = totalFat,
                    selectedMacro = selectedMacro,
                    onSelectMacro = { id -> selectedMacro = if (selectedMacro == id) null else id }
                )
            }

            // 4. Filter Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Logged Meals",
                        color = MealsTokens.InkPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp
                    )
                    Text(
                        text = "${filteredMeals.size} ${if (filteredMeals.size == 1) "entry" else "entries"}",
                        style = TabularStyle,
                        color = MealsTokens.InkTertiary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filterOptions) { option ->
                        val active = option == selectedFilter
                        Surface(
                            onClick = { selectedFilter = option },
                            shape = CircleShape,
                            color = if (active) MealsTokens.ForestInk else MealsTokens.SurfacePaper,
                            border = BorderStroke(1.dp, if (active) MealsTokens.ForestInk else MealsTokens.Hairline)
                        ) {
                            Text(
                                text = option,
                                color = if (active) MealsTokens.LimeSignal else MealsTokens.InkSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // 5. Chronological Meal Timeline or Empty State
            if (filteredMeals.isEmpty()) {
                item {
                    EmptyMealSlot(filterName = selectedFilter, onAddMeal = onAddMeal)
                }
            } else {
                itemsIndexed(filteredMeals, key = { _, m -> m.id }) { index, meal ->
                    MealTimelineRow(
                        meal = meal,
                        isLast = index == filteredMeals.lastIndex,
                        onClick = { onMealClick(meal.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekCalendarStrip(
    weekDays: List<LocalDate>,
    selectedDate: String,
    loggedDates: Set<LocalDate>,
    onSelectDate: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MealsTokens.SurfacePaper,
        border = BorderStroke(1.dp, MealsTokens.Hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            weekDays.forEach { dateValue ->
                val day = dateValue.format(DateTimeFormatter.ofPattern("EEE", Locale.getDefault()))
                val date = dateValue.dayOfMonth.toString()
                val selected = date == selectedDate
                val hasLogs = dateValue in loggedDates
                val bgColor by animateColorAsState(
                    targetValue = if (selected) MealsTokens.ForestInk else Color.Transparent,
                    label = "day_bg_$date"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(13.dp))
                        .background(bgColor)
                        .clickable(role = Role.Button) { onSelectDate(date) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = day.take(3),
                        color = if (selected) Color.White.copy(alpha = 0.65f) else MealsTokens.InkTertiary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = date,
                        style = TabularStyle,
                        color = if (selected) MealsTokens.LimeSignal else MealsTokens.InkPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(
                                color = when {
                                    selected -> MealsTokens.LimeSignal
                                    hasLogs -> MealsTokens.ForestInk.copy(alpha = 0.25f)
                                    else -> Color.Transparent
                                },
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyIntakeLedger(
    calories: Int,
    mealCount: Int,
    protein: Int,
    carbs: Int,
    fat: Int,
    selectedMacro: String?,
    onSelectMacro: (String) -> Unit
) {
    val carbsKcal = carbs * 4
    val proteinKcal = protein * 4
    val fatKcal = fat * 9
    val totalMacroKcal = (carbsKcal + proteinKcal + fatKcal).coerceAtLeast(1)

    val animatedKcal by animateIntAsState(
        targetValue = calories,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "total_kcal"
    )

    val macroItems = listOf(
        Triple("carbs", "Carbs", Pair(carbs, carbsKcal)) to MealsTokens.Carbs,
        Triple("protein", "Protein", Pair(protein, proteinKcal)) to MealsTokens.Protein,
        Triple("fat", "Fat", Pair(fat, fatKcal)) to MealsTokens.Fat
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MealsTokens.ForestInk,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF1F3E32), MealsTokens.ForestInk),
                        center = Offset(160f, 60f),
                        radius = 650f
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(6.dp).background(MealsTokens.LimeSignal, CircleShape))
                        Text(
                            text = "DAILY INTAKE",
                            color = MealsTokens.LimeSignal,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "%,d".format(animatedKcal),
                            style = TabularStyle,
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text = " kcal",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 5.dp, start = 2.dp)
                        )
                    }
                }
                Surface(shape = CircleShape, color = MealsTokens.ForestElevated) {
                    Text(
                        text = "$mealCount ${if (mealCount == 1) "MEAL" else "MEALS"}",
                        style = TabularStyle,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Proportional Macro Ribbon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f)),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                macroItems.forEach { (info, color) ->
                    val (id, _, values) = info
                    val segColor by animateColorAsState(
                        targetValue = if (selectedMacro != null && selectedMacro != id) color.copy(alpha = 0.25f) else color,
                        label = "ribbon_$id"
                    )
                    Box(
                        modifier = Modifier
                            .weight((values.second.toFloat() / totalMacroKcal).coerceAtLeast(0.05f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(segColor)
                            .clickable { onSelectMacro(id) }
                    )
                }
            }

            // 3-Column Macro Breakdown
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                macroItems.forEachIndexed { index, (info, color) ->
                    val (id, label, values) = info
                    val (grams, kcal) = values
                    val pct = ((kcal * 100f) / totalMacroKcal).roundToInt()
                    val selected = selectedMacro == id

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) color.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable { onSelectMacro(id) }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(Modifier.size(6.dp).background(color, CircleShape))
                            Text(label.uppercase(), color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (selected) "$kcal kcal" else "${grams}g · $pct%",
                            style = TabularStyle,
                            color = if (selected) color else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (index < macroItems.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = 6.dp)
                                .width(1.dp)
                                .background(Color.White.copy(alpha = 0.1f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MealTimelineRow(
    meal: MealEntry,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val totalKcal = ((meal.protein * 4) + (meal.carbs * 4) + (meal.fat * 9)).coerceAtLeast(1)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // Timeline Rail
        Column(
            modifier = Modifier
                .width(20.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Box(Modifier.size(9.dp).background(meal.accent, CircleShape))
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp)
                        .width(1.5.dp)
                        .background(MealsTokens.Hairline)
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        // Meal Card
        Surface(
            onClick = onClick,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(18.dp),
            color = MealsTokens.SurfacePaper,
            border = BorderStroke(1.dp, MealsTokens.Hairline)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(meal.name, color = MealsTokens.InkPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(meal.time, style = TabularStyle, color = MealsTokens.InkTertiary, fontSize = 11.sp)
                        }
                        Text(
                            text = meal.description,
                            color = MealsTokens.InkSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(9.dp), color = MealsTokens.SageTint) {
                        Text(
                            text = "${meal.calories} kcal",
                            style = TabularStyle,
                            color = MealsTokens.ForestInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Compact Macro Bar + Inline Numbers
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
                        Box(Modifier.weight((meal.carbs * 4f / totalKcal).coerceAtLeast(0.05f)).fillMaxHeight().background(MealsTokens.Carbs))
                        Box(Modifier.weight((meal.protein * 4f / totalKcal).coerceAtLeast(0.05f)).fillMaxHeight().background(MealsTokens.Protein))
                        Box(Modifier.weight((meal.fat * 9f / totalKcal).coerceAtLeast(0.05f)).fillMaxHeight().background(MealsTokens.Fat))
                    }
                    Text(
                        text = "C ${meal.carbs}g · P ${meal.protein}g · F ${meal.fat}g",
                        style = TabularStyle,
                        color = MealsTokens.InkTertiary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyMealSlot(filterName: String, onAddMeal: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MealsTokens.SurfacePaper.copy(alpha = 0.65f))
            .clickable(role = Role.Button, onClick = onAddMeal)
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRoundRect(
                color = MealsTokens.Fat.copy(alpha = 0.45f),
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
            Column {
                Text("No $filterName logged", color = MealsTokens.InkPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Tap to record a meal for this slot", color = MealsTokens.InkSecondary, fontSize = 12.sp)
            }
            Surface(shape = RoundedCornerShape(9.dp), color = MealsTokens.Fat) {
                Text("+ Log", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
    }
}