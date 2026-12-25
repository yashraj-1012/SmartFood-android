package com.smartfood.app.screens.meals

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartfood.app.ui.theme.BackgroundLight
import com.smartfood.app.ui.theme.GreenPrimary
import com.smartfood.app.ui.theme.GreenSoft
import com.smartfood.app.ui.theme.SurfaceLight
import com.smartfood.app.ui.theme.TextPrimary
import com.smartfood.app.ui.theme.TextSecondary

private data class MealEntry(
    val emoji: String,
    val name: String,
    val description: String,
    val time: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

private val sampleMeals = listOf(
    MealEntry("🌅", "Breakfast", "Oats, banana & milk", "8:30 AM", 320, 14, 48, 9),
    MealEntry("☀️", "Lunch", "Roti, dal & mixed vegetables", "1:15 PM", 520, 22, 68, 16),
    MealEntry("🍎", "Snack", "Apple & handful of almonds", "4:30 PM", 180, 5, 24, 8)
)

@Composable
fun MealHistoryPage() {
    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundLight).padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Text("MEAL JOURNAL", color = GreenPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(7.dp))
        Text("Meal history", style = MaterialTheme.typography.headlineSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
        Text("Your food log for today", color = TextSecondary, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF205F45))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("TODAY'S INTAKE", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("1,020 kcal", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                    Text("3 meals logged", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
                Box(Modifier.size(58.dp).background(Color.White.copy(alpha = 0.15f), CircleShape), contentAlignment = Alignment.Center) {
                    Text("🥗", fontSize = 29.sp)
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Today", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Surface(color = GreenSoft, shape = RoundedCornerShape(30.dp)) {
                Text("25 Dec", color = GreenPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
            }
        }
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(sampleMeals) { meal ->
                MealHistoryCard(meal)
            }
        }

        Text(
            "Sample entries shown for layout preview. Meal logging will be connected next.",
            color = TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)
        )
    }
}

@Composable
private fun MealHistoryCard(meal: MealEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(46.dp).background(GreenSoft, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    Text(meal.emoji, fontSize = 23.sp)
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(meal.name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(meal.description, color = TextSecondary, fontSize = 12.sp)
                    Text(meal.time, color = TextSecondary, fontSize = 10.sp)
                }
                Text("${meal.calories} kcal", color = GreenPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MacroValue("Protein", meal.protein, Color(0xFF3975B9))
                MacroValue("Carbs", meal.carbs, Color(0xFFB97822))
                MacroValue("Fat", meal.fat, Color(0xFFC35D55))
            }
        }
    }
}

@Composable
private fun MacroValue(label: String, grams: Int, color: Color) {
    Column {
        Text(label, color = TextSecondary, fontSize = 10.sp)
        Text("${grams}g", color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
