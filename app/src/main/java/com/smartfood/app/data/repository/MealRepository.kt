package com.smartfood.app.data.repository

import com.smartfood.app.data.model.Meal

interface MealRepository {
    fun getMeals(): List<Meal>
    fun addMeal(meal: Meal)
    fun deleteMeal(mealId: String)
}
