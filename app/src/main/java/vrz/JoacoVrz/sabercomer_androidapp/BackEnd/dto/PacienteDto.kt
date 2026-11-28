package vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto

// Ficha de paciente tal como la devuelve la API (todos los campos planos)
data class PacienteDto(
    val id: String,
    val nombre: String,
    val telefono: String?,
    val fechaNacimiento: String?,   // ISO en UTC
    val fechaInicio: String?,       // ISO en UTC
    val direccion: String?,
    val ciudad: String?,
    val ocupacion: String?,
    val notasAdicionales: String?,

    // Antecedentes heredofamiliares (AHF)
    val ahfHta: Boolean?,
    val ahfDm: Boolean?,
    val ahfCa: Boolean?,
    val ahfTiroides: Boolean?,
    val ahfCardiopatias: Boolean?,
    val ahfOtros: String?,

    // Antecedentes personales no patológicos (APNP)
    val apnpTabaquismo: Boolean?,
    val apnpDrogas: Boolean?,
    val apnpOh: Boolean?,

    // Antecedentes personales patológicos (APP)
    val appEnfermedades: String?,
    val appTraumaticos: String?,
    val appQuirurgicos: String?,
    val appAlergiaMeds: String?,
    val appAlergiaAlim: String?,

    // Antecedentes gineco-obstétricos (AGO)
    val agoG: String?,
    val agoP: String?,
    val agoC: String?,
    val agoA: String?,
    val agoFur: String?,
    val agoOtros: String?,

    // Control de peso (CDP)
    val cdpAntecedentes: String?,
    val cdpPesoInicio: Double?,
    val cdpPesoIdeal: Double?,
    val cdpSuIdeal: Double?,
    val cdpEstatura: Double?,       // metros, ej. 1.62

    val createdAt: String?,
    val updatedAt: String?
)

// Body para POST /fichaPacientes y PATCH /fichaPacientes/:id.
// No lleva id, createdAt ni updatedAt. Los campos null no se envían (Gson los omite),
// así que en un PATCH un null significa "no cambiar".
data class PacienteRequestDto(
    val nombre: String?,
    val telefono: String?,          // solo dígitos
    val fechaNacimiento: String?,   // "AAAA-MM-DD", sin convertir a ISO
    val fechaInicio: String?,       // "AAAA-MM-DD"
    val direccion: String?,
    val ciudad: String?,
    val ocupacion: String?,
    val notasAdicionales: String?,

    val ahfHta: Boolean?,
    val ahfDm: Boolean?,
    val ahfCa: Boolean?,
    val ahfTiroides: Boolean?,
    val ahfCardiopatias: Boolean?,
    val ahfOtros: String?,

    val apnpTabaquismo: Boolean?,
    val apnpDrogas: Boolean?,
    val apnpOh: Boolean?,

    val appEnfermedades: String?,
    val appTraumaticos: String?,
    val appQuirurgicos: String?,
    val appAlergiaMeds: String?,
    val appAlergiaAlim: String?,

    val agoG: String?,
    val agoP: String?,
    val agoC: String?,
    val agoA: String?,
    val agoFur: String?,
    val agoOtros: String?,

    val cdpAntecedentes: String?,
    val cdpPesoInicio: Double?,
    val cdpPesoIdeal: Double?,
    val cdpSuIdeal: Double?,
    val cdpEstatura: Double?
)
