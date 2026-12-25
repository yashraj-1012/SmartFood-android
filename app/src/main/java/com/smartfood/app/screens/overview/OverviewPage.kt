package com.smartfood.app.screens.overview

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartfood.app.ui.theme.BackgroundLight
import com.smartfood.app.ui.theme.GreenDark
import com.smartfood.app.ui.theme.GreenPrimary
import com.smartfood.app.ui.theme.GreenSoft
import com.smartfood.app.ui.theme.SurfaceLight
import com.smartfood.app.ui.theme.TextPrimary
import com.smartfood.app.ui.theme.TextSecondary

@Composable
fun OverviewPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("SMARTFOOD", color = GreenPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Spacer(Modifier.height(7.dp))
                Text("Your daily overview", style = MaterialTheme.typography.headlineSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("A healthier day starts with small choices.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            }
            Box(
                modifier = Modifier.size(46.dp).background(GreenSoft, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🥗", fontSize = 23.sp)
            }
        }

        Spacer(Modifier.height(24.dp))
        CalorieSummaryCard()
        Spacer(Modifier.height(22.dp))

        SectionTitle("Nutrition", "Today's macro intake")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MacroCard("Protein", "42", "g", "75 g goal", Color(0xFFE8F2FF), Color(0xFF3975B9), Modifier.weight(1f))
            MacroCard("Carbs", "128", "g", "220 g goal", Color(0xFFFFF2DF), Color(0xFFB97822), Modifier.weight(1f))
            MacroCard("Fat", "38", "g", "60 g goal", Color(0xFFFCE9E8), Color(0xFFC35D55), Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        SectionTitle("Today's meals", "View all")
        Spacer(Modifier.height(12.dp))
        MealRow("🌅", "Breakfast", "Oats, banana & milk", "8:30 AM", "320 kcal")
        Spacer(Modifier.height(10.dp))
        MealRow("☀️", "Lunch", "Roti, dal & mixed vegetables", "1:15 PM", "520 kcal")
        Spacer(Modifier.height(10.dp))
        MealRow("🌙", "Dinner", "Not added yet", "Add your meal", "—")

        Spacer(Modifier.height(20.dp))
        Text(
            "Demo values — connect meal tracking to show your actual nutrition.",
            color = TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun CalorieSummaryCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = GreenDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("CALORIES", color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.weight(1f))
                Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                    Text("Today", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text("840", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                Text(" kcal eaten", color = Color.White.copy(alpha = 0.75f), fontSize = 14.sp, modifier = Modifier.padding(start = 7.dp, bottom = 7.dp))
            }
            Spacer(Modifier.height(5.dp))
            Text("1,160 kcal remaining of 2,000 kcal", color = Color.White.copy(alpha = 0.78f), fontSize = 13.sp)
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { 0.42f },
                modifier = Modifier.fillMaxWidth().height(9.dp),
                color = Color(0xFFB7E4C7),
                trackColor = Color.White.copy(alpha = 0.18f)
            )
            Spacer(Modifier.height(15.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("42% of daily goal", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Text("2,000 kcal goal", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, action: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text(action, color = GreenPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MacroCard(
    title: String,
    amount: String,
    unit: String,
    goal: String,
    tint: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(modifier = Modifier.size(29.dp).background(tint, CircleShape), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.size(9.dp).background(accent, CircleShape))
            }
            Spacer(Modifier.height(12.dp))
            Text(title, color = TextSecondary, fontSize = 12.sp)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(amount, color = TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text(unit, color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(start = 2.dp, bottom = 4.dp))
            }
            Text(goal, color = TextSecondary, fontSize = 10.sp)
        }
    }
}

@Composable
private fun MealRow(icon: String, title: String, description: String, time: String, calories: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(44.dp).background(GreenSoft, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text(icon, fontSize = 21.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(3.dp))
                Text(description, color = TextSecondary, fontSize = 11.sp)
                Spacer(Modifier.height(4.dp))
                Text(time, color = TextSecondary, fontSize = 10.sp)
            }
            Text(calories, color = GreenPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
