package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.views

import vrz.JoacoVrz.sabercomer_androidapp.ui.theme.coloresApp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.MedidasCorporales
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.RecordMedidas
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.DateUtils
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Validaciones
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels.RecordMedidasViewModel
import java.time.LocalDate
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalFocusManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabRecordMedidas(
    pacienteId: String,
    viewModel: RecordMedidasViewModel
) {
    val medidasList by viewModel.medidasList.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val successMessage by viewModel.successMessage.collectAsStateWithLifecycle()
    val mostrarSheet by viewModel.mostrarBottomSheet.collectAsStateWithLifecycle()
    val rangoFechas by viewModel.rangoFechas.collectAsStateWithLifecycle()
    val totalMedidas by viewModel.totalMedidas.collectAsStateWithLifecycle()
    var mostrarSelectorFechas by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var medidaEditando by remember { mutableStateOf<RecordMedidas?>(null) }
    var medidaAEliminar by remember { mutableStateOf<RecordMedidas?>(null) }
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
        if (totalMedidas > 0) {
            BarraFiltroFechas(
                rango = rangoFechas,
                visibles = medidasList.size,
                total = totalMedidas,
                nombreRegistros = "registros",
                onAbrirSelector = { mostrarSelectorFechas = true },
                onQuitarFiltro = viewModel::quitarRangoFechas
            )
        }

        if (medidasList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (rangoFechas != null) "No hay medidas en ese rango de fechas."
                    else "No hay medidas registradas.",
                    color = MaterialTheme.coloresApp.textoSecundario
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
            ) {
                items(medidasList, key = { it.id }) { medida ->
                    RecordMedidasCard(
                        medida = medida,
                        onEditClick = {
                            medidaEditando = medida
                            viewModel.mostrarBottomSheet()
                        },
                        onDeleteClick = { medidaAEliminar = medida }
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

    if (mostrarSheet) {
        BackHandler(enabled = true){focusManager.clearFocus()}
        ModalBottomSheet(
            onDismissRequest = {
                focusManager.clearFocus()
                viewModel.ocultarBottomSheet()
                medidaEditando = null
            },
            sheetState = sheetState,
            containerColor = MaterialTheme.coloresApp.superficie,
            // El botón del sistema para bajar el teclado envía "atrás"; si el sheet lo
            // escucha, se cierra junto con el teclado. Así solo se baja el teclado.
            properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false)
        ) {
            RecordMedidasForm(
                pacienteId = pacienteId,
                medidaExistente = medidaEditando,
                onGuardar = { medida ->
                    if (medidaEditando != null) {
                        viewModel.actualizarMedida(medida)
                    } else {
                        viewModel.crearMedida(medida)
                    }
                    viewModel.ocultarBottomSheet()
                    medidaEditando = null
                },
                onCancelar = {
                    viewModel.ocultarBottomSheet()
                    medidaEditando = null
                }
            )
        }
    }

    if (medidaAEliminar != null) {
        ConfirmacionDialog(
            titulo = "Eliminar medida",
            mensaje = "¿Eliminar el registro del ${DateUtils.formatearFecha(medidaAEliminar!!.fecha)}?",
            onConfirmar = {
                viewModel.borrarMedida(medidaAEliminar!!.id)
                medidaAEliminar = null
            },
            onCancelar = { medidaAEliminar = null }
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

@Composable
private fun RecordMedidasCard(
    medida: RecordMedidas,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = DateUtils.formatearFecha(medida.fecha),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = primaryColor
                )
                Row {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = primaryColor)
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.coloresApp.peligro)
                    }
                }
            }

            Divider(color = MaterialTheme.coloresApp.borde, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(8.dp))

            val m = medida.medidas
            if (m != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MedidaItem("Busto", m.busto)
                    MedidaItem("Abd. Alto", m.abdomenAlto)
                    MedidaItem("Ombligo", m.ombligo)
                    MedidaItem("Cadera", m.cadera)
                }
            }

            if (!medida.observaciones.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "\"${medida.observaciones}\"",
                    fontSize = 12.sp,
                    color = MaterialTheme.coloresApp.textoSecundario,
                    fontWeight = FontWeight.Light
                )
            }
        }
    }
}

@Composable
private fun MedidaItem(label: String, valor: Double?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = valor?.let { "$it" } ?: "-",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.coloresApp.texto
        )
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.coloresApp.textoSecundario)
    }
}

@Composable
private fun RecordMedidasForm(
    pacienteId: String,
    medidaExistente: RecordMedidas?,
    onGuardar: (RecordMedidas) -> Unit,
    onCancelar: () -> Unit
) {
    val primaryColor = MaterialTheme.coloresApp.primario
    val today = LocalDate.now().toString()

    var fecha by remember {
        mutableStateOf(medidaExistente?.let { DateUtils.isoAFechaLocal(it.fecha) } ?: today)
    }
    var busto by remember { mutableStateOf(medidaExistente?.medidas?.busto?.toString() ?: "") }
    var abdomenAlto by remember {
        mutableStateOf(medidaExistente?.medidas?.abdomenAlto?.toString() ?: "")
    }
    var ombligo by remember {
        mutableStateOf(medidaExistente?.medidas?.ombligo?.toString() ?: "")
    }
    var cadera by remember { mutableStateOf(medidaExistente?.medidas?.cadera?.toString() ?: "") }
    var observaciones by remember { mutableStateOf(medidaExistente?.observaciones ?: "") }

    // Después del primer intento de guardar, los errores se recalculan mientras se escribe
    var intentoGuardar by remember { mutableStateOf(false) }
    val errores = if (intentoGuardar) {
        Validaciones.validarMedidas(fecha, busto, abdomenAlto, ombligo, cadera)
    } else emptyMap()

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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = if (medidaExistente != null) "Editar Medidas" else "Nuevas Medidas",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.coloresApp.texto
        )
        CampoFecha(
            label = "Fecha de las medidas",
            valor = fecha,
            error = errores[Validaciones.Campo.FECHA],
            onValueChange = { fecha = it }
        )
        errores[Validaciones.Campo.MEDIDAS]?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        // Las 4 medidas en dos filas de 2
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = busto,
                onValueChange = { busto = it },
                label = { Text("Busto (cm)") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                isError = errores[Validaciones.Campo.BUSTO] != null,
                supportingText = errores[Validaciones.Campo.BUSTO]?.let { { Text(it) } },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                colors = textFieldColors
            )
            OutlinedTextField(
                value = abdomenAlto,
                onValueChange = { abdomenAlto = it },
                label = { Text("Abd. Alto (cm)") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                isError = errores[Validaciones.Campo.ABDOMEN_ALTO] != null,
                supportingText = errores[Validaciones.Campo.ABDOMEN_ALTO]?.let { { Text(it) } },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                colors = textFieldColors
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = ombligo,
                onValueChange = { ombligo = it },
                label = { Text("Ombligo (cm)") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                isError = errores[Validaciones.Campo.OMBLIGO] != null,
                supportingText = errores[Validaciones.Campo.OMBLIGO]?.let { { Text(it) } },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                colors = textFieldColors
            )
            OutlinedTextField(
                value = cadera,
                onValueChange = { cadera = it },
                label = { Text("Cadera (cm)") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                isError = errores[Validaciones.Campo.CADERA] != null,
                supportingText = errores[Validaciones.Campo.CADERA]?.let { { Text(it) } },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                colors = textFieldColors
            )
        }
        OutlinedTextField(
            value = observaciones,
            onValueChange = { observaciones = it },
            label = { Text("Observaciones") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 3,
            colors = textFieldColors
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onCancelar, modifier = Modifier.weight(1f)) {
                Text("Cancelar", color = MaterialTheme.coloresApp.textoSecundario)
            }
            Button(
                onClick = {
                    intentoGuardar = true
                    if (Validaciones.validarMedidas(fecha, busto, abdomenAlto, ombligo, cadera).isNotEmpty()) {
                        return@Button
                    }
                    onGuardar(
                        RecordMedidas(
                            id = medidaExistente?.id ?: "",
                            pacienteId = pacienteId,
                            fecha = fecha,
                            medidas = MedidasCorporales(
                                busto = Validaciones.aDecimal(busto),
                                abdomenAlto = Validaciones.aDecimal(abdomenAlto),
                                ombligo = Validaciones.aDecimal(ombligo),
                                cadera = Validaciones.aDecimal(cadera)
                            ),
                            observaciones = observaciones
                        )
                    )
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
            ) {
                Text("Guardar", color = Color.White)
            }
        }
    }
}