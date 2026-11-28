package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components

import vrz.JoacoVrz.sabercomer_androidapp.ui.theme.coloresApp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ConfirmacionDialog(
    titulo: String,
    mensaje: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    textoConfirmar: String = "Eliminar",
    icono: ImageVector = Icons.Default.Delete
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        icon = {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = MaterialTheme.coloresApp.peligro
            )
        },
        title = {
            Text(text = titulo, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.coloresApp.texto)
        },
        text = {
            Text(text = mensaje, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.coloresApp.texto)
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmar,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.coloresApp.peligro)
            ) {
                Text(textoConfirmar, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar", color = MaterialTheme.coloresApp.primario, fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.coloresApp.superficie
    )
}