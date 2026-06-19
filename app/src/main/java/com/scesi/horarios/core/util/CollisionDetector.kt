package com.scesi.horarios.core.util

import com.scesi.horarios.domain.Slot

/**
 * Tipos de colisión que pueden ocurrir en un horario
 */
enum class CollisionType {
    /** Colisión de tiempo: dos clases al mismo tiempo (el estudiante no puede estar en ambas) */
    TIME_OVERLAP,
    /** Colisión de aula: dos grupos diferentes programados en la misma aula al mismo tiempo */
    CLASSROOM_CONFLICT,
    /** Ambos tipos de colisión */
    BOTH
}

data class CollisionInfo(
    val hasCollision: Boolean,
    val type: CollisionType? = null,
    val conflictingRooms: Set<String> = emptySet()
)

object CollisionDetector {
    // Verifica si dos slots se superponen en tiempo y día
    fun slotsOverlap(slot1: Slot, slot2: Slot): Boolean {
        if (slot1.day != slot2.day) return false
        return slot1.startMin < slot2.endMin && slot2.startMin < slot1.endMin
    }

    // Conflicto de aula: mismo lugar y horario
    fun hasClassroomConflict(slot1: Slot, slot2: Slot): Boolean {
        if (slot1.room.isBlank() || slot2.room.isBlank()) return false
        if (slot1.room != slot2.room) return false
        return slotsOverlap(slot1, slot2)
    }

    fun detectCollisionType(slot1: Slot, slot2: Slot): CollisionInfo {
        val timeOverlap = slotsOverlap(slot1, slot2)
        if (!timeOverlap) return CollisionInfo(false)

        val classroomConflict = hasClassroomConflict(slot1, slot2)

        return when {
            classroomConflict -> CollisionInfo(
                hasCollision = true,
                type = CollisionType.CLASSROOM_CONFLICT,
                conflictingRooms = setOf(slot1.room)
            )
            else -> CollisionInfo(
                hasCollision = true,
                type = CollisionType.TIME_OVERLAP
            )
        }
    }

    fun hasCollision(newSlots: List<Slot>, existingSlots: List<Slot>): Boolean {
        for (newSlot in newSlots) {
            for (existingSlot in existingSlots) {
                if (slotsOverlap(newSlot, existingSlot)) {
                    return true
                }
            }
        }
        return false
    }

    /**
     * Detecta colisiones y retorna mapa de índice -> CollisionInfo
     */
    fun detectAllCollisions(slots: List<Pair<Slot, String>>): Map<Int, CollisionInfo> {
        val collisions = mutableMapOf<Int, CollisionInfo>()

        for (i in slots.indices) {
            for (j in i + 1 until slots.size) {
                val (slot1, id1) = slots[i]
                val (slot2, id2) = slots[j]

                // No verificar colisiones del mismo grupo
                if (id1 == id2) continue

                val collision = detectCollisionType(slot1, slot2)
                if (collision.hasCollision) {
                    // Actualizar colisión para slot i
                    val existing1 = collisions[i]
                    collisions[i] = mergeCollisions(existing1, collision)

                    // Actualizar colisión para slot j
                    val existing2 = collisions[j]
                    collisions[j] = mergeCollisions(existing2, collision)
                }
            }
        }

        return collisions
    }

    /**
     * Combina información de colisiones múltiples
     */
    private fun mergeCollisions(existing: CollisionInfo?, new: CollisionInfo): CollisionInfo {
        if (existing == null) return new

        val combinedType = when {
            existing.type == CollisionType.BOTH || new.type == CollisionType.BOTH -> CollisionType.BOTH
            existing.type == CollisionType.CLASSROOM_CONFLICT && new.type == CollisionType.TIME_OVERLAP -> CollisionType.BOTH
            existing.type == CollisionType.TIME_OVERLAP && new.type == CollisionType.CLASSROOM_CONFLICT -> CollisionType.BOTH
            existing.type == CollisionType.CLASSROOM_CONFLICT || new.type == CollisionType.CLASSROOM_CONFLICT -> CollisionType.CLASSROOM_CONFLICT
            else -> CollisionType.TIME_OVERLAP
        }

        return CollisionInfo(
            hasCollision = true,
            type = combinedType,
            conflictingRooms = existing.conflictingRooms + new.conflictingRooms
        )
    }
}
