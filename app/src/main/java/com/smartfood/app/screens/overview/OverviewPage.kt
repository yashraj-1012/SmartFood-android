package com.smartfood.app.screens.overview
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import com.smartfood.app.data.model.Meal
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import com.smartfood.app.data.HydrationPreferences
import androidx.compose.ui.platform.LocalContext
import com.smartfood.app.data.NutritionGoalsPreferences
private object NourishTokens {
    val CanvasBg = Color(0xFFF6F3EC)
    val SurfacePaper = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFEEE9DE)
    val Hairline = Color(0xFFE4DDD0)
    val ForestInk = Color(0xFF13261F)
    val ForestElevated = Color(0xFF1D382E)
    val LimeSignal = Color(0xFFB5E66E)
    val SageTint = Color(0xFFE6EFE8)
    val InkPrimary = Color(0xFF161A17)
    val InkSecondary = Color(0xFF666B63)
    val InkTertiary = Color(0xFF91968D)
    val Protein = Color(0xFF2E5E7E)
    val Carbs = Color(0xFFC78328)
    val Fat = Color(0xFFC85A32)
    val Hydration = Color(0xFF1C7E80)
    val HydrationSoft = Color(0xFFE3F2F2)
}
private val TabularStyle = TextStyle(fontFeatureSettings = "tnum")
private data class MacroSpec(
    val id: String,
    val label: String,
    val grams: Int,
    val goalGrams: Int,
    val kcal: Int,
    val color: Color
)
private data class MealEntry(
    val id: String,
    val title: String,
    val description: String,
    val time: String,
    val caloriesLabel: String,
    val isLogged: Boolean,
    val accent: Color
)
@Composable
fun OverviewPage(
    onViewAllMeals: () -> Unit = {},
    onMealClick: (String) -> Unit = {},
    loggedMeals: List<Meal> = emptyList(),
    contentPadding: PaddingValues = PaddingValues(bottom = 96.dp)
) {
    val context = LocalContext.current
    var glassesDrank by remember(context) { mutableIntStateOf(HydrationPreferences.todayGlasses(context)) }
    var selectedMacroId by remember { mutableStateOf<String?>(null) }
    var revealed by remember { mutableStateOf(false) }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        revealed = true
    }
    val waterGoal = HydrationPreferences.goalGlasses(context)
    val goalCalories = NutritionGoalsPreferences.calories(context)
    val goalCarbs = NutritionGoalsPreferences.carbs(context)
    val goalProtein = NutritionGoalsPreferences.protein(context)
    val goalFat = NutritionGoalsPreferences.fat(context)
    val today = remember { LocalDate.now() }
    val todayMeals = remember(loggedMeals, today) {
        loggedMeals.filter { it.loggedAt.atZone(ZoneId.systemDefault()).toLocalDate() == today }
    }
    val eatenCalories = todayMeals.sumOf { meal -> meal.foods.sumOf { it.caloriesPerServing * it.servings } }
    val carbs = todayMeals.sumOf { meal -> meal.foods.sumOf { it.carbsGrams * it.servings } }.roundToInt()
    val protein = todayMeals.sumOf { meal -> meal.foods.sumOf { it.proteinGrams * it.servings } }.roundToInt()
    val fat = todayMeals.sumOf { meal -> meal.foods.sumOf { it.fatGrams * it.servings } }.roundToInt()
    val macros = listOf(
        MacroSpec("carbs", "Carbs", carbs, goalCarbs, carbs * 4, NourishTokens.Carbs),
        MacroSpec("protein", "Protein", protein, goalProtein, protein * 4, NourishTokens.Protein),
        MacroSpec("fat", "Fat", fat, goalFat, fat * 9, NourishTokens.Fat)
    )
    val meals = remember(todayMeals) {
        todayMeals.sortedBy { it.loggedAt }.map { meal ->
            MealEntry(
                id = meal.id,
                title = meal.name,
                description = meal.foods.joinToString { it.name },
                time = meal.loggedAt.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault())),
                caloriesLabel = "${meal.foods.sumOf { it.caloriesPerServing * it.servings }} kcal",
                isLogged = true,
                accent = when (meal.name.lowercase()) {
                    "breakfast" -> NourishTokens.Carbs
                    "lunch" -> NourishTokens.ForestInk
                    "dinner" -> NourishTokens.Protein
                    else -> NourishTokens.Fat
                }
            )
        } + listOf(
            MealEntry("", "Dinner", "Tap to record your evening meal", "Pending", "Log meal", false, NourishTokens.Fat)
        ).filterNot { placeholder -> todayMeals.any { it.name.equals(placeholder.title, true) } }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NourishTokens.CanvasBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(22.dp))
            EditorialHeader(
                loggedCount = meals.count { it.isLogged },
                totalMeals = meals.size,
                onQuickLog = { onMealClick("Dinner") }
            )
            Spacer(Modifier.height(20.dp))
            EnergyInstrumentCard(
                eaten = eatenCalories,
                goal = goalCalories,
                macros = macros,
                selectedMacroId = selectedMacroId,
                onSelectMacro = { id ->
                    selectedMacroId = if (selectedMacroId == id) null else id
                },
                revealed = revealed
            )
            Spacer(Modifier.height(24.dp))
            SectionHeaderRow(
                eyebrow = "NUTRIENT TARGETS",
                title = "Macronutrients",
                actionLabel = "View meals",
                onAction = onViewAllMeals
            )
            Spacer(Modifier.height(10.dp))
            UnifiedMacroLedger(
                macros = macros,
                selectedMacroId = selectedMacroId,
                onSelectMacro = { id ->
                    selectedMacroId = if (selectedMacroId == id) null else id
                },
                revealed = revealed
            )
            Spacer(Modifier.height(14.dp))
            HydrationVesselCard(
                current = glassesDrank,
                goal = waterGoal,
                onChange = {
                    val updated = it.coerceIn(0, waterGoal)
                    glassesDrank = updated
                    HydrationPreferences.setTodayGlasses(context, updated)
                }
            )
            Spacer(Modifier.height(26.dp))
            SectionHeaderRow(
                eyebrow = "CHRONOLOGY",
                title = "Today's meals",
                actionLabel = "View all",
                onAction = onViewAllMeals
            )
            Spacer(Modifier.height(12.dp))
            MealTimeline(
                meals = meals,
                onMealClick = onMealClick
            )
            Spacer(Modifier.height(20.dp))
            PreviewFootnote()
            Spacer(Modifier.height(contentPadding.calculateBottomPadding()))
        }
    }
}
@Composable
private fun EditorialHeader(
    loggedCount: Int,
    totalMeals: Int,
    onQuickLog: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(NourishTokens.ForestInk, CircleShape)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "SMARTFOOD · DAILY LEDGER",
                    color = NourishTokens.InkSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp
                )
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = "Daily Balance",
                color = NourishTokens.InkPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp
            )
            Text(
                text = "$loggedCount of $totalMeals meals logged · Steady energy",
                color = NourishTokens.InkSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal
            )
        }
        Spacer(Modifier.width(12.dp))
        Surface(
            onClick = onQuickLog,
            shape = RoundedCornerShape(14.dp),
            color = NourishTokens.ForestInk,
            modifier = Modifier.semantics {
                contentDescription = "Quick log next meal"
            }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlusGlyph(color = NourishTokens.LimeSignal, size = 12.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Log",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
@Composable
private fun EnergyInstrumentCard(
    eaten: Int,
    goal: Int,
    macros: List<MacroSpec>,
    selectedMacroId: String?,
    onSelectMacro: (String) -> Unit,
    revealed: Boolean,
    paceFraction: Float = 0.52f // Optional: expected intake fraction for current time of day
) {
    var showConsumed by remember { mutableStateOf(false) }
    val remaining = (goal - eaten).coerceAtLeast(0)
    val targetProgress = (eaten.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    val totalMacroKcal = macros.sumOf { it.kcal }.coerceAtLeast(1)
    val activeMacro = macros.firstOrNull { it.id == selectedMacroId }
    val dialTarget = when {
        activeMacro != null -> (activeMacro.kcal.toFloat() / totalMacroKcal).coerceIn(0f, 1f)
        else -> targetProgress
    }
    val animatedProgress by animateFloatAsState(
        targetValue = if (revealed) dialTarget else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "energy_dial_progress"
    )
    val activeArcColor by animateColorAsState(
        targetValue = activeMacro?.color ?: NourishTokens.LimeSignal,
        animationSpec = tween(durationMillis = 350),
        label = "energy_arc_color"
    )
    val centerNumberTarget = when {
        activeMacro != null -> activeMacro.kcal
        showConsumed -> eaten
        else -> remaining
    }
    val animatedCenterNumber by animateIntAsState(
        targetValue = if (revealed) centerNumberTarget else 0,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "center_kcal_number"
    )
    val statusText = when {
        activeMacro != null -> "${activeMacro.label.uppercase()} · ${activeMacro.grams}G OF ${activeMacro.goalGrams}G"
        eaten <= goal -> "${(targetProgress * 100).roundToInt()}% OF GOAL"
        else -> "${eaten - goal} KCAL OVER"
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = NourishTokens.ForestInk,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1F3E32),
                            NourishTokens.ForestInk
                        ),
                        center = Offset(180f, 80f),
                        radius = 750f
                    )
                )
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(activeArcColor, CircleShape)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "ENERGY BUDGET",
                        color = activeArcColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp
                    )
                }
                Surface(
                    onClick = {
                        if (activeMacro != null) {
                            onSelectMacro(activeMacro.id) // Clear macro selection
                        } else {
                            showConsumed = !showConsumed
                        }
                    },
                    shape = CircleShape,
                    color = NourishTokens.ForestElevated,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Text(
                        text = if (activeMacro != null) "RESET VIEW" else if (showConsumed) "SHOW LEFT" else "SHOW EATEN",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(188.dp)
                    .clickable(
                        role = Role.Button,
                        onClick = {
                            if (activeMacro != null) {
                                onSelectMacro(activeMacro.id)
                            } else {
                                showConsumed = !showConsumed
                            }
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(210.dp)
                        .padding(top = 6.dp)
                ) {
                    val strokeWidth = 11.dp.toPx()
                    val inset = strokeWidth / 2f + 12.dp.toPx()
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    val topLeft = Offset(inset, inset)
                    val startAngle = 150f
                    val sweepTotal = 240f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val arcRadius = arcSize.width / 2f
                    val outerRadius = size.minDimension / 2f
                    val tickCount = 24
                    for (i in 0..tickCount) {
                        val angleDeg = startAngle + (sweepTotal / tickCount) * i
                        val angleRad = angleDeg * (PI / 180.0)
                        val isMajor = i % 6 == 0
                        val tickStart = outerRadius - if (isMajor) 7.dp.toPx() else 4.dp.toPx()
                        drawLine(
                            color = Color.White.copy(alpha = if (isMajor) 0.30f else 0.11f),
                            start = Offset(
                                x = center.x + (tickStart * cos(angleRad)).toFloat(),
                                y = center.y + (tickStart * sin(angleRad)).toFloat()
                            ),
                            end = Offset(
                                x = center.x + (outerRadius * cos(angleRad)).toFloat(),
                                y = center.y + (outerRadius * sin(angleRad)).toFloat()
                            ),
                            strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    drawArc(
                        color = Color.White.copy(alpha = 0.11f),
                        startAngle = startAngle,
                        sweepAngle = sweepTotal,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    if (activeMacro == null) {
                        val paceAngleRad = (startAngle + sweepTotal * paceFraction.coerceIn(0f, 1f)) * (PI / 180.0)
                        val innerPace = arcRadius - strokeWidth * 0.72f
                        val outerPace = arcRadius + strokeWidth * 0.72f
                        drawLine(
                            color = Color.White.copy(alpha = 0.55f),
                            start = Offset(
                                x = center.x + (innerPace * cos(paceAngleRad)).toFloat(),
                                y = center.y + (innerPace * sin(paceAngleRad)).toFloat()
                            ),
                            end = Offset(
                                x = center.x + (outerPace * cos(paceAngleRad)).toFloat(),
                                y = center.y + (outerPace * sin(paceAngleRad)).toFloat()
                            ),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    val activeSweep = sweepTotal * animatedProgress
                    if (activeSweep > 0.5f) {
                        drawArc(
                            color = activeArcColor.copy(alpha = 0.22f),
                            startAngle = startAngle,
                            sweepAngle = activeSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth + 7.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = activeArcColor,
                            startAngle = startAngle,
                            sweepAngle = activeSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        val tipAngleRad = (startAngle + activeSweep) * (PI / 180.0)
                        val tipCenter = Offset(
                            x = center.x + (arcRadius * cos(tipAngleRad)).toFloat(),
                            y = center.y + (arcRadius * sin(tipAngleRad)).toFloat()
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3.2.dp.toPx(),
                            center = tipCenter
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 14.dp)
                ) {
                    Text(
                        text = formatNumber(animatedCenterNumber),
                        style = TabularStyle,
                        color = Color.White,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1.5).sp
                    )
                    AnimatedContent(
                        targetState = when {
                            activeMacro != null -> "kcal from ${activeMacro.label.lowercase()}"
                            showConsumed -> "kcal consumed"
                            else -> "kcal remaining"
                        },
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                        label = "dial_subtitle"
                    ) { subtitle ->
                        Text(
                            text = subtitle,
                            color = Color.White.copy(alpha = 0.70f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = statusText,
                        style = TabularStyle,
                        color = activeArcColor.copy(alpha = 0.92f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.10f))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LedgerStat(
                    label = "Consumed",
                    value = "${formatNumber(eaten)} kcal",
                    highlight = showConsumed && activeMacro == null,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(Color.White.copy(alpha = 0.10f))
                )
                LedgerStat(
                    label = "Daily Target",
                    value = "${formatNumber(goal)} kcal",
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(Color.White.copy(alpha = 0.10f))
                )
                LedgerStat(
                    label = if (activeMacro != null) "${activeMacro.label} Share" else "Remaining",
                    value = if (activeMacro != null) {
                        "${((activeMacro.kcal * 100f) / totalMacroKcal).roundToInt()}% kcal"
                    } else {
                        "${formatNumber(remaining)} kcal"
                    },
                    highlight = activeMacro != null || !showConsumed,
                    accentColor = activeArcColor,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f)),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                macros.forEach { macro ->
                    val weight = (macro.kcal.toFloat() / totalMacroKcal).coerceAtLeast(0.05f)
                    val isDimmed = selectedMacroId != null && selectedMacroId != macro.id
                    val segmentColor by animateColorAsState(
                        targetValue = if (isDimmed) macro.color.copy(alpha = 0.25f) else macro.color,
                        label = "macro_ribbon_${macro.id}"
                    )
                    Box(
                        modifier = Modifier
                            .weight(weight)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(segmentColor)
                            .clickable { onSelectMacro(macro.id) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                macros.forEach { macro ->
                    val isSelected = selectedMacroId == macro.id
                    Surface(
                        onClick = { onSelectMacro(macro.id) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) macro.color.copy(alpha = 0.18f) else NourishTokens.ForestElevated.copy(alpha = 0.65f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) macro.color else Color.White.copy(alpha = 0.06f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(macro.color, CircleShape)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "${macro.label} ${macro.kcal}",
                                style = TabularStyle,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f),
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun LedgerStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    accentColor: Color = NourishTokens.LimeSignal
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label.uppercase(),
            color = Color.White.copy(alpha = 0.50f),
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = TabularStyle,
            color = if (highlight) accentColor else Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
@Composable
private fun UnifiedMacroLedger(
    macros: List<MacroSpec>,
    selectedMacroId: String?,
    onSelectMacro: (String) -> Unit,
    revealed: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = NourishTokens.SurfacePaper,
        border = BorderStroke(1.dp, NourishTokens.Hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            macros.forEachIndexed { index, macro ->
                val isSelected = selectedMacroId == macro.id
                val progress = (macro.grams.toFloat() / macro.goalGrams.toFloat()).coerceIn(0f, 1f)
                val animatedBar by animateFloatAsState(
                    targetValue = if (revealed) progress else 0f,
                    animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                    label = "macro_bar_${macro.id}"
                )
                val remainingGrams = (macro.goalGrams - macro.grams).coerceAtLeast(0)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isSelected) macro.color.copy(alpha = 0.06f) else Color.Transparent
                        )
                        .clickable { onSelectMacro(macro.id) }
                        .padding(horizontal = 14.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(macro.color, CircleShape)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = macro.label,
                                color = NourishTokens.InkSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${(progress * 100).roundToInt()}%",
                            style = TabularStyle,
                            color = macro.color,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${macro.grams}",
                            style = TabularStyle,
                            color = NourishTokens.InkPrimary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.6).sp
                        )
                        Text(
                            text = "g",
                            color = NourishTokens.InkSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(start = 2.dp, bottom = 3.dp)
                        )
                    }
                    Text(
                        text = "${remainingGrams}g left",
                        style = TabularStyle,
                        color = NourishTokens.InkTertiary,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(macro.color.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedBar)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(macro.color)
                        )
                    }
                }
                if (index < macros.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(vertical = 14.dp)
                            .width(1.dp)
                            .background(NourishTokens.Hairline)
                    )
                }
            }
        }
    }
}
@Composable
private fun HydrationVesselCard(
    current: Int,
    goal: Int,
    onChange: (Int) -> Unit
) {
    val fillTarget = (current.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = fillTarget,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow),
        label = "hydration_vessel_fill"
    )
    val mlConsumed = current * 250
    val mlGoal = goal * 250
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = NourishTokens.SurfacePaper,
        border = BorderStroke(1.dp, NourishTokens.Hairline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 38.dp, height = 46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NourishTokens.HydrationSoft)
                        .border(1.dp, NourishTokens.Hydration.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val waterHeight = size.height * animatedFill
                        if (waterHeight > 0f) {
                            val topY = size.height - waterHeight
                            drawRect(
                                color = NourishTokens.Hydration,
                                topLeft = Offset(0f, topY),
                                size = Size(size.width, waterHeight)
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.45f),
                                start = Offset(4.dp.toPx(), topY + 2.dp.toPx()),
                                end = Offset(size.width - 4.dp.toPx(), topY + 2.dp.toPx()),
                                strokeWidth = 1.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HYDRATION",
                        color = NourishTokens.Hydration,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${formatNumber(mlConsumed)} ml",
                            style = TabularStyle,
                            color = NourishTokens.InkPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = " / ${formatNumber(mlGoal)} ml",
                            style = TabularStyle,
                            color = NourishTokens.InkTertiary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }
                    Text(
                        text = "$current of $goal glasses · ${(fillTarget * 100).roundToInt()}%",
                        style = TabularStyle,
                        color = NourishTokens.InkSecondary,
                        fontSize = 11.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StepperButton(
                        enabled = current > 0,
                        description = "Decrease water intake",
                        onClick = { onChange(current - 1) }
                    ) {
                        MinusGlyph(
                            color = if (current > 0) NourishTokens.InkPrimary else NourishTokens.InkTertiary
                        )
                    }
                    StepperButton(
                        enabled = current < goal,
                        isPrimary = true,
                        description = "Add one glass of water",
                        onClick = { onChange(current + 1) }
                    ) {
                        PlusGlyph(
                            color = if (current < goal) Color.White else NourishTokens.InkTertiary,
                            size = 11.dp
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (glassIndex in 1..goal) {
                    val isFilled = glassIndex <= current
                    val barColor by animateColorAsState(
                        targetValue = if (isFilled) NourishTokens.Hydration else NourishTokens.HydrationSoft,
                        label = "glass_pip_$glassIndex"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(barColor)
                            .clickable(role = Role.Button) {
                                onChange(if (glassIndex == current) glassIndex - 1 else glassIndex)
                            }
                            .semantics {
                                contentDescription = "Set hydration to $glassIndex of $goal glasses"
                            }
                    )
                }
            }
        }
    }
}
@Composable
private fun StepperButton(
    enabled: Boolean,
    description: String,
    isPrimary: Boolean = false,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    val bgColor = when {
        isPrimary && enabled -> NourishTokens.Hydration
        isPrimary -> NourishTokens.SurfaceMuted
        else -> NourishTokens.CanvasBg
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = bgColor,
        border = if (!isPrimary) BorderStroke(1.dp, NourishTokens.Hairline) else null,
        modifier = Modifier
            .size(38.dp)
            .semantics { contentDescription = description }
    ) {
        Box(contentAlignment = Alignment.Center) {
            icon()
        }
    }
}
@Composable
private fun MealTimeline(
    meals: List<MealEntry>,
    onMealClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        meals.forEachIndexed { index, meal ->
            val isLast = index == meals.lastIndex
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Column(
                    modifier = Modifier
                        .width(24.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(18.dp))
                    if (meal.isLogged) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(meal.accent, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .border(2.dp, NourishTokens.Fat, CircleShape)
                                .background(NourishTokens.CanvasBg, CircleShape)
                        )
                    }
                    if (!isLast) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 4.dp)
                                .width(1.5.dp)
                                .background(NourishTokens.Hairline)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = if (isLast) 0.dp else 12.dp)
                ) {
                    if (meal.isLogged) {
                        LoggedMealCard(meal = meal, onClick = { onMealClick(if (meal.isLogged) meal.id else meal.title) })
                    } else {
                        UnloggedMealInvitation(meal = meal, onClick = { onMealClick(meal.title) })
                    }
                }
            }
        }
    }
}
@Composable
private fun LoggedMealCard(
    meal: MealEntry,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = NourishTokens.SurfacePaper,
        border = BorderStroke(1.dp, NourishTokens.Hairline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = meal.title,
                        color = NourishTokens.InkPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = meal.time,
                        style = TabularStyle,
                        color = NourishTokens.InkTertiary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = meal.description,
                    color = NourishTokens.InkSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = NourishTokens.SageTint
            ) {
                Text(
                    text = meal.caloriesLabel,
                    style = TabularStyle,
                    color = NourishTokens.ForestInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
@Composable
private fun UnloggedMealInvitation(
    meal: MealEntry,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NourishTokens.SurfacePaper.copy(alpha = 0.65f))
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRoundRect(
                color = NourishTokens.Fat.copy(alpha = 0.45f),
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                style = Stroke(
                    width = 1.25.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = meal.title,
                    color = NourishTokens.InkPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = meal.description,
                    color = NourishTokens.InkSecondary,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = NourishTokens.Fat
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlusGlyph(color = Color.White, size = 10.dp)
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = meal.caloriesLabel,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
@Composable
private fun SectionHeaderRow(
    eyebrow: String,
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = eyebrow,
                color = NourishTokens.InkTertiary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp
            )
            Text(
                text = title,
                color = NourishTokens.InkPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )
        }
        Text(
            text = actionLabel,
            color = NourishTokens.Fat,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onAction)
                .padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}
@Composable
private fun PreviewFootnote() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .background(NourishTokens.InkTertiary.copy(alpha = 0.6f), CircleShape)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = "Live totals from your meals logged today",
            color = NourishTokens.InkTertiary,
            fontSize = 11.sp
        )
    }
}
@Composable
private fun PlusGlyph(color: Color, size: androidx.compose.ui.unit.Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = 1.8.dp.toPx()
        val half = this.size.minDimension / 2f
        drawLine(color, Offset(0f, half), Offset(this.size.width, half), stroke, StrokeCap.Round)
        drawLine(color, Offset(half, 0f), Offset(half, this.size.height), stroke, StrokeCap.Round)
    }
}
@Composable
private fun MinusGlyph(color: Color) {
    Canvas(modifier = Modifier.size(11.dp)) {
        val stroke = 1.8.dp.toPx()
        val half = size.height / 2f
        drawLine(color, Offset(0f, half), Offset(size.width, half), stroke, StrokeCap.Round)
    }
}
private fun formatNumber(value: Int): String {
    return "%,d".format(value)
}
