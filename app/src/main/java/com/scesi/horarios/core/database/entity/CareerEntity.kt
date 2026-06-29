package com.scesi.horarios.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "careers")
data class CareerEntity(
    @PrimaryKey val code: Int,
    val name: String,
    val pdfUrl: String,
    val semester: String,
    val lastUpdated: Long = System.currentTimeMillis()
)
