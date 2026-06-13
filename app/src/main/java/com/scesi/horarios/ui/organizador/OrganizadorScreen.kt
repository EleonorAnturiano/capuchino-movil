package com.scesi.horarios.ui.organizador

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.scesi.horarios.R

// Bloque de horario de prueba para maquetar la grilla
private data class BloqueMock(val dia: String, val hora: String, val materia: String, val aula: String)

private val bloquesMock = listOf(
    BloqueMock("LU", "07:00 - 09:15", "CALCULO I", "Aula 101"),
    BloqueMock("MA", "09:30 - 11:45", "FISICA BASICA", "Aula 203"),
    BloqueMock("MI", "07:00 - 09:15", "PROGRAMACION I", "Lab 4"),
    BloqueMock("VI", "11:00 - 13:15", "ALGEBRA", "Aula 102")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizadorScreen() {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.organizador)) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            bloquesMock.forEach { bloque ->
                BloqueHorario(bloque)
            }
        }
    }
}

@Composable
private fun BloqueHorario(bloque: BloqueMock) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = bloque.materia, style = MaterialTheme.typography.titleSmall)
            Text(text = "${bloque.dia}  ${bloque.hora}", style = MaterialTheme.typography.bodySmall)
        }
        Text(text = bloque.aula, style = MaterialTheme.typography.bodySmall)
    }
}
