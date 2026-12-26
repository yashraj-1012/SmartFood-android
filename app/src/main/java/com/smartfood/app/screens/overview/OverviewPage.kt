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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object KitchenPalette {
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
    val Protein = Color(0xFF346A8E)
    val Carbs = Color(0xFFD9822B)
    val Fat = Color(0xFFD65A47)
    val Aqua = Color(0xFF1F9D9B)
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
            .background(Brush.verticalGradient(listOf(KitchenPalette.CanvasTop, KitchenPalette.CanvasBg)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(20.dp))

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SMARTFOOD · SAMPLE",
                    color = KitchenPalette.ForestMid,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Your daily overview",
                    style = MaterialTheme.typography.headlineSmall,
                    color = KitchenPalette.InkPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Balanced plates, steady energy.",
                    color = KitchenPalette.InkSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(16.dp),
                color = KitchenPalette.CardLinen,
                border = BorderStroke(1.dp, KitchenPalette.Border)
            ) {
                Box(contentAlignment = Alignment.Center) { Text("🥗", fontSize = 23.sp) }
            }
        }

        Spacer(Modifier.height(18.dp))

        CalorieSummaryCard(
            eaten = 840,
            goal = 2000,
            proteinKcal = proteinGrams * 4,
            carbsKcal = carbsGrams * 4,
            fatKcal = fatGrams * 9
        )

        Spacer(Modifier.height(18.dp))

        SectionHeader(title = "Macros", action = "View meals", onAction = onViewAllMeals)
        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MacroCard("Protein", proteinGrams, 75, KitchenPalette.Protein, Modifier.weight(1f))
            MacroCard("Carbs", carbsGrams, 220, KitchenPalette.Carbs, Modifier.weight(1f))
            MacroCard("Fat", fatGrams, 60, KitchenPalette.Fat, Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))

        HydrationCard(
            current = glassesDrank,
            goal = waterGoal,
            onSelect = { glassesDrank = it }
        )

        Spacer(Modifier.height(20.dp))

        SectionHeader(title = "Today's meals", action = "View all", onAction = onViewAllMeals)
        Spacer(Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MealRow("🌅", "Breakfast", "Oats, banana & milk", "8:30 AM", "320 kcal", true, KitchenPalette.Carbs) { onMealClick("Breakfast") }
            MealRow("☀️", "Lunch", "Roti, dal & mixed vegetables", "1:15 PM", "520 kcal", true, KitchenPalette.ForestMid) { onMealClick("Lunch") }
            MealRow("🌙", "Dinner", "Tap to log evening meal", "Not added yet", "+ Log", false, KitchenPalette.Fat) { onMealClick("Dinner") }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Sample values shown for UI preview.",
            color = KitchenPalette.InkSecondary.copy(alpha = 0.8f),
            fontSize = 11.sp
        )
        Spacer(Modifier.height(contentPadding.calculateBottomPadding()))
    }
}

@Composable
private fun CalorieSummaryCard(
    eaten: Int,
    goal: Int,
    proteinKcal: Int,
    carbsKcal: Int,
    fatKcal: Int
) {
    val remaining = (goal - eaten).coerceAtLeast(0)
    val progress = (eaten.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "calorie_progress"
    )
    val total = (proteinKcal + carbsKcal + fatKcal).coerceAtLeast(1)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = KitchenPalette.ForestDeep
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(KitchenPalette.ForestDeep, KitchenPalette.ForestMid)))
                .padding(20.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DAILY CALORIES",
                        color = KitchenPalette.LimeGlow,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$remaining", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = " kcal left",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                        )
                    }
                    Text("$eaten eaten of $goal kcal", color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp)
                }

                Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 9.dp.toPx()
                        drawArc(Color.White.copy(alpha = 0.16f), 0f, 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
                        drawArc(KitchenPalette.LimeGlow, -90f, 360f * animatedProgress, false, style = Stroke(stroke, cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${(progress * 100).toInt()}%", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        Text("goal", color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Box(Modifier.weight((carbsKcal.toFloat() / total).coerceAtLeast(0.04f)).fillMaxHeight().background(KitchenPalette.Carbs))
                Box(Modifier.weight((proteinKcal.toFloat() / total).coerceAtLeast(0.04f)).fillMaxHeight().background(KitchenPalette.Protein))
                Box(Modifier.weight((fatKcal.toFloat() / total).coerceAtLeast(0.04f)).fillMaxHeight().background(KitchenPalette.Fat))
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                LegendDot(KitchenPalette.Carbs, "Carbs $carbsKcal")
                LegendDot(KitchenPalette.Protein, "Protein $proteinKcal")
                LegendDot(KitchenPalette.Fat, "Fat $fatKcal")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).background(color, CircleShape))
        Spacer(Modifier.width(5.dp))
        Text(label, color = Color.White.copy(alpha = 0.84f), fontSize = 10.sp)
    }
}

@Composable
private fun SectionHeader(title: String, action: String, onAction: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            color = KitchenPalette.InkPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = action,
            color = KitchenPalette.Fat,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable(onClick = onAction)
        )
    }
}

@Composable
private fun MacroCard(
    title: String,
    current: Int,
    goal: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val progress = (current.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = KitchenPalette.CardLinen,
        border = BorderStroke(1.dp, KitchenPalette.Border)
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, color = KitchenPalette.InkSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("${(progress * 100).toInt()}%", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Text("${current}g", color = KitchenPalette.InkPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("of ${goal}g", color = KitchenPalette.InkSecondary, fontSize = 10.sp)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                color = accent,
                trackColor = accent.copy(alpha = 0.15f)
            )
        }
    }
}

@Composable
private fun HydrationCard(current: Int, goal: Int, onSelect: (Int) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = KitchenPalette.CardLinen,
        border = BorderStroke(1.dp, KitchenPalette.Aqua.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("💧", fontSize = 18.sp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hydration", color = KitchenPalette.InkPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("$current of $goal glasses (${current * 250} ml)", color = KitchenPalette.InkSecondary, fontSize = 11.sp)
                }
                Text("${(current * 100) / goal}%", color = KitchenPalette.Aqua, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 1..goal) {
                    val filled = i <= current
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (filled) KitchenPalette.Aqua else KitchenPalette.Aqua.copy(alpha = 0.16f))
                            .clickable { onSelect(if (i == current) i - 1 else i) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MealRow(
    icon: String,
    title: String,
    description: String,
    time: String,
    calories: String,
    isAdded: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = KitchenPalette.CardLinen,
        border = BorderStroke(1.dp, if (isAdded) KitchenPalette.Border else KitchenPalette.Fat.copy(alpha = 0.35f)),
        onClick = onClick
    ) {
        Row(modifier = Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).background(accent.copy(alpha = 0.14f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) { Text(icon, fontSize = 21.sp) }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = KitchenPalette.InkPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(description, color = KitchenPalette.InkSecondary, fontSize = 12.sp)
                Text(time, color = KitchenPalette.InkSecondary.copy(alpha = 0.8f), fontSize = 10.sp)
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isAdded) KitchenPalette.SageSoft else KitchenPalette.Fat
            ) {
                Text(
                    text = calories,
                    color = if (isAdded) KitchenPalette.ForestDeep else Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                )
            }
        }
    }
}