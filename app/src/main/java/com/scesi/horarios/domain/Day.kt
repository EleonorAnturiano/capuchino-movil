package com.scesi.horarios.domain

enum class Day(val code: String, val displayName: String) {
    LU("LU", "Lunes"),
    MA("MA", "Martes"),
    MI("MI", "Miércoles"),
    JU("JU", "Jueves"),
    VI("VI", "Viernes"),
    SA("SA", "Sábado");

    companion object {
        fun fromCode(code: String): Day? {
            return entries.find { it.code.equals(code, ignoreCase = true) }
        }
    }
}
