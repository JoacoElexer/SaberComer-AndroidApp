package vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto

// ===== CONTROL CLÍNICO ===== //
// Tal como lo devuelve la API (campos planos)
data class ControlClinicoDto(
    val id: String,
    val pacienteId: String,
    val fecha: String?,             // ISO en UTC
    val peso: Double?,              // kg
    val calificacion: Int?,         // 0 a 10
    val tx: String?,
    val guia: String?,
    val observaciones: String?,
    val mesoterapia: Boolean?,
    val acupuntura: Boolean?,
    val ejercicios: Boolean?,
    val agua: Boolean?,
    val createdAt: String?,
    val updatedAt: String?
)

// Body para POST /controlClinico/:idFicha y PATCH /controlClinico/:id
// (el pacienteId lo toma la API de la URL; los null no se envían)
data class ControlClinicoRequestDto(
    val fecha: String?,             // "AAAA-MM-DD"
    val peso: Double?,
    val calificacion: Int?,
    val tx: String?,
    val guia: String?,
    val observaciones: String?,
    val mesoterapia: Boolean?,
    val acupuntura: Boolean?,
    val ejercicios: Boolean?,
    val agua: Boolean?
)

// ===== RECORD DE MEDIDAS ===== //
data class RecordMedidasDto(
    val id: String,
    val pacienteId: String,
    val fecha: String?,             // ISO en UTC
    val busto: Double?,             // cm
    val abdomenAlto: Double?,
    val ombligo: Double?,
    val cadera: Double?,
    val observaciones: String?,
    val createdAt: String?,
    val updatedAt: String?
)

// Body para POST /recordMedidas/:idFicha y PATCH /recordMedidas/:id
data class RecordMedidasRequestDto(
    val fecha: String?,             // "AAAA-MM-DD"
    val busto: Double?,
    val abdomenAlto: Double?,
    val ombligo: Double?,
    val cadera: Double?,
    val observaciones: String?
)
