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

// Fresh, organic nutrition palette
private object NutritionPalette {
    val Background = Color(0xFFF6F8F6)
    val Surface = Color(0xFFFFFFFF)
    val PrimaryDark = Color(0xFF134E41)
    val PrimaryMid = Color(0xFF1D6F5B)
    val AccentMint = Color(0xFF7BE495)
    val SoftGreenBg = Color(0xFFE9F6EE)
    val TextPrimary = Color(0xFF172621)
    val TextSecondary = Color(0xFF64756E)
    val BorderLight = Color(0xFFE7EDE9)

    // Macro colors
    val ProteinColor = Color(0xFF3A86FF)
    val ProteinBg = Color(0xFFEBF3FF)
    val CarbsColor = Color(0xFFF4A261)
    val CarbsBg = Color(0xFFFFF4E6)
    val FatColor = Color(0xFFE76F51)
    val FatBg = Color(0xFFFDEEE9)

    // Hydration
    val WaterColor = Color(0xFF2EC4B6)
    val WaterBg = Color(0xFFE6F8F6)
}

@Composable
fun OverviewPage() {
    var glassesDrank by remember { mutableIntStateOf(5) }
    val waterGoal = 8

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NutritionPalette.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SMARTFOOD",
                    color = NutritionPalette.PrimaryMid,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.2.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Your daily overview",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NutritionPalette.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Nourish your body with mindful choices.",
                    color = NutritionPalette.TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = NutritionPalette.SoftGreenBg,
                border = BorderStroke(1.dp, NutritionPalette.AccentMint.copy(alpha = 0.5f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("🥗", fontSize = 23.sp)
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // Hero Calorie Summary Card with Circular Gauge
        CalorieSummaryCard(
            eaten = 840,
            goal = 2000
        )

        Spacer(Modifier.height(22.dp))

        // Macro Intake Section
        SectionTitle("Macros", "Today's balance")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MacroCard(
                title = "Protein",
                current = 42,
                goal = 75,
                unit = "g",
                tint = NutritionPalette.ProteinBg,
                accent = NutritionPalette.ProteinColor,
                modifier = Modifier.weight(1f)
            )
            MacroCard(
                title = "Carbs",
                current = 128,
                goal = 220,
                unit = "g",
                tint = NutritionPalette.CarbsBg,
                accent = NutritionPalette.CarbsColor,
                modifier = Modifier.weight(1f)
            )
            MacroCard(
                title = "Fat",
                current = 38,
                goal = 60,
                unit = "g",
                tint = NutritionPalette.FatBg,
                accent = NutritionPalette.FatColor,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(18.dp))

        // Interactive Hydration Tracker
        HydrationCard(
            currentGlasses = glassesDrank,
            goalGlasses = waterGoal,
            onAddGlass = { if (glassesDrank < waterGoal) glassesDrank++ },
            onRemoveGlass = { if (glassesDrank > 0) glassesDrank-- }
        )

        Spacer(Modifier.height(24.dp))

        // Meals Section
        SectionTitle("Today's meals", "View all")
        Spacer(Modifier.height(12.dp))
        MealRow(
            icon = "🌅",
            iconBg = Color(0xFFFFF4E0),
            title = "Breakfast",
            description = "Oats, banana & milk",
            time = "8:30 AM",
            calories = "320 kcal",
            isAdded = true
        )
        Spacer(Modifier.height(10.dp))
        MealRow(
            icon = "☀️",
            iconBg = NutritionPalette.SoftGreenBg,
            title = "Lunch",
            description = "Roti, dal & mixed vegetables",
            time = "1:15 PM",
            calories = "520 kcal",
            isAdded = true
        )
        Spacer(Modifier.height(10.dp))
        MealRow(
            icon = "🌙",
            iconBg = Color(0xFFEEF1F8),
            title = "Dinner",
            description = "Tap to log your evening meal",
            time = "Not added yet",
            calories = "+ Add",
            isAdded = false
        )

        Spacer(Modifier.height(20.dp))
        Text(
            text = "Demo values — connect meal tracking to show your actual nutrition.",
            color = NutritionPalette.TextSecondary.copy(alpha = 0.8f),
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun CalorieSummaryCard(eaten: Int, goal: Int) {
    val remaining = (goal - eaten).coerceAtLeast(0)
    val progress = (eaten.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "calorie_progress"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(NutritionPalette.PrimaryDark, NutritionPalette.PrimaryMid)
                    )
                )
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "DAILY CALORIES",
                            color = NutritionPalette.AccentMint,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$remaining",
                            color = Color.White,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = " left",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "$eaten eaten of $goal kcal goal",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        MiniStat(label = "Eaten", value = "$eaten kcal")
                        MiniStat(label = "Target", value = "$goal kcal")
                    }
                }

                Spacer(Modifier.width(12.dp))

                // Circular Progress Ring
                Box(
                    modifier = Modifier.size(104.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 10.dp.toPx()
                        drawArc(
                            color = Color.White.copy(alpha = 0.16f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = NutritionPalette.AccentMint,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "done",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 10.sp
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SectionTitle(title: String, action: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = NutritionPalette.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = action,
            color = NutritionPalette.PrimaryMid,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MacroCard(
    title: String,
    current: Int,
    goal: Int,
    unit: String,
    tint: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val progress = (current.toFloat() / goal.toFloat()).coerceIn(0f, 1f)

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NutritionPalette.Surface),
        border = BorderStroke(1.dp, NutritionPalette.BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(tint, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(accent, CircleShape)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                color = NutritionPalette.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$current",
                    color = NutritionPalette.TextPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$unit / $goal$unit",
                    color = NutritionPalette.TextSecondary,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(start = 3.dp, bottom = 3.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = accent,
                trackColor = tint
            )
        }
    }
}

@Composable
private fun HydrationCard(
    currentGlasses: Int,
    goalGlasses: Int,
    onAddGlass: () -> Unit,
    onRemoveGlass: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NutritionPalette.WaterBg),
        border = BorderStroke(1.dp, NutritionPalette.WaterColor.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(NutritionPalette.WaterColor.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("💧", fontSize = 19.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hydration",
                    color = NutritionPalette.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$currentGlasses of $goalGlasses glasses today",
                    color = NutritionPalette.TextSecondary,
                    fontSize = 11.sp
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = NutritionPalette.Surface,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { onRemoveGlass() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("−", color = NutritionPalette.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = NutritionPalette.WaterColor,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { onAddGlass() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("+", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MealRow(
    icon: String,
    iconBg: Color,
    title: String,
    description: String,
    time: String,
    calories: String,
    isAdded: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NutritionPalette.Surface),
        border = BorderStroke(1.dp, NutritionPalette.BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(iconBg, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 22.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = NutritionPalette.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    color = NutritionPalette.TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = time,
                    color = NutritionPalette.TextSecondary.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isAdded) NutritionPalette.SoftGreenBg else NutritionPalette.PrimaryMid
            ) {
                Text(
                    text = calories,
                    color = if (isAdded) NutritionPalette.PrimaryDark else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}