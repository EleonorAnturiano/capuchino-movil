package com.scesi.horarios.domain

data class SelectedGroup(
    val careerCode: Int,
    val careerName: String,
    val subjectCode: Int,
    val subjectName: String,
    val groupCode: String,
    val teacher: String,
    val schedule: List<Slot>
)
