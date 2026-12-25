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

// Warm editorial kitchen & nutrition palette
private object KitchenPalette {
    val CanvasBg = Color(0xFFF5EFE6)
    val CardLinen = Color(0xFFFFFCF7)
    val CardBorder = Color(0xFFE7DEC9)

    val ForestDeep = Color(0xFF17382B)
    val ForestMid = Color(0xFF2B5B46)
    val LimeGlow = Color(0xFFA8E063)
    val SageSoft = Color(0xFFE4EFE6)

    val InkPrimary = Color(0xFF1E241F)
    val InkSecondary = Color(0xFF6B7066)

    // Macros
    val ProteinAccent = Color(0xFF346A8E)
    val ProteinTint = Color(0xFFE3EFF7)

    val CarbsAccent = Color(0xFFD9822B)
    val CarbsTint = Color(0xFFFCF0DF)

    val FatAccent = Color(0xFFD65A47)
    val FatTint = Color(0xFFFCE8E4)

    // Hydration
    val AquaAccent = Color(0xFF1F9D9B)
    val AquaTint = Color(0xFFE1F4F3)

    // Meal badges
    val BreakfastBg = Color(0xFFFFEED6)
    val LunchBg = Color(0xFFE3F1E5)
    val DinnerPendingBg = Color(0xFFF3E8E6)
    val TerracottaCta = Color(0xFFD65A47)
}

@Composable
fun OverviewPage(
    onViewAllMeals: () -> Unit = {},
    onMealClick: (String) -> Unit = {}
) {
    var glassesDrank by remember { mutableIntStateOf(5) }
    val waterGoal = 8

    val proteinGrams = 42
    val carbsGrams = 128
    val fatGrams = 38

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF9F4EC),
                        KitchenPalette.CanvasBg
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        // Editorial Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(KitchenPalette.TerracottaCta, CircleShape)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "SMARTFOOD",
                        color = KitchenPalette.ForestMid,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.4.sp
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "Your daily overview",
                    style = MaterialTheme.typography.headlineSmall,
                    color = KitchenPalette.InkPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Balanced plates, steady energy.",
                    color = KitchenPalette.InkSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(18.dp),
                color = KitchenPalette.CardLinen,
                border = BorderStroke(1.5.dp, KitchenPalette.CardBorder),
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("🥗", fontSize = 25.sp)
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // Hero Calorie Summary Card
        CalorieSummaryCard(
            eaten = 840,
            goal = 2000,
            proteinKcal = proteinGrams * 4,
            carbsKcal = carbsGrams * 4,
            fatKcal = fatGrams * 9
        )

        Spacer(Modifier.height(22.dp))

        // Macro Section
        SectionTitle(
            title = "Macros",
            action = "Target split",
            onActionClick = onViewAllMeals
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MacroCard(
                title = "Protein",
                current = proteinGrams,
                goal = 75,
                unit = "g",
                tint = KitchenPalette.ProteinTint,
                accent = KitchenPalette.ProteinAccent,
                modifier = Modifier.weight(1f)
            )
            MacroCard(
                title = "Carbs",
                current = carbsGrams,
                goal = 220,
                unit = "g",
                tint = KitchenPalette.CarbsTint,
                accent = KitchenPalette.CarbsAccent,
                modifier = Modifier.weight(1f)
            )
            MacroCard(
                title = "Fat",
                current = fatGrams,
                goal = 60,
                unit = "g",
                tint = KitchenPalette.FatTint,
                accent = KitchenPalette.FatAccent,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(18.dp))

        // Segmented Hydration Tracker
        HydrationCard(
            currentGlasses = glassesDrank,
            goalGlasses = waterGoal,
            onSelectGlasses = { glassesDrank = it }
        )

        Spacer(Modifier.height(24.dp))

        // Meals Section
        SectionTitle(
            title = "Today's meals",
            action = "View all",
            onActionClick = onViewAllMeals
        )
        Spacer(Modifier.height(12.dp))
        MealRow(
            icon = "🌅",
            iconBg = KitchenPalette.BreakfastBg,
            accentStripe = KitchenPalette.CarbsAccent,
            title = "Breakfast",
            description = "Oats, banana & milk",
            time = "8:30 AM",
            calories = "320 kcal",
            isAdded = true,
            onClick = { onMealClick("Breakfast") }
        )
        Spacer(Modifier.height(10.dp))
        MealRow(
            icon = "☀️",
            iconBg = KitchenPalette.LunchBg,
            accentStripe = KitchenPalette.ForestMid,
            title = "Lunch",
            description = "Roti, dal & mixed vegetables",
            time = "1:15 PM",
            calories = "520 kcal",
            isAdded = true,
            onClick = { onMealClick("Lunch") }
        )
        Spacer(Modifier.height(10.dp))
        MealRow(
            icon = "🌙",
            iconBg = KitchenPalette.DinnerPendingBg,
            accentStripe = KitchenPalette.TerracottaCta,
            title = "Dinner",
            description = "Tap to log your evening meal",
            time = "Not added yet",
            calories = "+ Log",
            isAdded = false,
            onClick = { onMealClick("Dinner") }
        )

        Spacer(Modifier.height(20.dp))
        Text(
            text = "Demo values — connect meal tracking to show your actual nutrition.",
            color = KitchenPalette.InkSecondary.copy(alpha = 0.85f),
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )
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
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "calorie_progress"
    )

    val macroTotal = (proteinKcal + carbsKcal + fatKcal).coerceAtLeast(1)
    val pWeight = proteinKcal.toFloat() / macroTotal
    val cWeight = carbsKcal.toFloat() / macroTotal
    val fWeight = fatKcal.toFloat() / macroTotal

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            KitchenPalette.ForestDeep,
                            KitchenPalette.ForestMid,
                            Color(0xFF4A6B4A)
                        )
                    )
                )
                .padding(22.dp)
        ) {
            Column {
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
                                color = KitchenPalette.LimeGlow,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.5.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$remaining",
                                color = Color.White,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = " kcal left",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(start = 5.dp, bottom = 7.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "$eaten eaten of $goal kcal goal",
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Box(
                        modifier = Modifier.size(106.dp),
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
                                color = KitchenPalette.LimeGlow,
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
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "goal",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Stacked macro energy bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.15f))
                ) {
                    Box(
                        modifier = Modifier
                            .weight(cWeight.coerceAtLeast(0.01f))
                            .fillMaxHeight()
                            .background(KitchenPalette.CarbsAccent)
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
                            .background(KitchenPalette.TerracottaCta)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EnergyLegendDot(KitchenPalette.CarbsAccent, "Carbs $carbsKcal")
                    EnergyLegendDot(Color(0xFF63A4D6), "Protein $proteinKcal")
                    EnergyLegendDot(KitchenPalette.TerracottaCta, "Fat $fatKcal")
                }
            }
        }
    }
}

@Composable
private fun EnergyLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(color, CircleShape)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.82f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SectionTitle(
    title: String,
    action: String,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = KitchenPalette.InkPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = action,
            color = KitchenPalette.TerracottaCta,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onActionClick() }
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
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = KitchenPalette.CardLinen),
        border = BorderStroke(1.dp, KitchenPalette.CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(tint, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(accent, CircleShape)
                    )
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    color = accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                color = KitchenPalette.InkSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$current",
                    color = KitchenPalette.InkPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "$unit / $goal$unit",
                    color = KitchenPalette.InkSecondary,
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
    onSelectGlasses: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = KitchenPalette.CardLinen),
        border = BorderStroke(1.dp, KitchenPalette.AquaAccent.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(KitchenPalette.AquaTint, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("💧", fontSize = 18.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hydration",
                        color = KitchenPalette.InkPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$currentGlasses of $goalGlasses glasses (${currentGlasses * 250} ml)",
                        color = KitchenPalette.InkSecondary,
                        fontSize = 11.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = KitchenPalette.AquaTint
                ) {
                    Text(
                        text = "${(currentGlasses * 100) / goalGlasses}%",
                        color = KitchenPalette.AquaAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (index in 1..goalGlasses) {
                    val filled = index <= currentGlasses
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (filled) KitchenPalette.AquaAccent
                                else KitchenPalette.AquaTint
                            )
                            .clickable {
                                onSelectGlasses(if (index == currentGlasses) index - 1 else index)
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun MealRow(
    icon: String,
    iconBg: Color,
    accentStripe: Color,
    title: String,
    description: String,
    time: String,
    calories: String,
    isAdded: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = KitchenPalette.CardLinen),
        border = BorderStroke(
            width = 1.dp,
            color = if (isAdded) KitchenPalette.CardBorder else KitchenPalette.TerracottaCta.copy(alpha = 0.35f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(54.dp)
                    .background(accentStripe)
            )
            Spacer(Modifier.width(12.dp))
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
                    color = KitchenPalette.InkPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    color = KitchenPalette.InkSecondary,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = time,
                    color = KitchenPalette.InkSecondary.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isAdded) KitchenPalette.SageSoft else KitchenPalette.TerracottaCta
            ) {
                Text(
                    text = calories,
                    color = if (isAdded) KitchenPalette.ForestDeep else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}