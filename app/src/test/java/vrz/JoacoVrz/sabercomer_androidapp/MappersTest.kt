package vrz.JoacoVrz.sabercomer_androidapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.ControlClinicoDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.PacienteDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.RecordMedidasDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.UsuarioDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers.aControlClinico
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers.aPaciente
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers.aRecordMedidas
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers.aRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers.aUsuario
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.ControlDePeso

class MappersTest {

    // ===== USUARIO ===== //
    @Test
    fun usuario_valoresNulos_usanDefaults() {
        val usuario = UsuarioDto("u-1", "ana", "ana@ejemplo.com", null, null, null, null, null).aUsuario()
        assertEquals("user", usuario.rol)
        assertEquals("pendiente", usuario.estado)
        assertFalse(usuario.protegido)
        assertFalse(usuario.esAdmin)
    }

    @Test
    fun usuario_adminYDevSonAdmin() {
        assertTrue(UsuarioDto("1", "a", "a@a.com", "admin", "activo", false, null, null).aUsuario().esAdmin)
        assertTrue(UsuarioDto("2", "d", "d@d.com", "dev", "activo", true, null, null).aUsuario().esAdmin)
    }

    // ===== PACIENTE ===== //
    private fun pacienteDto(
        telefono: String? = "5512345678",
        ahfDm: Boolean? = true,
        apnpOh: Boolean? = null,
        cdpPesoInicio: Double? = 82.5,
        cdpEstatura: Double? = 1.62
    ) = PacienteDto(
        id = "p-1", nombre = "María", telefono = telefono,
        fechaNacimiento = "1988-03-14T06:00:00.000Z", fechaInicio = "2026-10-16T04:30:00.000Z",
        direccion = "Calle 1", ciudad = "CDMX", ocupacion = "Docente", notasAdicionales = null,
        ahfHta = false, ahfDm = ahfDm, ahfCa = null, ahfTiroides = null, ahfCardiopatias = null, ahfOtros = "Ninguno",
        apnpTabaquismo = true, apnpDrogas = false, apnpOh = apnpOh,
        appEnfermedades = "Ninguna", appTraumaticos = "Ninguno", appQuirurgicos = "Apendicitis",
        appAlergiaMeds = "Ninguna", appAlergiaAlim = "Mariscos",
        agoG = "2", agoP = "1", agoC = "1", agoA = "0", agoFur = "", agoOtros = "",
        cdpAntecedentes = "Dieta keto", cdpPesoInicio = cdpPesoInicio, cdpPesoIdeal = 65.0,
        cdpSuIdeal = 70.0, cdpEstatura = cdpEstatura,
        createdAt = null, updatedAt = null
    )

    @Test
    fun paciente_aplanadoASecciones() {
        val p = pacienteDto().aPaciente()
        assertEquals("p-1", p.id)
        assertEquals(true, p.ahf?.dm)
        assertEquals(false, p.ahf?.ca)            // null -> false
        assertEquals(true, p.apnp?.tabaquismo)
        assertEquals(false, p.apnp?.oh)           // null -> false
        assertEquals("Apendicitis", p.app?.antecedentesQuirurgicos)
        assertEquals("Mariscos", p.app?.alergiasAlimentos)
        assertEquals("2", p.ago?.g)
        assertEquals(82.5, p.cdp?.pesoInicio)
        assertEquals("Dieta keto", p.cdp?.antecedentesTratamientosCP)
    }

    @Test
    fun paciente_fechasEnHoraDeMexico() {
        val p = pacienteDto().aPaciente()
        assertEquals("1988-03-14", p.fechaNacimiento)
        assertEquals("2026-10-15", p.fechaInicio)   // registro de la noche, no pasa al 16
    }

    @Test
    fun paciente_idaYVuelta_conservaLosCampos() {
        val body = pacienteDto().aPaciente().aRequestDto()
        assertEquals("María", body.nombre)
        assertEquals("1988-03-14", body.fechaNacimiento)
        assertEquals(true, body.ahfDm)
        assertEquals(true, body.apnpTabaquismo)
        assertEquals("Apendicitis", body.appQuirurgicos)
        assertEquals("Mariscos", body.appAlergiaAlim)
        assertEquals(82.5, body.cdpPesoInicio)
        assertEquals(1.62, body.cdpEstatura)
    }

    @Test
    fun paciente_telefonoSoloDigitos() {
        val body = pacienteDto(telefono = "55 1234-5678").aPaciente().aRequestDto()
        assertEquals("5512345678", body.telefono)
    }

    @Test
    fun paciente_telefonoSinDigitos_noSeEnvia() {
        assertNull(pacienteDto(telefono = " - ").aPaciente().aRequestDto().telefono)
    }

    @Test
    fun paciente_pesosEnCero_seEnvianComoSinDato() {
        val paciente = pacienteDto().aPaciente().copy(cdp = ControlDePeso())  // defaults 0.0
        val body = paciente.aRequestDto()
        assertNull(body.cdpPesoInicio)
        assertNull(body.cdpPesoIdeal)
        assertNull(body.cdpEstatura)
        assertNull(body.cdpSuIdeal)
    }

    @Test
    fun paciente_fechaVacia_noSeEnvia() {
        val body = pacienteDto().aPaciente().copy(fechaNacimiento = "  ").aRequestDto()
        assertNull(body.fechaNacimiento)
    }

    // ===== CONTROL CLÍNICO ===== //
    @Test
    fun control_opcionesSeAgrupanYVuelvenAAplanarse() {
        val dto = ControlClinicoDto(
            id = "c-1", pacienteId = "p-1", fecha = "2026-10-15T06:00:00.000Z", peso = 79.6,
            calificacion = 9, tx = "", guia = "", observaciones = "Buen avance",
            mesoterapia = true, acupuntura = null, ejercicios = false, agua = true,
            createdAt = null, updatedAt = null
        )
        val control = dto.aControlClinico()
        assertEquals("c-1", control.id)
        assertEquals("p-1", control.pacienteId)
        assertEquals(true, control.opcionesControl?.mesoterapia)
        assertEquals(false, control.opcionesControl?.acupuntura)   // null -> false

        val body = control.copy(fecha = "2026-10-15").aRequestDto()
        assertEquals("2026-10-15", body.fecha)
        assertEquals(79.6, body.peso)
        assertEquals(9, body.calificacion)
        assertEquals(true, body.agua)
        assertEquals(false, body.ejercicios)
    }

    // ===== RECORD DE MEDIDAS ===== //
    @Test
    fun medidas_seAgrupanYVuelvenAAplanarse() {
        val dto = RecordMedidasDto(
            id = "m-1", pacienteId = "p-1", fecha = "2026-10-15T06:00:00.000Z",
            busto = 95.0, abdomenAlto = 88.0, ombligo = null, cadera = 102.5,
            observaciones = "", createdAt = null, updatedAt = null
        )
        val registro = dto.aRecordMedidas()
        assertEquals("m-1", registro.id)
        assertEquals(95.0, registro.medidas?.busto)
        assertNull(registro.medidas?.ombligo)

        val body = registro.aRequestDto()
        assertEquals(102.5, body.cadera)
        assertNull(body.ombligo)
    }
}
