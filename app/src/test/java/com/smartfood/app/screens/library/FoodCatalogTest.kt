package com.smartfood.app.screens.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodCatalogTest {
    @Test
    fun catalogueContainsIndianAndInternationalFoodGroups() {
        assertTrue(FoodCatalog.foods.size >= 30)
        val categories = FoodCatalog.foods.map { it.category }.toSet()
        assertTrue(categories.containsAll(setOf("Grains", "Protein", "Dairy", "Fruits", "Vegetables", "Nuts", "Beverages", "Seafood")))
    }

    @Test
    fun everyFoodHasValidDisplayAndNutritionValues() {
        FoodCatalog.foods.forEach { food ->
            assertFalse(food.name.isBlank())
            assertFalse(food.serving.isBlank())
            assertTrue(food.calories >= 0)
            assertTrue(food.protein >= 0)
            assertTrue(food.carbs >= 0)
            assertTrue(food.fat >= 0)
        }
    }

    @Test
    fun foodNamesAreUniqueForStableListKeys() {
        val names = FoodCatalog.foods.map { it.name }
        assertEquals(names.size, names.toSet().size)
    }
}
