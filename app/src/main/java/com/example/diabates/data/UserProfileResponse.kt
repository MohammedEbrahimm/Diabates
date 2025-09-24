package com.example.diabates.data

data class UserProfileResponse(
    val id: Int,
    val name: String,
    val lastname: String,
    val email: String,
    val birthday: String,
    val phone: String,
    val first_time_Record: Int,
    val gender: String,
    val activity_level: String,
    val diabetes: Int,
    val smoking_history: String,
    val DiabetesType: String,
    val created_at: String,
    val updated_at: String,
    val admin: Int
)