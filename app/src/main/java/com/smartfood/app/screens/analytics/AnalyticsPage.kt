package com.smartfood.app.screens.analytics

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.abs

private object AnalyticsPalette {
    val BackgroundTop = Color(0xFFFBF7F0)
    val BackgroundBottom = Color(0xFFF3ECE0)
    val Card = Color(0xFFFFFDF9)
    val Forest = Color(0xFF143327)
    val ForestLight = Color(0xFF1F4D3B)
    val Green = Color(0xFF2B5B46)
    val Lime = Color(0xFFB4EC6B)
    val Muted = Color(0xFF6B7268)
    val Border = Color(0xFFE7DFCE)
    val Blue = Color(0xFF2E6F9E)
    val BlueTint = Color(0xFFE5F1F8)
    val Orange = Color(0xFFD97B29)
    val OrangeTint = Color(0xFFFCF0E0)
    val Red = Color(0xFFD45542)
    val RedTint = Color(0xFFFCE8E4)
    val Sage = Color(0xFFE6F0E7)
}

private data class DayIntake(val day: String, val calories: Int)

@Composable
fun AnalyticsPage() {
    val dailyGoal = 2000
    val week = remember {
        listOf(
            DayIntake("Mon", 1680), DayIntake("Tue", 1920),
            DayIntake("Wed", 1540), DayIntake("Thu", 2100),
            DayIntake("Fri", 1780), DayIntake("Sat", 2250),
            DayIntake("Sun", 1840)
        )
    }
    val average = remember(week) { week.map { it.calories }.average().toInt() }
    val diff = average - dailyGoal
    var selectedDayIndex by remember { mutableIntStateOf(6) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AnalyticsPalette.BackgroundTop, AnalyticsPalette.BackgroundBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))
        Text("YOUR NUTRITION", color = AnalyticsPalette.Green, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp)
        Text("Analytics", style = MaterialTheme.typography.headlineLarge, color = AnalyticsPalette.Forest, fontWeight = FontWeight.ExtraBold)
        Text("A clearer picture of your eating habits.", color = AnalyticsPalette.Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))

        HeroAverageCard(average, dailyGoal, diff)
        Spacer(Modifier.height(14.dp))
        CalorieIntakeCard(week, dailyGoal, selectedDayIndex) { selectedDayIndex = it }

        Spacer(Modifier.height(18.dp))
        Text("Macro balance", color = AnalyticsPalette.Forest, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text("Today's intake against your targets", color = AnalyticsPalette.Muted, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))

        MacroProgressCard("Protein", 42, 75, "g", AnalyticsPalette.Blue, AnalyticsPalette.BlueTint)
        Spacer(Modifier.height(8.dp))
        MacroProgressCard("Carbohydrates", 128, 220, "g", AnalyticsPalette.Orange, AnalyticsPalette.OrangeTint)
        Spacer(Modifier.height(8.dp))
        MacroProgressCard("Fat", 38, 60, "g", AnalyticsPalette.Red, AnalyticsPalette.RedTint)

        Spacer(Modifier.height(14.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = AnalyticsPalette.Sage,
            border = BorderStroke(1.dp, AnalyticsPalette.Green.copy(alpha = 0.15f))
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp).background(AnalyticsPalette.Forest, CircleShape), contentAlignment = Alignment.Center) {
                    Text("✦", color = AnalyticsPalette.Lime, fontSize = 14.sp)
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Avg ${"%,d".format(average)} kcal/day (${abs(diff)} ${if (diff <= 0) "below" else "above"} target). Log meals consistently for real trends.",
                    color = AnalyticsPalette.Green,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun HeroAverageCard(average: Int, dailyGoal: Int, diff: Int) {
    val progress by animateFloatAsState(
        targetValue = (average.toFloat() / dailyGoal).coerceIn(0f, 1f),
        animationSpec = tween(650, easing = FastOutSlowInEasing),
        label = "hero_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(AnalyticsPalette.Forest, AnalyticsPalette.ForestLight)))
            .padding(20.dp)
    ) {
        Column {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("WEEKLY CALORIE AVERAGE", color = AnalyticsPalette.Lime, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.12f)) {
                    Text(
                        text = if (diff <= 0) "$diff kcal" else "+$diff kcal",
                        color = AnalyticsPalette.Lime,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("%,d".format(average), color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                Text(" kcal / day", color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp, bottom = 6.dp))
            }
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = AnalyticsPalette.Lime,
                trackColor = Color.White.copy(alpha = 0.16f),
                strokeCap = StrokeCap.Round
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${(progress * 100).toInt()}% of goal", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                Text("Target: ${"%,d".format(dailyGoal)} kcal", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun CalorieIntakeCard(
    data: List<DayIntake>,
    dailyGoal: Int,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val selected = data[selectedIndex]
    val diff = selected.calories - dailyGoal
    val isOver = diff > 0
    val lowest = remember(data) { data.minByOrNull { it.calories } }
    val highest = remember(data) { data.maxByOrNull { it.calories } }
    val onTargetCount = remember(data, dailyGoal) { data.count { it.calories <= dailyGoal } }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = AnalyticsPalette.Card),
        border = BorderStroke(1.dp, AnalyticsPalette.Border),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Calorie intake", color = AnalyticsPalette.Forest, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Last 7 days · Tap a bar", color = AnalyticsPalette.Muted, fontSize = 11.sp)
                }
                Surface(shape = RoundedCornerShape(12.dp), color = if (isOver) AnalyticsPalette.OrangeTint else AnalyticsPalette.Sage) {
                    Column(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${selected.day} · ${"%,d".format(selected.calories)}",
                            color = if (isOver) AnalyticsPalette.Orange else AnalyticsPalette.Forest,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isOver) "+$diff over" else "$diff under",
                            color = if (isOver) AnalyticsPalette.Orange else AnalyticsPalette.Green,
                            fontSize = 9.5.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            WeeklyBarChart(data, dailyGoal, selectedIndex, onSelect)
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = AnalyticsPalette.Border, thickness = 1.dp)
            Spacer(Modifier.height(10.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatCell("LOWEST", lowest?.let { "${it.calories} (${it.day})" } ?: "-", AnalyticsPalette.Green)
                StatCell("HIGHEST", highest?.let { "${it.calories} (${it.day})" } ?: "-", AnalyticsPalette.Orange)
                StatCell("UNDER GOAL", "$onTargetCount/${data.size} days", AnalyticsPalette.Forest)
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, color: Color) {
    Column {
        Text(label, color = AnalyticsPalette.Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
        Text(value, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WeeklyBarChart(
    data: List<DayIntake>,
    goal: Int,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val maxValue = 2600f
    val barHeight = 94.dp
    var played by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { played = true }
    val goalFraction = (goal / maxValue).coerceIn(0f, 1f)

    Box(Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .padding(top = 18.dp)
                .drawBehind {
                    val y = size.height * (1f - goalFraction)
                    drawLine(
                        color = AnalyticsPalette.Green.copy(alpha = 0.35f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                }
        ) {
            Text(
                text = "Goal ${String.format(Locale.US, "%.1fk", goal / 1000f)}",
                color = AnalyticsPalette.Green.copy(alpha = 0.7f),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = (barHeight.value * (1f - goalFraction) - 13f).coerceAtLeast(0f).dp)
                    .background(AnalyticsPalette.Card)
                    .padding(start = 4.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(barHeight + 42.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            data.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                val isOver = item.calories > goal
                val target = (item.calories / maxValue).coerceIn(0.08f, 1f)
                val animated by animateFloatAsState(
                    targetValue = if (played) target else 0f,
                    animationSpec = tween(520, delayMillis = index * 40, easing = FastOutSlowInEasing),
                    label = "bar_$index"
                )
                val color = when {
                    isSelected && isOver -> AnalyticsPalette.Orange
                    isSelected -> AnalyticsPalette.Forest
                    isOver -> AnalyticsPalette.Orange.copy(alpha = 0.55f)
                    else -> AnalyticsPalette.Green.copy(alpha = 0.38f)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(remember { MutableInteractionSource() }, null) { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1fk", item.calories / 1000f),
                        color = if (isSelected) AnalyticsPalette.Forest else AnalyticsPalette.Muted,
                        fontSize = 9.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier.width(24.dp).height(barHeight).clip(RoundedCornerShape(8.dp)).background(AnalyticsPalette.Border.copy(alpha = 0.28f)),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(Modifier.fillMaxWidth().height(barHeight * animated).clip(RoundedCornerShape(8.dp)).background(color))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.day,
                        color = if (isSelected) AnalyticsPalette.Forest else AnalyticsPalette.Muted,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                    )
                    Box(
                        Modifier
                            .padding(top = 2.dp)
                            .size(4.dp)
                            .background(if (isSelected) color else Color.Transparent, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroProgressCard(title: String, current: Int, goal: Int, unit: String, accent: Color, tint: Color) {
    val ratio = (current.toFloat() / goal).coerceIn(0f, 1f)
    val remaining = (goal - current).coerceAtLeast(0)
    val animated by animateFloatAsState(ratio, tween(600, easing = FastOutSlowInEasing), label = "macro_$title")

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = AnalyticsPalette.Card,
        border = BorderStroke(1.dp, AnalyticsPalette.Border)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).background(accent, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(title, color = AnalyticsPalette.Forest, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("$current / $goal $unit", color = AnalyticsPalette.Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(50), color = tint) {
                    Text(
                        text = "${(ratio * 100).toInt()}%",
                        color = accent,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { animated },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                color = accent,
                trackColor = tint,
                strokeCap = StrokeCap.Round
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = if (remaining > 0) "$remaining$unit remaining today" else "Daily target reached",
                color = AnalyticsPalette.Muted,
                fontSize = 11.sp
            )
        }
    }
}