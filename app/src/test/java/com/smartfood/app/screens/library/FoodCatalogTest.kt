package com.smartfood.app.screens.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodCatalogTest {
    @Test
    fun catalogueContainsGlobalFoodChoices() {
        assertTrue("Expected a useful offline starter catalogue", FoodCatalog.foods.size >= 40)
        assertTrue(FoodCatalog.foods.any { it.category == "Grains" })
        assertTrue(FoodCatalog.foods.any { it.category == "Seafood" })
        assertTrue(FoodCatalog.foods.any { it.category == "Fruits" })
    }

    @Test
    fun foodEntriesHaveValidNutritionValues() {
        FoodCatalog.foods.forEach { food ->
            assertTrue(food.name.isNotBlank())
            assertTrue(food.serving.isNotBlank())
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
