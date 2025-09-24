package com.example.diabates.data

import com.google.gson.annotations.SerializedName

data class ManualMealInput(
    @SerializedName("User_id")
    val userId: Int,
    val pre_glucose: Float,
    val carbs_grams: Float,
    val insulin_units: Float,
    val activity_minutes_prev_hour: Int,
    val sleep_hours_prev_night: Float
)

data class ManualRiskResponse(
    @SerializedName("predicted_glucose")
    val predictedGlucose: Float,
    @SerializedName("risk_class")
    val risk: String
)