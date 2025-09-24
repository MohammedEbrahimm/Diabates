package com.example.diabates.data

data class NewRegisterResponse(
    val message: String,
    val token: String,
    val user: UserRegister
)