package com.example.diabates.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_table")
data class BasicUserInformation(
    @PrimaryKey(autoGenerate = true) val id: Int? = null, // make it nullable with a default
    val patient_id: Int?,
    val name: String?,
    val phone: String?,
    val gmail: String?,
    val gender: String?,
    val age: Int?,
    val height: Double?,
    val weight: Double?,
    val lastname: String,
    val bmi: Double?,
    val activity_level: String?,
    val diabetes: Int?,
    val HbA1c_level: Int?,
    val CGM_or_manual:Int?,
    val smoking_history: String?,
    val first_time_Record: Int?,
    val modelTwoResult: Int?,
    val DiabetesType: String?,
    val token: String?
)
