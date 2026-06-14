package com.scesi.horarios.domain

data class CareerDetail(
    val code: Int,
    val name: String,
    val pdfUrl: String,
    val levels: List<Level>
)
