package com.example.diabates.data

data class TypeRequest(
    val User_id: Int,
    val insulin: Int,
    val glucose: Int,
    val hba1c: Int,
    val bmi: Double?,
    val homa_ir: Int,
    val family_history: Boolean,
    val pregnant: Boolean,
    val c_peptide: Int,
    val gad_antibodies: Boolean

)