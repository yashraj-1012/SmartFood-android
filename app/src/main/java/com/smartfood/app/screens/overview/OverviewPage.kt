package com.smartfood.app.screens.overview

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object OverviewPalette {
    val BackgroundTop = Color(0xFFFAF7F0)
    val BackgroundBottom = Color(0xFFF2EDE3)
    val Surface = Color(0xFFFFFEFA)
    val Border = Color(0xFFE8E1D4)
    val Forest = Color(0xFF17382B)
    val ForestLight = Color(0xFF2B5B46)
    val Lime = Color(0xFFA8E063)
    val Sage = Color(0xFFE8F0E7)
    val Muted = Color(0xFF70796F)
    val Protein = Color(0xFF47799A)
    val Carbs = Color(0xFFD58A3A)
    val Fat = Color(0xFFC96B59)
    val Water = Color(0xFF399C9B)
}

@Composable
fun OverviewPage(
    onViewAllMeals: () -> Unit = {},
    onMealClick: (String) -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(bottom = 96.dp)
) {
    var glassesDrank by remember { mutableIntStateOf(5) }
    val waterGoal = 8
    val proteinGrams = 42
    val carbsGrams = 128
    val fatGrams = 38

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(OverviewPalette.BackgroundTop, OverviewPalette.BackgroundBottom)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("YOUR NUTRITION SPACE", color = OverviewPalette.ForestLight, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.7.sp)
                Text("Daily overview", style = MaterialTheme.typography.headlineMedium, color = OverviewPalette.Forest, fontWeight = FontWeight.ExtraBold)
                Text("Small choices add up to better days.", color = OverviewPalette.Muted, fontSize = 13.sp)
            }
            Surface(shape = CircleShape, color = OverviewPalette.Sage, border = BorderStroke(1.dp, OverviewPalette.Border), modifier = Modifier.size(52.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("🥗", fontSize = 25.sp) }
            }
        }

        Spacer(Modifier.height(22.dp))
        CalorieSummaryCard(
            eaten = 840,
            goal = 2000,
            proteinKcal = proteinGrams * 4,
            carbsKcal = carbsGrams * 4,
            fatKcal = fatGrams * 9
        )

        Spacer(Modifier.height(24.dp))
        SectionHeading("Your macros", "A closer look at today's balance", "Meals", onViewAllMeals)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            MacroCard("Protein", proteinGrams, 75, OverviewPalette.Protein, Modifier.weight(1f))
            MacroCard("Carbs", carbsGrams, 220, OverviewPalette.Carbs, Modifier.weight(1f))
            MacroCard("Fat", fatGrams, 60, OverviewPalette.Fat, Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))
        HydrationCard(glassesDrank, waterGoal) { glassesDrank = it }

        Spacer(Modifier.height(24.dp))
        SectionHeading("Today's meals", "Keep track of what you've enjoyed", "View all", onViewAllMeals)
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MealRow("🌅", "Breakfast", "Oats, banana & milk", "8:30 AM", "320 kcal", true, OverviewPalette.Carbs) { onMealClick("Breakfast") }
            MealRow("☀️", "Lunch", "Roti, dal & mixed vegetables", "1:15 PM", "520 kcal", true, OverviewPalette.ForestLight) { onMealClick("Lunch") }
            MealRow("🌙", "Dinner", "Add your evening meal", "Not logged yet", "＋ Log", false, OverviewPalette.Fat) { onMealClick("Dinner") }
        }

        Spacer(Modifier.height(12.dp))
        Text("Preview nutrition values · Connect meal tracking to see your own daily totals.", color = OverviewPalette.Muted, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(horizontal = 2.dp))
        Spacer(Modifier.height(contentPadding.calculateBottomPadding() + 12.dp))
    }
}

@Composable
private fun CalorieSummaryCard(eaten: Int, goal: Int, proteinKcal: Int, carbsKcal: Int, fatKcal: Int) {
    val remaining = (goal - eaten).coerceAtLeast(0)
    val progress = if (goal > 0) (eaten.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(progress, tween(650, easing = FastOutSlowInEasing), label = "overview_calorie_progress")
    val total = (proteinKcal + carbsKcal + fatKcal).coerceAtLeast(1)

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), color = OverviewPalette.Forest, shadowElevation = 5.dp) {
        Column(
            modifier = Modifier.background(Brush.linearGradient(listOf(OverviewPalette.Forest, OverviewPalette.ForestLight))).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("CALORIE INTAKE", color = OverviewPalette.Lime, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("%,d".format(remaining), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                        Text(" kcal left", color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, modifier = Modifier.padding(start = 5.dp, bottom = 6.dp))
                    }
                    Text("%,d eaten of %,d kcal".format(eaten, goal), color = Color.White.copy(alpha = 0.76f), fontSize = 12.sp)
                }
                Box(modifier = Modifier.size(86.dp).background(Color.White.copy(alpha = 0.08f), CircleShape).padding(9.dp), contentAlignment = Alignment.Center) {
                    CircularProgressVisual(animatedProgress)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${(progress * 100).toInt()}%", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text("of goal", color = Color.White.copy(alpha = 0.72f), fontSize = 9.sp)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f))) {
                    Box(Modifier.weight((carbsKcal.toFloat() / total).coerceAtLeast(0.01f)).fillMaxHeight().background(OverviewPalette.Carbs))
                    Box(Modifier.weight((proteinKcal.toFloat() / total).coerceAtLeast(0.01f)).fillMaxHeight().background(OverviewPalette.Protein))
                    Box(Modifier.weight((fatKcal.toFloat() / total).coerceAtLeast(0.01f)).fillMaxHeight().background(OverviewPalette.Fat))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MacroLegend(OverviewPalette.Carbs, "Carbs")
                    MacroLegend(OverviewPalette.Protein, "Protein")
                    MacroLegend(OverviewPalette.Fat, "Fat")
                }
            }
        }
    }
}

@Composable
private fun CircularProgressVisual(progress: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = 7.dp.toPx()
        drawArc(Color.White.copy(alpha = 0.18f), -90f, 360f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        drawArc(OverviewPalette.Lime, -90f, 360f * progress, false, style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    }
}

@Composable
private fun MacroLegend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(7.dp).background(color, CircleShape))
        Text(label, color = Color.White.copy(alpha = 0.82f), fontSize = 10.sp)
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String, action: String, onAction: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = OverviewPalette.Forest, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, color = OverviewPalette.Muted, fontSize = 11.sp)
        }
        Surface(onClick = onAction, color = OverviewPalette.Sage, shape = RoundedCornerShape(50)) {
            Row(modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(action, color = OverviewPalette.Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = OverviewPalette.Forest, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun MacroCard(title: String, current: Int, goal: Int, accent: Color, modifier: Modifier = Modifier) {
    val progress = if (goal > 0) (current.toFloat() / goal).coerceIn(0f, 1f) else 0f
    Surface(modifier = modifier, shape = RoundedCornerShape(19.dp), color = OverviewPalette.Surface, border = BorderStroke(1.dp, OverviewPalette.Border)) {
        Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(8.dp).background(accent, CircleShape))
            Text(title, color = OverviewPalette.Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text("${current}g", color = OverviewPalette.Forest, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
            Text("of ${goal}g", color = OverviewPalette.Muted, fontSize = 10.sp)
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape), color = accent, trackColor = accent.copy(alpha = 0.13f))
        }
    }
}

@Composable
private fun HydrationCard(current: Int, goal: Int, onSelect: (Int) -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = OverviewPalette.Surface, border = BorderStroke(1.dp, OverviewPalette.Border)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(38.dp).background(OverviewPalette.Water.copy(alpha = 0.12f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    Text("💧", fontSize = 19.sp)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Water intake", color = OverviewPalette.Forest, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("$current of $goal glasses · ${current * 250} ml", color = OverviewPalette.Muted, fontSize = 11.sp)
                }
                Text("${if (goal > 0) current * 100 / goal else 0}%", color = OverviewPalette.Water, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                for (index in 1..goal) {
                    val filled = index <= current
                    Box(modifier = Modifier.weight(1f).height(9.dp).clip(CircleShape).background(if (filled) OverviewPalette.Water else OverviewPalette.Water.copy(alpha = 0.14f)).clickable { onSelect(if (index == current) index - 1 else index) })
                }
            }
            Text("Tap a segment to update your glasses.", color = OverviewPalette.Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun MealRow(icon: String, title: String, description: String, time: String, calories: String, isAdded: Boolean, accent: Color, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(19.dp), color = OverviewPalette.Surface, border = BorderStroke(1.dp, OverviewPalette.Border), onClick = onClick) {
        Row(modifier = Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(46.dp).background(accent.copy(alpha = 0.13f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text(icon, fontSize = 21.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = OverviewPalette.Forest, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(description, color = OverviewPalette.Muted, fontSize = 11.sp, maxLines = 1)
                Text(time, color = OverviewPalette.Muted.copy(alpha = 0.85f), fontSize = 10.sp)
            }
            Surface(shape = RoundedCornerShape(50), color = if (isAdded) OverviewPalette.Sage else OverviewPalette.Forest) {
                Text(calories, color = if (isAdded) OverviewPalette.Forest else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
            }
        }
    }
}
