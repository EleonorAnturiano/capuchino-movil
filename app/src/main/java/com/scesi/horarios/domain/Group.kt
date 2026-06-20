package com.scesi.horarios.domain

data class Group(
    val code: String,
    val teacher: String,
    val schedule: List<Slot>
)
