package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.views

import vrz.JoacoVrz.sabercomer_androidapp.ui.theme.coloresApp
import android.graphics.drawable.Icon
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.CampoFecha
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.DateUtils
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Validaciones
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.AvisoDialog
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.HeaderComponent
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.AntecedentesGinecoObstetricos
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.AntecedentesHeredoFamiliares
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.AntecedentesPersonalesNoPatologicos
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.AntecedentesPersonalesPatologicos
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.ControlDePeso
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Paciente
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels.ControlClinicoViewModel
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels.PatientsViewModel
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels.RecordMedidasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDetailScreen(
    navController: NavController,
    pacienteId: String,
    viewModel: PatientsViewModel,
    ccViewModel: ControlClinicoViewModel,
    rmViewModel: RecordMedidasViewModel
    ) {

    val pacienteDetalle by viewModel.pacienteSeleccionado.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val successMessage by viewModel.successMessage.collectAsStateWithLifecycle()

    var tabSeleccionada by remember { mutableIntStateOf(0) }
    val tabs = listOf("Ficha", "Control", "Medidas")

    var isEditing by remember { mutableStateOf(false) }
    var editablePaciente by remember(pacienteDetalle) {
        mutableStateOf(pacienteDetalle?.copy())
    }

    val headerBackground = Brush.verticalGradient(
        colors = listOf(MaterialTheme.coloresApp.encabezadoInicio, MaterialTheme.coloresApp.encabezadoFin)
    )
    val contentBackground = MaterialTheme.coloresApp.encabezadoFin
    val fabGradient = Brush.verticalGradient(
        colors = listOf(MaterialTheme.coloresApp.encabezadoInicio, MaterialTheme.coloresApp.encabezadoFin)
    )

    LaunchedEffect(pacienteId) {
        viewModel.cargarDetallePAciente(pacienteId)
        ccViewModel.cargarControles(pacienteId)
        rmViewModel.cargarMedidas(pacienteId)
    }

    var mostrarDialogo by remember { mutableStateOf(false) }

    LaunchedEffect(successMessage, errorMessage) {
        if (successMessage != null || errorMessage != null) {
            mostrarDialogo = true
        }
    }

    // Después del primer intento de guardar, los errores se recalculan mientras se escribe
    var intentoGuardar by remember { mutableStateOf(false) }
    val erroresFicha = if (intentoGuardar && isEditing) {
        editablePaciente?.let { Validaciones.validarPaciente(it) } ?: emptyMap()
    } else emptyMap()

    val onSave = {
        editablePaciente?.let { p ->
            intentoGuardar = true
            val errores = Validaciones.validarPaciente(p)
            if (errores.isEmpty()) {
                viewModel.actualizarPaciente(p)
            } else {
                viewModel.setManualError("Revisa los campos marcados:\n• " + errores.values.joinToString("\n• "))
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            when (tabSeleccionada) {
                0 -> {
                    if (pacienteDetalle != null) {
                        FloatingActionButton(
                            onClick = {
                                if (isEditing) onSave() else isEditing = true
                            },
                            containerColor = MaterialTheme.coloresApp.primario,
                            contentColor = Color.White,
                            shape = MaterialTheme.shapes.extraLarge
                        ) {
                            Icon(
                                imageVector = if (isEditing) Icons.Filled.Save else Icons.Filled.Edit,
                                contentDescription = if (isEditing) "Guardar" else "Editar"
                            )
                        }
                    }
                }
                1 -> {
                    FloatingActionButton(
                        onClick = { ccViewModel.mostrarBottomSheet() },
                        containerColor = MaterialTheme.coloresApp.primario,
                        contentColor = Color.White,
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Nuevo Control")
                    }
                }
                2 -> {
                    FloatingActionButton(
                        onClick = { rmViewModel.mostrarBottomSheet() },
                        containerColor = MaterialTheme.coloresApp.primario,
                        contentColor = Color.White,
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Nueva Medida")
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).background(MaterialTheme.coloresApp.fondo)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(brush = headerBackground, shape = RoundedCornerShape(bottomEnd = 70.dp)),
                contentAlignment = Alignment.Center
            ) {
                HeaderComponent(
                    title = pacienteDetalle?.nombre ?: "Detalle Paciente",
                    subtitle = when (tabSeleccionada) {
                        0 -> if (isEditing) "Modo Edición" else "Ficha Clínica"
                        1 -> "Control de Peso"
                        else -> "Récord de Medidas"
                    }
                )
            }

            Box(
                modifier = Modifier
                    .background(color = contentBackground)
                    .fillMaxWidth()
                    .weight(4f)
            )
            {
                Column(
                    modifier = Modifier
                        .background(MaterialTheme.coloresApp.fondo, shape = RoundedCornerShape(topStart = 50.dp))
                        .fillMaxSize()
                ) {
                    TabRow(
                        selectedTabIndex = tabSeleccionada,
                        containerColor = MaterialTheme.coloresApp.superficie,
                        contentColor = MaterialTheme.coloresApp.primario,
                        indicator = { tabPositions ->
                            TabRowDefaults.Indicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[tabSeleccionada]),
                                color = MaterialTheme.coloresApp.primario
                            )
                        }
                    ) {
                        tabs.forEachIndexed { index, titulo ->
                            Tab(
                                selected = tabSeleccionada == index,
                                onClick = { tabSeleccionada = index },
                                text = {
                                    Text(
                                        text = titulo,
                                        color = if (tabSeleccionada == index)
                                            MaterialTheme.coloresApp.primario else MaterialTheme.coloresApp.textoSecundario,
                                        fontWeight = if (tabSeleccionada == index)
                                            FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            )
                        }
                    }

                    if (isLoading && pacienteDetalle == null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        when (tabSeleccionada) {
                            0 -> TabFicha(
                                paciente = editablePaciente ?: pacienteDetalle,
                                isEditing = isEditing,
                                isLoading = isLoading,
                                onValueChange = { editablePaciente = it },
                                errores = erroresFicha
                            )
                            1 -> TabControlClinico(
                                pacienteId = pacienteId,
                                viewModel = ccViewModel
                            )
                            2 -> TabRecordMedidas(
                                pacienteId = pacienteId,
                                viewModel = rmViewModel
                            )
                        }
                    }
                }
            }
        }

        if (mostrarDialogo) {
            AvisoDialog(
                titulo = if (errorMessage != null) "Atención" else "¡Éxito!",
                mensaje = errorMessage ?: successMessage ?: "",
                esError = errorMessage != null,
                onDismiss = {
                    mostrarDialogo = false
                    if (successMessage != null) {
                        isEditing = false
                        intentoGuardar = false
                    }
                    viewModel.limpiarMensajes()
                }
            )
        }
    }
}

@Composable
private fun TabFicha(
    paciente: Paciente?,
    isEditing: Boolean,
    isLoading: Boolean,
    onValueChange: (Paciente) -> Unit,
    errores: Map<String, String> = emptyMap()
) {
    if (paciente == null) {
        if (!isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Paciente no encontrado")
            }
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
    ) {
        item {
            DetallesDeFicha(
                paciente = paciente,
                isEditing = isEditing,
                onValueChange = onValueChange,
                errores = errores
            )
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun DetallesDeFicha(
    paciente: Paciente,
    isEditing: Boolean,
    onValueChange: (Paciente) -> Unit,
    errores: Map<String, String> = emptyMap()   // campo -> mensaje (ver Validaciones.Campo)
) {

    @Composable
    fun Campo(
        label: String,
        value: String,
        keyboardType: KeyboardType = KeyboardType.Text,
        error: String? = null,
        setter: (String) -> Unit
    ) {
        if (isEditing) {
            InputText(
                label = label,
                value = value,
                keyboardType = keyboardType,
                error = error,
                onValueChange = setter
            )
        } else {
            CampoSoloLectura(label = label, value = value)
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(top = 20.dp).background(Color.Transparent, shape = RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp))) {
        Text("Información Básica", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.coloresApp.texto)
        Divider(modifier = Modifier.padding(vertical = 4.dp))

        // --- CAMPOS EDITABLES ---
        Campo(
            label = "Nombre",
            value = paciente.nombre,
            error = errores[Validaciones.Campo.NOMBRE],
            setter = { onValueChange(paciente.copy(nombre = it)) }
        )
        Campo(
            label = "Teléfono",
            value = paciente.telefono.orEmpty(),
            keyboardType = KeyboardType.Phone,
            error = errores[Validaciones.Campo.TELEFONO],
            setter = { onValueChange(paciente.copy(telefono = it)) }
        )
        Campo(
            label = "Ocupación",
            value = paciente.ocupacion.orEmpty(),
            setter = { onValueChange(paciente.copy(ocupacion = it)) }
        )
        Campo(
            label = "Dirección",
            value = paciente.direccion.orEmpty(),
            setter = { onValueChange(paciente.copy(direccion = it)) }
        )
        Campo(
            label = "Ciudad",
            value = paciente.ciudad.orEmpty(),
            setter = { onValueChange(paciente.copy(ciudad = it)) }
        )

        // Fechas: se eligen con calendario y se guardan como "AAAA-MM-DD"
        if (isEditing) {
            CampoFecha(
                label = "Fecha de nacimiento",
                valor = paciente.fechaNacimiento,
                error = errores[Validaciones.Campo.FECHA_NACIMIENTO],
                onValueChange = { onValueChange(paciente.copy(fechaNacimiento = it)) }
            )
        } else {
            CampoSoloLectura(label = "Fecha de nacimiento", value = DateUtils.formatearFecha(paciente.fechaNacimiento))
        }
        CampoSoloLectura(label = "Fecha de inicio", value = DateUtils.formatearFecha(paciente.fechaInicio))

        Spacer(modifier = Modifier.height(20.dp))

        SeccionExpandible(titulo = "Control de peso") {
            Column() {
                Campo(
                    label = "Antecedentes de tratamiento de control de peso",
                    value = paciente.cdp?.antecedentesTratamientosCP.orEmpty(),
                    setter = { valor ->
                        val nuevoCDP = (paciente.cdp ?: ControlDePeso()).copy(
                            antecedentesTratamientosCP = valor
                        )
                        onValueChange(paciente.copy(cdp = nuevoCDP))
                    }
                )
                val cdp = paciente.cdp ?: ControlDePeso()
                CampoNumero(
                    label = "Peso inicial (kg)",
                    valor = cdp.pesoInicio,
                    editable = isEditing,
                    error = errores[Validaciones.Campo.PESO_INICIO],
                    onValueChange = { onValueChange(paciente.copy(cdp = cdp.copy(pesoInicio = it))) }
                )
                CampoNumero(
                    label = "Peso ideal (kg)",
                    valor = cdp.pesoIdeal,
                    editable = isEditing,
                    error = errores[Validaciones.Campo.PESO_IDEAL],
                    onValueChange = { onValueChange(paciente.copy(cdp = cdp.copy(pesoIdeal = it))) }
                )
                CampoNumero(
                    label = "Estatura (m, ej. 1.62)",
                    valor = cdp.estatura,
                    editable = isEditing,
                    error = errores[Validaciones.Campo.ESTATURA],
                    onValueChange = { onValueChange(paciente.copy(cdp = cdp.copy(estatura = it))) }
                )
                CampoNumero(
                    label = "Peso ideal según el paciente (kg)",
                    valor = cdp.suIdeal,
                    editable = isEditing,
                    error = errores[Validaciones.Campo.SU_IDEAL],
                    onValueChange = { onValueChange(paciente.copy(cdp = cdp.copy(suIdeal = it))) }
                )
            }
        }

        SeccionExpandible(titulo = "Antecedentes Heredofamiliares") {
            Column() {
                SwitchCampo(
                    label = "Hipertensión (HTA)",
                    checked = paciente.ahf?.hta?: false,
                    enabled = isEditing,
                    onCheckedChange = { check ->
                        val nuevoAHF = (paciente.ahf?: AntecedentesHeredoFamiliares()).copy(hta = check)
                        onValueChange(paciente.copy(ahf = nuevoAHF)) }
                )
                SwitchCampo(
                    label = "Diabetes (DM)",
                    checked = paciente.ahf?.dm?: false,
                    enabled = isEditing,
                    onCheckedChange = { check ->
                        val nuevoAHF = (paciente.ahf?: AntecedentesHeredoFamiliares()).copy(dm = check)
                        onValueChange(paciente.copy(ahf = nuevoAHF)) }
                )
                SwitchCampo(
                    label = "Cancer (CA)",
                    checked = paciente.ahf?.ca?: false,
                    enabled = isEditing,
                    onCheckedChange = { check ->
                        val nuevoAHF = (paciente.ahf?: AntecedentesHeredoFamiliares()).copy(ca = check)
                        onValueChange(paciente.copy(ahf = nuevoAHF)) }
                )
                SwitchCampo(
                    label = "Tiroides",
                    checked = paciente.ahf?.tiroides?: false,
                    enabled = isEditing,
                    onCheckedChange = { check ->
                        val nuevoAHF = (paciente.ahf?: AntecedentesHeredoFamiliares()).copy(tiroides = check)
                        onValueChange(paciente.copy(ahf = nuevoAHF)) }
                )
                SwitchCampo(
                    label = "Cardiopatias",
                    checked = paciente.ahf?.cardiopatias?: false,
                    enabled = isEditing,
                    onCheckedChange = { check ->
                        val nuevoAHF = (paciente.ahf?: AntecedentesHeredoFamiliares()).copy(cardiopatias = check)
                        onValueChange(paciente.copy(ahf = nuevoAHF)) }
                )
                Campo(
                    label = "Otros AHFs",
                    value = paciente.ahf?.ahfOtros.orEmpty(),
                    setter = { valor ->
                        val nuevoAHF = (paciente.ahf?: AntecedentesHeredoFamiliares()).copy(ahfOtros = valor)
                        onValueChange(paciente.copy(ahf = nuevoAHF))
                    }
                )
            }
        }

        SeccionExpandible(titulo = "Antecedentes personales no patológicos") {
            Column() {
                SwitchCampo(
                    label = "Tabaquismo",
                    checked = paciente.apnp?.tabaquismo?: false,
                    enabled = isEditing,
                    onCheckedChange = { check ->
                        val nuevoAPNP = (paciente.apnp?: AntecedentesPersonalesNoPatologicos()).copy(tabaquismo = check)
                        onValueChange(paciente.copy(apnp = nuevoAPNP)) }
                )
                SwitchCampo(
                    label = "Drogas",
                    checked = paciente.apnp?.drogas?: false,
                    enabled = isEditing,
                    onCheckedChange = { check ->
                        val nuevoAPNP = (paciente.apnp?: AntecedentesPersonalesNoPatologicos()).copy(drogas = check)
                        onValueChange(paciente.copy(apnp = nuevoAPNP)) }
                )
                SwitchCampo(
                    label = "OH",
                    checked = paciente.apnp?.oh?: false,
                    enabled = isEditing,
                    onCheckedChange = { check ->
                        val nuevoAPNP = (paciente.apnp?: AntecedentesPersonalesNoPatologicos()).copy(oh = check)
                        onValueChange(paciente.copy(apnp = nuevoAPNP)) }
                )
            }
        }

        SeccionExpandible(titulo = "Antecedentes personales patológicos") {
            Column() {
                Campo(
                    label = "Enfermedades padecidas",
                    value = paciente.app?.enfermedadesPadecidas.orEmpty(),
                    setter = { valor ->
                        val nuevoAPP = (paciente.app?: AntecedentesPersonalesPatologicos()).copy(enfermedadesPadecidas = valor)
                        onValueChange(paciente.copy(app = nuevoAPP))
                    }
                )
                Campo(
                    label = "Antecedentes traumaticos",
                    value = paciente.app?.antecedentesTraumaticos.orEmpty(),
                    setter = { valor ->
                        val nuevoAPP = (paciente.app?: AntecedentesPersonalesPatologicos()).copy(antecedentesTraumaticos = valor)
                        onValueChange(paciente.copy(app = nuevoAPP))
                    }
                )
                Campo(
                    label = "Antecedentes quirurgicos",
                    value = paciente.app?.antecedentesQuirurgicos.orEmpty(),
                    setter = { valor ->
                        val nuevoAPP = (paciente.app?: AntecedentesPersonalesPatologicos()).copy(antecedentesQuirurgicos = valor)
                        onValueChange(paciente.copy(app = nuevoAPP))
                    }
                )
                Campo(
                    label = "Alergias a medicamentos",
                    value = paciente.app?.alergiasMedicamentos.orEmpty(),
                    setter = { valor ->
                        val nuevoAPP = (paciente.app?: AntecedentesPersonalesPatologicos()).copy(alergiasMedicamentos = valor)
                        onValueChange(paciente.copy(app = nuevoAPP))
                    }
                )
                Campo(
                    label = "Alergias a alimentos",
                    value = paciente.app?.alergiasAlimentos.orEmpty(),
                    setter = { valor ->
                        val nuevoAPP = (paciente.app?: AntecedentesPersonalesPatologicos()).copy(alergiasAlimentos = valor)
                        onValueChange(paciente.copy(app = nuevoAPP))
                    }
                )
            }
        }

        SeccionExpandible(titulo = "Antecedentes gineco-obstetricos") {
            Column() {
                Campo(
                    label = "G",
                    value = paciente.ago?.g.orEmpty(),
                    setter = { valor ->
                        val nuevoAGO = (paciente.ago?: AntecedentesGinecoObstetricos()).copy(g = valor)
                        onValueChange(paciente.copy(ago = nuevoAGO))
                    }
                )
                Campo(
                    label = "P",
                    value = paciente.ago?.p.orEmpty(),
                    setter = { valor ->
                        val nuevoAGO = (paciente.ago?: AntecedentesGinecoObstetricos()).copy(p = valor)
                        onValueChange(paciente.copy(ago = nuevoAGO))
                    }
                )
                Campo(
                    label = "C",
                    value = paciente.ago?.c.orEmpty(),
                    setter = { valor ->
                        val nuevoAGO = (paciente.ago?: AntecedentesGinecoObstetricos()).copy(c = valor)
                        onValueChange(paciente.copy(ago = nuevoAGO))
                    }
                )
                Campo(
                    label = "A",
                    value = paciente.ago?.a.orEmpty(),
                    setter = { valor ->
                        val nuevoAGO = (paciente.ago?: AntecedentesGinecoObstetricos()).copy(a = valor)
                        onValueChange(paciente.copy(ago = nuevoAGO))
                    }
                )
                Campo(
                    label = "FUR",
                    value = paciente.ago?.fur.orEmpty(),
                    setter = { valor ->
                        val nuevoAGO = (paciente.ago?: AntecedentesGinecoObstetricos()).copy(fur = valor)
                        onValueChange(paciente.copy(ago = nuevoAGO))
                    }
                )
                Campo(
                    label = "Otros",
                    value = paciente.ago?.agoOtros.orEmpty(),
                    setter = { valor ->
                        val nuevoAGO = (paciente.ago?: AntecedentesGinecoObstetricos()).copy(agoOtros = valor)
                        onValueChange(paciente.copy(ago = nuevoAGO))
                    }
                )
            }
        }
    }
}

@Composable
fun InputText(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
    error: String? = null,
    onValueChange: (String) -> Unit
) {
    val primaryColor = MaterialTheme.coloresApp.primario
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        singleLine = true,
        enabled = enabled,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.coloresApp.superficie,
            unfocusedContainerColor = MaterialTheme.coloresApp.superficie,
            errorContainerColor = MaterialTheme.coloresApp.superficie,
            errorTextColor = MaterialTheme.coloresApp.texto,
            disabledContainerColor = MaterialTheme.coloresApp.borde.copy(alpha = 0.3f),
            focusedTextColor = MaterialTheme.coloresApp.texto,
            unfocusedTextColor = MaterialTheme.coloresApp.texto,
            focusedLabelColor = primaryColor,
            unfocusedLabelColor = MaterialTheme.coloresApp.textoSecundario,
            focusedBorderColor = primaryColor,
            unfocusedBorderColor = MaterialTheme.coloresApp.borde
        )
    )
}

/**
 * Campo numérico con decimales (acepta coma o punto).
 * Guarda el texto tal como se escribe, así "79." no se convierte en "79.0" a media escritura.
 * 0 o vacío = sin dato.
 */
@Composable
fun CampoNumero(
    label: String,
    valor: Double?,
    editable: Boolean,
    error: String? = null,
    onValueChange: (Double?) -> Unit
) {
    var texto by remember { mutableStateOf(formatearNumero(valor)) }
    // Si el valor cambia desde fuera (por ejemplo al recargar la ficha), se sincroniza
    LaunchedEffect(valor) {
        if (Validaciones.aDecimal(texto) != valor && !(texto.isBlank() && (valor == null || valor == 0.0))) {
            texto = formatearNumero(valor)
        }
    }

    if (!editable) {
        CampoSoloLectura(label = label, value = formatearNumero(valor).ifEmpty { "—" })
        return
    }
    InputText(
        label = label,
        value = texto,
        keyboardType = KeyboardType.Decimal,
        error = error,
        onValueChange = { nuevo ->
            val filtrado = nuevo.filter { it.isDigit() || it == '.' || it == ',' }
            if (filtrado.count { it == '.' || it == ',' } <= 1) {
                texto = filtrado
                onValueChange(Validaciones.aDecimal(filtrado))
            }
        }
    )
}

private fun formatearNumero(valor: Double?): String = when {
    valor == null || valor == 0.0 -> ""
    valor % 1.0 == 0.0 -> valor.toLong().toString()
    else -> valor.toString()
}

@Composable
fun SwitchCampo(label: String, checked: Boolean, enabled: Boolean = true, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.coloresApp.texto)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.coloresApp.primario,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = MaterialTheme.coloresApp.borde,
                disabledCheckedTrackColor = MaterialTheme.coloresApp.primario.copy(alpha = 0.4f),
                disabledUncheckedTrackColor = MaterialTheme.coloresApp.borde.copy(alpha = 0.4f)
            )
        )
    }
}

@Composable
fun CampoSoloLectura(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.coloresApp.texto)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.coloresApp.texto)
    }
}

@Composable
fun SeccionExpandible(
    titulo: String,
    contenido: @Composable () -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = { expandido = !expandido }, // Al tocar la tarjeta se abre/cierra
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.coloresApp.superficie,
            contentColor = MaterialTheme.coloresApp.texto
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.coloresApp.texto)
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (expandido) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.coloresApp.texto
                )
            }
            if (expandido) {
                Spacer(modifier = Modifier.height(8.dp))
                contenido()
            }
        }
    }
}