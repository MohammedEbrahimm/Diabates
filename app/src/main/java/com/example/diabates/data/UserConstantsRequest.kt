package com.example.diabates.data

data class UserConstantsRequest(
    val id: Int, // same as user ID
    val activity_level: Int,
    val diabetes: Int,
    val smoking_history: String
)
