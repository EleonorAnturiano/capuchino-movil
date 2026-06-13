package com.scesi.horarios.ui.detallecarrera

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.scesi.horarios.R

// Estructura de prueba niveles -> materias -> grupos
private data class GrupoMock(val code: String, val teacher: String, val horario: String)
private data class MateriaMock(val name: String, val grupos: List<GrupoMock>)
private data class NivelMock(val code: String, val materias: List<MateriaMock>)

private val nivelesMock = listOf(
    NivelMock(
        "A",
        listOf(
            MateriaMock("CALCULO I", listOf(
                GrupoMock("01", "Perez Juan", "LU 07:00-09:15"),
                GrupoMock("02", "Gomez Ana", "MA 09:30-11:45")
            )),
            MateriaMock("PROGRAMACION I", listOf(
                GrupoMock("01", "Rojas Luis", "MI 07:00-09:15")
            ))
        )
    ),
    NivelMock(
        "B",
        listOf(
            MateriaMock("FISICA BASICA", listOf(
                GrupoMock("01", "Flores Mario", "JU 07:00-09:15")
            ))
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleCarreraScreen(
    careerCode: Int,
    careerName: String,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(careerName) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            nivelesMock.forEach { nivel ->
                item {
                    Text(
                        text = "Nivel ${nivel.code}",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                nivel.materias.forEach { materia ->
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(materia.name, style = MaterialTheme.typography.titleMedium)
                                materia.grupos.forEach { grupo ->
                                    GrupoItem(grupo)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GrupoItem(grupo: GrupoMock) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("Grupo ${grupo.code}", style = MaterialTheme.typography.bodyMedium)
            Text(grupo.teacher, style = MaterialTheme.typography.bodySmall)
            Text(grupo.horario, style = MaterialTheme.typography.bodySmall)
        }
        AssistChip(onClick = {}, label = { Text("Teórica") })
    }
}
