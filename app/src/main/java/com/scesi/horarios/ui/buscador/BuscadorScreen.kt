package com.scesi.horarios.ui.buscador

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.scesi.horarios.R

// Datos de prueba mientras no hay red
private data class CarreraMock(val code: Int, val name: String, val semester: String)

private val carrerasMock = listOf(
    CarreraMock(134111, "INFORMATICA - ING", "2026-01"),
    CarreraMock(134112, "SISTEMAS - ING", "2026-01"),
    CarreraMock(134113, "INDUSTRIAL - ING", "2026-01"),
    CarreraMock(134114, "CIVIL - ING", "2026-01"),
    CarreraMock(134115, "ELECTRICA - ING", "2026-01")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuscadorScreen(
    onCarreraClick: (Int, String) -> Unit
) {
    var query by remember { mutableStateOf("") }

    val carreras = if (query.isBlank()) {
        carrerasMock
    } else {
        carrerasMock.filter { it.name.contains(query, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.buscador)) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.buscar_carrera)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            if (carreras.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text(stringResource(R.string.sin_resultados))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(carreras) { carrera ->
                        CarreraCard(carrera) { onCarreraClick(carrera.code, carrera.name) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CarreraCard(carrera: CarreraMock, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = carrera.name, style = MaterialTheme.typography.titleMedium)
            AssistChip(
                onClick = {},
                label = { Text(carrera.semester) }
            )
        }
    }
}
