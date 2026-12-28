package com.smartfood.app.screens.library

import android.content.Context

/**
 * Small offline persistence layer for Food Library personalisation.
 * Food names are stable catalogue identifiers for this bundled catalogue.
 */
internal object FoodLibraryPreferences {
    private const val PREFS_NAME = "food_library_preferences"
    private const val KEY_FAVORITES = "favorite_food_names"
    private const val KEY_RECENT = "recent_food_names"
    private const val RECENT_LIMIT = 10
    private const val SEPARATOR = "\u001F"

    fun favorites(context: Context): Set<String> =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_FAVORITES, emptySet())
            ?.toSet()
            ?: emptySet()

    fun toggleFavorite(context: Context, foodName: String): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val updated = prefs.getStringSet(KEY_FAVORITES, emptySet())
            ?.toMutableSet()
            ?: mutableSetOf()
        if (!updated.add(foodName)) updated.remove(foodName)
        prefs.edit().putStringSet(KEY_FAVORITES, updated).apply()
        return updated
    }

    fun recentlyViewed(context: Context): List<String> =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_RECENT, "")
            .orEmpty()
            .split(SEPARATOR)
            .filter { it.isNotBlank() }
            .take(RECENT_LIMIT)

    fun recordViewed(context: Context, foodName: String): List<String> {
        val updated = (listOf(foodName) + recentlyViewed(context).filterNot { it == foodName })
            .take(RECENT_LIMIT)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_RECENT, updated.joinToString(SEPARATOR))
            .apply()
        return updated
    }
}
