package com.scesi.horarios.domain

data class Subject(
    val code: Int,
    val name: String,
    val groups: List<Group>
)
