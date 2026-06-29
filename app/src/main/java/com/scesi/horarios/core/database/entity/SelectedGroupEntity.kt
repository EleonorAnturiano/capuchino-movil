package com.scesi.horarios.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "selected_groups")
data class SelectedGroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val careerCode: Int,
    val careerName: String,
    val subjectCode: Int,
    val subjectName: String,
    val groupCode: String,
    val teacher: String,
    val scheduleJson: String
)
