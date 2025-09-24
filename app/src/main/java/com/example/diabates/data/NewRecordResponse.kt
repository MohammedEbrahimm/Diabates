package com.example.diabates.data

data class NewRecordResponse(
    val data: UserRecord,
    val message: String,
    val status: Int
)