package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components

import vrz.JoacoVrz.sabercomer_androidapp.ui.theme.coloresApp
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.DateUtils
import java.time.LocalDate


/**
 * Calendario de un solo día.
 * Con [fechaMaxima] no se pueden elegir días posteriores (por ejemplo, hoy).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorFecha(
    fechaInicial: LocalDate?,
    onConfirmar: (LocalDate) -> Unit,
    onCancelar: () -> Unit,
    fechaMaxima: LocalDate? = null
) {
    val maximoMillis = fechaMaxima?.let { DateUtils.fechaAMillisDatePicker(it) }
    val estado = rememberDatePickerState(
        initialSelectedDateMillis = DateUtils.fechaAMillisDatePicker(fechaInicial ?: fechaMaxima ?: LocalDate.now()),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                maximoMillis == null || utcTimeMillis <= maximoMillis

            override fun isSelectableYear(year: Int): Boolean =
                fechaMaxima == null || year <= fechaMaxima.year
        }
    )
    val colores = DatePickerDefaults.colors(
        containerColor = MaterialTheme.coloresApp.superficie,
        selectedDayContainerColor = MaterialTheme.coloresApp.primario,
        selectedYearContainerColor = MaterialTheme.coloresApp.primario,
        todayDateBorderColor = MaterialTheme.coloresApp.primario,
        todayContentColor = MaterialTheme.coloresApp.primario
    )

    DatePickerDialog(
        onDismissRequest = onCancelar,
        confirmButton = {
            TextButton(
                enabled = estado.selectedDateMillis != null,
                onClick = {
                    estado.selectedDateMillis?.let { onConfirmar(DateUtils.millisDatePickerAFecha(it)) }
                }
            ) { Text("Aceptar", color = MaterialTheme.coloresApp.primario) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar", color = MaterialTheme.coloresApp.textoSecundario) }
        },
        colors = colores
    ) {
        DatePicker(state = estado, colors = colores)
    }
}

/**
 * Campo de formulario para una fecha de calendario.
 * Guarda y devuelve "AAAA-MM-DD"; muestra la fecha en texto ("14 de marzo de 1988")
 * y al tocarlo abre el calendario. [error] se muestra debajo del campo.
 */
@Composable
fun CampoFecha(
    label: String,
    valor: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    fechaMaxima: LocalDate? = LocalDate.now()
) {
    var mostrarCalendario by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val fecha = remember(valor) {
        try { LocalDate.parse(valor) } catch (e: Exception) { null }
    }

    Box(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        OutlinedTextField(
            value = fecha?.let { DateUtils.formatearFecha(it.toString()) } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text("Toca para elegir") },
            trailingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Elegir fecha") },
            singleLine = true,
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.coloresApp.superficie,
                unfocusedContainerColor = MaterialTheme.coloresApp.superficie,
                errorContainerColor = MaterialTheme.coloresApp.superficie,
                focusedTextColor = MaterialTheme.coloresApp.texto,
                unfocusedTextColor = MaterialTheme.coloresApp.texto,
                errorTextColor = MaterialTheme.coloresApp.texto,
                focusedLabelColor = MaterialTheme.coloresApp.primario,
                unfocusedLabelColor = MaterialTheme.coloresApp.textoSecundario,
                focusedBorderColor = MaterialTheme.coloresApp.primario,
                unfocusedBorderColor = MaterialTheme.coloresApp.borde,
                focusedTrailingIconColor = MaterialTheme.coloresApp.primario,
                unfocusedTrailingIconColor = MaterialTheme.coloresApp.primario
            )
        )
        // Capa transparente: todo el campo abre el calendario (no se escribe a mano)
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable {
                    // Sin foco en otro campo, el teclado no se reabre al cerrar el calendario
                    focusManager.clearFocus()
                    mostrarCalendario = true
                }
        )
    }

    if (mostrarCalendario) {
        SelectorFecha(
            fechaInicial = fecha,
            fechaMaxima = fechaMaxima,
            onConfirmar = {
                mostrarCalendario = false
                onValueChange(it.toString()) // "AAAA-MM-DD"
            },
            onCancelar = { mostrarCalendario = false }
        )
    }
}
