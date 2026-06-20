package com.scesi.horarios.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SlotDto(
    @SerialName("day") val day: String,
    @SerialName("start") val start: String,
    @SerialName("end") val end: String,
    @SerialName("duration") val duration: Int? = null,
    @SerialName("room") val room: String,
    @SerialName("teacher") val teacher: String,
    @SerialName("isClass") val isClass: Boolean
)

@Serializable
data class GroupDto(
    @SerialName("code") val code: String,
    @SerialName("teacher") val teacher: String,
    @SerialName("schedule") val schedule: List<SlotDto>
)

@Serializable
data class SubjectDto(
    @SerialName("code") val code: Int,
    @SerialName("name") val name: String,
    @SerialName("groups") val groups: List<GroupDto>
)

@Serializable
data class LevelDto(
    @SerialName("code") val code: String,
    @SerialName("subjects") val subjects: List<SubjectDto>
)

@Serializable
data class CareerDetailDto(
    @SerialName("code") val code: Int,
    @SerialName("name") val name: String,
    @SerialName("url") val url: String,
    @SerialName("levels") val levels: List<LevelDto>
)
