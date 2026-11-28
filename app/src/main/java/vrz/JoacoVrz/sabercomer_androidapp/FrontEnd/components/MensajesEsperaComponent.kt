package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components

import vrz.JoacoVrz.sabercomer_androidapp.ui.theme.coloresApp
import androidx.compose.material3.MaterialTheme
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import kotlinx.coroutines.delay

// Frases cortas para que la espera se sienta acompañada
private val MENSAJES_ESPERA = listOf(
    "Conectando con el servidor…",
    "Trabajando en eso…",
    "Despertando al servidor…",
    "Revisando tus datos…",
    "Un momento, casi listo…",
    "Preparando todo…",
    "Estableciendo una conexión segura…",
    "Esto puede tardar unos segundos…",
    "Sigue en camino…",
    "Afinando los últimos detalles…"
)

/**
 * Mensajes discretos que van cambiando mientras [activo] es true.
 * Ocupa siempre la misma altura para que la pantalla no salte al aparecer.
 */
@Composable
fun MensajesDeEspera(
    activo: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.coloresApp.textoSecundario
) {
    var mensaje by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(activo) {
        if (!activo) {
            mensaje = null
            return@LaunchedEffect
        }
        // Una pequeña pausa: si la respuesta es rápida, no se muestra nada
        delay(800)
        var anterior: String? = null
        while (true) {
            val siguiente = MENSAJES_ESPERA.filter { it != anterior }.random()
            mensaje = siguiente
            anterior = siguiente
            delay(2800)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = mensaje,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "mensajes_espera"
        ) { texto ->
            if (texto != null) {
                Text(
                    text = texto,
                    color = color,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
