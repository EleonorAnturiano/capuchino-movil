package com.scesi.horarios.ui.configuracion

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.scesi.horarios.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguracionScreen(
    viewModel: ConfiguracionViewModel,
    onNavigateBack: () -> Unit
) {
    val theme by viewModel.theme.collectAsState()
    var showThemeDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.configuracion)) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SettingItem(
                title = stringResource(R.string.tema),
                subtitle = when (theme) {
                    "light" -> "Claro"
                    "dark" -> "Oscuro"
                    else -> "Sistema"
                },
                onClick = { showThemeDialog = true }
            )
            Divider()
            SettingItem(
                title = stringResource(R.string.limpiar_cache),
                subtitle = "Eliminar datos almacenados localmente",
                onClick = { viewModel.clearCache() }
            )
            Divider()
            SettingItem(
                title = stringResource(R.string.refrescar_datos),
                subtitle = "Obtener datos actualizados del servidor",
                onClick = { viewModel.refreshData() }
            )
            Divider()
            SettingItem(
                title = stringResource(R.string.acerca_de),
                subtitle = "Versión 1.0.0\nFuente de datos: SCESI",
                onClick = { }
            )
        }

        if (showThemeDialog) {
            AlertDialog(
                onDismissRequest = { showThemeDialog = false },
                title = { Text("Seleccionar tema") },
                text = {
                    Column {
                        ThemeOption("Sistema", theme == "system") {
                            viewModel.setTheme("system")
                            showThemeDialog = false
                        }
                        ThemeOption("Claro", theme == "light") {
                            viewModel.setTheme("light")
                            showThemeDialog = false
                        }
                        ThemeOption("Oscuro", theme == "dark") {
                            viewModel.setTheme("dark")
                            showThemeDialog = false
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showThemeDialog = false }) {
                        Text("Cerrar")
                    }
                }
            )
        }
    }
}

@Composable
fun SettingItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ThemeOption(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label)
    }
}
