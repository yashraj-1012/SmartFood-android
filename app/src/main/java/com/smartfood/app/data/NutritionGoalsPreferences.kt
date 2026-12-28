package com.smartfood.app.data

import android.content.Context

/**
 * Offline storage for user-defined daily nutrition targets.
 */
object NutritionGoalsPreferences {
    private const val PREFS = "smartfood_nutrition_goals"
    const val DEFAULT_CALORIES = 2000
    const val DEFAULT_CARBS = 220
    const val DEFAULT_PROTEIN = 75
    const val DEFAULT_FAT = 60

    fun calories(context: Context) = prefs(context).getInt("calories", DEFAULT_CALORIES)
    fun carbs(context: Context) = prefs(context).getInt("carbs", DEFAULT_CARBS)
    fun protein(context: Context) = prefs(context).getInt("protein", DEFAULT_PROTEIN)
    fun fat(context: Context) = prefs(context).getInt("fat", DEFAULT_FAT)

    fun save(context: Context, calories: Int, carbs: Int, protein: Int, fat: Int) {
        prefs(context).edit()
            .putInt("calories", calories.coerceIn(500, 10000))
            .putInt("carbs", carbs.coerceIn(10, 1000))
            .putInt("protein", protein.coerceIn(10, 500))
            .putInt("fat", fat.coerceIn(10, 500))
            .apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
