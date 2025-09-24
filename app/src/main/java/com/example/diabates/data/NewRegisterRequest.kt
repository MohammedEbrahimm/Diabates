package com.example.diabates.data

data class NewRegisterRequest(
    val name: String,
    val lastname: String,
    val email: String,
    val password: String,
    val birthday: String,
    val phone: String,
    val gender: String
)
