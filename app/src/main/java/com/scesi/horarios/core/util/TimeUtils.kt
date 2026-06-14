package com.scesi.horarios.core.util

object TimeUtils {
    fun parseTimeToMinutes(timeStr: String): Int {
        val cleaned = timeStr.trim()

        return when (cleaned.length) {
            3 -> {
                val hour = cleaned.substring(0, 1).toInt()
                val minute = cleaned.substring(1, 3).toInt()
                hour * 60 + minute
            }
            4 -> {
                val hour = cleaned.substring(0, 2).toInt()
                val minute = cleaned.substring(2, 4).toInt()
                hour * 60 + minute
            }
            else -> 0
        }
    }

    fun minutesToTimeString(minutes: Int): String {
        val hour = minutes / 60
        val minute = minutes % 60
        return String.format("%02d:%02d", hour, minute)
    }
}
