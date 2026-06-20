package com.scesi.horarios.domain

data class Slot(
    val day: Day,
    val startMin: Int,
    val endMin: Int,
    val room: String,
    val teacher: String,
    val isClass: Boolean
)
