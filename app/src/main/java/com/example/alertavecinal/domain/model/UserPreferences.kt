package com.example.alertavecinal.domain.model

data class UserPreferences(
    val radiusKm: Double = 5.0,
    val visibleCategories: Set<Category> = Category.values().toSet(),
    val darkTheme: Boolean = false
)