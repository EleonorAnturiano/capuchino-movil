package com.scesi.horarios.data.mapper

import com.scesi.horarios.core.util.TimeUtils
import com.scesi.horarios.data.dto.*
import com.scesi.horarios.domain.*

fun CareerDto.toDomain(): Career {
    return Career(
        code = code,
        name = name,
        pdfUrl = url,
        semester = semester
    )
}

fun CareerDetailDto.toDomain(): CareerDetail {
    return CareerDetail(
        code = code,
        name = name,
        pdfUrl = url,
        levels = levels.map { it.toDomain() }
    )
}

fun LevelDto.toDomain(): Level {
    return Level(
        code = code,
        subjects = subjects.map { it.toDomain() }
    )
}

fun SubjectDto.toDomain(): Subject {
    return Subject(
        code = code,
        name = name,
        groups = groups.map { it.toDomain() }
    )
}

fun GroupDto.toDomain(): Group {
    return Group(
        code = code,
        teacher = teacher,
        schedule = schedule.map { it.toDomain() }
    )
}

fun SlotDto.toDomain(): Slot {
    val dayEnum = Day.fromCode(day) ?: Day.LU

    return Slot(
        day = dayEnum,
        startMin = TimeUtils.parseTimeToMinutes(start),
        endMin = TimeUtils.parseTimeToMinutes(end),
        room = room,
        teacher = teacher,
        isClass = isClass
    )
}
