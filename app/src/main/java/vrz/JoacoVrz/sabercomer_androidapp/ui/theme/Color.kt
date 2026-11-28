package vrz.JoacoVrz.sabercomer_androidapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ===== Colores de marca ===== //
val AzulMarca = Color(0xFF006192)
val CelesteMarca = Color(0xFF5ABDEF)
val AzulBotonInicio = Color(0xFF396BC2)
val AzulBotonFin = Color(0xFF2153A7)
val RojoPeligro = Color(0xFFD32F2F)

/**
 * Paleta semántica de la app. Las pantallas usan estos nombres en lugar de colores fijos
 * (Color.White, Color.Black...), así cambian solos entre modo claro y oscuro.
 * Se lee con MaterialTheme.coloresApp.
 */
data class ColoresApp(
    val fondo: Color,              // fondo de las pantallas
    val superficie: Color,         // tarjetas, diálogos, sheets, campos de texto
    val texto: Color,              // texto principal
    val textoSecundario: Color,    // etiquetas, ayudas, texto gris
    val borde: Color,              // bordes de campos y chips
    val divisor: Color,            // líneas separadoras
    val primario: Color,           // botones, chips seleccionados, acentos, enlaces
    val sobrePrimario: Color,      // texto e íconos encima de primario
    val peligro: Color,            // eliminar, rechazar, cerrar sesión, errores
    val encabezadoInicio: Color,   // degradado del encabezado (arriba)
    val encabezadoFin: Color,      // degradado del encabezado (abajo) y fondo detrás de la esquina redondeada
    val fondoAcceso: Color,        // panel oscuro de login y registro
    val campoAcceso: Color,        // fondo de los campos de login y registro
    val textoCampoAcceso: Color,   // texto de los campos de login y registro
    val enlace: Color              // "registrate", "Inicia sesión"
)

val ColoresClaros = ColoresApp(
    fondo = Color.White,
    superficie = Color.White,
    texto = Color.Black,
    textoSecundario = Color(0xFF6B6B6B),
    borde = Color(0xFFC8C8C8),
    divisor = Color(0xFFEEEEEE),
    primario = AzulMarca,
    sobrePrimario = Color.White,
    peligro = RojoPeligro,
    encabezadoInicio = AzulMarca,
    encabezadoFin = CelesteMarca,
    fondoAcceso = Color(0xFF292929),
    campoAcceso = Color(0xFFF5F5F5),
    textoCampoAcceso = Color.Black,
    enlace = AzulBotonFin
)

val ColoresOscuros = ColoresApp(
    fondo = Color(0xFF121417),
    superficie = Color(0xFF1E2226),
    texto = Color(0xFFE8EAED),
    textoSecundario = Color(0xFFA6ABB2),
    borde = Color(0xFF3C4248),
    divisor = Color(0xFF2C3136),
    primario = Color(0xFF2E86B8),      // azul de marca más claro para leerse sobre fondo oscuro
    sobrePrimario = Color.White,
    peligro = Color(0xFFEF6B6B),
    encabezadoInicio = Color(0xFF003A57),
    encabezadoFin = Color(0xFF1B5F82),
    fondoAcceso = Color(0xFF1A1C1F),
    campoAcceso = Color(0xFF2A2E33),
    textoCampoAcceso = Color(0xFFE8EAED),
    enlace = Color(0xFF6FB3E8)
)

val LocalColoresApp = staticCompositionLocalOf { ColoresClaros }

// Acceso desde cualquier composable: MaterialTheme.coloresApp.texto
val MaterialTheme.coloresApp: ColoresApp
    @Composable
    @ReadOnlyComposable
    get() = LocalColoresApp.current
