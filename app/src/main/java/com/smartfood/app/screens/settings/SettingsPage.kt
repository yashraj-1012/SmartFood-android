package com.smartfood.app.screens.settings

import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartfood.app.data.HydrationPreferences
import com.smartfood.app.data.NutritionGoalsPreferences

private object SettingsTokens {
    val CanvasBg = Color(0xFFF6F3EC)
    val SurfacePaper = Color(0xFFFFFFFF)
    val SurfaceWarm = Color(0xFFF0EBE1)
    val Hairline = Color(0xFFE4DDD0)
    val ForestInk = Color(0xFF13261F)
    val ForestElevated = Color(0xFF1D382E)
    val LimeSignal = Color(0xFFB5E66E)
    val SageTint = Color(0xFFE6EFE8)
    val InkPrimary = Color(0xFF161A17)
    val InkSecondary = Color(0xFF626860)
    val InkTertiary = Color(0xFF91968D)

    // Macro & Hydration Accents
    val Protein = Color(0xFF2E5E7E)
    val ProteinTint = Color(0xFFEAF2F7)
    val Carbs = Color(0xFFC78328)
    val CarbsTint = Color(0xFFFCF3E6)
    val Fat = Color(0xFFC85A32)
    val FatTint = Color(0xFFFBECE7)
    val Water = Color(0xFF1C7E80)
    val WaterTint = Color(0xFFE6F4F4)
}

private val TabularStyle = TextStyle(fontFeatureSettings = "tnum")

private enum class SettingsInfoDialog {
    PRIVACY,
    RESET,
    ABOUT,
    LOGOUT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPage(onOpenProfile: () -> Unit = {}, onLogout: () -> Unit = {}) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val preferences = remember(context) {
        context.getSharedPreferences("smartfood_settings", Context.MODE_PRIVATE)
    }

    var mealReminders by remember { mutableStateOf(preferences.getBoolean("mealReminders", true)) }
    var weeklySummary by remember { mutableStateOf(preferences.getBoolean("weeklySummary", false)) }

    var savedCalories by remember { mutableIntStateOf(NutritionGoalsPreferences.calories(context)) }
    var savedProtein by remember { mutableIntStateOf(NutritionGoalsPreferences.protein(context)) }
    var savedCarbs by remember { mutableIntStateOf(NutritionGoalsPreferences.carbs(context)) }
    var savedFat by remember { mutableIntStateOf(NutritionGoalsPreferences.fat(context)) }
    var savedWater by remember { mutableIntStateOf(HydrationPreferences.goalGlasses(context)) }

    var showGoalsSheet by remember { mutableStateOf(false) }
    var activeDialog by remember { mutableStateOf<SettingsInfoDialog?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SettingsTokens.CanvasBg)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 14.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Settings",
                    color = SettingsTokens.InkPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.8).sp
                )
                Text(
                    text = "Personalize your nutrition targets and app preferences.",
                    color = SettingsTokens.InkSecondary,
                    fontSize = 13.sp
                )
            }

            ProfileHeroCard(onClick = onOpenProfile)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionOverline("DAILY TARGETS")
                DailyTargetsCard(
                    calories = savedCalories,
                    protein = savedProtein,
                    carbs = savedCarbs,
                    fat = savedFat,
                    waterGlasses = savedWater,
                    mlPerGlass = HydrationPreferences.ML_PER_GLASS,
                    onEdit = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showGoalsSheet = true
                    }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionOverline("PREFERENCES")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SettingsTokens.SurfacePaper,
                    border = BorderStroke(1.dp, SettingsTokens.Hairline)
                ) {
                    Column {
                        SettingsToggleItem(
                            title = "Meal reminders",
                            subtitle = "Get a gentle nudge to log your meals.",
                            checked = mealReminders,
                            icon = { BellGlyph(SettingsTokens.ForestInk) },
                            onCheckedChange = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                mealReminders = enabled
                                preferences.edit().putBoolean("mealReminders", enabled).apply()
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = SettingsTokens.Hairline
                        )
                        SettingsToggleItem(
                            title = "Weekly nutrition summary",
                            subtitle = "Review your macro balance at a glance.",
                            checked = weeklySummary,
                            icon = { FlagGlyph(SettingsTokens.ForestInk) },
                            onCheckedChange = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                weeklySummary = enabled
                                preferences.edit().putBoolean("weeklySummary", enabled).apply()
                            }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionOverline("APP & DATA")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SettingsTokens.SurfacePaper,
                    border = BorderStroke(1.dp, SettingsTokens.Hairline)
                ) {
                    Column {
                        SettingsActionItem(
                            title = "Privacy & data",
                            subtitle = "How your local nutrition records are stored.",
                            icon = { ShieldGlyph(SettingsTokens.ForestInk) },
                            onClick = { activeDialog = SettingsInfoDialog.PRIVACY }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = SettingsTokens.Hairline
                        )
                        SettingsActionItem(
                            title = "Reset preferences",
                            subtitle = "Restore default reminders and summary switches.",
                            icon = { ResetGlyph(SettingsTokens.Fat) },
                            iconBg = SettingsTokens.FatTint,
                            onClick = { activeDialog = SettingsInfoDialog.RESET }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = SettingsTokens.Hairline
                        )
                        SettingsActionItem(
                            title = "About SmartFood",
                            subtitle = "App details and version info.",
                            icon = { InfoGlyph(SettingsTokens.ForestInk) },
                            onClick = { activeDialog = SettingsInfoDialog.ABOUT }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionOverline("ACCOUNT")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SettingsTokens.SurfacePaper,
                    border = BorderStroke(1.dp, SettingsTokens.Hairline)
                ) {
                    SettingsActionItem(
                        title = "Log out",
                        subtitle = "Return to the SmartFood welcome screen.",
                        icon = { ResetGlyph(SettingsTokens.Fat) },
                        iconBg = SettingsTokens.FatTint,
                        onClick = { activeDialog = SettingsInfoDialog.LOGOUT }
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SettingsTokens.SageTint.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, SettingsTokens.Hairline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.padding(top = 2.dp)) {
                        InfoGlyph(SettingsTokens.ForestInk)
                    }
                    Text(
                        text = "Preference switches are stored locally on this device. Scheduled notifications and cloud sync will be connected in a future update.",
                        color = SettingsTokens.InkSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        if (showGoalsSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showGoalsSheet = false },
                sheetState = sheetState,
                containerColor = SettingsTokens.SurfacePaper,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp, bottom = 6.dp)
                            .width(38.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(SettingsTokens.Hairline)
                    )
                }
            ) {
                GoalsEditorSheetContent(
                    initialCalories = savedCalories,
                    initialProtein = savedProtein,
                    initialCarbs = savedCarbs,
                    initialFat = savedFat,
                    initialWater = savedWater,
                    mlPerGlass = HydrationPreferences.ML_PER_GLASS,
                    onSave = { cal, pro, carb, fat, water ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        NutritionGoalsPreferences.save(context, cal, carb, pro, fat)
                        HydrationPreferences.saveGoalGlasses(context, water)
                        savedCalories = cal
                        savedProtein = pro
                        savedCarbs = carb
                        savedFat = fat
                        savedWater = water
                        showGoalsSheet = false
                    },
                    onDismiss = { showGoalsSheet = false }
                )
            }
        }

        activeDialog?.let { dialog ->
            when (dialog) {
                SettingsInfoDialog.PRIVACY -> {
                    AlertDialog(
                        onDismissRequest = { activeDialog = null },
                        containerColor = SettingsTokens.SurfacePaper,
                        title = {
                            Text("Privacy & data", color = SettingsTokens.InkPrimary, fontWeight = FontWeight.Bold)
                        },
                        text = {
                            Text(
                                "Your nutrition goals, hydration targets, and app preferences are stored locally on your device using Android SharedPreferences. No personal data is shared externally.",
                                color = SettingsTokens.InkSecondary,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = { activeDialog = null }) {
                                Text("Got it", color = SettingsTokens.ForestInk, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

                SettingsInfoDialog.RESET -> {
                    AlertDialog(
                        onDismissRequest = { activeDialog = null },
                        containerColor = SettingsTokens.SurfacePaper,
                        title = {
                            Text("Reset preferences?", color = SettingsTokens.InkPrimary, fontWeight = FontWeight.Bold)
                        },
                        text = {
                            Text(
                                "This restores meal reminders (On) and weekly summary (Off) to their default states. Your saved nutrition goals will remain intact.",
                                color = SettingsTokens.InkSecondary,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    mealReminders = true
                                    weeklySummary = false
                                    preferences.edit()
                                        .putBoolean("mealReminders", true)
                                        .putBoolean("weeklySummary", false)
                                        .putBoolean("darkAppearance", false)
                                        .apply()
                                    activeDialog = null
                                }
                            ) {
                                Text("Reset", color = SettingsTokens.Fat, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { activeDialog = null }) {
                                Text("Cancel", color = SettingsTokens.InkSecondary)
                            }
                        }
                    )
                }

                SettingsInfoDialog.ABOUT -> {
                    AlertDialog(
                        onDismissRequest = { activeDialog = null },
                        containerColor = SettingsTokens.SurfacePaper,
                        title = {
                            Text("SmartFood", color = SettingsTokens.InkPrimary, fontWeight = FontWeight.Bold)
                        },
                        text = {
                            Text(
                                "SmartFood is an IoT-enabled nutrition companion designed for effortless meal logging, macro tracking, and daily hydration monitoring.",
                                color = SettingsTokens.InkSecondary,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = { activeDialog = null }) {
                                Text("Close", color = SettingsTokens.ForestInk, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }
                SettingsInfoDialog.LOGOUT -> {
                    AlertDialog(
                        onDismissRequest = { activeDialog = null },
                        containerColor = SettingsTokens.SurfacePaper,
                        title = {
                            Text("Log out of SmartFood?", color = SettingsTokens.InkPrimary, fontWeight = FontWeight.Bold)
                        },
                        text = {
                            Text(
                                "You will return to the welcome screen. Your locally saved meals and preferences will remain on this device.",
                                color = SettingsTokens.InkSecondary,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                activeDialog = null
                                onLogout()
                            }) {
                                Text("Log out", color = SettingsTokens.Fat, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { activeDialog = null }) {
                                Text("Cancel", color = SettingsTokens.InkSecondary)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionOverline(text: String) {
    Text(
        text = text,
        color = SettingsTokens.InkTertiary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun ProfileHeroCard(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = SettingsTokens.ForestInk
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(SettingsTokens.ForestElevated),
                contentAlignment = Alignment.Center
            ) {
                UserGlyph(SettingsTokens.LimeSignal)
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Your SmartFood profile",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Body metrics, diet type & activity level",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(SettingsTokens.ForestElevated),
                contentAlignment = Alignment.Center
            ) {
                ChevronRightGlyph(SettingsTokens.LimeSignal)
            }
        }
    }
}

@Composable
private fun DailyTargetsCard(
    calories: Int,
    protein: Int,
    carbs: Int,
    fat: Int,
    waterGlasses: Int,
    mlPerGlass: Int,
    onEdit: () -> Unit
) {
    val totalMacroKcal = ((protein * 4) + (carbs * 4) + (fat * 9)).coerceAtLeast(1)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = SettingsTokens.SurfacePaper,
        border = BorderStroke(1.dp, SettingsTokens.Hairline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Daily energy goal",
                        color = SettingsTokens.InkSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "%,d".format(calories),
                            style = TabularStyle,
                            color = SettingsTokens.ForestInk,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 28.sp
                        )
                        Text(
                            text = " kcal / day",
                            color = SettingsTokens.InkTertiary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 3.dp, start = 2.dp)
                        )
                    }
                }

                Surface(
                    onClick = onEdit,
                    shape = RoundedCornerShape(12.dp),
                    color = SettingsTokens.SageTint,
                    border = BorderStroke(1.dp, SettingsTokens.ForestInk.copy(alpha = 0.12f))
                ) {
                    Text(
                        text = "Edit targets",
                        color = SettingsTokens.ForestInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    Modifier
                        .weight((protein * 4f / totalMacroKcal).coerceAtLeast(0.05f))
                        .fillMaxHeight()
                        .background(SettingsTokens.Protein)
                )
                Box(
                    Modifier
                        .weight((carbs * 4f / totalMacroKcal).coerceAtLeast(0.05f))
                        .fillMaxHeight()
                        .background(SettingsTokens.Carbs)
                )
                Box(
                    Modifier
                        .weight((fat * 9f / totalMacroKcal).coerceAtLeast(0.05f))
                        .fillMaxHeight()
                        .background(SettingsTokens.Fat)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TargetStatPill(
                    label = "Protein",
                    value = "${protein}g",
                    accent = SettingsTokens.Protein,
                    tint = SettingsTokens.ProteinTint,
                    modifier = Modifier.weight(1f)
                )
                TargetStatPill(
                    label = "Carbs",
                    value = "${carbs}g",
                    accent = SettingsTokens.Carbs,
                    tint = SettingsTokens.CarbsTint,
                    modifier = Modifier.weight(1f)
                )
                TargetStatPill(
                    label = "Fat",
                    value = "${fat}g",
                    accent = SettingsTokens.Fat,
                    tint = SettingsTokens.FatTint,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = SettingsTokens.Hairline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SettingsTokens.WaterTint),
                        contentAlignment = Alignment.Center
                    ) {
                        DropletGlyph(SettingsTokens.Water)
                    }
                    Column {
                        Text(
                            text = "Hydration target",
                            color = SettingsTokens.InkPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${waterGlasses * mlPerGlass} ml daily",
                            style = TabularStyle,
                            color = SettingsTokens.InkSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SettingsTokens.WaterTint
                ) {
                    Text(
                        text = "$waterGlasses glasses",
                        style = TabularStyle,
                        color = SettingsTokens.Water,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TargetStatPill(
    label: String,
    value: String,
    accent: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(tint)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(
                text = label,
                color = accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = value,
            style = TabularStyle,
            color = SettingsTokens.InkPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SettingsToggleItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    icon: @Composable () -> Unit,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SettingsTokens.SageTint),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = SettingsTokens.InkPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = subtitle,
                color = SettingsTokens.InkSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
        Spacer(Modifier.width(10.dp))
        BotanicalSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsActionItem(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    iconBg: Color = SettingsTokens.SageTint,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = SettingsTokens.InkPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = subtitle,
                color = SettingsTokens.InkSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
        Spacer(Modifier.width(8.dp))
        ChevronRightGlyph(SettingsTokens.InkTertiary)
    }
}

@Composable
private fun BotanicalSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) SettingsTokens.ForestInk else SettingsTokens.SurfaceWarm,
        label = "switchTrack"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) SettingsTokens.LimeSignal else SettingsTokens.SurfacePaper,
        label = "switchThumb"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "switchOffset"
    )

    Box(
        modifier = Modifier
            .width(46.dp)
            .height(26.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch
            ) { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(20.dp)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

@Composable
private fun GoalsEditorSheetContent(
    initialCalories: Int,
    initialProtein: Int,
    initialCarbs: Int,
    initialFat: Int,
    initialWater: Int,
    mlPerGlass: Int,
    onSave: (calories: Int, protein: Int, carbs: Int, fat: Int, water: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var calorieText by remember { mutableStateOf(initialCalories.toString()) }
    var proteinText by remember { mutableStateOf(initialProtein.toString()) }
    var carbsText by remember { mutableStateOf(initialCarbs.toString()) }
    var fatText by remember { mutableStateOf(initialFat.toString()) }
    var waterText by remember { mutableStateOf(initialWater.toString()) }

    val calories = calorieText.toIntOrNull()
    val protein = proteinText.toIntOrNull()
    val carbs = carbsText.toIntOrNull()
    val fat = fatText.toIntOrNull()
    val water = waterText.toIntOrNull()

    val isCalValid = calories != null && calories in 500..10000
    val isProValid = protein != null && protein in 10..500
    val isCarbValid = carbs != null && carbs in 10..1000
    val isFatValid = fat != null && fat in 10..500
    val isWaterValid = water != null && water in 1..40
    val allValid = isCalValid && isProValid && isCarbValid && isFatValid && isWaterValid

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Daily targets",
                color = SettingsTokens.InkPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp
            )
            Text(
                text = "Set the daily goals displayed across your dashboard.",
                color = SettingsTokens.InkSecondary,
                fontSize = 12.sp
            )
        }

        NumericGoalField(
            label = "Calories",
            unit = "kcal",
            value = calorieText,
            isError = !isCalValid,
            hint = "500 – 10,000",
            accent = SettingsTokens.ForestInk,
            onValueChange = { calorieText = it.filter(Char::isDigit).take(5) }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NumericGoalField(
                label = "Protein",
                unit = "g",
                value = proteinText,
                isError = !isProValid,
                hint = "10 – 500",
                accent = SettingsTokens.Protein,
                onValueChange = { proteinText = it.filter(Char::isDigit).take(3) },
                modifier = Modifier.weight(1f)
            )
            NumericGoalField(
                label = "Carbs",
                unit = "g",
                value = carbsText,
                isError = !isCarbValid,
                hint = "10 – 1,000",
                accent = SettingsTokens.Carbs,
                onValueChange = { carbsText = it.filter(Char::isDigit).take(4) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NumericGoalField(
                label = "Fat",
                unit = "g",
                value = fatText,
                isError = !isFatValid,
                hint = "10 – 500",
                accent = SettingsTokens.Fat,
                onValueChange = { fatText = it.filter(Char::isDigit).take(3) },
                modifier = Modifier.weight(1f)
            )
            NumericGoalField(
                label = "Water",
                unit = "glasses",
                value = waterText,
                isError = !isWaterValid,
                hint = if (water != null && isWaterValid) "${water * mlPerGlass} ml" else "1 – 40",
                accent = SettingsTokens.Water,
                onValueChange = { waterText = it.filter(Char::isDigit).take(2) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onDismiss,
                shape = RoundedCornerShape(15.dp),
                color = SettingsTokens.CanvasBg,
                border = BorderStroke(1.dp, SettingsTokens.Hairline)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cancel",
                        color = SettingsTokens.InkSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Surface(
                onClick = {
                    if (allValid) {
                        onSave(calories!!, protein!!, carbs!!, fat!!, water!!)
                    }
                },
                enabled = allValid,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(15.dp),
                color = if (allValid) SettingsTokens.ForestInk else SettingsTokens.SurfaceWarm
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Save targets",
                        color = if (allValid) SettingsTokens.LimeSignal else SettingsTokens.InkTertiary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun NumericGoalField(
    label: String,
    unit: String,
    value: String,
    isError: Boolean,
    hint: String,
    accent: Color,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> SettingsTokens.Fat
            focused -> SettingsTokens.ForestInk
            else -> SettingsTokens.Hairline
        },
        label = "fieldBorder_$label"
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Text(
                    text = label,
                    color = SettingsTokens.InkPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = hint,
                style = TabularStyle,
                color = if (isError) SettingsTokens.Fat else SettingsTokens.InkTertiary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SettingsTokens.CanvasBg,
            border = BorderStroke(if (focused || isError) 1.5.dp else 1.dp, borderColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    cursorBrush = SolidColor(SettingsTokens.ForestInk),
                    textStyle = TabularStyle.copy(
                        color = SettingsTokens.InkPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { focused = it.isFocused }
                )
                Text(
                    text = unit,
                    color = SettingsTokens.InkTertiary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun UserGlyph(color: Color) {
    Canvas(Modifier.size(22.dp)) {
        val stroke = 1.9.dp.toPx()
        val headR = size.minDimension * 0.19f
        drawCircle(
            color = color,
            radius = headR,
            center = Offset(size.width / 2f, size.height * 0.30f),
            style = Stroke(stroke)
        )
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(size.width * 0.16f, size.height * 0.54f),
            size = Size(size.width * 0.68f, size.height * 0.60f),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun ChevronRightGlyph(color: Color) {
    Canvas(Modifier.size(14.dp)) {
        val stroke = 1.9.dp.toPx()
        drawLine(color, Offset(size.width * 0.35f, size.height * 0.18f), Offset(size.width * 0.72f, size.height * 0.5f), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.72f, size.height * 0.5f), Offset(size.width * 0.35f, size.height * 0.82f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun DropletGlyph(color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val stroke = 1.7.dp.toPx()
        val path = Path().apply {
            moveTo(size.width / 2f, size.height * 0.12f)
            cubicTo(
                size.width * 0.86f, size.height * 0.52f,
                size.width * 0.86f, size.height * 0.88f,
                size.width / 2f, size.height * 0.88f
            )
            cubicTo(
                size.width * 0.14f, size.height * 0.88f,
                size.width * 0.14f, size.height * 0.52f,
                size.width / 2f, size.height * 0.12f
            )
            close()
        }
        drawPath(path, color = color, style = Stroke(stroke, join = StrokeJoin.Round))
    }
}

@Composable
private fun BellGlyph(color: Color) {
    Canvas(Modifier.size(18.dp)) {
        val stroke = 1.7.dp.toPx()
        val path = Path().apply {
            moveTo(size.width * 0.22f, size.height * 0.72f)
            lineTo(size.width * 0.78f, size.height * 0.72f)
            lineTo(size.width * 0.72f, size.height * 0.42f)
            cubicTo(
                size.width * 0.72f, size.height * 0.18f,
                size.width * 0.28f, size.height * 0.18f,
                size.width * 0.28f, size.height * 0.42f
            )
            close()
        }
        drawPath(path, color = color, style = Stroke(stroke, join = StrokeJoin.Round))
        drawLine(
            color = color,
            start = Offset(size.width * 0.42f, size.height * 0.86f),
            end = Offset(size.width * 0.58f, size.height * 0.86f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun FlagGlyph(color: Color) {
    Canvas(Modifier.size(17.dp)) {
        val stroke = 1.7.dp.toPx()
        drawLine(color, Offset(size.width * 0.24f, size.height * 0.14f), Offset(size.width * 0.24f, size.height * 0.88f), stroke, StrokeCap.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.24f, size.height * 0.18f),
            size = Size(size.width * 0.56f, size.height * 0.36f),
            cornerRadius = CornerRadius(2.dp.toPx()),
            style = Stroke(stroke)
        )
    }
}

@Composable
private fun ShieldGlyph(color: Color) {
    Canvas(Modifier.size(18.dp)) {
        val stroke = 1.7.dp.toPx()
        val path = Path().apply {
            moveTo(size.width / 2f, size.height * 0.12f)
            lineTo(size.width * 0.82f, size.height * 0.26f)
            lineTo(size.width * 0.82f, size.height * 0.52f)
            cubicTo(
                size.width * 0.82f, size.height * 0.72f,
                size.width * 0.64f, size.height * 0.84f,
                size.width / 2f, size.height * 0.90f
            )
            cubicTo(
                size.width * 0.36f, size.height * 0.84f,
                size.width * 0.18f, size.height * 0.72f,
                size.width * 0.18f, size.height * 0.52f
            )
            lineTo(size.width * 0.18f, size.height * 0.26f)
            close()
        }
        drawPath(path, color = color, style = Stroke(stroke, join = StrokeJoin.Round))
    }
}

@Composable
private fun ResetGlyph(color: Color) {
    Canvas(Modifier.size(17.dp)) {
        val stroke = 1.7.dp.toPx()
        val inset = 2.5.dp.toPx()
        drawArc(
            color = color,
            startAngle = -55f,
            sweepAngle = 295f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2, size.height - inset * 2),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
        drawLine(color, Offset(size.width * 0.68f, size.height * 0.16f), Offset(size.width * 0.86f, size.height * 0.28f), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.86f, size.height * 0.28f), Offset(size.width * 0.70f, size.height * 0.42f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun InfoGlyph(color: Color) {
    Canvas(Modifier.size(17.dp)) {
        val stroke = 1.6.dp.toPx()
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color, size.minDimension * 0.44f, c, style = Stroke(stroke))
        drawCircle(color, 1.1.dp.toPx(), Offset(c.x, size.height * 0.31f))
        drawLine(color, Offset(c.x, size.height * 0.46f), Offset(c.x, size.height * 0.72f), stroke, StrokeCap.Round)
    }
}
