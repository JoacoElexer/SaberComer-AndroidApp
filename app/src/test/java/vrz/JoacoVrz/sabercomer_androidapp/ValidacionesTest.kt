package vrz.JoacoVrz.sabercomer_androidapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.ControlDePeso
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Paciente
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Validaciones
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Validaciones.Campo
import java.time.LocalDate

class ValidacionesTest {

    private val hoy = LocalDate.of(2026, 11, 28)

    // ===== CONTRASEÑA ===== //
    @Test
    fun passwordValida() {
        assertNull(Validaciones.validarPassword("Clave2026"))
        assertNull(Validaciones.validarPassword("abcdefg1"))      // exactamente 8
    }

    @Test
    fun passwordCorta() {
        assertNotNull(Validaciones.validarPassword("abc123"))
        assertNotNull(Validaciones.validarPassword("abcdef1"))    // 7
    }

    @Test
    fun passwordSinNumeroOSinLetra() {
        assertNotNull(Validaciones.validarPassword("soloLetras"))
        assertNotNull(Validaciones.validarPassword("12345678"))
    }

    @Test
    fun passwordDe72BytesEsValida_de73No() {
        assertNull(Validaciones.validarPassword("a1" + "x".repeat(70)))      // 72 bytes
        assertNotNull(Validaciones.validarPassword("a1" + "x".repeat(71)))   // 73 bytes
    }

    @Test
    fun passwordCuentaBytesNoCaracteres() {
        // "ñ" ocupa 2 bytes: 37 ñ + "a1" = 76 bytes aunque sean 39 caracteres
        assertNotNull(Validaciones.validarPassword("a1" + "ñ".repeat(37)))
    }

    // ===== CORREO Y USUARIO ===== //
    @Test
    fun correo() {
        assertNull(Validaciones.validarCorreo("ana@ejemplo.com"))
        assertNull(Validaciones.validarCorreo("  ana@ejemplo.com.mx "))
        assertNotNull(Validaciones.validarCorreo(""))
        assertNotNull(Validaciones.validarCorreo("ana@ejemplo"))
        assertNotNull(Validaciones.validarCorreo("ana ejemplo@correo.com"))
        assertNotNull(Validaciones.validarCorreo("@correo.com"))
    }

    @Test
    fun usuario() {
        assertNull(Validaciones.validarUsuario("ana"))
        assertNotNull(Validaciones.validarUsuario("   "))
        assertNotNull(Validaciones.validarUsuario("a".repeat(51)))
    }

    // ===== CAMPOS ===== //
    @Test
    fun aDecimal_aceptaComaYPunto() {
        assertEquals(79.5, Validaciones.aDecimal("79,5")!!, 0.0)
        assertEquals(79.5, Validaciones.aDecimal(" 79.5 ")!!, 0.0)
        assertNull(Validaciones.aDecimal(""))
        assertNull(Validaciones.aDecimal("abc"))
    }

    @Test
    fun telefono() {
        assertNull(Validaciones.validarTelefono("5512345678"))
        assertNull(Validaciones.validarTelefono("55 1234-5678"))
        assertNull(Validaciones.validarTelefono("+52 (55) 1234 5678"))
        assertNotNull(Validaciones.validarTelefono(""))
        assertNotNull(Validaciones.validarTelefono(null))
        assertNotNull(Validaciones.validarTelefono("1234"))
        assertNotNull(Validaciones.validarTelefono("55a1234567"))
        assertNotNull(Validaciones.validarTelefono("1".repeat(16)))
    }

    @Test
    fun fechaNacimiento() {
        assertNull(Validaciones.validarFechaNacimiento("1988-03-14", hoy))
        assertNull(Validaciones.validarFechaNacimiento("2026-11-28", hoy))     // hoy
        assertNotNull(Validaciones.validarFechaNacimiento("", hoy))
        assertNotNull(Validaciones.validarFechaNacimiento("2026-11-29", hoy))  // futura
        assertNotNull(Validaciones.validarFechaNacimiento("1850-01-01", hoy))  // más de 120 años
        assertNotNull(Validaciones.validarFechaNacimiento("14/03/1988", hoy))  // formato inválido
    }

    @Test
    fun estatura_enMetros() {
        assertNull(Validaciones.validarEstatura(1.62))
        assertNull(Validaciones.validarEstatura(null))
        assertNull(Validaciones.validarEstatura(0.0))                           // sin dato
        assertEquals(
            "La estatura va en metros, por ejemplo 1.62.",
            Validaciones.validarEstatura(162.0)
        )
        assertNotNull(Validaciones.validarEstatura(0.3))
    }

    @Test
    fun peso() {
        assertNull(Validaciones.validarPeso(79.6))
        assertNull(Validaciones.validarPeso(null))
        assertNotNull(Validaciones.validarPeso(5.0))
        assertNotNull(Validaciones.validarPeso(796.0))   // se le fue el punto
    }

    // ===== FORMULARIOS ===== //
    private fun paciente(
        nombre: String = "María",
        telefono: String? = "5512345678",
        fechaNacimiento: String = "1988-03-14",
        cdp: ControlDePeso? = ControlDePeso()
    ) = Paciente(
        id = "p-1", nombre = nombre, telefono = telefono,
        fechaNacimiento = fechaNacimiento, fechaInicio = "2026-11-28", cdp = cdp
    )

    @Test
    fun pacienteValido_sinErrores() {
        assertTrue(Validaciones.validarPaciente(paciente(), hoy).isEmpty())
    }

    @Test
    fun pacienteVacio_marcaLosObligatorios() {
        val errores = Validaciones.validarPaciente(paciente(nombre = "", telefono = "", fechaNacimiento = ""), hoy)
        assertTrue(Campo.NOMBRE in errores)
        assertTrue(Campo.TELEFONO in errores)
        assertTrue(Campo.FECHA_NACIMIENTO in errores)
    }

    @Test
    fun paciente_estaturaEnCentimetros_seMarca() {
        val errores = Validaciones.validarPaciente(paciente(cdp = ControlDePeso(estatura = 162.0)), hoy)
        assertEquals(setOf(Campo.ESTATURA), errores.keys)
    }

    @Test
    fun control() {
        assertTrue(Validaciones.validarControl("2026-11-28", "79,6", hoy).isEmpty())
        assertTrue(Validaciones.validarControl("2026-11-28", "", hoy).isEmpty())   // peso opcional
        assertTrue(Campo.FECHA in Validaciones.validarControl("", "79", hoy))
        assertTrue(Campo.FECHA in Validaciones.validarControl("2026-12-01", "79", hoy))
        assertTrue(Campo.PESO in Validaciones.validarControl("2026-11-28", "abc", hoy))
        assertTrue(Campo.PESO in Validaciones.validarControl("2026-11-28", "796", hoy))
    }

    @Test
    fun medidas() {
        assertTrue(Validaciones.validarMedidas("2026-11-28", "95", "", "", "", hoy).isEmpty())
        assertTrue(Campo.MEDIDAS in Validaciones.validarMedidas("2026-11-28", "", "", "", "", hoy))
        val errores = Validaciones.validarMedidas("2026-11-28", "95", "x", "", "1020", hoy)
        assertTrue(Campo.ABDOMEN_ALTO in errores)
        assertTrue(Campo.CADERA in errores)
        assertFalse(Campo.MEDIDAS in errores)   // ya hay errores concretos, no se repite
    }
}
