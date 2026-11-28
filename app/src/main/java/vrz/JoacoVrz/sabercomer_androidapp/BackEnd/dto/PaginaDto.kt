package vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto

// Respuesta de todas las rutas que devuelven listas:
// { data: [...], page, limit, total, totalPages }
// Una lista vacía responde 200 con data = [] (no es un error).
data class PaginaDto<T>(
    val data: List<T>?,
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int
)
