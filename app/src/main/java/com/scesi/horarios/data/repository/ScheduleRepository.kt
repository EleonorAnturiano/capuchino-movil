package com.scesi.horarios.data.repository

import com.scesi.horarios.core.database.dao.SelectedGroupDao
import com.scesi.horarios.core.database.entity.SelectedGroupEntity
import com.scesi.horarios.domain.Day
import com.scesi.horarios.domain.SelectedGroup
import com.scesi.horarios.domain.Slot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.Serializable

@Serializable
data class SlotJson(
    val day: String,
    val startMin: Int,
    val endMin: Int,
    val room: String,
    val teacher: String,
    val isClass: Boolean
)

class ScheduleRepository(
    private val selectedGroupDao: SelectedGroupDao
) {
    private val json = Json

    fun getSelectedGroups(): Flow<List<SelectedGroup>> {
        return selectedGroupDao.getAllSelectedGroups().map { entities ->
            entities.map { entity ->
                val slots = json.decodeFromString<List<SlotJson>>(entity.scheduleJson).map {
                    Slot(
                        day = Day.fromCode(it.day) ?: Day.LU,
                        startMin = it.startMin,
                        endMin = it.endMin,
                        room = it.room,
                        teacher = it.teacher,
                        isClass = it.isClass
                    )
                }
                SelectedGroup(
                    careerCode = entity.careerCode,
                    careerName = entity.careerName,
                    subjectCode = entity.subjectCode,
                    subjectName = entity.subjectName,
                    groupCode = entity.groupCode,
                    teacher = entity.teacher,
                    schedule = slots
                )
            }
        }
    }

    suspend fun addSelectedGroup(selectedGroup: SelectedGroup) {
        val slotsJson = selectedGroup.schedule.map {
            SlotJson(
                day = it.day.code,
                startMin = it.startMin,
                endMin = it.endMin,
                room = it.room,
                teacher = it.teacher,
                isClass = it.isClass
            )
        }

        val entity = SelectedGroupEntity(
            careerCode = selectedGroup.careerCode,
            careerName = selectedGroup.careerName,
            subjectCode = selectedGroup.subjectCode,
            subjectName = selectedGroup.subjectName,
            groupCode = selectedGroup.groupCode,
            teacher = selectedGroup.teacher,
            scheduleJson = json.encodeToString(slotsJson)
        )
        selectedGroupDao.insertGroup(entity)
    }

    suspend fun removeSelectedGroup(selectedGroup: SelectedGroup) {
        val entity = selectedGroupDao.getGroup(
            selectedGroup.careerCode,
            selectedGroup.subjectCode,
            selectedGroup.groupCode
        )
        entity?.let { selectedGroupDao.deleteGroup(it) }
    }

    suspend fun clearSchedule() {
        selectedGroupDao.deleteAll()
    }
}
