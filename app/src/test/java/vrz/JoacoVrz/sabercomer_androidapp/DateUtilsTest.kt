package vrz.JoacoVrz.sabercomer_androidapp

import org.junit.Assert.assertEquals
import org.junit.Test
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.DateUtils
import java.time.LocalDate

class DateUtilsTest {

    @Test
    fun isoAFechaLocal_medianocheDeMexico_conservaElDia() {
        // La API guarda "1988-03-14" como medianoche en México = 06:00 UTC
        assertEquals("1988-03-14", DateUtils.isoAFechaLocal("1988-03-14T06:00:00.000Z"))
    }

    @Test
    fun isoAFechaLocal_registroDeLaNoche_noPasaAlDiaSiguiente() {
        // 22:30 del 15 de octubre en México ya es 16 de octubre en UTC
        assertEquals("2026-10-15", DateUtils.isoAFechaLocal("2026-10-16T04:30:00.000Z"))
    }

    @Test
    fun isoAFechaLocal_fechaSimple_seQuedaIgual() {
        assertEquals("2026-01-15", DateUtils.isoAFechaLocal("2026-01-15"))
    }

    @Test
    fun isoAFechaLocal_nullVacioOInvalido_devuelveVacio() {
        assertEquals("", DateUtils.isoAFechaLocal(null))
        assertEquals("", DateUtils.isoAFechaLocal(""))
        assertEquals("", DateUtils.isoAFechaLocal("no es fecha"))
    }

    @Test
    fun formatearFechaCorta_usaLaZonaDeMexico() {
        assertEquals("15/10/2026", DateUtils.formatearFechaCorta("2026-10-16T04:30:00.000Z"))
        assertEquals("15/01/2026", DateUtils.formatearFechaCorta("2026-01-15"))
        assertEquals("Sin fecha", DateUtils.formatearFechaCorta(null))
    }

    @Test
    fun datePicker_idaYVuelta_conservaElDia() {
        val fecha = LocalDate.of(2026, 10, 15)
        val millis = DateUtils.fechaAMillisDatePicker(fecha)
        assertEquals(fecha, DateUtils.millisDatePickerAFecha(millis))
    }

    @Test
    fun formatearRango_unSoloDia_noRepiteLaFecha() {
        val dia = LocalDate.of(2026, 10, 15)
        val texto = DateUtils.formatearRango(dia, dia)
        assertEquals(false, texto.contains("–"))
        assertEquals(true, texto.startsWith("15 "))
        assertEquals(true, texto.endsWith("2026"))
    }

    @Test
    fun formatearRango_mismoAnio_muestraElAnioUnaVez() {
        val texto = DateUtils.formatearRango(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31))
        assertEquals(1, Regex("2026").findAll(texto).count())
        assertEquals(true, texto.contains("–"))
    }

    @Test
    fun formatearRango_distintoAnio_muestraLosDosAnios() {
        val texto = DateUtils.formatearRango(LocalDate.of(2025, 12, 20), LocalDate.of(2026, 1, 5))
        assertEquals(true, texto.contains("2025"))
        assertEquals(true, texto.contains("2026"))
    }
}
