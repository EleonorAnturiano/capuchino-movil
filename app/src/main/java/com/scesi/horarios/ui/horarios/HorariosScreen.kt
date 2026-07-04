package com.scesi.horarios.ui.horarios

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scesi.horarios.R
import com.scesi.horarios.domain.Career
import com.scesi.horarios.domain.Group
import com.scesi.horarios.domain.Level
import com.scesi.horarios.domain.SelectedGroup
import com.scesi.horarios.domain.Slot
import com.scesi.horarios.domain.Subject
import com.scesi.horarios.ui.components.ColorDot
import com.scesi.horarios.ui.components.EmptyState
import com.scesi.horarios.ui.components.InfoChip
import com.scesi.horarios.ui.components.LoadingState
import com.scesi.horarios.ui.components.ModernCard
import com.scesi.horarios.ui.components.WeeklyScheduleTable
import com.scesi.horarios.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HorariosScreen(
    viewModel: HorariosViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedGroups by viewModel.selectedGroups.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    var isPanelExpanded by rememberSaveable { mutableStateOf(true) }
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Horarios FCYT")
                        if (selectedGroups.isNotEmpty()) {
                            Text(
                                text = "${selectedGroups.size} ${if (selectedGroups.size == 1) "grupo seleccionado" else "grupos seleccionados"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    if (selectedGroups.isNotEmpty()) {
                        TextButton(onClick = { showClearDialog = true }) {
                            Text("Vaciar")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Grilla de horarios arriba
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (selectedGroups.isEmpty()) {
                    EmptyState(
                        message = "Selecciona grupos para ver tu horario",
                        icon = Icons.Default.DateRange,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    WeeklyScheduleTable(
                        selectedGroups = selectedGroups,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Botón para expandir/contraer panel
            Surface(
                modifier = Modifier.fillMaxWidth(),
                onClick = { isPanelExpanded = !isPanelExpanded },
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isPanelExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                        contentDescription = "Expandir/Contraer",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPanelExpanded) "Ocultar oferta académica" else "Mostrar oferta académica",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Panel de oferta académica (colapsable con persistencia de estado)
            val panelHeight by animateDpAsState(
                targetValue = if (isPanelExpanded) 400.dp else 0.dp,
                label = "panelHeight"
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(panelHeight),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = if (isPanelExpanded) 8.dp else 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(0.dp))
                ) {
                        // Buscador
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.onSearchQueryChange(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            placeholder = { Text("Buscar carrera...") },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Lista de carreras
                        when (uiState) {
                            is HorariosUiState.Loading -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }

                            is HorariosUiState.Success -> {
                                val careers = (uiState as HorariosUiState.Success).careers
                                LazyColumn(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(careers) { career ->
                                        CareerAccordion(
                                            career = career,
                                            viewModel = viewModel
                                        )
                                    }
                                }
                            }

                            is HorariosUiState.Error -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Info,
                                            contentDescription = null,
                                            modifier = Modifier.size(48.dp),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = (uiState as HorariosUiState.Error).message,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(onClick = { viewModel.refreshCareers() }) {
                                            Text("Reintentar")
                                        }
                                    }
                                }
                            }

                            is HorariosUiState.Empty -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No se encontraron resultados")
                                }
                            }
                        }
                }
            }
        }

        // Diálogo de confirmación para vaciar
        if (showClearDialog) {
            AlertDialog(
                onDismissRequest = { showClearDialog = false },
                title = { Text("Vaciar horario") },
                text = { Text("¿Estás seguro de que deseas eliminar todos los grupos seleccionados?") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.clearSchedule()
                        showClearDialog = false
                    }) {
                        Text("Sí")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDialog = false }) {
                        Text("No")
                    }
                }
            )
        }
    }
}

@Composable
fun CareerAccordion(
    career: Career,
    viewModel: HorariosViewModel
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val careerDetail by viewModel.getCareerDetail(career.code).collectAsState(initial = null)
    val selectedGroups by viewModel.selectedGroups.collectAsState()
    val careerErrors by viewModel.careerErrors.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(expanded) {
        if (expanded && careerDetail == null) {
            viewModel.loadCareerDetail(career.code, career.name)
        }
    }

    ModernCard(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        // Header de carrera
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Blue40,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = career.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Código: ${career.code} • Sem. ${career.semester}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.rotate(if (expanded) 180f else 0f),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        // Contenido expandible (niveles y materias)
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                when {
                    careerDetail == null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    }
                    careerDetail!!.levels.isEmpty() -> {
                        val errorMessage = careerErrors[career.code]
                            ?: "No hay información disponible para esta carrera"

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                TextButton(
                                    onClick = {
                                        viewModel.loadCareerDetail(career.code, career.name)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reintentar")
                                }
                            }
                        }
                    }
                    else -> {
                        // Botón "Ver PDF original"
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(career.pdfUrl))
                                context.startActivity(intent)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ver PDF oficial",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        careerDetail!!.levels.forEach { level ->
                            LevelAccordion(
                                level = level,
                                careerCode = career.code,
                                careerName = career.name,
                                viewModel = viewModel
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LevelAccordion(
    level: Level,
    careerCode: Int,
    careerName: String,
    viewModel: HorariosViewModel
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nivel ${level.code}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${level.subjects.size} materias",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(if (expanded) 180f else 0f),
                        tint = Teal40
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    level.subjects.forEachIndexed { index, subject ->
                        if (index > 0) Spacer(modifier = Modifier.height(6.dp))
                        SubjectItem(
                            subject = subject,
                            careerCode = careerCode,
                            careerName = careerName,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectItem(
    subject: Subject,
    careerCode: Int,
    careerName: String,
    viewModel: HorariosViewModel
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val selectedGroups by viewModel.selectedGroups.collectAsState()

    // Verificar si hay grupo seleccionado de esta materia y si tiene choque
    val selectedGroup = selectedGroups.find { it.subjectCode == subject.code }
    val hasCollision = selectedGroup?.let {
        viewModel.hasCollision(subject.code, it.groupCode)
    } ?: false

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = subject.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${subject.groups.size} grupos disponibles",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (selectedGroup != null) {
                                Text(
                                    text = "• Gr. ${selectedGroup.groupCode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Blue40,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Indicador de conflicto en el header
                    if (hasCollision) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Choque de horario",
                            tint = Color(0xFFEF5350),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    subject.groups.forEach { group ->
                        GroupSelectionItem(
                            group = group,
                            subjectCode = subject.code,
                            subjectName = subject.name,
                            careerCode = careerCode,
                            careerName = careerName,
                            viewModel = viewModel
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun GroupSelectionItem(
    group: Group,
    subjectCode: Int,
    subjectName: String,
    careerCode: Int,
    careerName: String,
    viewModel: HorariosViewModel
) {
    val isSelected = viewModel.isGroupSelected(subjectCode, group.code)
    val colorIndex = viewModel.getColorForSubject(subjectCode, subjectName)

    val hasCollision = if (isSelected) {
        viewModel.hasCollision(subjectCode, group.code)
    } else {
        viewModel.wouldGroupCollide(group.schedule, excludeSubjectCode = subjectCode)
    }

    // Colores y estilos basados en GENDA
    val (backgroundColor, borderColor, borderWidth) = when {
        isSelected && hasCollision -> Triple(
            Color(0xFFFFEBEE), // Rojo muy claro para seleccionado con choque
            Color(0xFFEF5350), // Rojo intenso
            2.dp
        )
        isSelected -> Triple(
            Blue40.copy(alpha = 0.1f),
            Color.Transparent,
            0.dp
        )
        hasCollision -> Triple(
            Color(0xFFFFF3E0), // Naranja claro para advertencia
            Color(0xFFFF9800), // Naranja
            1.dp
        )
        else -> Triple(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
            Color(0xFFE0E0E0),
            1.dp
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                viewModel.toggleGroup(
                    subjectCode = subjectCode,
                    subjectName = subjectName,
                    group = group,
                    careerCode = careerCode,
                    careerName = careerName
                )
            },
        shape = RoundedCornerShape(6.dp),
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(borderWidth, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isSelected && colorIndex != null) {
                        ColorDot(
                            color = getSubjectColor(colorIndex),
                            size = 12.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = "Grupo ${group.code}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (hasCollision && !isSelected) Color(0xFFE65100) else MaterialTheme.colorScheme.onSurface
                    )

                    // Badge de conflicto
                    if (hasCollision) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = if (isSelected) Color(0xFFEF5350) else Color(0xFFFF9800),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = if (isSelected) "CHOQUE" else "CONFLICTO",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = group.teacher,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isSelected) {
                Surface(
                    shape = CircleShape,
                    color = if (hasCollision) Color(0xFFEF5350) else Success
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.padding(4.dp).size(16.dp)
                    )
                }
            }
        }
    }
}

// Función para obtener color de la paleta
@Composable
fun getSubjectColor(index: Int): Color {
    val colors = listOf(
        Blue40, Teal40, Purple40, Orange40,
        Pink40, Green40, Indigo40, Red40,
        Cyan40, Amber40, Lime40, DeepPurple40,
        LightBlue40, Yellow40, DeepOrange40, LightGreen40
    )
    return colors[index % colors.size]
}
