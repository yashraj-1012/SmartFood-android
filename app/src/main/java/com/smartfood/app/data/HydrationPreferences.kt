package com.smartfood.app.data

import android.content.Context
import java.time.LocalDate

/**
 * Offline daily hydration tracker. Intake resets when the local calendar date changes.
 * One glass is represented as 250 ml in the current dashboard UI.
 */
object HydrationPreferences {
    const val ML_PER_GLASS = 250
    const val DEFAULT_GOAL_GLASSES = 8
    private const val PREFS = "smartfood_hydration"
    private const val KEY_DATE = "intake_date"
    private const val KEY_GLASSES = "glasses"
    private const val KEY_GOAL = "goal_glasses"

    fun goalGlasses(context: Context): Int =
        prefs(context).getInt(KEY_GOAL, DEFAULT_GOAL_GLASSES).coerceIn(1, 40)

    fun todayGlasses(context: Context): Int {
        val p = prefs(context)
        return if (p.getString(KEY_DATE, null) == LocalDate.now().toString()) {
            p.getInt(KEY_GLASSES, 0).coerceIn(0, 40)
        } else 0
    }

    fun setTodayGlasses(context: Context, glasses: Int) {
        prefs(context).edit()
            .putString(KEY_DATE, LocalDate.now().toString())
            .putInt(KEY_GLASSES, glasses.coerceIn(0, 40))
            .apply()
    }

    fun saveGoalGlasses(context: Context, glasses: Int) {
        prefs(context).edit()
            .putInt(KEY_GOAL, glasses.coerceIn(1, 40))
            .apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
