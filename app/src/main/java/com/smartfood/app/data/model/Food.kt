package com.smartfood.app.data.model

data class Food(
    val id: String,
    val name: String,
    val caloriesPerServing: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val servings: Int = 1
)
