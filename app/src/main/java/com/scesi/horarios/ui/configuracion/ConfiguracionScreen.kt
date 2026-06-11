package com.scesi.horarios.ui.configuracion

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.scesi.horarios.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguracionScreen(
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.configuracion)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.tema)) },
                supportingContent = { Text("Sistema") }
            )
            Divider()
            ListItem(headlineContent = { Text(stringResource(R.string.limpiar_cache)) })
            Divider()
            ListItem(headlineContent = { Text(stringResource(R.string.refrescar_datos)) })
            Divider()
            ListItem(
                headlineContent = { Text(stringResource(R.string.acerca_de)) },
                supportingContent = { Text("App de Horarios SCESI") }
            )
        }
    }
}
