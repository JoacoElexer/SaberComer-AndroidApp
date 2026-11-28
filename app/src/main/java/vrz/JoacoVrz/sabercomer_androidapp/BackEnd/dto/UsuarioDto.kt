package vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto

// DTOs: copian exactamente el JSON de la API. No se usan directamente en la UI;
// el repositorio los convierte a los modelos de FrontEnd/models con los mappers.

// Respuesta de usuario (la API nunca devuelve la contraseña)
data class UsuarioDto(
    val id: String,
    val usuario: String,
    val correo: String,
    val rol: String?,          // "user" | "admin" | "dev"
    val estado: String?,       // "pendiente" | "activo" | "rechazado"
    val protegido: Boolean?,
    val createdAt: String?,
    val updatedAt: String?
)

// POST /users/login
data class LoginRequestDto(
    val correo: String,
    val password: String
)

data class LoginResponseDto(
    val message: String?,
    val token: String,
    val expiresAt: String,
    val user: UsuarioDto
)

// POST /users (registro público: siempre crea un "user" en estado "pendiente")
data class RegistroRequestDto(
    val usuario: String,
    val correo: String,
    val password: String
)

// PATCH /users/estado/:id
data class EstadoRequestDto(
    val estado: String         // "activo" | "rechazado"
)
