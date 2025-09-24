package com.example.diabates.data

data class NewRecordRequest(
    val User_id: Int,
    val bmi: Double,
    val HbA1c_level: Int,
    val blood_glucose_level: Int,
    val hypertension: Int,
    val heart_disease: Int
)