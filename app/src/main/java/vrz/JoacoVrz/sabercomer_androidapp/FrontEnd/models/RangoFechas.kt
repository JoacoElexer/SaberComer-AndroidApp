package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models

import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.DateUtils
import java.time.LocalDate

// Rango de días para filtrar historiales. Si desde == hasta, es un solo día.
// Los dos extremos están incluidos.
data class RangoFechas(
    val desde: LocalDate,
    val hasta: LocalDate
) {
    val esUnSoloDia: Boolean get() = desde == hasta

    // Compara el día del registro en hora de México
    fun contiene(fechaIso: String?): Boolean {
        val dia = DateUtils.isoAFechaLocal(fechaIso).takeIf { it.isNotEmpty() } ?: return false
        val fecha = LocalDate.parse(dia)
        return !fecha.isBefore(desde) && !fecha.isAfter(hasta)
    }

    companion object {
        // Ordena los extremos por si llegan al revés
        fun crear(a: LocalDate, b: LocalDate): RangoFechas =
            if (a.isAfter(b)) RangoFechas(b, a) else RangoFechas(a, b)
    }
}
