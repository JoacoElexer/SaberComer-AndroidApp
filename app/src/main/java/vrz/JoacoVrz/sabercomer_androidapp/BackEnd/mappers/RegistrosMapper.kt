package vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers

import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.ControlClinicoDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.ControlClinicoRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.RecordMedidasDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.RecordMedidasRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.ControlClinico
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.MedidasCorporales
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.OpcionesControl
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.RecordMedidas

// ===== CONTROL CLÍNICO ===== //
fun ControlClinicoDto.aControlClinico(): ControlClinico = ControlClinico(
    id = id,
    pacienteId = pacienteId,
    fecha = fecha ?: "",
    peso = peso,
    tx = tx,
    guia = guia,
    observaciones = observaciones,
    calificacion = calificacion,
    opcionesControl = OpcionesControl(
        mesoterapia = mesoterapia ?: false,
        acupuntura = acupuntura ?: false,
        ejercicios = ejercicios ?: false,
        agua = agua ?: false
    )
)

fun ControlClinico.aRequestDto(): ControlClinicoRequestDto = ControlClinicoRequestDto(
    fecha = fecha.trim().takeIf { it.isNotEmpty() },
    peso = peso,
    calificacion = calificacion,
    tx = tx,
    guia = guia,
    observaciones = observaciones,
    mesoterapia = opcionesControl?.mesoterapia ?: false,
    acupuntura = opcionesControl?.acupuntura ?: false,
    ejercicios = opcionesControl?.ejercicios ?: false,
    agua = opcionesControl?.agua ?: false
)

// ===== RECORD DE MEDIDAS ===== //
fun RecordMedidasDto.aRecordMedidas(): RecordMedidas = RecordMedidas(
    id = id,
    pacienteId = pacienteId,
    fecha = fecha ?: "",
    medidas = MedidasCorporales(
        busto = busto,
        abdomenAlto = abdomenAlto,
        ombligo = ombligo,
        cadera = cadera
    ),
    observaciones = observaciones
)

fun RecordMedidas.aRequestDto(): RecordMedidasRequestDto = RecordMedidasRequestDto(
    fecha = fecha.trim().takeIf { it.isNotEmpty() },
    busto = medidas?.busto,
    abdomenAlto = medidas?.abdomenAlto,
    ombligo = medidas?.ombligo,
    cadera = medidas?.cadera,
    observaciones = observaciones
)
