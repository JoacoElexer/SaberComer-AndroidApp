package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models

// Modelo de usuario que usa la app.
// Lo que llega de la API es UsuarioDto (BackEnd/dto) y se convierte con aUsuario().
data class Usuario(
    val id: String,            // UUID
    val usuario: String,
    val correo: String,
    val rol: String,           // "dev", "admin", "user"
    val estado: String,        // "pendiente", "activo", "rechazado"
    val protegido: Boolean = false
) {
    val esAdmin: Boolean get() = rol == "admin" || rol == "dev"
}
