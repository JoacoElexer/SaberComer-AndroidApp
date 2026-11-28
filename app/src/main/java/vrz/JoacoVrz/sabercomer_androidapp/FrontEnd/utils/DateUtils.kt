package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    // La clínica trabaja en hora de México; la API guarda "AAAA-MM-DD" como
    // medianoche de ese día en esta zona y responde en UTC.
    val ZONA_CLINICA: ZoneId = ZoneId.of("America/Mexico_City")

    private val localeMx = Locale("es", "MX")

    private val formatter = DateTimeFormatter
        .ofPattern("dd 'de' MMMM 'de' yyyy", localeMx)
        .withZone(ZONA_CLINICA)

    private val formatterCorto = DateTimeFormatter
        .ofPattern("dd/MM/yyyy", localeMx)
        .withZone(ZONA_CLINICA)

    /**
     * Convierte un timestamp ISO 8601 a formato largo.
     * Ejemplo: "2026-01-15T06:00:00.000Z" -> "15 de enero de 2026"
     */
    fun formatearFecha(isoString: String?): String {
        if (isoString.isNullOrBlank()) return "Sin fecha"
        return try {
            val instant = Instant.parse(isoString)
            formatter.format(instant)
        } catch (e: Exception) {
            // Si ya viene como "yyyy-MM-dd" sin hora, lo manejamos también
            try {
                val localDate = LocalDate.parse(isoString)
                localDate.format(DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy", localeMx))
            } catch (e2: Exception) {
                isoString // Si falla todo, mostramos el string original
            }
        }
    }

    /**
     * Convierte un timestamp ISO 8601 a formato corto.
     * Ejemplo: "2026-01-15T06:00:00.000Z" -> "15/01/2026"
     */
    fun formatearFechaCorta(isoString: String?): String {
        if (isoString.isNullOrBlank()) return "Sin fecha"
        return try {
            val instant = Instant.parse(isoString)
            formatterCorto.format(instant)
        } catch (e: Exception) {
            try {
                val localDate = LocalDate.parse(isoString)
                localDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", localeMx))
            } catch (e2: Exception) {
                isoString
            }
        }
    }

    /**
     * Convierte la ISO que manda la API a "AAAA-MM-DD" en la zona de la clínica.
     * Ejemplo: "1988-03-14T06:00:00.000Z" -> "1988-03-14"
     * Si ya viene como "AAAA-MM-DD" la deja igual. Si es null o inválida, devuelve "".
     */
    fun isoAFechaLocal(isoString: String?): String {
        if (isoString.isNullOrBlank()) return ""
        return try {
            Instant.parse(isoString).atZone(ZONA_CLINICA).toLocalDate().toString()
        } catch (e: Exception) {
            try {
                LocalDate.parse(isoString).toString()
            } catch (e2: Exception) {
                ""
            }
        }
    }

    /**
     * Texto corto para un rango de días.
     * Ejemplos: "15 oct 2026" · "1 oct – 31 oct 2026" · "20 dic 2025 – 5 ene 2026"
     */
    fun formatearRango(desde: LocalDate, hasta: LocalDate): String {
        val conAnio = DateTimeFormatter.ofPattern("d MMM yyyy", localeMx)
        val sinAnio = DateTimeFormatter.ofPattern("d MMM", localeMx)
        return when {
            desde == hasta -> desde.format(conAnio)
            desde.year == hasta.year -> "${desde.format(sinAnio)} – ${hasta.format(conAnio)}"
            else -> "${desde.format(conAnio)} – ${hasta.format(conAnio)}"
        }.replace(".", "") // algunos dispositivos escriben "oct."
    }

    /**
     * Convierte un LocalDate a los milisegundos que espera el DatePicker de Material3
     * (medianoche UTC de ese día).
     */
    fun fechaAMillisDatePicker(fecha: LocalDate): Long {
        return fecha.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
    }

    /**
     * Convierte los milisegundos que entrega el DatePicker de Material3
     * (medianoche UTC del día elegido) a LocalDate.
     */
    fun millisDatePickerAFecha(millis: Long): LocalDate {
        return Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
    }
}
