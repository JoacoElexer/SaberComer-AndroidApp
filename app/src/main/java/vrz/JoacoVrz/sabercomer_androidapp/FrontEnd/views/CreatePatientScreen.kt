package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.views

import vrz.JoacoVrz.sabercomer_androidapp.ui.theme.coloresApp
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Validaciones
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.HeaderComponent
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.AntecedentesGinecoObstetricos
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.ControlDePeso
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Paciente
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels.PatientsViewModel
import java.util.UUID
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextFieldDefaults
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.AvisoDialog
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.AntecedentesHeredoFamiliares
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.AntecedentesPersonalesNoPatologicos
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.AntecedentesPersonalesPatologicos
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun CrearPacienteScreen(navController: NavController, viewModel: PatientsViewModel) {

    val todayDate = remember {
        LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    // Inicializamos el objeto con todas sus subclases para evitar NullPointer al editar
    var nuevoPaciente by remember {
        mutableStateOf(
            Paciente(
                id = UUID.randomUUID().toString(),
                nombre = "",
                fechaNacimiento = "",
                fechaInicio = todayDate,
                ahf = AntecedentesHeredoFamiliares(),
                apnp = AntecedentesPersonalesNoPatologicos(),
                app = AntecedentesPersonalesPatologicos(),
                ago = AntecedentesGinecoObstetricos(),
                cdp = ControlDePeso(),
                telefono = "",
                direccion = "",
                ciudad = "",
                ocupacion = ""
            )
        )
    }

    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val successMessage by viewModel.successMessage.collectAsStateWithLifecycle()

    val headerBackground = Brush.verticalGradient(
        colors = listOf(MaterialTheme.coloresApp.encabezadoInicio, MaterialTheme.coloresApp.encabezadoFin)
    )
    val contentBackground = MaterialTheme.coloresApp.encabezadoFin
    val fabGradient = Brush.verticalGradient(
        colors = listOf(MaterialTheme.coloresApp.encabezadoInicio, MaterialTheme.coloresApp.encabezadoFin)
    )

    // Después del primer intento de guardar, los errores se recalculan mientras se escribe
    var intentoGuardar by remember { mutableStateOf(false) }
    val erroresFicha = if (intentoGuardar) Validaciones.validarPaciente(nuevoPaciente) else emptyMap()

    val onSave = {
        intentoGuardar = true
        val errores = Validaciones.validarPaciente(nuevoPaciente)
        if (errores.isEmpty()) {
            viewModel.crearPaciente(nuevoPaciente)
        } else {
            viewModel.setManualError("Revisa los campos marcados:\n• " + errores.values.joinToString("\n• "))
        }
    }

    var mostrarDialogo by remember { mutableStateOf(false) }
    var navegarAlCerrar by remember { mutableStateOf(false) }

    LaunchedEffect(successMessage, errorMessage) {
        if (successMessage != null || errorMessage != null) {
            mostrarDialogo = true
            if (successMessage != null) navegarAlCerrar = true
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onSave,
                containerColor = MaterialTheme.coloresApp.primario, // Color sólido para evitar el cuadro blanco
                contentColor = Color.White,
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Icon(imageVector = Icons.Filled.Check, contentDescription = "Guardar")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).background(MaterialTheme.coloresApp.fondo)
        ) {
            // HEADER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(brush = headerBackground, shape = RoundedCornerShape(bottomEnd = 70.dp)),
                contentAlignment = Alignment.Center
            ) {
                HeaderComponent(title = "Nuevo Paciente", subtitle = "Ficha de Registro")
            }

            // CUERPO
            Box(
                modifier = Modifier.background(color = contentBackground).fillMaxWidth().weight(4f)
            ) {
                Column(
                    modifier = Modifier
                        .background(MaterialTheme.coloresApp.fondo, shape = RoundedCornerShape(topStart = 50.dp))
                        .fillMaxSize()
                        .padding(top = 16.dp)
                ) {
                    if (isLoading) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                    }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        item {
                            // Reutilizamos DetallesDeFicha pero en modo edición forzado
                            DetallesDeFicha(
                                paciente = nuevoPaciente,
                                isEditing = true,
                                onValueChange = { nuevoPaciente = it },
                                errores = erroresFicha
                            )
                            Spacer(modifier = Modifier.height(80.dp)) // Espacio para el FAB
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
                    viewModel.limpiarMensajes()
                    if (navegarAlCerrar) {
                        navegarAlCerrar = false
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}