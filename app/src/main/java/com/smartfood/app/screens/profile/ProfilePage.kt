package com.smartfood.app.screens.profile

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object ProfilePalette {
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
fun ProfilePage(onBack: () -> Unit = {}) {
    var name by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableStateOf("") }
    var height by rememberSaveable { mutableStateOf("") }
    var currentWeight by rememberSaveable { mutableStateOf("") }
    var targetWeight by rememberSaveable { mutableStateOf("") }
    var calorieGoal by rememberSaveable { mutableStateOf("2000") }
    var proteinGoal by rememberSaveable { mutableStateOf("100") }
    var diet by rememberSaveable { mutableStateOf("Vegetarian") }
    var activity by rememberSaveable { mutableStateOf("Moderate") }
    var saved by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfilePalette.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))
        Text("YOUR DETAILS", color = ProfilePalette.Green, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        Spacer(Modifier.height(5.dp))
        Text("Your profile", style = MaterialTheme.typography.headlineMedium, color = ProfilePalette.Forest, fontWeight = FontWeight.ExtraBold)
        Text("Personalize your nutrition targets and preferences.", color = ProfilePalette.Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ProfilePalette.Forest)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(54.dp).background(Color.White.copy(alpha = 0.13f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Icon(Icons.Outlined.Person, contentDescription = null, tint = ProfilePalette.Lime, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.size(13.dp))
                Column {
                    Text(if (name.isBlank()) "Set up your profile" else name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Your information stays on this device in this prototype.", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        ProfileSection("Personal information")
        ProfileField("Full name", name, { name = it; saved = false }, "Enter your name")
        ProfileField("Age", age, { age = it; saved = false }, "Years", numeric = true)
        ProfileField("Height (cm)", height, { height = it; saved = false }, "e.g. 170", numeric = true)

        Spacer(Modifier.height(16.dp))
        ProfileSection("Body metrics")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) {
                ProfileField("Current weight (kg)", currentWeight, { currentWeight = it; saved = false }, "e.g. 65", numeric = true)
            }
            Box(Modifier.weight(1f)) {
                ProfileField("Target weight (kg)", targetWeight, { targetWeight = it; saved = false }, "e.g. 60", numeric = true)
            }
        }

        Spacer(Modifier.height(16.dp))
        ProfileSection("Nutrition goals")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) {
                ProfileField("Calories / day", calorieGoal, { calorieGoal = it; saved = false }, "kcal", numeric = true)
            }
            Box(Modifier.weight(1f)) {
                ProfileField("Protein / day", proteinGoal, { proteinGoal = it; saved = false }, "grams", numeric = true)
            }
        }

        Spacer(Modifier.height(16.dp))
        ProfileSection("Diet preference")
        ChoiceRow(listOf("Vegetarian", "Vegan", "Eggetarian", "Non-veg"), diet) { diet = it; saved = false }

        Spacer(Modifier.height(16.dp))
        ProfileSection("Activity level")
        ChoiceRow(listOf("Low", "Light", "Moderate", "High"), activity) { activity = it; saved = false }

        Spacer(Modifier.height(22.dp))
        Button(
            onClick = { saved = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(17.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ProfilePalette.Forest)
        ) {
            Text(if (saved) "Profile saved in this session" else "Save profile", fontWeight = FontWeight.Bold)
        }
        if (saved) {
            Spacer(Modifier.height(8.dp))
            Text("Your entries are currently held in app state. Persistent profile storage will be added with the database integration.", color = ProfilePalette.Green, fontSize = 11.sp)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ProfileSection(title: String) {
    Text(title, color = ProfilePalette.Forest, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    numeric: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp)) {
        Text(label, color = ProfilePalette.Green, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, fontSize = 12.sp) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
    }
}

@Composable
private fun ChoiceRow(
    choices: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        choices.chunked(2).forEach { group ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                group.forEach { choice ->
                    FilterChip(
                        selected = selected == choice,
                        onClick = { onSelected(choice) },
                        label = { Text(choice, fontSize = 12.sp) }
                    )
                }
            }
        }
    }
}
