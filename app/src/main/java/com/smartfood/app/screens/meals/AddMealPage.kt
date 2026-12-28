package com.smartfood.app.screens.meals

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartfood.app.screens.library.FoodCatalog

private object AddMealTokens {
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

data class FoodChoice(
    val emoji: String,
    val name: String,
    val detail: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

data class LoggedMealDraft(
    val mealType: String,
    val food: FoodChoice,
    val servings: Int
)

private val foodChoices = FoodCatalog.foods.map { food ->
    FoodChoice(
        emoji = food.emoji,
        name = food.name,
        detail = food.serving,
        calories = food.calories,
        protein = food.protein,
        carbs = food.carbs,
        fat = food.fat
    )
}

private val mealTypes = listOf("Breakfast", "Lunch", "Dinner", "Snack")

@Composable
fun AddMealPage(
    initialMealType: String = "Breakfast",
    initialFoodName: String? = null,
    onBack: () -> Unit = {},
    onSaveMeal: (LoggedMealDraft) -> Unit = {}
) {
    var search by remember { mutableStateOf("") }
    var selectedMealType by remember { mutableStateOf(initialMealType) }
    var selectedFood by remember { mutableStateOf<FoodChoice?>(null) }
    var servings by remember { mutableIntStateOf(1) }

    LaunchedEffect(initialFoodName) {
        if (!initialFoodName.isNullOrBlank()) {
            selectedFood = foodChoices.firstOrNull { it.name == initialFoodName }
            servings = 1
        }
    }

    val visibleFoods = remember(search) {
        if (search.isBlank()) foodChoices
        else foodChoices.filter {
            it.name.contains(search, ignoreCase = true) ||
                    it.detail.contains(search, ignoreCase = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AddMealTokens.CanvasBg)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Compact Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = AddMealTokens.SurfacePaper,
                    border = BorderStroke(1.dp, AddMealTokens.Hairline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        BackChevronGlyph(AddMealTokens.ForestInk)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Log a Meal",
                        color = AddMealTokens.InkPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Adding to $selectedMealType",
                        color = AddMealTokens.InkSecondary,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = "${visibleFoods.size} items",
                    style = TabularStyle,
                    color = AddMealTokens.InkTertiary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // 2. Segmented Meal-Type Control
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = AddMealTokens.SurfacePaper,
                border = BorderStroke(1.dp, AddMealTokens.Hairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    mealTypes.forEach { type ->
                        val selected = selectedMealType == type
                        val bg by animateColorAsState(
                            targetValue = if (selected) AddMealTokens.ForestInk else Color.Transparent,
                            label = "type_$type"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .clickable(role = Role.Button) { selectedMealType = type }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = type,
                                color = if (selected) AddMealTokens.LimeSignal else AddMealTokens.InkSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 3. Minimal Search Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = AddMealTokens.SurfacePaper,
                border = BorderStroke(1.dp, AddMealTokens.Hairline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SearchGlyph(AddMealTokens.InkTertiary)
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (search.isEmpty()) {
                            Text(
                                text = "Search oats, dal, roti...",
                                color = AddMealTokens.InkTertiary,
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = search,
                            onValueChange = { search = it },
                            singleLine = true,
                            cursorBrush = SolidColor(AddMealTokens.ForestInk),
                            textStyle = TextStyle(color = AddMealTokens.InkPrimary, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (search.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(AddMealTokens.CanvasBg)
                                .clickable(role = Role.Button) { search = "" },
                            contentAlignment = Alignment.Center
                        ) {
                            CloseGlyph(AddMealTokens.InkSecondary)
                        }
                    }
                }
            }

            // 4. Scannable Food List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visibleFoods, key = { it.name }) { item ->
                    val isSelected = selectedFood?.name == item.name
                    FoodChoiceRow(
                        item = item,
                        isSelected = isSelected,
                        onClick = {
                            if (isSelected) {
                                selectedFood = null
                            } else {
                                selectedFood = item
                                servings = 1
                            }
                        }
                    )
                }

                if (visibleFoods.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = AddMealTokens.SurfacePaper,
                            border = BorderStroke(1.dp, AddMealTokens.Hairline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp, horizontal = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("No matching foods", color = AddMealTokens.InkPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Try searching another ingredient.", color = AddMealTokens.InkSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // 5. Unified Bottom Action Dock
            BottomLogDock(
                food = selectedFood,
                mealType = selectedMealType,
                servings = servings,
                onServingsChange = { servings = it.coerceAtLeast(1) },
                onSave = {
                    selectedFood?.let { onSaveMeal(LoggedMealDraft(selectedMealType, it, servings)) }
                }
            )
        }
    }
}

@Composable
private fun FoodChoiceRow(
    item: FoodChoice,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val totalMacroKcal = ((item.protein * 4) + (item.carbs * 4) + (item.fat * 9)).coerceAtLeast(1)

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) AddMealTokens.SageTint else AddMealTokens.SurfacePaper,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) AddMealTokens.ForestInk else AddMealTokens.Hairline
        )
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
                    Text(
                        text = item.name,
                        color = AddMealTokens.InkPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.detail,
                        color = AddMealTokens.InkSecondary,
                        fontSize = 11.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (isSelected) AddMealTokens.ForestInk else AddMealTokens.SageTint
                ) {
                    Text(
                        text = "${item.calories} kcal",
                        style = TabularStyle,
                        color = if (isSelected) AddMealTokens.LimeSignal else AddMealTokens.ForestInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                if (isSelected) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(AddMealTokens.ForestInk, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        CheckGlyph(AddMealTokens.LimeSignal)
                    }
                }
            }

            // Proportional Macro Bar + Inline Grams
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
                    Box(Modifier.weight((item.carbs * 4f / totalMacroKcal).coerceAtLeast(0.05f)).fillMaxHeight().background(AddMealTokens.Carbs))
                    Box(Modifier.weight((item.protein * 4f / totalMacroKcal).coerceAtLeast(0.05f)).fillMaxHeight().background(AddMealTokens.Protein))
                    Box(Modifier.weight((item.fat * 9f / totalMacroKcal).coerceAtLeast(0.05f)).fillMaxHeight().background(AddMealTokens.Fat))
                }
                Text(
                    text = "C ${item.carbs}g · P ${item.protein}g · F ${item.fat}g",
                    style = TabularStyle,
                    color = AddMealTokens.InkTertiary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun BottomLogDock(
    food: FoodChoice?,
    mealType: String,
    servings: Int,
    onServingsChange: (Int) -> Unit,
    onSave: () -> Unit
) {
    val calories = (food?.calories ?: 0) * servings
    val animatedKcal by animateIntAsState(
        targetValue = calories,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "dock_kcal"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = if (food != null) AddMealTokens.ForestInk else AddMealTokens.SurfacePaper,
        border = BorderStroke(1.dp, if (food != null) Color.White.copy(alpha = 0.08f) else AddMealTokens.Hairline)
    ) {
        Column(
            modifier = Modifier
                .then(
                    if (food != null) {
                        Modifier.background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF1F3E32), AddMealTokens.ForestInk),
                                center = Offset(160f, 40f),
                                radius = 600f
                            )
                        )
                    } else Modifier
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedVisibility(
                visible = food != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                if (food != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${food.name} · ${mealType.uppercase()}",
                                    color = AddMealTokens.LimeSignal,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "%,d".format(animatedKcal),
                                        style = TabularStyle,
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = " kcal",
                                        color = Color.White.copy(alpha = 0.65f),
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(bottom = 3.dp, start = 2.dp)
                                    )
                                }
                            }

                            // Serving Stepper
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DockStepperButton("−", servings > 1) { onServingsChange(servings - 1) }
                                Text(
                                    text = "${servings}x",
                                    style = TabularStyle,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                                DockStepperButton("+", true) { onServingsChange(servings + 1) }
                            }
                        }

                        // Inline Macro Pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DockMacroChip("Carbs ${food.carbs * servings}g", AddMealTokens.Carbs, Modifier.weight(1f))
                            DockMacroChip("Protein ${food.protein * servings}g", AddMealTokens.Protein, Modifier.weight(1f))
                            DockMacroChip("Fat ${food.fat * servings}g", AddMealTokens.Fat, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Primary Action Button
            Surface(
                onClick = onSave,
                enabled = food != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = if (food != null) AddMealTokens.Fat else AddMealTokens.CanvasBg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (food != null) "Add to $mealType" else "Select a food above to log",
                        color = if (food != null) Color.White else AddMealTokens.InkTertiary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DockStepperButton(symbol: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(34.dp),
        shape = CircleShape,
        color = if (enabled) AddMealTokens.ForestElevated else Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = if (enabled) 0.14f else 0.05f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.3f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DockMacroChip(label: String, accent: Color, modifier: Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AddMealTokens.ForestElevated.copy(alpha = 0.8f))
            .padding(vertical = 5.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(6.dp).background(accent, CircleShape))
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = TabularStyle,
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ── Lightweight Vector Glyphs (No material-icons-extended dependency) ────────

@Composable
private fun BackChevronGlyph(color: Color) {
    Canvas(Modifier.size(14.dp)) {
        val stroke = 2.dp.toPx()
        drawLine(color, Offset(size.width * 0.65f, size.height * 0.15f), Offset(size.width * 0.25f, size.height * 0.5f), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.25f, size.height * 0.5f), Offset(size.width * 0.65f, size.height * 0.85f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun SearchGlyph(color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val stroke = 1.8.dp.toPx()
        val r = size.minDimension * 0.34f
        val c = Offset(size.width * 0.42f, size.height * 0.42f)
        drawCircle(color, r, c, style = Stroke(stroke))
        drawLine(color, Offset(c.x + r * 0.72f, c.y + r * 0.72f), Offset(size.width * 0.9f, size.height * 0.9f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun CloseGlyph(color: Color) {
    Canvas(Modifier.size(9.dp)) {
        val stroke = 1.6.dp.toPx()
        drawLine(color, Offset(0f, 0f), Offset(size.width, size.height), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width, 0f), Offset(0f, size.height), stroke, StrokeCap.Round)
    }
}

@Composable
private fun CheckGlyph(color: Color) {
    Canvas(Modifier.size(11.dp)) {
        val stroke = 1.8.dp.toPx()
        drawLine(color, Offset(size.width * 0.15f, size.height * 0.52f), Offset(size.width * 0.42f, size.height * 0.78f), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.42f, size.height * 0.78f), Offset(size.width * 0.88f, size.height * 0.22f), stroke, StrokeCap.Round)
    }
}