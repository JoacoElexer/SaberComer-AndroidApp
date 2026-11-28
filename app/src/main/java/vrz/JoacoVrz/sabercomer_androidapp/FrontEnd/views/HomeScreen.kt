package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.AvisoDialog
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.ConfirmacionDialog
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.HeaderComponent
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.patientCard
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.FiltroPaciente
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.navigation.Screen
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.DateUtils
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels.PatientsViewModel
import java.time.LocalDate
import java.time.ZoneOffset

private val ColorPrimario = Color(0xFF006192)

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: PatientsViewModel,
    solicitudesPendientes: Int = 0     // solo > 0 para admins: globo rojo en el avatar
) {
    val pacientes by viewModel.pacientes.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val successMessage by viewModel.successMessage.collectAsStateWithLifecycle()
    val filtro by viewModel.filtro.collectAsStateWithLifecycle()
    val textoBusqueda by viewModel.textoBusqueda.collectAsStateWithLifecycle()
    val fechaBusqueda by viewModel.fechaBusqueda.collectAsStateWithLifecycle()
    val hayMasPaginas by viewModel.hayMasPaginas.collectAsStateWithLifecycle()
    val cargandoMas by viewModel.cargandoMas.collectAsStateWithLifecycle()
    val totalPacientes by viewModel.totalPacientes.collectAsStateWithLifecycle()

    // Se recarga cada vez que se vuelve a Home (por ejemplo, después de crear o editar)
    LaunchedEffect(Unit) {
        viewModel.cargarPacientes()
    }

    val headerBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF006192),
            Color(0xFF5ABDEF)
        )
    )
    val secondBackground = Color(0xFF5ABDEF)

    var mostrarDialogo by remember { mutableStateOf(false) }
    LaunchedEffect(successMessage, errorMessage) {
        if (successMessage != null || errorMessage != null) {
            mostrarDialogo = true
        }
    }

    var pacienteIdAEliminar by remember { mutableStateOf<String?>(null) }
    var nombrePacienteAEliminar by remember { mutableStateOf("") }
    var mostrarCalendario by remember { mutableStateOf(false) }

    // Global container
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.CrearPaciente.route) },
                containerColor = Color.Transparent,
                contentColor = Color.White,
                modifier = Modifier.background(
                    brush = headerBackground,
                    shape = MaterialTheme.shapes.extraLarge
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Paciente")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
        ) {

            // 1. HEADER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        brush = headerBackground,
                        shape = RoundedCornerShape(bottomEnd = 70.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                HeaderComponent(
                    title = "Lista de Pacientes",
                    subtitle = "Inicio",
                    onAvatarClick = { navController.navigate(Screen.Cuenta.route) },
                    notificaciones = solicitudesPendientes
                )
            }

            Box(
                modifier = Modifier
                    .background(color = secondBackground)
                    .fillMaxWidth()
                    .weight(4f) // 4/5 del espacio (aprox)
            )
            {
                Column(
                    modifier = Modifier
                        .background(
                            Color.White,
                            shape = RoundedCornerShape(topStart = 50.dp)
                        )
                        .fillMaxSize()
                ) {

                    // 2. BUSCADOR Y FILTROS
                    BarraBusqueda(
                        filtro = filtro,
                        texto = textoBusqueda,
                        fecha = fechaBusqueda,
                        onFiltroChange = viewModel::cambiarFiltro,
                        onTextoChange = viewModel::cambiarTextoBusqueda,
                        onAbrirCalendario = { mostrarCalendario = true },
                        onLimpiar = viewModel::limpiarBusqueda
                    )

                    if (!isLoading && pacientes.isNotEmpty()) {
                        Text(
                            text = if (viewModel.hayFiltroActivo) "$totalPacientes resultado(s)"
                            else "$totalPacientes paciente(s)",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 24.dp, bottom = 4.dp)
                        )
                    }

                    // 3. LISTA
                    if (isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (pacientes.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                if (viewModel.hayFiltroActivo) "No se encontraron pacientes con ese criterio."
                                else "No hay pacientes registrados."
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp),
                            verticalArrangement = Arrangement.Top
                        ) {
                            items(pacientes, key = { it.id }) { paciente ->
                                patientCard(
                                    nombre = paciente.nombre,
                                    telefono = paciente.telefono ?: "N/D",
                                    onDetalleClick = {
                                        navController.navigate(Screen.DetallePaciente.createRoute(paciente.id))
                                    },
                                    onDeleteClick = {
                                        pacienteIdAEliminar = paciente.id
                                        nombrePacienteAEliminar = paciente.nombre
                                    }
                                )
                            }

                            // Al llegar al final se pide la siguiente página
                            if (hayMasPaginas) {
                                item(key = "cargar_mas") {
                                    LaunchedEffect(pacientes.size) {
                                        viewModel.cargarMasPacientes()
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (cargandoMas) {
                                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (mostrarCalendario) {
            SelectorFecha(
                fechaInicial = fechaBusqueda,
                onConfirmar = { fecha ->
                    mostrarCalendario = false
                    viewModel.cambiarFechaBusqueda(fecha)
                },
                onCancelar = { mostrarCalendario = false }
            )
        }
        if (pacienteIdAEliminar != null) {
            ConfirmacionDialog(
                titulo = "Eliminar paciente",
                mensaje = "¿Estás seguro de que quieres eliminar a $nombrePacienteAEliminar? También se eliminarán sus controles y medidas. Esta acción no se puede deshacer.",
                onConfirmar = {
                    viewModel.borrarPaciente(pacienteIdAEliminar!!)
                    pacienteIdAEliminar = null
                },
                onCancelar = {
                    pacienteIdAEliminar = null
                }
            )
        }
        if (mostrarDialogo) {
            AvisoDialog(
                titulo = if (errorMessage != null) "Atención" else "¡Éxito!",
                mensaje = errorMessage ?: successMessage ?: "",
                esError = errorMessage != null,
                onDismiss = {
                    mostrarDialogo = false
                    viewModel.limpiarMensajes()
                }
            )
        }
    }
}

// Campo de búsqueda + chips con los filtros que ofrece la API
@Composable
private fun BarraBusqueda(
    filtro: FiltroPaciente,
    texto: String,
    fecha: LocalDate?,
    onFiltroChange: (FiltroPaciente) -> Unit,
    onTextoChange: (String) -> Unit,
    onAbrirCalendario: () -> Unit,
    onLimpiar: () -> Unit
) {
    Column(modifier = Modifier.padding(start = 24.dp, end = 16.dp, top = 20.dp, bottom = 4.dp)) {
        val coloresCampo = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ColorPrimario,
            unfocusedBorderColor = Color.LightGray,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = ColorPrimario,
            focusedLeadingIconColor = ColorPrimario,
            unfocusedLeadingIconColor = Color.Gray,
            focusedPlaceholderColor = Color.Gray,
            unfocusedPlaceholderColor = Color.Gray
        )

        if (filtro == FiltroPaciente.FECHA_INICIO) {
            // Para la fecha el campo solo abre el calendario
            Box {
                OutlinedTextField(
                    value = fecha?.let { DateUtils.formatearFecha(it.toString()) } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Elige el día de inicio") },
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                    trailingIcon = {
                        if (fecha != null) {
                            IconButton(onClick = onLimpiar) {
                                Icon(Icons.Default.Close, contentDescription = "Quitar fecha", tint = Color.Gray)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(50.dp),
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                // Capa transparente para que todo el campo abra el calendario
                // (deja libre la zona del botón de quitar)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(end = if (fecha != null) 48.dp else 0.dp)
                        .clickable(onClick = onAbrirCalendario)
                )
            }
        } else {
            OutlinedTextField(
                value = texto,
                onValueChange = onTextoChange,
                placeholder = {
                    Text(if (filtro == FiltroPaciente.TELEFONO) "Buscar por teléfono" else "Buscar por nombre")
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (texto.isNotEmpty()) {
                        IconButton(onClick = onLimpiar) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda", tint = Color.Gray)
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (filtro == FiltroPaciente.TELEFONO) KeyboardType.Phone else KeyboardType.Text,
                    imeAction = ImeAction.Search
                ),
                shape = RoundedCornerShape(50.dp),
                colors = coloresCampo,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            FiltroPaciente.entries.forEach { opcion ->
                FilterChip(
                    selected = filtro == opcion,
                    onClick = { onFiltroChange(opcion) },
                    label = { Text(opcion.etiqueta, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.White,
                        labelColor = Color.DarkGray,
                        selectedContainerColor = ColorPrimario,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorFecha(
    fechaInicial: LocalDate?,
    onConfirmar: (LocalDate) -> Unit,
    onCancelar: () -> Unit
) {
    // El DatePicker trabaja con la medianoche UTC del día elegido
    val estado = rememberDatePickerState(
        initialSelectedDateMillis = (fechaInicial ?: LocalDate.now())
            .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    val colores = DatePickerDefaults.colors(
        containerColor = Color.White,
        selectedDayContainerColor = ColorPrimario,
        todayDateBorderColor = ColorPrimario,
        todayContentColor = ColorPrimario
    )

    DatePickerDialog(
        onDismissRequest = onCancelar,
        confirmButton = {
            TextButton(
                onClick = {
                    estado.selectedDateMillis?.let { onConfirmar(DateUtils.millisDatePickerAFecha(it)) }
                        ?: onCancelar()
                }
            ) { Text("Aceptar", color = ColorPrimario) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar", color = Color.Gray) }
        },
        colors = colores
    ) {
        DatePicker(state = estado, colors = colores)
    }
}
