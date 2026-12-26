package com.smartfood.app.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

private object ProfilePalette {
    val CanvasBg = Color(0xFFF6F2EA)
    val CardLinen = Color(0xFFFFFDF9)
    val CardBorder = Color(0xFFE6DEC9)
    val FieldBg = Color(0xFFF9F6EF)
    val ForestDeep = Color(0xFF153326)
    val ForestMid = Color(0xFF285540)
    val LimeAccent = Color(0xFFA6E064)
    val SageTint = Color(0xFFE6F1E7)
    val Terracotta = Color(0xFFD65A47)
    val InkPrimary = Color(0xFF1A241E)
    val InkMuted = Color(0xFF676E64)
}

@Composable
fun ProfilePage(onBack: () -> Unit = {}) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val profilePrefs = remember(context) { context.getSharedPreferences("smartfood_profile", android.content.Context.MODE_PRIVATE) }

    var name by rememberSaveable { mutableStateOf(profilePrefs.getString("name", "") ?: "") }
    var age by rememberSaveable { mutableStateOf(profilePrefs.getString("age", "") ?: "") }
    var height by rememberSaveable { mutableStateOf(profilePrefs.getString("height", "") ?: "") }
    var currentWeight by rememberSaveable { mutableStateOf(profilePrefs.getString("currentWeight", "") ?: "") }
    var targetWeight by rememberSaveable { mutableStateOf(profilePrefs.getString("targetWeight", "") ?: "") }
    var calorieGoal by rememberSaveable { mutableStateOf(profilePrefs.getString("calorieGoal", "2000") ?: "2000") }
    var proteinGoal by rememberSaveable { mutableStateOf(profilePrefs.getString("proteinGoal", "100") ?: "100") }
    var diet by rememberSaveable { mutableStateOf(profilePrefs.getString("diet", "Vegetarian") ?: "Vegetarian") }
    var activity by rememberSaveable { mutableStateOf(profilePrefs.getString("activity", "Moderate") ?: "Moderate") }
    var saved by rememberSaveable { mutableStateOf(false) }

    val bmiText = remember(height, currentWeight) {
        val h = height.toFloatOrNull()
        val w = currentWeight.toFloatOrNull()
        if (h != null && w != null && h in 50f..260f && w in 20f..300f) {
            val meters = h / 100f
            val bmi = w / (meters * meters)
            String.format("%.1f", bmi)
        } else {
            "—"
        }
    }

    val weightDeltaText = remember(currentWeight, targetWeight) {
        val current = currentWeight.toFloatOrNull()
        val target = targetWeight.toFloatOrNull()
        if (current != null && target != null) {
            val diff = target - current
            when {
                abs(diff) < 0.1f -> "At target weight"
                diff < 0f -> "${String.format("%.1f", abs(diff))} kg to lose"
                else -> "${String.format("%.1f", diff)} kg to gain"
            }
        } else {
            null
        }
    }

    Scaffold(
        containerColor = ProfilePalette.CanvasBg,
        topBar = {
            ProfileTopBar(onBack = onBack)
        },
        bottomBar = {
            ProfileSaveBar(
                saved = saved,
                onSave = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    profilePrefs.edit()
                        .putString("name", name).putString("age", age)
                        .putString("height", height).putString("currentWeight", currentWeight)
                        .putString("targetWeight", targetWeight).putString("calorieGoal", calorieGoal)
                        .putString("proteinGoal", proteinGoal).putString("diet", diet)
                        .putString("activity", activity).apply()
                    saved = true
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(2.dp))

            ProfileHeroCard(
                name = name,
                diet = diet,
                activity = activity,
                bmiText = bmiText,
                calorieGoal = calorieGoal.ifBlank { "—" },
                proteinGoal = proteinGoal.ifBlank { "—" }
            )

            ProfileSectionCard(
                eyebrow = "IDENTITY",
                title = "Personal details"
            ) {
                ProfileTextField(
                    label = "Full name",
                    value = name,
                    onValueChange = { name = it; saved = false },
                    placeholder = "Enter your name",
                    capitalization = KeyboardCapitalization.Words
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileTextField(
                        label = "Age",
                        value = age,
                        onValueChange = { age = filterDigits(it, maxLen = 3); saved = false },
                        placeholder = "24",
                        unit = "yrs",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileTextField(
                        label = "Height",
                        value = height,
                        onValueChange = { height = filterDecimal(it, maxLen = 5); saved = false },
                        placeholder = "170",
                        unit = "cm",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            ProfileSectionCard(
                eyebrow = "METRICS",
                title = "Body targets",
                trailingBadge = weightDeltaText
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileTextField(
                        label = "Current weight",
                        value = currentWeight,
                        onValueChange = { currentWeight = filterDecimal(it, maxLen = 5); saved = false },
                        placeholder = "65",
                        unit = "kg",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileTextField(
                        label = "Target weight",
                        value = targetWeight,
                        onValueChange = { targetWeight = filterDecimal(it, maxLen = 5); saved = false },
                        placeholder = "60",
                        unit = "kg",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            ProfileSectionCard(
                eyebrow = "DAILY TARGETS",
                title = "Nutrition goals"
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileTextField(
                        label = "Calories / day",
                        value = calorieGoal,
                        onValueChange = { calorieGoal = filterDigits(it, maxLen = 4); saved = false },
                        placeholder = "2000",
                        unit = "kcal",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileTextField(
                        label = "Protein / day",
                        value = proteinGoal,
                        onValueChange = { proteinGoal = filterDigits(it, maxLen = 3); saved = false },
                        placeholder = "100",
                        unit = "g",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            ProfileSectionCard(
                eyebrow = "PREFERENCES",
                title = "Diet preference"
            ) {
                SelectableTileGrid(
                    options = listOf("Vegetarian", "Vegan", "Eggetarian", "Non-veg"),
                    selected = diet,
                    onSelected = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        diet = it
                        saved = false
                    }
                )
            }

            ProfileSectionCard(
                eyebrow = "LIFESTYLE",
                title = "Activity level"
            ) {
                ActivitySegmentedRow(
                    options = listOf("Low", "Light", "Moderate", "High"),
                    selected = activity,
                    onSelected = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        activity = it
                        saved = false
                    }
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProfileTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ProfilePalette.CanvasBg)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack),
                shape = CircleShape,
                color = ProfilePalette.CardLinen,
                border = BorderStroke(1.dp, ProfilePalette.CardBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = ProfilePalette.ForestDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "Your Profile",
                    color = ProfilePalette.ForestDeep,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.2).sp
                )
                Text(
                    text = "Nutrition targets & preferences",
                    color = ProfilePalette.InkMuted,
                    fontSize = 11.5.sp
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = ProfilePalette.SageTint,
            border = BorderStroke(1.dp, ProfilePalette.CardBorder)
        ) {
            Text(
                text = "On-device",
                color = ProfilePalette.ForestMid,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun ProfileHeroCard(
    name: String,
    diet: String,
    activity: String,
    bmiText: String,
    calorieGoal: String,
    proteinGoal: String
) {
    val initials = remember(name) {
        name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = ProfilePalette.ForestDeep,
        border = BorderStroke(1.dp, ProfilePalette.ForestMid)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(ProfilePalette.LimeAccent.copy(alpha = 0.16f))
                        .border(1.dp, ProfilePalette.LimeAccent.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (initials.isNotEmpty()) {
                        Text(
                            text = initials,
                            color = ProfilePalette.LimeAccent,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = ProfilePalette.LimeAccent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (name.isBlank()) "Set up your profile" else name.trim(),
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "$diet  •  $activity activity",
                        color = Color.White.copy(alpha = 0.74f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HeroStatItem(label = "BMI", value = bmiText, modifier = Modifier.weight(1f))
                HeroStatItem(label = "DAILY KCAL", value = calorieGoal, modifier = Modifier.weight(1f))
                HeroStatItem(label = "PROTEIN", value = "${proteinGoal}g", modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeroStatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.56f),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.9.sp
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            color = ProfilePalette.LimeAccent,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun ProfileSectionCard(
    eyebrow: String,
    title: String,
    trailingBadge: String? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = ProfilePalette.CardLinen,
        border = BorderStroke(1.dp, ProfilePalette.CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = eyebrow,
                        color = ProfilePalette.ForestMid,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = title,
                        color = ProfilePalette.ForestDeep,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (trailingBadge != null) {
                    Surface(
                        shape = CircleShape,
                        color = ProfilePalette.SageTint
                    ) {
                        Text(
                            text = trailingBadge,
                            color = ProfilePalette.ForestDeep,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = ProfilePalette.InkMuted,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = TextStyle(
                color = ProfilePalette.InkPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            ),
            placeholder = {
                Text(
                    text = placeholder,
                    color = ProfilePalette.InkMuted.copy(alpha = 0.6f),
                    fontSize = 13.5.sp
                )
            },
            suffix = unit?.let {
                {
                    Text(
                        text = it,
                        color = ProfilePalette.InkMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                capitalization = capitalization
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ProfilePalette.CardLinen,
                unfocusedContainerColor = ProfilePalette.FieldBg,
                focusedBorderColor = ProfilePalette.ForestDeep,
                unfocusedBorderColor = ProfilePalette.CardBorder,
                cursorColor = ProfilePalette.ForestDeep
            )
        )
    }
}

@Composable
private fun SelectableTileGrid(
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(2).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowOptions.forEach { option ->
                    val isSelected = option == selected
                    val bgColor by animateColorAsState(
                        targetValue = if (isSelected) ProfilePalette.ForestDeep else ProfilePalette.FieldBg,
                        animationSpec = tween(160, easing = FastOutSlowInEasing),
                        label = "tile_bg"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) ProfilePalette.ForestMid else ProfilePalette.CardBorder,
                        animationSpec = tween(160),
                        label = "tile_border"
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) Color.White else ProfilePalette.InkPrimary,
                        animationSpec = tween(160),
                        label = "tile_text"
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bgColor)
                            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelected(option) }
                            )
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = option,
                            color = textColor,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = ProfilePalette.LimeAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivitySegmentedRow(
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ProfilePalette.FieldBg)
            .border(1.dp, ProfilePalette.CardBorder, RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) ProfilePalette.ForestDeep else Color.Transparent,
                animationSpec = tween(160, easing = FastOutSlowInEasing),
                label = "seg_bg"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else ProfilePalette.InkMuted,
                animationSpec = tween(160),
                label = "seg_text"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelected(option) }
                    )
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    color = textColor,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ProfileSaveBar(
    saved: Boolean,
    onSave: () -> Unit
) {
    Surface(
        color = ProfilePalette.CanvasBg,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            AnimatedVisibility(
                visible = saved,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(120))
            ) {
                Text(
                    text = "Saved in app state. Persistent storage will connect with the database.",
                    color = ProfilePalette.ForestMid,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (saved) ProfilePalette.ForestMid else ProfilePalette.ForestDeep,
                    contentColor = Color.White
                )
            ) {
                if (saved) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = ProfilePalette.LimeAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = if (saved) "Profile saved in this session" else "Save profile",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun filterDigits(input: String, maxLen: Int): String =
    input.filter { it.isDigit() }.take(maxLen)

private fun filterDecimal(input: String, maxLen: Int): String {
    var hasDot = false
    val filtered = buildString {
        for (ch in input) {
            if (ch.isDigit()) {
                append(ch)
            } else if (ch == '.' && !hasDot) {
                hasDot = true
                append(ch)
            }
        }
    }
    return filtered.take(maxLen)
}