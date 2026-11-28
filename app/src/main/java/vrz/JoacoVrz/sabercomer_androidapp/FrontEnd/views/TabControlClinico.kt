package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.views

import vrz.JoacoVrz.sabercomer_androidapp.ui.theme.coloresApp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.AvisoDialog
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.BarraFiltroFechas
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.CampoFecha
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.SelectorRangoFechas
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.ConfirmacionDialog
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.ControlClinico
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.OpcionesControl
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.DateUtils
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Validaciones
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels.ControlClinicoViewModel
import java.time.LocalDate
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalFocusManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabControlClinico(
    pacienteId: String,
    viewModel: ControlClinicoViewModel
) {
    val controles by viewModel.controles.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val successMessage by viewModel.successMessage.collectAsStateWithLifecycle()
    val mostrarSheet by viewModel.mostrarBottomSheet.collectAsStateWithLifecycle()
    val rangoFechas by viewModel.rangoFechas.collectAsStateWithLifecycle()
    val totalControles by viewModel.totalControles.collectAsStateWithLifecycle()
    var mostrarSelectorFechas by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Control seleccionado para editar (null = nuevo)
    var controlEditando by remember { mutableStateOf<ControlClinico?>(null) }
    var controlAEliminar by remember { mutableStateOf<ControlClinico?>(null) }
    var mostrarDialogo by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    LaunchedEffect(successMessage, errorMessage) {
        if (successMessage != null || errorMessage != null) {
            mostrarDialogo = true
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Filtro por fecha: solo tiene sentido si hay registros
        if (totalControles > 0) {
            BarraFiltroFechas(
                rango = rangoFechas,
                visibles = controles.size,
                total = totalControles,
                nombreRegistros = "controles",
                onAbrirSelector = { mostrarSelectorFechas = true },
                onQuitarFiltro = viewModel::quitarRangoFechas
            )
        }

        if (controles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (rangoFechas != null) "No hay controles en ese rango de fechas."
                    else "No hay controles registrados.",
                    color = MaterialTheme.coloresApp.textoSecundario
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    top = 12.dp, bottom = 80.dp
                )
            ) {
                items(controles, key = { it.id }) { control ->
                    ControlClinicoCard(
                        control = control,
                        onEditClick = {
                            controlEditando = control
                            viewModel.mostrarBottomSheet()
                        },
                        onDeleteClick = { controlAEliminar = control }
                    )
                }
            }
        }
    }

    if (mostrarSelectorFechas) {
        SelectorRangoFechas(
            rangoInicial = rangoFechas,
            onConfirmar = { rango ->
                mostrarSelectorFechas = false
                viewModel.aplicarRangoFechas(rango)
            },
            onCancelar = { mostrarSelectorFechas = false }
        )
    }

    // Bottom Sheet — nuevo o editar
    if (mostrarSheet) {
        BackHandler(enabled = true){focusManager.clearFocus()}
        ModalBottomSheet(
            onDismissRequest = {
                focusManager.clearFocus()
                viewModel.ocultarBottomSheet()
                controlEditando = null
            },
            sheetState = sheetState,
            containerColor = MaterialTheme.coloresApp.superficie,
            // El botón del sistema para bajar el teclado envía "atrás"; si el sheet lo
            // escucha, se cierra junto con el teclado. Así solo se baja el teclado.
            properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false)
        ) {
            ControlClinicoForm(
                pacienteId = pacienteId,
                controlExistente = controlEditando,
                onGuardar = { control ->
                    if (controlEditando != null) {
                        viewModel.actualizarControl(control)
                    } else {
                        viewModel.crearControl(control)
                    }
                    viewModel.ocultarBottomSheet()
                    controlEditando = null
                },
                onCancelar = {
                    viewModel.ocultarBottomSheet()
                    controlEditando = null
                }
            )
        }
    }

    // Diálogo de confirmación de eliminación
    if (controlAEliminar != null) {
        ConfirmacionDialog(
            titulo = "Eliminar control",
            mensaje = "¿Eliminar el control del ${DateUtils.formatearFecha(controlAEliminar!!.fecha)}?",
            onConfirmar = {
                viewModel.borrarControl(controlAEliminar!!.id)
                controlAEliminar = null
            },
            onCancelar = { controlAEliminar = null }
        )
    }

    // Diálogo de aviso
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

@Composable
private fun ControlClinicoCard(
    control: ControlClinico,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val primaryColor = MaterialTheme.coloresApp.primario

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.coloresApp.superficie),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Encabezado: fecha + botones
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = DateUtils.formatearFecha(control.fecha),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = primaryColor
                )
                Row {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar",
                            tint = primaryColor)
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar",
                            tint = MaterialTheme.coloresApp.peligro)
                    }
                }
            }

            Divider(color = MaterialTheme.coloresApp.borde, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Peso y calificación
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (control.peso != null) {
                    Text("Peso: ${control.peso} kg", fontSize = 14.sp, color = MaterialTheme.coloresApp.texto)
                }
                if (control.calificacion != null) {
                    Text("Calificación: ${control.calificacion}/10", fontSize = 14.sp, color = MaterialTheme.coloresApp.texto)
                }
            }

            // Guía y TX
            if (!control.guia.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Guía: ${control.guia}", fontSize = 13.sp, color = MaterialTheme.coloresApp.textoSecundario)
            }
            if (!control.tx.isNullOrBlank()) {
                Text("TX: ${control.tx}", fontSize = 13.sp, color = MaterialTheme.coloresApp.textoSecundario)
            }

            // Opciones activas
            val opciones = control.opcionesControl
            if (opciones != null) {
                val activas = buildList {
                    if (opciones.mesoterapia) add("Mesoterapia")
                    if (opciones.acupuntura) add("Acupuntura")
                    if (opciones.ejercicios) add("Ejercicios")
                    if (opciones.agua) add("Agua")
                }.joinToString(" · ")

                if (activas.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(activas, fontSize = 12.sp, color = primaryColor)
                }
            }

            // Observaciones
            if (!control.observaciones.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "\"${control.observaciones}\"",
                    fontSize = 12.sp,
                    color = MaterialTheme.coloresApp.textoSecundario,
                    fontWeight = FontWeight.Light
                )
            }
        }
    }
}

@Composable
private fun ControlClinicoForm(
    pacienteId: String,
    controlExistente: ControlClinico?,
    onGuardar: (ControlClinico) -> Unit,
    onCancelar: () -> Unit
) {
    val primaryColor = MaterialTheme.coloresApp.primario
    val today = LocalDate.now().toString()

    var fecha by remember {
        mutableStateOf(controlExistente?.let { DateUtils.isoAFechaLocal(it.fecha) } ?: today)
    }
    var peso by remember {
        mutableStateOf(controlExistente?.peso?.toString() ?: "")
    }
    var guia by remember { mutableStateOf(controlExistente?.guia ?: "") }
    var tx by remember { mutableStateOf(controlExistente?.tx ?: "") }
    var observaciones by remember { mutableStateOf(controlExistente?.observaciones ?: "") }
    var calificacion by remember {
        mutableStateOf(controlExistente?.calificacion?.toFloat() ?: 5f)
    }
    var mesoterapia by remember {
        mutableStateOf(controlExistente?.opcionesControl?.mesoterapia ?: false)
    }
    var acupuntura by remember {
        mutableStateOf(controlExistente?.opcionesControl?.acupuntura ?: false)
    }
    var ejercicios by remember {
        mutableStateOf(controlExistente?.opcionesControl?.ejercicios ?: false)
    }
    var agua by remember {
        mutableStateOf(controlExistente?.opcionesControl?.agua ?: false)
    }

    // Después del primer intento de guardar, los errores se recalculan mientras se escribe
    var intentoGuardar by remember { mutableStateOf(false) }
    val errores = if (intentoGuardar) Validaciones.validarControl(fecha, peso) else emptyMap()

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        errorContainerColor = MaterialTheme.coloresApp.superficie,
        errorTextColor = MaterialTheme.coloresApp.texto,
        focusedBorderColor = primaryColor,
        unfocusedBorderColor = MaterialTheme.coloresApp.borde,
        focusedLabelColor = primaryColor,
        unfocusedLabelColor = MaterialTheme.coloresApp.textoSecundario,
        focusedTextColor = MaterialTheme.coloresApp.texto,
        unfocusedTextColor = MaterialTheme.coloresApp.texto,
        focusedContainerColor = MaterialTheme.coloresApp.superficie,
        unfocusedContainerColor = MaterialTheme.coloresApp.superficie
    )

    val switchColors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = primaryColor,
        uncheckedThumbColor = Color.White,
        uncheckedTrackColor = MaterialTheme.coloresApp.borde
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 32.dp)
    ) {
        item {
            Text(
                text = if (controlExistente != null) "Editar Control" else "Nuevo Control",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.coloresApp.texto
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        item {
            CampoFecha(
                label = "Fecha del control",
                valor = fecha,
                error = errores[Validaciones.Campo.FECHA],
                onValueChange = { fecha = it }
            )
        }
        item {
            OutlinedTextField(
                value = peso,
                onValueChange = { peso = it },
                label = { Text("Peso (kg)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = errores[Validaciones.Campo.PESO] != null,
                supportingText = errores[Validaciones.Campo.PESO]?.let { { Text(it) } },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                colors = textFieldColors
            )
        }
        item {
            OutlinedTextField(
                value = guia,
                onValueChange = { guia = it },
                label = { Text("Guía") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColors
            )
        }
        item {
            OutlinedTextField(
                value = tx,
                onValueChange = { tx = it },
                label = { Text("TX") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColors
            )
        }
        item {
            OutlinedTextField(
                value = observaciones,
                onValueChange = { observaciones = it },
                label = { Text("Observaciones") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 3,
                colors = textFieldColors
            )
        }
        item {
            Text(
                "Calificación: ${calificacion.toInt()}/10",
                color = MaterialTheme.coloresApp.texto,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = calificacion,
                onValueChange = { calificacion = it },
                valueRange = 1f..10f,
                steps = 8,
                colors = SliderDefaults.colors(
                    thumbColor = primaryColor,
                    activeTrackColor = primaryColor
                )
            )
        }
        item {
            Divider()
            Text(
                "Opciones de tratamiento",
                color = MaterialTheme.coloresApp.texto,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            SwitchFila("Mesoterapia", mesoterapia, switchColors) { mesoterapia = it }
            SwitchFila("Acupuntura", acupuntura, switchColors) { acupuntura = it }
            SwitchFila("Ejercicios", ejercicios, switchColors) { ejercicios = it }
            SwitchFila("Agua", agua, switchColors) { agua = it }
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = onCancelar,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancelar", color = MaterialTheme.coloresApp.textoSecundario)
                }
                androidx.compose.material3.Button(
                    onClick = {
                        intentoGuardar = true
                        if (Validaciones.validarControl(fecha, peso).isNotEmpty()) return@Button
                        onGuardar(
                            ControlClinico(
                                id = controlExistente?.id ?: "",
                                pacienteId = pacienteId,
                                fecha = fecha,
                                peso = Validaciones.aDecimal(peso),
                                guia = guia,
                                tx = tx,
                                observaciones = observaciones,
                                calificacion = calificacion.toInt(),
                                opcionesControl = OpcionesControl(
                                    mesoterapia = mesoterapia,
                                    acupuntura = acupuntura,
                                    ejercicios = ejercicios,
                                    agua = agua
                                )
                            )
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = primaryColor
                    )
                ) {
                    Text("Guardar", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun SwitchFila(
    label: String,
    checked: Boolean,
    colors: androidx.compose.material3.SwitchColors,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MaterialTheme.coloresApp.texto)
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = colors)
    }
}