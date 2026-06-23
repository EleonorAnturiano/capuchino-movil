package com.scesi.horarios.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scesi.horarios.core.util.CollisionDetector
import com.scesi.horarios.core.util.CollisionInfo
import com.scesi.horarios.core.util.CollisionType
import com.scesi.horarios.core.util.TimeUtils
import com.scesi.horarios.domain.Day
import com.scesi.horarios.domain.SelectedGroup
import com.scesi.horarios.domain.Slot
import com.scesi.horarios.ui.theme.*
import kotlin.math.max
import kotlin.math.min

data class ScheduleSlot(
    val slot: Slot,
    val group: SelectedGroup,
    val color: Color,
    val collisionInfo: CollisionInfo
)

@Composable
fun WeeklyScheduleTable(
    selectedGroups: List<SelectedGroup>,
    modifier: Modifier = Modifier,
    onSlotClick: ((ScheduleSlot) -> Unit)? = null
) {
    val scheduleSlots = remember(selectedGroups) {
        createScheduleSlots(selectedGroups)
    }

    // Mostrar solo días con clases
    val activeDays = remember(scheduleSlots) {
        if (scheduleSlots.isEmpty()) {
            Day.entries.toTypedArray() // Si no hay materias, mostrar todos
        } else {
            val daysWithClasses = scheduleSlots.map { it.slot.day }.toSet()
            Day.entries.filter { it in daysWithClasses }.toTypedArray()
        }
    }

    // Calcular rango de horas basado en las clases
    val (minHour, maxHour) = remember(scheduleSlots) {
        if (scheduleSlots.isEmpty()) {
            6 to 22
        } else {
            val earliestMin = scheduleSlots.minOf { it.slot.startMin }
            val latestMin = scheduleSlots.maxOf { it.slot.endMin }

            // Margen de 1 hora arriba y abajo
            val startHour = ((earliestMin / 60) - 1).coerceAtLeast(6)
            val endHour = ((latestMin + 59) / 60 + 1).coerceAtMost(22)

            startHour to endHour
        }
    }

    // Estados de scroll compartidos
    val horizontalScrollState = rememberScrollState()
    val verticalScrollState = rememberScrollState()

    val density = LocalDensity.current

    // Calcular dimensiones de la tabla
    val minutesPerPixel = 1.5f
    val totalMinutes = (maxHour - minHour) * 60
    val tableHeight = with(density) { (totalMinutes / minutesPerPixel).dp.toPx() }
    val tableWidth = with(density) { (60.dp + (activeDays.size * 100).dp).toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val containerWidth = maxWidth
        val containerHeight = maxHeight - 60.dp // Restar altura del header y botones de zoom

        // Calcular zoom mínimo dinámico basado SOLO en el ancho
        // El alto siempre será scrolleable, evitando que el zoom se haga muy pequeño
        val calculatedMinZoom = with(density) {
            val widthZoom = containerWidth.toPx() / tableWidth
            // Solo usar el ancho para calcular zoom mínimo
            widthZoom.coerceAtLeast(0.3f)
        }

        // Control de zoom
        var zoom by remember { mutableStateOf(1f) }
        val zoomMin by remember(calculatedMinZoom) { mutableStateOf(calculatedMinZoom) }
        val zoomMax = 1.5f
        val zoomStep = 0.1f

        // Funciones de zoom
        val zoomIn = { zoom = (zoom + zoomStep).coerceAtMost(zoomMax) }
        val zoomOut = { zoom = (zoom - zoomStep).coerceAtLeast(zoomMin) }
        val zoomReset = { zoom = 1f.coerceAtLeast(zoomMin) }

        // Ajustar zoom si está fuera del rango permitido
        LaunchedEffect(zoomMin) {
            if (zoom < zoomMin) {
                zoom = zoomMin
            }
        }

        // Contenedor con scroll limitado y gestos
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    // Gestos de zoom
                    detectTransformGestures { _, _, zoomChange, _ ->
                        zoom = (zoom * zoomChange).coerceIn(zoomMin, zoomMax)
                    }
                }
        ) {
            Box(
                modifier = Modifier
                    .horizontalScroll(horizontalScrollState)
                    .verticalScroll(verticalScrollState)
            ) {
                // Contenido de la tabla con zoom aplicado a los tamaños
                Column(
                    modifier = Modifier
                        .size(
                            width = with(density) { (tableWidth * zoom).toDp() },
                            height = with(density) { (tableHeight * zoom).toDp() }
                        )
                ) {
                    // Header fijo horizontalmente scrolleable
                    Row {
                        // Espacio para la columna de horas
                        Box(
                            modifier = Modifier
                                .width(60.dp * zoom)
                                .background(TimeHeaderBg)
                        )

                        // Header de días (solo días activos)
                        Row {
                            activeDays.forEach { day ->
                                Box(
                                    modifier = Modifier.width(100.dp * zoom),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        color = DayHeaderBg,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(vertical = 12.dp * zoom)
                                        ) {
                                            Text(
                                                text = day.displayName.take(3),
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontSize = 14.sp * zoom
                                                ),
                                                fontWeight = FontWeight.Bold,
                                                color = Blue40
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Divider(thickness = 2.dp * zoom, color = GridLine)

                    // Grilla con tamaño escalado
                    Row {
                        ScheduleGrid(
                            days = activeDays,
                            minHour = minHour,
                            maxHour = maxHour,
                            scheduleSlots = scheduleSlots,
                            zoom = zoom,
                            onSlotClick = onSlotClick
                        )
                    }
                }
            }
        }

        // Controles de zoom
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botón de zoom out (-)
                Button(
                    onClick = zoomOut,
                    modifier = Modifier.size(36.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text(
                        text = "−",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Indicador de porcentaje
                Text(
                    text = "${(zoom * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .clickable { zoomReset() }
                        .padding(horizontal = 8.dp)
                )

                // Botón de zoom in (+)
                Button(
                    onClick = zoomIn,
                    modifier = Modifier.size(36.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text(
                        text = "+",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}


@Composable
private fun ScheduleGrid(
    days: Array<Day>,
    minHour: Int,
    maxHour: Int,
    scheduleSlots: List<ScheduleSlot>,
    zoom: Float,
    onSlotClick: ((ScheduleSlot) -> Unit)?
) {
    val minutesPerPixel = 1.5f // 1.5 minutos por dp
    val cellWidth = 100.dp * zoom
    val timeColumnWidth = 60.dp * zoom

    // Recolectar todos los tiempos únicos de inicio y fin de las materias
    val exactTimes = remember(scheduleSlots) {
        scheduleSlots.flatMap { listOf(it.slot.startMin, it.slot.endMin) }
            .distinct()
            .sorted()
    }

    // Calcular altura total basada en el rango de minutos
    val totalMinutes = (maxHour - minHour) * 60
    val totalHeight = (totalMinutes / minutesPerPixel).dp * zoom

    Row(modifier = Modifier.fillMaxWidth()) {
        // Columna de timeline con marcas de tiempo exactas
        TimelineColumn(
            minHour = minHour,
            maxHour = maxHour,
            exactTimes = exactTimes,
            totalHeight = totalHeight,
            minutesPerPixel = minutesPerPixel,
            zoom = zoom,
            modifier = Modifier.width(timeColumnWidth)
        )

        // Columnas de días con posicionamiento absoluto
        Row {
            days.forEach { day ->
                DayColumnAbsolute(
                    day = day,
                    minHour = minHour,
                    scheduleSlots = scheduleSlots,
                    totalHeight = totalHeight,
                    minutesPerPixel = minutesPerPixel,
                    zoom = zoom,
                    onSlotClick = onSlotClick,
                    modifier = Modifier.width(cellWidth)
                )
            }
        }
    }
}

@Composable
private fun TimelineColumn(
    minHour: Int,
    maxHour: Int,
    exactTimes: List<Int>,
    totalHeight: Dp,
    minutesPerPixel: Float,
    zoom: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(totalHeight)
            .background(TimeHeaderBg)
            .padding(horizontal = 4.dp * zoom)
    ) {
        exactTimes.forEach { timeMin ->
            val hours = timeMin / 60
            val minutes = timeMin % 60

            // Calcular offset desde minHour (escalado con zoom)
            val offsetMinutes = timeMin - (minHour * 60)
            val offsetDp = (offsetMinutes / minutesPerPixel).dp * zoom

            Text(
                text = String.format("%02d:%02d", hours, minutes),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp * zoom
                ),
                color = Blue40,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .offset(y = offsetDp)
                    .padding(vertical = 1.dp * zoom)
            )
        }
    }
}

@Composable
private fun TimeCell(
    hour: Int,
    exactTimes: List<Int>,
    modifier: Modifier = Modifier
) {
    // Filtrar los tiempos exactos que caen en esta hora
    val timesInThisHour = exactTimes.filter { timeMin ->
        timeMin / 60 == hour
    }.sorted()

    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(TimeHeaderBg)
            .padding(horizontal = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            if (timesInThisHour.isNotEmpty()) {
                // Mostrar tiempos exactos de las materias en esta hora
                timesInThisHour.forEach { timeMin ->
                    val hours = timeMin / 60
                    val minutes = timeMin % 60
                    Text(
                        text = String.format("%02d:%02d", hours, minutes),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp
                        ),
                        color = Blue40,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 1.dp)
                    )
                }
            } else {
                // Mostrar solo la hora si no hay materias
                Text(
                    text = String.format("%02d:00", hour),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp
                    ),
                    color = BlueGrey60,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun DayColumnAbsolute(
    day: Day,
    minHour: Int,
    scheduleSlots: List<ScheduleSlot>,
    totalHeight: Dp,
    minutesPerPixel: Float,
    zoom: Float,
    onSlotClick: ((ScheduleSlot) -> Unit)?,
    modifier: Modifier = Modifier
) {
    // Filtrar slots para este día
    val slotsForDay = scheduleSlots.filter { it.slot.day == day }

    Box(
        modifier = modifier
            .height(totalHeight)
            .background(GridBackground)
            .padding(horizontal = 2.dp * zoom)
    ) {
        // Dibujar líneas de grilla punteadas horizontales
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxHour = minHour + (totalHeight.toPx() / zoom * minutesPerPixel / 60).toInt()

            // Líneas horizontales cada hora (punteadas)
            for (hour in minHour..maxHour) {
                val offsetMinutes = (hour * 60) - (minHour * 60)
                val yPos = (offsetMinutes / minutesPerPixel) * zoom

                drawLine(
                    color = androidx.compose.ui.graphics.Color.LightGray,
                    start = Offset(0f, yPos),
                    end = Offset(size.width, yPos),
                    strokeWidth = 2f * zoom,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f * zoom, 10f * zoom), 0f)
                )
            }

            // Borde vertical derecho (punteado)
            drawLine(
                color = androidx.compose.ui.graphics.Color.Gray,
                start = Offset(size.width, 0f),
                end = Offset(size.width, size.height),
                strokeWidth = 1.5f * zoom,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f * zoom, 8f * zoom), 0f)
            )
        }

        // Agrupar slots que se solapan
        val overlappingGroups = findOverlappingGroups(slotsForDay)

        overlappingGroups.forEach { group ->
            if (group.size > 1) {
                // Múltiples slots solapados - renderizar como bloque de choque
                RenderCollisionBlockAbsolute(
                    slots = group,
                    minHour = minHour,
                    minutesPerPixel = minutesPerPixel,
                    zoom = zoom,
                    onClick = onSlotClick
                )
            } else {
                // Slot individual sin choque
                val scheduleSlot = group.first()
                val slot = scheduleSlot.slot

                // Calcular posición y altura absolutas (escaladas con zoom)
                val offsetMinutes = slot.startMin - (minHour * 60)
                val offsetDp = (offsetMinutes / minutesPerPixel).dp * zoom
                val durationMinutes = slot.endMin - slot.startMin
                val heightDp = ((durationMinutes / minutesPerPixel) - 2).dp * zoom // -2dp para espacio entre bloques

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = offsetDp + (1.dp * zoom)) // +1dp para centrar en el espacio
                        .height(heightDp)
                        .padding(horizontal = 2.dp * zoom)
                ) {
                    SlotBlock(
                        scheduleSlot = scheduleSlot,
                        zoom = zoom,
                        onClick = onSlotClick
                    )
                }
            }
        }
    }
}

@Composable
private fun RenderCollisionBlockAbsolute(
    slots: List<ScheduleSlot>,
    minHour: Int,
    minutesPerPixel: Float,
    zoom: Float,
    onClick: ((ScheduleSlot) -> Unit)?
) {
    // Calcular el rango completo del bloque de choque
    val minStart = slots.minOf { it.slot.startMin }
    val maxEnd = slots.maxOf { it.slot.endMin }

    val offsetMinutes = minStart - (minHour * 60)
    val offsetDp = (offsetMinutes / minutesPerPixel).dp * zoom
    val durationMinutes = maxEnd - minStart
    val heightDp = ((durationMinutes / minutesPerPixel) - 2).dp * zoom // -2dp para espacio entre bloques

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = offsetDp + (1.dp * zoom)) // +1dp para centrar en el espacio
            .height(heightDp)
            .padding(horizontal = 2.dp * zoom)
    ) {
        CollisionBlock(
            slots = slots,
            zoom = zoom,
            onClick = onClick
        )
    }
}

@Composable
private fun DayCell(
    day: Day,
    hour: Int,
    minHour: Int,
    scheduleSlots: List<ScheduleSlot>,
    cellHeight: Float,
    cellWidth: Float,
    zoom: Float,
    onSlotClick: ((ScheduleSlot) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val slotsInCell = scheduleSlots.filter { scheduleSlot ->
        val slot = scheduleSlot.slot
        slot.day == day &&
                slot.startMin / 60 <= hour &&
                slot.endMin / 60 > hour
    }

    Box(
        modifier = modifier
            .background(GridBackground)
    ) {
        val overlappingGroups = findOverlappingGroups(slotsInCell)

        overlappingGroups.forEach { group ->
            if (group.size > 1) {
                // Múltiples slots solapados - renderizar como bloque de choque
                RenderCollisionBlock(
                    slots = group,
                    hour = hour,
                    cellHeight = cellHeight,
                    zoom = zoom,
                    onClick = onSlotClick
                )
            } else {
                // Slot individual sin choque
                val scheduleSlot = group.first()
                val slot = scheduleSlot.slot
                val startMinuteOfHour = slot.startMin % 60
                val durationMinutes = slot.endMin - slot.startMin
                val topOffset = if (slot.startMin / 60 == hour) {
                    (startMinuteOfHour / 60f) * cellHeight
                } else {
                    0f
                }

                val slotHeight = min((durationMinutes / 60f) * cellHeight, cellHeight - topOffset)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = topOffset.dp)
                        .height(slotHeight.dp)
                        .padding(2.dp)
                ) {
                    SlotBlock(
                        scheduleSlot = scheduleSlot,
                        zoom = zoom,
                        onClick = onSlotClick
                    )
                }
            }
        }
    }
}

// Agrupa slots que se solapan en el horario
private fun findOverlappingGroups(slots: List<ScheduleSlot>): List<List<ScheduleSlot>> {
    if (slots.isEmpty()) return emptyList()

    val groups = mutableListOf<MutableList<ScheduleSlot>>()
    val processed = mutableSetOf<ScheduleSlot>()

    for (slot in slots) {
        if (slot in processed) continue

        val group = mutableListOf(slot)
        processed.add(slot)

        // Encontrar todos los slots que se solapan con este
        for (other in slots) {
            if (other in processed) continue

            // Verificar si se solapan
            if (CollisionDetector.slotsOverlap(slot.slot, other.slot)) {
                group.add(other)
                processed.add(other)
            }
        }

        groups.add(group)
    }

    return groups
}

@Composable
private fun RenderCollisionBlock(
    slots: List<ScheduleSlot>,
    hour: Int,
    cellHeight: Float,
    zoom: Float,
    onClick: ((ScheduleSlot) -> Unit)?
) {
    // Calcular el rango completo del bloque de choque
    val minStart = slots.minOf { it.slot.startMin }
    val maxEnd = slots.maxOf { it.slot.endMin }

    val startMinuteOfHour = minStart % 60
    val durationMinutes = maxEnd - minStart

    val topOffset = if (minStart / 60 == hour) {
        (startMinuteOfHour / 60f) * cellHeight
    } else {
        0f
    }

    val blockHeight = min((durationMinutes / 60f) * cellHeight, cellHeight - topOffset)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = topOffset.dp)
            .height(blockHeight.dp)
            .padding(2.dp)
    ) {
        CollisionBlock(
            slots = slots,
            zoom = zoom,
            onClick = onClick
        )
    }
}

// Muestra materias en conflicto
@Composable
private fun CollisionBlock(
    slots: List<ScheduleSlot>,
    zoom: Float,
    onClick: ((ScheduleSlot) -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(6.dp * zoom),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFEF5350) // Fondo rojo sólido
        ),
        border = androidx.compose.foundation.BorderStroke(2.dp * zoom, Color(0xFFB71C1C)), // Borde rojo oscuro
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp * zoom)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp * zoom),
            verticalArrangement = Arrangement.spacedBy(2.dp * zoom)
        ) {
            // Header compacto
            Text(
                text = "⚠ CHOQUE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp * zoom,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 1.dp * zoom),
                textAlign = TextAlign.Center
            )

            // Scroll vertical para materias si son muchas
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(3.dp * zoom)
            ) {
                // Materias en tarjetas - SIEMPRE visibles
                slots.forEach { scheduleSlot ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp * zoom)
                            .clickable { onClick?.invoke(scheduleSlot) },
                        shape = RoundedCornerShape(3.dp * zoom),
                        colors = CardDefaults.cardColors(
                            containerColor = scheduleSlot.color
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp * zoom)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp * zoom, vertical = 4.dp * zoom),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Nombre de materia - SIN límite de líneas
                            Text(
                                text = scheduleSlot.group.subjectName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp * zoom,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 13.sp * zoom
                                ),
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(3.dp * zoom))

                            // Info de grupo y aula - SIEMPRE visible
                            Text(
                                text = "G${scheduleSlot.group.groupCode} • ${scheduleSlot.slot.room}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp * zoom,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotBlock(
    scheduleSlot: ScheduleSlot,
    zoom: Float,
    onClick: ((ScheduleSlot) -> Unit)?
) {
    val slot = scheduleSlot.slot
    val group = scheduleSlot.group

    // Slot sin choque - mostrar con su color normal
    Card(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (onClick != null) Modifier.clickable { onClick(scheduleSlot) }
                else Modifier
            ),
        shape = RoundedCornerShape(6.dp * zoom),
        colors = CardDefaults.cardColors(
            containerColor = scheduleSlot.color.copy(alpha = 0.85f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp * zoom)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp * zoom),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = group.subjectName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp * zoom,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 12.sp * zoom
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // SIEMPRE mostrar el aula - sin ellipsis
            Text(
                text = "G${group.groupCode} • ${slot.room}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.sp * zoom,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

private fun createScheduleSlots(selectedGroups: List<SelectedGroup>): List<ScheduleSlot> {
    val allSlots = selectedGroups.flatMap { group ->
        group.schedule.map { slot -> slot to group }
    }

    val groupColors = mutableMapOf<String, Color>()
    var colorIndex = 0

    // Preparar slots con IDs únicos para detección de colisiones
    val slotsWithIds = allSlots.map { (slot, group) ->
        val groupId = "${group.subjectCode}_${group.groupCode}"
        slot to groupId
    }

    // Detectar todas las colisiones con tipo
    val collisions = CollisionDetector.detectAllCollisions(slotsWithIds)

    return allSlots.mapIndexed { index, (slot, group) ->
        val key = "${group.subjectCode}_${group.groupCode}"
        val color = groupColors.getOrPut(key) {
            subjectColors[colorIndex % subjectColors.size].also {
                colorIndex++
            }
        }

        val collisionInfo = collisions[index] ?: CollisionInfo(hasCollision = false)

        ScheduleSlot(slot, group, color, collisionInfo)
    }
}
