package com.smartfood.app.screens.analytics

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import com.smartfood.app.data.model.Meal
import com.smartfood.app.data.NutritionGoalsPreferences
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle

private object AnalyticsTokens {
    val CanvasTop = Color(0xFFFBF8F1)
    val CanvasBottom = Color(0xFFF3ECE0)
    val Surface = Color(0xFFFFFDF9)
    val SurfaceSubtle = Color(0xFFF6F1E6)
    val Hairline = Color(0xFFE6DEC9)

    val ForestDeep = Color(0xFF102A20)
    val ForestMid = Color(0xFF1B4333)
    val ForestText = Color(0xFF143327)
    val SageText = Color(0xFF2B5B46)
    val MutedText = Color(0xFF6B7369)

    val Lime = Color(0xFFB7EE6F)
    val SageTint = Color(0xFFE5F0E6)

    val Protein = Color(0xFF2B6E9E)
    val ProteinTint = Color(0xFFE6F1F8)

    val Carbs = Color(0xFFD67828)
    val CarbsTint = Color(0xFFFCF0E1)

    val Fat = Color(0xFFCE5242)
    val FatTint = Color(0xFFFCE8E4)
}

private data class DayIntake(val day: String, val calories: Int)

private data class MacroItem(
    val label: String,
    val current: Int,
    val goal: Int,
    val unit: String,
    val accent: Color,
    val tint: Color
) {
    val ratio: Float get() = (current.toFloat() / goal).coerceIn(0f, 1f)
    val remaining: Int get() = (goal - current).coerceAtLeast(0)
}

@Composable
fun AnalyticsPage(loggedMeals: List<Meal> = emptyList()) {
    val context = LocalContext.current
    val dailyGoal = NutritionGoalsPreferences.calories(context)
    val goalCarbs = NutritionGoalsPreferences.carbs(context)
    val goalProtein = NutritionGoalsPreferences.protein(context)
    val goalFat = NutritionGoalsPreferences.fat(context)
    val today = LocalDate.now()
    val zone = ZoneId.systemDefault()
    val weekDates = remember(today) { (6 downTo 0).map { today.minusDays(it.toLong()) } }
    val week = remember(loggedMeals, today) {
        weekDates.map { date ->
            val calories = loggedMeals
                .filter { it.loggedAt.atZone(zone).toLocalDate() == date }
                .sumOf { meal -> meal.foods.sumOf { it.caloriesPerServing * it.servings } }
            DayIntake(
                day = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                calories = calories
            )
        }
    }
    val weekMeals = remember(loggedMeals, today) {
        loggedMeals.filter { it.loggedAt.atZone(zone).toLocalDate() in weekDates }
    }
    val macros = remember(weekMeals, goalProtein, goalCarbs, goalFat) {
        val proteinAverage = (weekMeals.sumOf { meal -> meal.foods.sumOf { it.proteinGrams * it.servings } } / 7.0).roundToInt()
        val carbsAverage = (weekMeals.sumOf { meal -> meal.foods.sumOf { it.carbsGrams * it.servings } } / 7.0).roundToInt()
        val fatAverage = (weekMeals.sumOf { meal -> meal.foods.sumOf { it.fatGrams * it.servings } } / 7.0).roundToInt()
        listOf(
            MacroItem("Protein", proteinAverage, goalProtein, "g", AnalyticsTokens.Protein, AnalyticsTokens.ProteinTint),
            MacroItem("Carbs", carbsAverage, goalCarbs, "g", AnalyticsTokens.Carbs, AnalyticsTokens.CarbsTint),
            MacroItem("Fat", fatAverage, goalFat, "g", AnalyticsTokens.Fat, AnalyticsTokens.FatTint)
        )
    }

    val average = remember(week) { week.map { it.calories }.average().roundToInt() }
    val diff = average - dailyGoal
    val lowest = remember(week) { week.minByOrNull { it.calories } }
    val highest = remember(week) { week.maxByOrNull { it.calories } }
    val onTargetCount = remember(week, dailyGoal) { week.count { it.calories in 1..dailyGoal } }
    var selectedDayIndex by remember(week) { mutableIntStateOf(week.lastIndex) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AnalyticsTokens.CanvasTop, AnalyticsTokens.CanvasBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))
        EditorialHeader(onTargetCount = onTargetCount, totalDays = week.size)
        Spacer(Modifier.height(18.dp))
        HeroTelemetryBlock(
            average = average,
            dailyGoal = dailyGoal,
            diff = diff,
            lowest = lowest,
            highest = highest,
            onTargetCount = onTargetCount,
            totalDays = week.size
        )
        Spacer(Modifier.height(22.dp))
        WeeklyRhythmSection(
            data = week,
            dailyGoal = dailyGoal,
            selectedIndex = selectedDayIndex,
            onSelect = { selectedDayIndex = it }
        )
        Spacer(Modifier.height(24.dp))
        MacroBalanceSection(macros = macros)
        Spacer(Modifier.height(18.dp))
        EditorialInsightStrip(average = average, diff = diff)
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun EditorialHeader(onTargetCount: Int, totalDays: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "NUTRITION DIGEST · 7 DAYS",
                color = AnalyticsTokens.SageText,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.6.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Analytics",
                color = AnalyticsTokens.ForestText,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.8).sp
            )
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = AnalyticsTokens.Surface,
            border = BorderStroke(1.dp, AnalyticsTokens.Hairline)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(AnalyticsTokens.SageText, CircleShape)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "$onTargetCount/$totalDays on goal",
                    color = AnalyticsTokens.ForestText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HeroTelemetryBlock(
    average: Int,
    dailyGoal: Int,
    diff: Int,
    lowest: DayIntake?,
    highest: DayIntake?,
    onTargetCount: Int,
    totalDays: Int
) {
    val rawProgress = (average.toFloat() / dailyGoal).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "hero_arc"
    )
    val isUnderOrEqual = diff <= 0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(AnalyticsTokens.ForestDeep, AnalyticsTokens.ForestMid),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 700f)
                )
            )
            .padding(22.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DAILY AVERAGE",
                        color = AnalyticsTokens.Lime.copy(alpha = 0.88f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "%,d".format(Locale.US, average),
                            color = Color.White,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1.2).sp
                        )
                        Text(
                            text = " kcal",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 7.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isUnderOrEqual) {
                                AnalyticsTokens.Lime.copy(alpha = 0.16f)
                            } else {
                                AnalyticsTokens.Carbs.copy(alpha = 0.25f)
                            }
                        ) {
                            Text(
                                text = if (isUnderOrEqual) "$diff vs target" else "+$diff vs target",
                                color = if (isUnderOrEqual) AnalyticsTokens.Lime else Color(0xFFFFC18A),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Goal ${"%,d".format(Locale.US, dailyGoal)}",
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                GoalArcGauge(
                    progress = animatedProgress,
                    percentText = "${(rawProgress * 100).roundToInt()}%",
                    size = 86.dp
                )
            }

            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.12f), thickness = 1.dp)
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HeroStatItem(
                    label = "LOWEST",
                    value = lowest?.let { "%,d".format(Locale.US, it.calories) } ?: "-",
                    sub = lowest?.day ?: ""
                )
                HeroStatItem(
                    label = "HIGHEST",
                    value = highest?.let { "%,d".format(Locale.US, it.calories) } ?: "-",
                    sub = highest?.day ?: ""
                )
                HeroStatItem(
                    label = "CONSISTENCY",
                    value = "$onTargetCount/$totalDays",
                    sub = "under goal"
                )
            }
        }
    }
}

@Composable
private fun GoalArcGauge(progress: Float, percentText: String, size: Dp) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = Color.White.copy(alpha = 0.14f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = AnalyticsTokens.Lime,
                startAngle = 135f,
                sweepAngle = 270f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = percentText,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "of goal",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun HeroStatItem(label: String, value: String, sub: String) {
    Column {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.9.sp
        )
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            if (sub.isNotEmpty()) {
                Spacer(Modifier.width(4.dp))
                Text(
                    text = sub,
                    color = AnalyticsTokens.Lime.copy(alpha = 0.8f),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun WeeklyRhythmSection(
    data: List<DayIntake>,
    dailyGoal: Int,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val selected = data[selectedIndex]
    val diff = selected.calories - dailyGoal
    val isOver = diff > 0
    val maxScale = remember(data, dailyGoal) {
        (maxOf(dailyGoal, data.maxOf { it.calories }) * 1.15f).coerceAtLeast(2400f)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = AnalyticsTokens.Surface,
        border = BorderStroke(1.dp, AnalyticsTokens.Hairline)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Calorie rhythm",
                        color = AnalyticsTokens.ForestText,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Tap any day to inspect",
                        color = AnalyticsTokens.MutedText,
                        fontSize = 11.5.sp
                    )
                }

                AnimatedContent(
                    targetState = selected,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "day_inspector"
                ) { item ->
                    val itemDiff = item.calories - dailyGoal
                    val itemOver = itemDiff > 0
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (itemOver) AnalyticsTokens.CarbsTint else AnalyticsTokens.SageTint
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "${item.day} · ${"%,d".format(Locale.US, item.calories)} kcal",
                                color = if (itemOver) AnalyticsTokens.Carbs else AnalyticsTokens.ForestText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (itemOver) "+$itemDiff over target" else "${abs(itemDiff)} under target",
                                color = if (itemOver) AnalyticsTokens.Carbs else AnalyticsTokens.SageText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            WeeklyRhythmChart(
                data = data,
                goal = dailyGoal,
                maxScale = maxScale,
                selectedIndex = selectedIndex,
                onSelect = onSelect
            )
        }
    }
}

@Composable
private fun WeeklyRhythmChart(
    data: List<DayIntake>,
    goal: Int,
    maxScale: Float,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val barAreaHeight = 124.dp
    val goalFraction = (goal / maxScale).coerceIn(0.05f, 0.95f)
    var played by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { played = true }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Aligned plot area: dashed goal line + bars share the exact same height
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barAreaHeight)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val goalY = size.height * (1f - goalFraction)
                drawLine(
                    color = AnalyticsTokens.SageText.copy(alpha = 0.35f),
                    start = Offset(0f, goalY),
                    end = Offset(size.width, goalY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            }

            // Inline goal tag pinned above the dashed line on the right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = (barAreaHeight.value * (1f - goalFraction) - 18f).coerceAtLeast(0f).dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(AnalyticsTokens.SurfaceSubtle)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Goal ${String.format(Locale.US, "%.1fk", goal / 1000f)}",
                    color = AnalyticsTokens.SageText,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                data.forEachIndexed { index, item ->
                    val isSelected = index == selectedIndex
                    val isOver = item.calories > goal
                    val targetFraction = (item.calories / maxScale).coerceIn(0.08f, 1f)
                    val animatedFraction by animateFloatAsState(
                        targetValue = if (played) targetFraction else 0f,
                        animationSpec = tween(550, delayMillis = index * 45, easing = FastOutSlowInEasing),
                        label = "bar_height_$index"
                    )

                    val barBrush = when {
                        isSelected && isOver -> Brush.verticalGradient(
                            listOf(AnalyticsTokens.Carbs, Color(0xFFB55D18))
                        )
                        isSelected -> Brush.verticalGradient(
                            listOf(AnalyticsTokens.ForestMid, AnalyticsTokens.ForestDeep)
                        )
                        isOver -> Brush.verticalGradient(
                            listOf(AnalyticsTokens.Carbs.copy(alpha = 0.45f), AnalyticsTokens.Carbs.copy(alpha = 0.28f))
                        )
                        else -> Brush.verticalGradient(
                            listOf(AnalyticsTokens.SageText.copy(alpha = 0.34f), AnalyticsTokens.SageText.copy(alpha = 0.18f))
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(remember { MutableInteractionSource() }, null) { onSelect(index) },
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        // Subtle track behind bar
                        Box(
                            modifier = Modifier
                                .width(26.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AnalyticsTokens.SurfaceSubtle.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(barAreaHeight * animatedFraction)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(barBrush)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Day labels & compact value strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            data.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                val isOver = item.calories > goal
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(remember { MutableInteractionSource() }, null) { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.day,
                        color = if (isSelected) AnalyticsTokens.ForestText else AnalyticsTokens.MutedText,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = String.format(Locale.US, "%.1fk", item.calories / 1000f),
                        color = when {
                            isSelected && isOver -> AnalyticsTokens.Carbs
                            isSelected -> AnalyticsTokens.SageText
                            else -> AnalyticsTokens.MutedText.copy(alpha = 0.7f)
                        },
                        fontSize = 9.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(width = if (isSelected) 16.dp else 4.dp, height = 3.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected && isOver -> AnalyticsTokens.Carbs
                                    isSelected -> AnalyticsTokens.ForestDeep
                                    else -> Color.Transparent
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroBalanceSection(macros: List<MacroItem>) {
    val totalGrams = remember(macros) { macros.sumOf { it.current }.coerceAtLeast(1) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "Macro balance",
                    color = AnalyticsTokens.ForestText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Today's intake against targets",
                    color = AnalyticsTokens.MutedText,
                    fontSize = 12.sp
                )
            }
            Text(
                text = "${totalGrams}g logged",
                color = AnalyticsTokens.SageText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

        // Unified proportional macro distribution strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(AnalyticsTokens.SurfaceSubtle),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            macros.forEach { macro ->
                val weight = (macro.current.toFloat() / totalGrams).coerceAtLeast(0.05f)
                Box(
                    modifier = Modifier
                        .weight(weight)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(macro.accent)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // 3-column bento tiles with circular progress rings
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            macros.forEach { macro ->
                MacroBentoTile(
                    item = macro,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MacroBentoTile(item: MacroItem, modifier: Modifier = Modifier) {
    val animatedRatio by animateFloatAsState(
        targetValue = item.ratio,
        animationSpec = tween(650, easing = FastOutSlowInEasing),
        label = "macro_ring_${item.label}"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = AnalyticsTokens.Surface,
        border = BorderStroke(1.dp, AnalyticsTokens.Hairline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(item.accent, CircleShape)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = item.label,
                    color = AnalyticsTokens.ForestText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 5.5.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    val topLeft = Offset(inset, inset)

                    drawArc(
                        color = item.tint,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke)
                    )
                    drawArc(
                        color = item.accent,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedRatio,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${(item.ratio * 100).roundToInt()}%",
                    color = AnalyticsTokens.ForestText,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "${item.current}/${item.goal}${item.unit}",
                color = AnalyticsTokens.ForestText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = if (item.remaining > 0) "${item.remaining}${item.unit} left" else "Goal met",
                color = AnalyticsTokens.MutedText,
                fontSize = 10.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EditorialInsightStrip(average: Int, diff: Int) {
    val statusPhrase = if (diff <= 0) "${abs(diff)} kcal below" else "$diff kcal above"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = AnalyticsTokens.SageTint,
        border = BorderStroke(1.dp, AnalyticsTokens.SageText.copy(alpha = 0.14f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(AnalyticsTokens.ForestDeep)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "WEEKLY TAKEAWAY",
                    color = AnalyticsTokens.ForestText,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Averaging ${"%,d".format(Locale.US, average)} kcal/day ($statusPhrase your target). Consistent meal logging will sharpen your weekly trend.",
                    color = AnalyticsTokens.SageText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}