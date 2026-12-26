package com.smartfood.app.screens.meals

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartfood.app.data.model.Meal
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DetailCanvas = Color(0xFFF6F3EC)
private val DetailForest = Color(0xFF153326)
private val DetailMuted = Color(0xFF676E64)

@Composable
fun MealDetailPage(meal: Meal?, onBack: () -> Unit = {}, onDelete: () -> Unit = {}) {
    Column(Modifier.fillMaxSize().background(DetailCanvas).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("MEAL JOURNAL", color = DetailMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text(meal?.name ?: "Meal not found", color = DetailForest, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        if (meal == null) {
            Text("This meal may have been removed.", color = DetailMuted)
        } else {
            Text(meal.loggedAt.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("EEE, dd MMM · hh:mm a", Locale.getDefault())), color = DetailMuted, fontSize = 13.sp)
            Surface(Modifier.fillMaxWidth(), color = Color.White, shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Food items", color = DetailForest, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    meal.foods.forEach { food ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(food.name, color = DetailForest, fontWeight = FontWeight.Medium)
                            Text("${food.caloriesPerServing * food.servings} kcal", color = DetailMuted)
                        }
                    }
                }
            }
            val calories = meal.foods.sumOf { it.caloriesPerServing * it.servings }
            val protein = meal.foods.sumOf { it.proteinGrams * it.servings }
            val carbs = meal.foods.sumOf { it.carbsGrams * it.servings }
            val fat = meal.foods.sumOf { it.fatGrams * it.servings }
            Surface(Modifier.fillMaxWidth(), color = DetailForest, shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Nutrition", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("$calories kcal", color = Color(0xFFA6E064), fontWeight = FontWeight.Bold, fontSize = 26.sp)
                    Text("Protein  %.1f g   ·   Carbs  %.1f g   ·   Fat  %.1f g".format(protein, carbs, fat), color = Color.White)
                }
            }
            Button(onClick = onDelete, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD65A47))) { Text("Delete meal") }
        }
        Spacer(Modifier.height(4.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = DetailForest)) { Text("Back to meals") }
    }
}