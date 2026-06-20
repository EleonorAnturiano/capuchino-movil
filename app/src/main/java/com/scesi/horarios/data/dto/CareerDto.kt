package com.scesi.horarios.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CareerDto(
    @SerialName("code") val code: Int,
    @SerialName("name") val name: String,
    @SerialName("url") val url: String,
    @SerialName("semester") val semester: String
)
