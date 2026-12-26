package com.smartfood.app.data.repository

import android.content.Context
import com.smartfood.app.data.model.Meal
import com.smartfood.app.data.model.Food
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

/**
 * Device-local meal storage. A Room-backed implementation can replace this
 * without changing the UI contract when the app grows.
 */
class SharedPreferencesMealRepository(context: Context) : MealRepository {
    private val preferences = context.applicationContext.getSharedPreferences(
        "smartfood_meals",
        Context.MODE_PRIVATE
    )

    override fun getMeals(): List<Meal> {
        val raw = preferences.getString(KEY_MEALS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    val foodsJson = item.optJSONArray("foods") ?: JSONArray()
                    val foods = buildList {
                        for (foodIndex in 0 until foodsJson.length()) {
                            val food = foodsJson.getJSONObject(foodIndex)
                            add(
                                Food(
                                    id = food.optString("id"),
                                    name = food.optString("name"),
                                    caloriesPerServing = food.optInt("calories"),
                                    proteinGrams = food.optDouble("protein"),
                                    carbsGrams = food.optDouble("carbs"),
                                    fatGrams = food.optDouble("fat"),
                                    servings = food.optInt("servings", 1).coerceAtLeast(1)
                                )
                            )
                        }
                    }
                    add(
                        Meal(
                            id = item.optString("id"),
                            name = item.optString("name"),
                            foods = foods,
                            loggedAt = Instant.parse(item.getString("loggedAt"))
                        )
                    )
                }
            }.sortedByDescending { it.loggedAt }
        }.getOrElse { emptyList() }
    }

    override fun addMeal(meal: Meal) {
        val updated = getMeals().filterNot { it.id == meal.id } + meal
        persist(updated.sortedByDescending { it.loggedAt })
    }

    override fun deleteMeal(mealId: String) {
        persist(getMeals().filterNot { it.id == mealId })
    }

    private fun persist(meals: List<Meal>) {
        val array = JSONArray()
        meals.forEach { meal ->
            val foods = JSONArray()
            meal.foods.forEach { food ->
                foods.put(
                    JSONObject()
                        .put("id", food.id)
                        .put("name", food.name)
                        .put("calories", food.caloriesPerServing)
                        .put("protein", food.proteinGrams)
                        .put("carbs", food.carbsGrams)
                        .put("fat", food.fatGrams)
                        .put("servings", food.servings)
                )
            }
            array.put(
                JSONObject()
                    .put("id", meal.id)
                    .put("name", meal.name)
                    .put("loggedAt", meal.loggedAt.toString())
                    .put("foods", foods)
            )
        }
        preferences.edit().putString(KEY_MEALS, array.toString()).apply()
    }

    private companion object {
        const val KEY_MEALS = "logged_meals"
    }
}
