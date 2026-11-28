package vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers

import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.PacienteDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.PacienteRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.AntecedentesGinecoObstetricos
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.AntecedentesHeredoFamiliares
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.AntecedentesPersonalesNoPatologicos
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.AntecedentesPersonalesPatologicos
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.ControlDePeso
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Paciente
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.DateUtils

// API (plano) -> app (con secciones).
// Las fechas de calendario se convierten a "AAAA-MM-DD" en la zona de la clínica,
// así se muestran y se editan sin que cambie el día.
fun PacienteDto.aPaciente(): Paciente = Paciente(
    id = id,
    nombre = nombre,
    direccion = direccion,
    ciudad = ciudad,
    telefono = telefono,
    fechaNacimiento = DateUtils.isoAFechaLocal(fechaNacimiento),
    fechaInicio = DateUtils.isoAFechaLocal(fechaInicio),
    ocupacion = ocupacion,
    ahf = AntecedentesHeredoFamiliares(
        hta = ahfHta ?: false,
        dm = ahfDm ?: false,
        ca = ahfCa ?: false,
        tiroides = ahfTiroides ?: false,
        cardiopatias = ahfCardiopatias ?: false,
        ahfOtros = ahfOtros
    ),
    apnp = AntecedentesPersonalesNoPatologicos(
        tabaquismo = apnpTabaquismo ?: false,
        drogas = apnpDrogas ?: false,
        oh = apnpOh ?: false
    ),
    app = AntecedentesPersonalesPatologicos(
        enfermedadesPadecidas = appEnfermedades,
        antecedentesTraumaticos = appTraumaticos,
        antecedentesQuirurgicos = appQuirurgicos,
        alergiasMedicamentos = appAlergiaMeds,
        alergiasAlimentos = appAlergiaAlim
    ),
    ago = AntecedentesGinecoObstetricos(
        g = agoG,
        p = agoP,
        c = agoC,
        a = agoA,
        fur = agoFur,
        agoOtros = agoOtros
    ),
    cdp = ControlDePeso(
        antecedentesTratamientosCP = cdpAntecedentes,
        pesoInicio = cdpPesoInicio,
        pesoIdeal = cdpPesoIdeal,
        estatura = cdpEstatura,
        suIdeal = cdpSuIdeal
    ),
    notasAdicionales = notasAdicionales
)

// App (con secciones) -> body plano para crear o actualizar
fun Paciente.aRequestDto(): PacienteRequestDto = PacienteRequestDto(
    nombre = nombre.trim(),
    telefono = telefono?.filter { it.isDigit() }?.takeIf { it.isNotEmpty() },
    fechaNacimiento = fechaNacimiento.trim().takeIf { it.isNotEmpty() },
    fechaInicio = fechaInicio.trim().takeIf { it.isNotEmpty() },
    direccion = direccion,
    ciudad = ciudad,
    ocupacion = ocupacion,
    notasAdicionales = notasAdicionales,

    ahfHta = ahf?.hta,
    ahfDm = ahf?.dm,
    ahfCa = ahf?.ca,
    ahfTiroides = ahf?.tiroides,
    ahfCardiopatias = ahf?.cardiopatias,
    ahfOtros = ahf?.ahfOtros,

    apnpTabaquismo = apnp?.tabaquismo,
    apnpDrogas = apnp?.drogas,
    apnpOh = apnp?.oh,

    appEnfermedades = app?.enfermedadesPadecidas,
    appTraumaticos = app?.antecedentesTraumaticos,
    appQuirurgicos = app?.antecedentesQuirurgicos,
    appAlergiaMeds = app?.alergiasMedicamentos,
    appAlergiaAlim = app?.alergiasAlimentos,

    agoG = ago?.g,
    agoP = ago?.p,
    agoC = ago?.c,
    agoA = ago?.a,
    agoFur = ago?.fur,
    agoOtros = ago?.agoOtros,

    cdpAntecedentes = cdp?.antecedentesTratamientosCP,
    // 0.0 es el valor por defecto del formulario: se envía como "sin dato"
    cdpPesoInicio = cdp?.pesoInicio?.takeIf { it > 0 },
    cdpPesoIdeal = cdp?.pesoIdeal?.takeIf { it > 0 },
    cdpSuIdeal = cdp?.suIdeal?.takeIf { it > 0 },
    cdpEstatura = cdp?.estatura?.takeIf { it > 0 }
)
