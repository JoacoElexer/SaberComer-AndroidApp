package vrz.JoacoVrz.sabercomer_androidapp

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Validaciones

class ValidacionesTest {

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
}
