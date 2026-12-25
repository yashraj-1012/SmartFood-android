package com.smartfood.app.data.repository

import com.smartfood.app.data.model.Meal

interface MealRepository {
    suspend fun getMeals(): List<Meal>
    suspend fun addMeal(meal: Meal)
}
