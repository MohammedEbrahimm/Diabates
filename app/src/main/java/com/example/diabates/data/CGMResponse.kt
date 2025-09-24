package com.example.diabates.data

data class CGMResponse(
    val data: CGMData
)

data class CGMData(
    val current_glucose: Double,
    val predicted_glucose: Double,
    val trend: String,
    val suggested_action: String,
    val plot_image: String // base64 image string
)
