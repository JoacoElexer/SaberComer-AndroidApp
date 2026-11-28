package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models

// Modelo de registro de medidas que usa la app.
// Lo que llega de la API es RecordMedidasDto (BackEnd/dto) y se convierte con aRecordMedidas().
data class RecordMedidas(
    val id: String,            // UUID del registro ("" si es nuevo)
    val pacienteId: String,    // UUID de la ficha del paciente
    val fecha: String,         // ISO desde la API, "AAAA-MM-DD" al enviar
    val medidas: MedidasCorporales?,
    val observaciones: String?
)

// Medidas en cm
data class MedidasCorporales(
    val busto: Double?,
    val abdomenAlto: Double?,
    val ombligo: Double?,
    val cadera: Double?
)
