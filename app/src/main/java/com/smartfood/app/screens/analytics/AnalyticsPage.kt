package com.smartfood.app.screens.analytics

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object AnalyticsPalette {
    val Background = Color(0xFFF5EFE6)
    val Card = Color(0xFFFFFCF7)
    val Forest = Color(0xFF17382B)
    val Green = Color(0xFF2B5B46)
    val Lime = Color(0xFFA8E063)
    val Muted = Color(0xFF6B7066)
    val Border = Color(0xFFE7DEC9)
    val Blue = Color(0xFF346A8E)
    val Orange = Color(0xFFD9822B)
    val Red = Color(0xFFD65A47)
    val Sage = Color(0xFFE4EFE6)
}

private data class DayIntake(val day: String, val calories: Int)

@Composable
fun AnalyticsPage() {
    val week = listOf(
        DayIntake("Mon", 1680), DayIntake("Tue", 1920),
        DayIntake("Wed", 1540), DayIntake("Thu", 2100),
        DayIntake("Fri", 1780), DayIntake("Sat", 2250),
        DayIntake("Sun", 1840)
    )
    val average = week.map { it.calories }.average().toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF9F4EC), AnalyticsPalette.Background)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))
        Text("YOUR NUTRITION", color = AnalyticsPalette.Green, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        Spacer(Modifier.height(5.dp))
        Text("Analytics", style = MaterialTheme.typography.headlineMedium, color = AnalyticsPalette.Forest, fontWeight = FontWeight.ExtraBold)
        Text("A clearer picture of your eating habits.", color = AnalyticsPalette.Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = AnalyticsPalette.Forest),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("WEEKLY CALORIE AVERAGE", color = AnalyticsPalette.Lime, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("$average", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                    Text(" kcal / day", color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp, bottom = 6.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text("Sample weekly data · target 2,000 kcal/day", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = AnalyticsPalette.Card),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Calorie intake", color = AnalyticsPalette.Forest, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Last 7 days", color = AnalyticsPalette.Muted, fontSize = 11.sp)
                Spacer(Modifier.height(18.dp))
                WeeklyBarChart(week)
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Macro balance", color = AnalyticsPalette.Forest, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text("Today's sample intake against your targets", color = AnalyticsPalette.Muted, fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        MacroProgressCard("Protein", 42, 75, "g", AnalyticsPalette.Blue, Color(0xFFE3EFF7))
        Spacer(Modifier.height(9.dp))
        MacroProgressCard("Carbohydrates", 128, 220, "g", AnalyticsPalette.Orange, Color(0xFFFCF0DF))
        Spacer(Modifier.height(9.dp))
        MacroProgressCard("Fat", 38, 60, "g", AnalyticsPalette.Red, Color(0xFFFCE8E4))

        Spacer(Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = AnalyticsPalette.Sage)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("A small insight", color = AnalyticsPalette.Forest, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(5.dp))
                Text(
                    "Your sample week averages ${average} kcal per day. Log meals consistently to turn these demo trends into meaningful personal insights.",
                    color = AnalyticsPalette.Green, fontSize = 12.sp, lineHeight = 18.sp
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Demo analytics — connect meal tracking to display your actual nutrition history.", color = AnalyticsPalette.Muted, fontSize = 11.sp, modifier = Modifier.padding(bottom = 14.dp))
    }
}

@Composable
private fun WeeklyBarChart(data: List<DayIntake>) {
    val maxValue = 2500f
    Row(
        modifier = Modifier.fillMaxWidth().height(150.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEachIndexed { index, item ->
            val fraction = (item.calories / maxValue).coerceIn(0.05f, 1f)
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Text("${item.calories / 1000f}k", color = AnalyticsPalette.Muted, fontSize = 8.sp)
                Spacer(Modifier.height(5.dp))
                Box(
                    modifier = Modifier.width(22.dp).height((105f * fraction).dp)
                        .background(if (index == 6) AnalyticsPalette.Forest else AnalyticsPalette.Green.copy(alpha = 0.65f), RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                )
                Spacer(Modifier.height(7.dp))
                Text(item.day, color = AnalyticsPalette.Muted, fontSize = 9.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun MacroProgressCard(title: String, current: Int, goal: Int, unit: String, accent: Color, tint: Color) {
    val progress = (current.toFloat() / goal).coerceIn(0f, 1f)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = AnalyticsPalette.Card,
        border = androidx.compose.foundation.BorderStroke(1.dp, AnalyticsPalette.Border)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).background(accent, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(title, color = AnalyticsPalette.Forest, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("$current / $goal $unit", color = AnalyticsPalette.Muted, fontSize = 11.sp)
                Spacer(Modifier.width(8.dp))
                Text("${(progress * 100).toInt()}%", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(7.dp), color = accent, trackColor = tint)
        }
    }
}
