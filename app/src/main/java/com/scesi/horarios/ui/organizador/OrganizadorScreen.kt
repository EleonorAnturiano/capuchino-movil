package com.scesi.horarios.ui.organizador

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.scesi.horarios.R
import com.scesi.horarios.core.util.CollisionDetector
import com.scesi.horarios.core.util.TimeUtils
import com.scesi.horarios.domain.Day
import com.scesi.horarios.domain.SelectedGroup
import com.scesi.horarios.domain.Slot
import com.scesi.horarios.ui.components.EmptyState
import com.scesi.horarios.ui.components.WeeklyScheduleTable
import com.scesi.horarios.ui.theme.AuxColor
import com.scesi.horarios.ui.theme.ClassColor
import com.scesi.horarios.ui.theme.CollisionColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizadorScreen(
    viewModel: OrganizadorViewModel
) {
    val selectedGroups by viewModel.selectedGroups.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var viewMode by remember { mutableStateOf(ViewMode.TABLE) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.organizador)) },
                actions = {
                    if (selectedGroups.isNotEmpty()) {
                        IconButton(onClick = {
                            viewMode = if (viewMode == ViewMode.TABLE) ViewMode.LIST else ViewMode.TABLE
                        }) {
                            Icon(
                                imageVector = if (viewMode == ViewMode.TABLE) Icons.Default.List else Icons.Default.DateRange,
                                contentDescription = "Cambiar vista"
                            )
                        }
                        TextButton(onClick = { showDialog = true }) {
                            Text(stringResource(R.string.vaciar_horario))
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (selectedGroups.isEmpty()) {
            EmptyState(
                message = "No hay grupos seleccionados",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        } else {
            AnimatedVisibility(
                visible = viewMode == ViewMode.TABLE,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                WeeklyScheduleTable(
                    selectedGroups = selectedGroups,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }

            AnimatedVisibility(
                visible = viewMode == ViewMode.LIST,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    WeeklyScheduleGrid(
                        selectedGroups = selectedGroups,
                        onRemoveGroup = { viewModel.removeGroup(it) }
                    )
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Vaciar horario") },
                text = { Text("¿Estás seguro de que deseas vaciar todo el horario?") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.clearSchedule()
                        showDialog = false
                    }) {
                        Text("Sí")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("No")
                    }
                }
            )
        }
    }
}

enum class ViewMode {
    TABLE, LIST
}

@Composable
fun WeeklyScheduleGrid(
    selectedGroups: List<SelectedGroup>,
    onRemoveGroup: (SelectedGroup) -> Unit
) {
    val allSlots = selectedGroups.flatMap { group ->
        group.schedule.map { slot ->
            SlotWithGroup(slot, group)
        }
    }

    val days = Day.entries.toTypedArray()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp)
    ) {
        days.forEach { day ->
            DaySchedule(
                day = day,
                slotsWithGroups = allSlots.filter { it.slot.day == day },
                allSlots = allSlots.map { it.slot }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

data class SlotWithGroup(val slot: Slot, val group: SelectedGroup)

@Composable
fun DaySchedule(
    day: Day,
    slotsWithGroups: List<SlotWithGroup>,
    allSlots: List<Slot>
) {
    if (slotsWithGroups.isEmpty()) return

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = day.displayName,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            slotsWithGroups.forEach { slotWithGroup ->
                val hasCollision = allSlots.count { otherSlot ->
                    otherSlot != slotWithGroup.slot &&
                            CollisionDetector.slotsOverlap(slotWithGroup.slot, otherSlot)
                } > 0

                SlotBlock(
                    slotWithGroup = slotWithGroup,
                    hasCollision = hasCollision
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
fun SlotBlock(
    slotWithGroup: SlotWithGroup,
    hasCollision: Boolean
) {
    val slot = slotWithGroup.slot
    val group = slotWithGroup.group

    val backgroundColor = when {
        hasCollision -> CollisionColor
        slot.isClass -> ClassColor
        else -> AuxColor
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (hasCollision) 2.dp else 0.dp,
                color = if (hasCollision) Color.Red else Color.Transparent,
                shape = MaterialTheme.shapes.medium
            ),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor.copy(alpha = 0.2f)
        )
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = group.subjectName,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "Grupo ${group.groupCode} - ${group.teacher}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "${TimeUtils.minutesToTimeString(slot.startMin)} - ${
                    TimeUtils.minutesToTimeString(slot.endMin)
                } | ${slot.room}",
                style = MaterialTheme.typography.bodySmall
            )
            if (hasCollision) {
                Text(
                    text = stringResource(R.string.colision_detectada),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Red
                )
            }
            Text(
                text = if (slot.isClass) stringResource(R.string.teorica) else stringResource(R.string.auxiliatura),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
