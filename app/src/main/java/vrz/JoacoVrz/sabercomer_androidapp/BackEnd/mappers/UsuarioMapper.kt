package vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers

import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.UsuarioDto
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Usuario

// DTO de la API -> modelo de la app
fun UsuarioDto.aUsuario(): Usuario = Usuario(
    id = id,
    usuario = usuario,
    correo = correo,
    rol = rol ?: "user",
    estado = estado ?: "pendiente",
    protegido = protegido ?: false
)
