package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models

// Modelo de control clínico que usa la app.
// Lo que llega de la API es ControlClinicoDto (BackEnd/dto) y se convierte con aControlClinico().
data class ControlClinico(
    val id: String,            // UUID del control ("" si es nuevo)
    val pacienteId: String,    // UUID de la ficha del paciente
    val fecha: String,         // ISO desde la API, "AAAA-MM-DD" al enviar
    val peso: Double?,
    val tx: String?,
    val guia: String?,
    val observaciones: String?,
    val calificacion: Int?,    // 0 a 10
    val opcionesControl: OpcionesControl?
)

data class OpcionesControl(
    val mesoterapia: Boolean = false,
    val acupuntura: Boolean = false,
    val ejercicios: Boolean = false,
    val agua: Boolean = false
)
