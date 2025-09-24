package com.example.diabates.data

data class DayMealPlanResponse(
    val meals: Map<String, Meal>,
    val total_calories: Int
)

data class Meal(
    val ID: Int,
    val Meal_name: String,
    val recipe: String,
    val Time: String,
    val calories: Int
)