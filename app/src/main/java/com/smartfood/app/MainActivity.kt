package com.smartfood.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.smartfood.app.navigation.AppNavigation
import com.smartfood.app.ui.theme.SmartFoodTheme

class MainActivity : ComponentActivity() {
    private val preferences by lazy {
        getSharedPreferences("smartfood_preferences", MODE_PRIVATE)
    }
    private var themeMode by mutableStateOf("system")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        themeMode = preferences.getString("theme_mode", "system") ?: "system"
        enableEdgeToEdge()
        setContent {
            SmartFoodTheme(mode = themeMode) {
                AppNavigation(
                    themeMode = themeMode,
                    onThemeModeChange = { newMode ->
                        themeMode = newMode
                        preferences.edit().putString("theme_mode", newMode).apply()
                    }
                )
            }
        }
    }
}
