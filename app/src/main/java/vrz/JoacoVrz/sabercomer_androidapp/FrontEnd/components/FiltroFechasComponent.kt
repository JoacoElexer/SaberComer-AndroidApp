package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components

import vrz.JoacoVrz.sabercomer_androidapp.ui.theme.coloresApp
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.RangoFechas
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.DateUtils


/**
 * Barra sobre la lista de un historial: botón para filtrar por fecha
 * (o el rango elegido con una ✕ para quitarlo) y el contador "3 de 12".
 */
@Composable
fun BarraFiltroFechas(
    rango: RangoFechas?,
    visibles: Int,
    total: Int,
    nombreRegistros: String,       // "controles", "registros"
    onAbrirSelector: () -> Unit,
    onQuitarFiltro: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (rango == null) {
            AssistChip(
                onClick = onAbrirSelector,
                label = { Text("Filtrar por fecha", fontSize = 12.sp) },
                leadingIcon = {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.coloresApp.superficie,
                    labelColor = MaterialTheme.coloresApp.primario,
                    leadingIconContentColor = MaterialTheme.coloresApp.primario
                )
            )
        } else {
            InputChip(
                selected = true,
                onClick = onAbrirSelector, // tocar el chip cambia el rango; la ✕ lo quita
                label = {
                    Text(DateUtils.formatearRango(rango.desde, rango.hasta), fontSize = 12.sp)
                },
                leadingIcon = {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                trailingIcon = {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Quitar filtro de fecha",
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(onClick = onQuitarFiltro)
                    )
                },
                colors = InputChipDefaults.inputChipColors(
                    selectedContainerColor = MaterialTheme.coloresApp.primario,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White,
                    selectedTrailingIconColor = Color.White
                )
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = if (rango == null) "$total $nombreRegistros" else "$visibles de $total $nombreRegistros",
            color = MaterialTheme.coloresApp.textoSecundario,
            fontSize = 12.sp
        )
    }
}

// Encabezado del calendario de rango con las etiquetas "Inicio" y "Fin"
@Composable
private fun EncabezadoRango(inicioMillis: Long?, finMillis: Long?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        ExtremoRango("Inicio", inicioMillis)
        ExtremoRango("Fin", finMillis)
    }
}

@Composable
private fun ExtremoRango(etiqueta: String, millis: Long?) {
    Column {
        Text(etiqueta, fontSize = 12.sp, color = MaterialTheme.coloresApp.textoSecundario)
        Text(
            text = millis?.let { DateUtils.formatearRango(DateUtils.millisDatePickerAFecha(it), DateUtils.millisDatePickerAFecha(it)) } ?: "—",
            fontSize = 20.sp,
            color = MaterialTheme.coloresApp.texto
        )
    }
}

/**
 * Calendario para elegir un rango de días.
 * - Para un solo día: tocar el mismo día dos veces, o tocarlo una vez y presionar Aceptar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorRangoFechas(
    rangoInicial: RangoFechas?,
    onConfirmar: (RangoFechas) -> Unit,
    onCancelar: () -> Unit
) {
    val estado = rememberDateRangePickerState(
        initialSelectedStartDateMillis = rangoInicial?.desde?.let { DateUtils.fechaAMillisDatePicker(it) },
        initialSelectedEndDateMillis = rangoInicial?.hasta?.let { DateUtils.fechaAMillisDatePicker(it) }
    )
    val colores = DatePickerDefaults.colors(
        containerColor = MaterialTheme.coloresApp.superficie,
        selectedDayContainerColor = MaterialTheme.coloresApp.primario,
        dayInSelectionRangeContainerColor = MaterialTheme.coloresApp.primario.copy(alpha = 0.15f),
        todayDateBorderColor = MaterialTheme.coloresApp.primario,
        todayContentColor = MaterialTheme.coloresApp.primario
    )

    DatePickerDialog(
        onDismissRequest = onCancelar,
        confirmButton = {
            TextButton(
                enabled = estado.selectedStartDateMillis != null,
                onClick = {
                    val inicio = estado.selectedStartDateMillis ?: return@TextButton
                    // Sin fin elegido = un solo día
                    val fin = estado.selectedEndDateMillis ?: inicio
                    onConfirmar(
                        RangoFechas.crear(
                            DateUtils.millisDatePickerAFecha(inicio),
                            DateUtils.millisDatePickerAFecha(fin)
                        )
                    )
                }
            ) { Text("Aceptar", color = MaterialTheme.coloresApp.primario) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar", color = MaterialTheme.coloresApp.textoSecundario) }
        },
        colors = colores
    ) {
        DateRangePicker(
            state = estado,
            showModeToggle = false,
            colors = colores,
            title = {
                Text(
                    "Elige el rango (toca dos veces el mismo día para uno solo)",
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)
                )
            },
            headline = {
                EncabezadoRango(
                    inicioMillis = estado.selectedStartDateMillis,
                    finMillis = estado.selectedEndDateMillis
                )
            },
            modifier = Modifier.weight(1f)
        )
    }
}
