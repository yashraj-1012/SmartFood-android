package com.smartfood.app.screens.settings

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.smartfood.app.data.NutritionGoalsPreferences
import com.smartfood.app.data.HydrationPreferences

private object SettingsPalette {
    val Background = Color(0xFFF5EFE6)
    val Card = Color(0xFFFFFCF7)
    val Forest = Color(0xFF17382B)
    val Green = Color(0xFF2B5B46)
    val Lime = Color(0xFFA8E063)
    val Muted = Color(0xFF6B7066)
    val Border = Color(0xFFE7DEC9)
    val Sage = Color(0xFFE4EFE6)
}

@Composable
fun SettingsPage(onOpenProfile: () -> Unit = {}) {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("smartfood_settings", android.content.Context.MODE_PRIVATE) }
    var mealReminders by remember { mutableStateOf(preferences.getBoolean("mealReminders", true)) }
    var weeklySummary by remember { mutableStateOf(preferences.getBoolean("weeklySummary", false)) }
    var darkAppearance by remember { mutableStateOf(preferences.getBoolean("darkAppearance", false)) }
    var showGoalsDialog by remember { mutableStateOf(false) }
    var calorieGoal by remember { mutableStateOf(NutritionGoalsPreferences.calories(context).toString()) }
    var carbsGoal by remember { mutableStateOf(NutritionGoalsPreferences.carbs(context).toString()) }
    var proteinGoal by remember { mutableStateOf(NutritionGoalsPreferences.protein(context).toString()) }
    var fatGoal by remember { mutableStateOf(NutritionGoalsPreferences.fat(context).toString()) }
    var hydrationGoal by remember { mutableStateOf(HydrationPreferences.goalGlasses(context).toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF9F4EC), SettingsPalette.Background)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))
        Text("PERSONALIZE YOUR APP", color = SettingsPalette.Green, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        Spacer(Modifier.height(5.dp))
        Text("Settings", style = MaterialTheme.typography.headlineMedium, color = SettingsPalette.Forest, fontWeight = FontWeight.ExtraBold)
        Text("Make SmartFood work the way you like.", color = SettingsPalette.Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenProfile),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SettingsPalette.Forest)
        ) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(50.dp).background(Color.White.copy(alpha = 0.13f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.AccountCircle, contentDescription = null, tint = SettingsPalette.Lime, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.size(13.dp))
                Column(Modifier.weight(1f)) {
                    Text("Your SmartFood profile", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Profile details and nutrition preferences", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
                }
                Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.8f))
            }
        }

        Spacer(Modifier.height(20.dp))
        SettingsSectionTitle("Nutrition goals")
        Spacer(Modifier.height(9.dp))
        Surface(
            modifier = Modifier.fillMaxWidth().clickable { showGoalsDialog = true },
            shape = RoundedCornerShape(18.dp),
            color = SettingsPalette.Card,
            border = androidx.compose.foundation.BorderStroke(1.dp, SettingsPalette.Border)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Daily targets", color = SettingsPalette.Forest, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "${NutritionGoalsPreferences.calories(context)} kcal · P ${NutritionGoalsPreferences.protein(context)}g · C ${NutritionGoalsPreferences.carbs(context)}g · F ${NutritionGoalsPreferences.fat(context)}g",
                    color = SettingsPalette.Muted,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
                Text("Edit nutrition goals  →", color = SettingsPalette.Green, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(20.dp))
        SettingsSectionTitle("Hydration goal")
        Spacer(Modifier.height(9.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = SettingsPalette.Card,
            border = androidx.compose.foundation.BorderStroke(1.dp, SettingsPalette.Border)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Daily water target", color = SettingsPalette.Forest, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${HydrationPreferences.goalGlasses(context)} glasses · ${HydrationPreferences.goalGlasses(context) * HydrationPreferences.ML_PER_GLASS} ml",
                    color = SettingsPalette.Muted,
                    fontSize = 12.sp
                )
                TextButton(onClick = { showGoalsDialog = true }) { Text("Edit goals") }
            }
        }

        Spacer(Modifier.height(20.dp))
        SettingsSectionTitle("Preferences")
        Spacer(Modifier.height(9.dp))
        SettingsToggleRow(Icons.Outlined.Notifications, "Meal reminders", "Get a nudge to log your meals.", mealReminders) { mealReminders = it; preferences.edit().putBoolean("mealReminders", it).apply() }
        SettingsToggleRow(Icons.Outlined.Flag, "Weekly nutrition summary", "Review your nutrition week at a glance.", weeklySummary) { weeklySummary = it; preferences.edit().putBoolean("weeklySummary", it).apply() }

        Spacer(Modifier.height(20.dp))
        SettingsSectionTitle("App & data")
        Spacer(Modifier.height(9.dp))
        SettingsActionRow(Icons.Outlined.PrivacyTip, "Privacy & data", "Learn how your nutrition data is handled.")
        SettingsActionRow(Icons.Outlined.RestartAlt, "Reset preferences", "Restore default app preferences.")
        SettingsActionRow(Icons.Outlined.Info, "About SmartFood", "App information and version.")

        Spacer(Modifier.height(18.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = SettingsPalette.Sage
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Settings preview", color = SettingsPalette.Forest, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text("Preference switches are local UI state for now. Notification scheduling, profile editing, privacy controls and persistent settings will be connected in a later development step.", color = SettingsPalette.Green, fontSize = 11.sp, lineHeight = 17.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    if (showGoalsDialog) {
        AlertDialog(
            onDismissRequest = { showGoalsDialog = false },
            title = { Text("Daily nutrition goals", color = SettingsPalette.Forest, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Set targets that appear on your dashboard.", color = SettingsPalette.Muted, fontSize = 12.sp)
                    OutlinedTextField(value = calorieGoal, onValueChange = { calorieGoal = it.filter(Char::isDigit).take(5) }, label = { Text("Calories (kcal)") }, singleLine = true)
                    OutlinedTextField(value = proteinGoal, onValueChange = { proteinGoal = it.filter(Char::isDigit).take(3) }, label = { Text("Protein (g)") }, singleLine = true)
                    OutlinedTextField(value = carbsGoal, onValueChange = { carbsGoal = it.filter(Char::isDigit).take(4) }, label = { Text("Carbohydrates (g)") }, singleLine = true)
                    OutlinedTextField(value = fatGoal, onValueChange = { fatGoal = it.filter(Char::isDigit).take(3) }, label = { Text("Fat (g)") }, singleLine = true)
                    OutlinedTextField(value = hydrationGoal, onValueChange = { hydrationGoal = it.filter(Char::isDigit).take(2) }, label = { Text("Water goal (250 ml glasses)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val calories = calorieGoal.toIntOrNull()
                    val protein = proteinGoal.toIntOrNull()
                    val carbs = carbsGoal.toIntOrNull()
                    val fat = fatGoal.toIntOrNull()
                    val water = hydrationGoal.toIntOrNull()
                    if (calories != null && protein != null && carbs != null && fat != null && water != null &&
                        calories in 500..10000 && protein in 10..500 && carbs in 10..1000 && fat in 10..500 && water in 1..40
                    ) {
                        NutritionGoalsPreferences.save(context, calories, carbs, protein, fat)
                        HydrationPreferences.saveGoalGlasses(context, water)
                        showGoalsDialog = false
                    }
                }) { Text("Save goals") }
            },
            dismissButton = {
                TextButton(onClick = { showGoalsDialog = false }) { Text("Cancel") }
            },
            containerColor = SettingsPalette.Card
        )
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(title, color = SettingsPalette.Forest, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        shape = RoundedCornerShape(18.dp),
        color = SettingsPalette.Card,
        border = androidx.compose.foundation.BorderStroke(1.dp, SettingsPalette.Border)
    ) {
        Row(Modifier.padding(horizontal = 13.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).background(SettingsPalette.Sage, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = SettingsPalette.Green, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.size(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = SettingsPalette.Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(description, color = SettingsPalette.Muted, fontSize = 10.sp, lineHeight = 14.sp)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun SettingsActionRow(icon: ImageVector, title: String, description: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { },
        shape = RoundedCornerShape(18.dp),
        color = SettingsPalette.Card,
        border = androidx.compose.foundation.BorderStroke(1.dp, SettingsPalette.Border)
    ) {
        Row(Modifier.padding(horizontal = 13.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).background(SettingsPalette.Sage, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = SettingsPalette.Green, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.size(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = SettingsPalette.Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(description, color = SettingsPalette.Muted, fontSize = 10.sp)
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = SettingsPalette.Muted)
        }
    }
}
