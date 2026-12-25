package com.smartfood.app.data.model

import java.time.Instant

data class Meal(
    val id: String,
    val name: String,
    val foods: List<Food>,
    val loggedAt: Instant
)
