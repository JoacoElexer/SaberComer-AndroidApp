package vrz.JoacoVrz.sabercomer_androidapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

// Esquemas de Material3 armados con la paleta de la app (los componentes que no tienen
// colores explícitos, como partes del DatePicker o el Slider, también siguen el modo).
// NO se usa dynamicColor: los colores de marca no deben cambiar según el fondo de pantalla.
private val LightColorScheme = lightColorScheme(
    primary = ColoresClaros.primario,
    onPrimary = ColoresClaros.sobrePrimario,
    secondary = ColoresClaros.encabezadoFin,
    background = ColoresClaros.fondo,
    onBackground = ColoresClaros.texto,
    surface = ColoresClaros.superficie,
    onSurface = ColoresClaros.texto,
    surfaceVariant = ColoresClaros.divisor,
    onSurfaceVariant = ColoresClaros.textoSecundario,
    surfaceContainerHigh = ColoresClaros.superficie,
    surfaceContainerLow = ColoresClaros.superficie,
    outline = ColoresClaros.borde,
    outlineVariant = ColoresClaros.divisor,
    error = ColoresClaros.peligro
)

private val DarkColorScheme = darkColorScheme(
    primary = ColoresOscuros.primario,
    onPrimary = ColoresOscuros.sobrePrimario,
    secondary = ColoresOscuros.encabezadoFin,
    background = ColoresOscuros.fondo,
    onBackground = ColoresOscuros.texto,
    surface = ColoresOscuros.superficie,
    onSurface = ColoresOscuros.texto,
    surfaceVariant = ColoresOscuros.divisor,
    onSurfaceVariant = ColoresOscuros.textoSecundario,
    surfaceContainerHigh = ColoresOscuros.superficie,
    surfaceContainerLow = ColoresOscuros.superficie,
    outline = ColoresOscuros.borde,
    outlineVariant = ColoresOscuros.divisor,
    error = ColoresOscuros.peligro
)

/**
 * Tema de la app: sigue el modo claro u oscuro de Android.
 */
@Composable
fun SaberComerAndroidAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colores = if (darkTheme) ColoresOscuros else ColoresClaros
    val esquema = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalColoresApp provides colores) {
        MaterialTheme(
            colorScheme = esquema,
            typography = Typography,
            content = content
        )
    }
}
