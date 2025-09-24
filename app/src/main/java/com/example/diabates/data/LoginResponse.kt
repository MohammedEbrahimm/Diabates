package com.example.diabates.data

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("user") val user: UserLogin,
    @SerializedName("token") val token: String,
    @SerializedName("expires_in") val expiresIn: Long
)