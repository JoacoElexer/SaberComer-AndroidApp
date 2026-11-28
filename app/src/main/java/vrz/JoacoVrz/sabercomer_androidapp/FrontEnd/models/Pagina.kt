package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models

// Una página de resultados ya convertida a modelos de la app
data class Pagina<T>(
    val elementos: List<T>,
    val pagina: Int,
    val totalPaginas: Int,
    val total: Int
) {
    val hayMas: Boolean get() = pagina < totalPaginas
}

// Búsquedas de pacientes que ofrece la API (no se pueden combinar entre sí)
enum class FiltroPaciente(val etiqueta: String) {
    NOMBRE("Nombre"),
    TELEFONO("Teléfono"),
    FECHA_INICIO("Fecha de inicio")
}
