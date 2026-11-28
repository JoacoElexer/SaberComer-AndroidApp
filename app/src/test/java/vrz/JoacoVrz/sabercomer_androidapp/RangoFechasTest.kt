package vrz.JoacoVrz.sabercomer_androidapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.RangoFechas
import java.time.LocalDate

class RangoFechasTest {

    private val octubre = RangoFechas(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31))

    @Test
    fun incluyeLosDosExtremos() {
        assertTrue(octubre.contiene("2026-10-01T06:00:00.000Z"))
        assertTrue(octubre.contiene("2026-10-31T06:00:00.000Z"))
    }

    @Test
    fun excluyeFueraDelRango() {
        assertFalse(octubre.contiene("2026-09-30T06:00:00.000Z"))
        assertFalse(octubre.contiene("2026-11-01T06:00:00.000Z"))
    }

    @Test
    fun comparaEnHoraDeMexico() {
        // 31 oct 22:30 en México = 1 nov 04:30 UTC: sigue siendo octubre
        assertTrue(octubre.contiene("2026-11-01T04:30:00.000Z"))
        // 30 sep 23:00 en México = 1 oct 05:00 UTC: todavía es septiembre
        assertFalse(octubre.contiene("2026-10-01T05:00:00.000Z"))
    }

    @Test
    fun unSoloDia() {
        val dia = LocalDate.of(2026, 10, 15)
        val rango = RangoFechas(dia, dia)
        assertTrue(rango.esUnSoloDia)
        assertTrue(rango.contiene("2026-10-15T06:00:00.000Z"))
        assertTrue(rango.contiene("2026-10-16T05:59:00.000Z")) // 23:59 del 15 en México
        assertFalse(rango.contiene("2026-10-16T06:00:00.000Z"))
        assertFalse(rango.contiene("2026-10-14T06:00:00.000Z"))
    }

    @Test
    fun fechaVaciaOInvalida_noSeIncluye() {
        assertFalse(octubre.contiene(null))
        assertFalse(octubre.contiene(""))
        assertFalse(octubre.contiene("basura"))
    }

    @Test
    fun crear_ordenaLosExtremos() {
        val rango = RangoFechas.crear(LocalDate.of(2026, 10, 31), LocalDate.of(2026, 10, 1))
        assertEquals(LocalDate.of(2026, 10, 1), rango.desde)
        assertEquals(LocalDate.of(2026, 10, 31), rango.hasta)
    }
}
