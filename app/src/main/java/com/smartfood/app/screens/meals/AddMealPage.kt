package com.smartfood.app.screens.meals

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object AddMealPalette {
    val CanvasTop = Color(0xFFF9F4EC)
    val Background = Color(0xFFF5EFE6)
    val Card = Color(0xFFFFFCF7)
    val Border = Color(0xFFE7DEC9)

    val Forest = Color(0xFF17382B)
    val Green = Color(0xFF2B5B46)
    val Lime = Color(0xFFA8E063)
    val Sage = Color(0xFFE4EFE6)

    val Ink = Color(0xFF1E241F)
    val Muted = Color(0xFF6B7066)
    val Accent = Color(0xFFD65A47)

    val ProteinAccent = Color(0xFF346A8E)
    val ProteinTint = Color(0xFFE3EFF7)
    val CarbsAccent = Color(0xFFD9822B)
    val CarbsTint = Color(0xFFFCF0DF)
    val FatAccent = Color(0xFFD65A47)
    val FatTint = Color(0xFFFCE8E4)
}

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

private val foodChoices = listOf(
    FoodChoice("🥣", "Oats", "1 bowl · 40 g", 150, 5, 27, 3),
    FoodChoice("🍌", "Banana", "1 medium · 118 g", 105, 1, 27, 0),
    FoodChoice("🥛", "Milk", "1 glass · 250 ml", 122, 8, 12, 5),
    FoodChoice("🫓", "Roti", "1 medium · 40 g", 120, 3, 22, 3),
    FoodChoice("🍲", "Dal", "1 bowl · 150 g", 180, 11, 27, 4),
    FoodChoice("🥗", "Mixed vegetables", "1 bowl · 150 g", 110, 4, 16, 4),
    FoodChoice("🍎", "Apple", "1 medium · 180 g", 95, 0, 25, 0),
    FoodChoice("🥜", "Almonds", "10 pieces · 12 g", 70, 3, 3, 6)
)

private val mealTypes = listOf("Breakfast", "Lunch", "Dinner", "Snack")

@Composable
fun AddMealPage(
    initialMealType: String = "Breakfast",
    onBack: () -> Unit = {},
    onSaveMeal: (LoggedMealDraft) -> Unit = {}
) {
    var search by remember { mutableStateOf("") }
    var selectedMealType by remember { mutableStateOf(initialMealType) }
    var selectedFood by remember { mutableStateOf<FoodChoice?>(null) }
    var servings by remember { mutableIntStateOf(1) }

    val visibleFoods = remember(search) {
        if (search.isBlank()) foodChoices
        else foodChoices.filter {
            it.name.contains(search, ignoreCase = true) ||
                    it.detail.contains(search, ignoreCase = true)
        }
    }

    val food = selectedFood
    val calories = (food?.calories ?: 0) * servings
    val protein = (food?.protein ?: 0) * servings
    val carbs = (food?.carbs ?: 0) * servings
    val fat = (food?.fat ?: 0) * servings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(AddMealPalette.CanvasTop, AddMealPalette.Background)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onBack() },
                shape = RoundedCornerShape(14.dp),
                color = AddMealPalette.Card,
                border = BorderStroke(1.dp, AddMealPalette.Border),
                shadowElevation = 1.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBackIosNew,
                        contentDescription = "Back",
                        tint = AddMealPalette.Forest,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(AddMealPalette.Accent, CircleShape)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "MEAL JOURNAL",
                        color = AddMealPalette.Green,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                }
                Text(
                    text = "Add a meal",
                    color = AddMealPalette.Ink,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Meal Type Selector
        Text(
            text = "Meal type",
            color = AddMealPalette.Ink,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            mealTypes.forEach { type ->
                val selected = selectedMealType == type
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedMealType = type },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) AddMealPalette.Forest else AddMealPalette.Card,
                    border = BorderStroke(
                        1.dp,
                        if (selected) AddMealPalette.Forest else AddMealPalette.Border
                    )
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 11.dp, horizontal = 6.dp)
                    ) {
                        Text(
                            text = type,
                            color = if (selected) AddMealPalette.Lime else AddMealPalette.Muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Search Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Find food",
                color = AddMealPalette.Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${visibleFoods.size} items",
                color = AddMealPalette.Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(Modifier.height(9.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AddMealPalette.Card,
            border = BorderStroke(1.dp, AddMealPalette.Border)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = AddMealPalette.Muted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (search.isEmpty()) {
                        Text(
                            text = "Search oats, dal, roti...",
                            color = AddMealPalette.Muted,
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = search,
                        onValueChange = { search = it },
                        singleLine = true,
                        cursorBrush = SolidColor(AddMealPalette.Forest),
                        textStyle = TextStyle(color = AddMealPalette.Ink, fontSize = 14.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (search.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = AddMealPalette.Muted,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { search = "" }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Food List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            items(visibleFoods, key = { it.name }) { item ->
                val isSelected = selectedFood?.name == item.name
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            selectedFood = item
                            servings = 1
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) AddMealPalette.Sage else AddMealPalette.Card
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) AddMealPalette.Green else AddMealPalette.Border
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 13.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    if (isSelected) Color.White else AddMealPalette.Background,
                                    RoundedCornerShape(13.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(item.emoji, fontSize = 22.sp)
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp)
                        ) {
                            Text(
                                text = item.name,
                                color = AddMealPalette.Ink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.detail,
                                color = AddMealPalette.Muted,
                                fontSize = 11.sp
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) AddMealPalette.Forest else AddMealPalette.Sage
                        ) {
                            Text(
                                text = "${item.calories} kcal",
                                color = if (isSelected) AddMealPalette.Lime else AddMealPalette.Forest,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        if (isSelected) {
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .background(AddMealPalette.Green, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (visibleFoods.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = AddMealPalette.Card),
                        border = BorderStroke(1.dp, AddMealPalette.Border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🍽️", fontSize = 28.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "No matching foods",
                                color = AddMealPalette.Ink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Try searching for another ingredient.",
                                color = AddMealPalette.Muted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Selected Food Summary & Serving Stepper
        if (food != null) {
            Spacer(Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(AddMealPalette.Forest, AddMealPalette.Green)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SELECTED · ${selectedMealType.uppercase()}",
                                    color = AddMealPalette.Lime,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.2.sp
                                )
                                Text(
                                    text = "${food.emoji} ${food.name}",
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StepperButton(
                                    symbol = "−",
                                    enabled = servings > 1,
                                    onClick = { if (servings > 1) servings-- }
                                )
                                Text(
                                    text = "$servings",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                StepperButton(
                                    symbol = "+",
                                    enabled = true,
                                    onClick = { servings++ }
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$calories kcal",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SummaryMacroPill("P ${protein}g", AddMealPalette.ProteinTint, AddMealPalette.ProteinAccent)
                                SummaryMacroPill("C ${carbs}g", AddMealPalette.CarbsTint, AddMealPalette.CarbsAccent)
                                SummaryMacroPill("F ${fat}g", AddMealPalette.FatTint, AddMealPalette.FatAccent)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                if (food != null) {
                    onSaveMeal(LoggedMealDraft(selectedMealType, food, servings))
                }
            },
            enabled = food != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AddMealPalette.Accent,
                contentColor = Color.White,
                disabledContainerColor = AddMealPalette.Border,
                disabledContentColor = AddMealPalette.Muted
            )
        ) {
            Text(
                text = if (food != null) "Add to $selectedMealType" else "Select a food to log",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StepperButton(
    symbol: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        shape = CircleShape,
        color = if (enabled) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.35f),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SummaryMacroPill(text: String, bg: Color, accent: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = text,
            color = accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}