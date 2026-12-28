package com.smartfood.app.screens.library

/**
 * Bundled starter catalogue used by the Food Library.
 *
 * Values are approximate estimates for the serving shown. They are intended
 * for general food logging, not clinical or medical nutrition decisions.
 * Keep this data independent from Compose so it can later be replaced by a
 * versioned local database without changing the screen.
 */
internal object FoodCatalog {
    val foods: List<LibraryFood> = listOf(
        LibraryFood("🥣", "Rolled oats", "Grains", "40 g · dry", 150, 5, 27, 3),
        LibraryFood("🍚", "Cooked white rice", "Grains", "1 cup · 158 g", 205, 4, 45, 0),
        LibraryFood("🌾", "Brown rice", "Grains", "1 cup · cooked", 216, 5, 45, 2),
        LibraryFood("🫓", "Whole wheat roti", "Grains", "1 medium · 40 g", 120, 3, 22, 3),
        LibraryFood("🥞", "Poha", "Grains", "1 bowl · prepared", 250, 5, 35, 7),
        LibraryFood("🍲", "Cooked quinoa", "Grains", "1 cup · 185 g", 222, 8, 39, 4),
        LibraryFood("🍞", "Whole wheat bread", "Grains", "2 slices · 60 g", 150, 7, 26, 2),
        LibraryFood("🥔", "Boiled potato", "Vegetables", "1 medium · 150 g", 130, 3, 30, 0),
        LibraryFood("🥦", "Broccoli", "Vegetables", "100 g", 34, 3, 7, 0),
        LibraryFood("🥕", "Carrot", "Vegetables", "100 g", 41, 1, 10, 0),
        LibraryFood("🍅", "Tomato", "Vegetables", "1 medium · 123 g", 22, 1, 5, 0),
        LibraryFood("🥬", "Spinach", "Vegetables", "100 g", 23, 3, 4, 0),
        LibraryFood("🥒", "Cucumber", "Vegetables", "100 g", 15, 1, 4, 0),
        LibraryFood("🍌", "Banana", "Fruits", "1 medium · 118 g", 105, 1, 27, 0),
        LibraryFood("🍎", "Apple", "Fruits", "1 medium · 180 g", 95, 0, 25, 0),
        LibraryFood("🍊", "Orange", "Fruits", "1 medium · 130 g", 62, 1, 15, 0),
        LibraryFood("🥭", "Mango", "Fruits", "100 g", 60, 1, 15, 0),
        LibraryFood("🍇", "Grapes", "Fruits", "100 g", 69, 1, 18, 0),
        LibraryFood("🥛", "Cow milk", "Dairy", "250 ml", 122, 8, 12, 5),
        LibraryFood("🧀", "Paneer", "Dairy", "100 g", 265, 18, 4, 20),
        LibraryFood("🥣", "Plain curd", "Dairy", "100 g", 61, 4, 5, 3),
        LibraryFood("🧈", "Greek yogurt", "Dairy", "100 g", 97, 9, 4, 5),
        LibraryFood("🍳", "Boiled egg", "Protein", "1 large · 50 g", 78, 6, 1, 5),
        LibraryFood("🫘", "Cooked chickpeas", "Protein", "100 g", 164, 9, 27, 3),
        LibraryFood("🍛", "Cooked moong dal", "Protein", "1 bowl · 150 g", 165, 11, 26, 2),
        LibraryFood("🫘", "Cooked rajma", "Protein", "100 g", 127, 9, 23, 1),
        LibraryFood("🌱", "Firm tofu", "Protein", "100 g", 144, 17, 3, 9),
        LibraryFood("🐟", "Salmon", "Seafood", "100 g · cooked", 206, 22, 0, 12),
        LibraryFood("🍤", "Prawns", "Seafood", "100 g · cooked", 99, 24, 0, 0),
        LibraryFood("🥜", "Almonds", "Nuts", "10 pieces · 12 g", 70, 3, 3, 6),
        LibraryFood("🥜", "Peanuts", "Nuts", "30 g", 170, 7, 5, 14),
        LibraryFood("🌰", "Walnuts", "Nuts", "30 g", 196, 5, 4, 20),
        LibraryFood("☕", "Black coffee", "Beverages", "1 cup · 240 ml", 2, 0, 0, 0),
        LibraryFood("🍵", "Green tea", "Beverages", "1 cup · 240 ml", 2, 0, 0, 0),
        LibraryFood("🥥", "Coconut water", "Beverages", "1 glass · 240 ml", 46, 2, 9, 0),
        LibraryFood("🍯", "Honey", "Other", "1 tbsp · 21 g", 64, 0, 17, 0)
    )
}
