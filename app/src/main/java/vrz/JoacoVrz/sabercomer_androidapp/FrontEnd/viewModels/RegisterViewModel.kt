package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Usuario
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.UserRole
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.repository.SaberComerRepository
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Resource

class RegisterViewModel(private val repository: SaberComerRepository) : ViewModel() {

    sealed class RegisterState {
        object Idle : RegisterState()
        object Loading : RegisterState()
        data class Success(val usuario: Usuario) : RegisterState()
        data class Error(val mensaje: String) : RegisterState()
    }

    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState

    fun registrar(
        usuario: String,
        correo: String,
        pin: String,
        confirmarPin: String,
        rol: String
    ) {
        // Validaciones locales antes de llamar a la API
        if (usuario.isBlank() || correo.isBlank() || pin.isBlank()) {
            _registerState.value = RegisterState.Error("Todos los campos son obligatorios.")
            return
        }
        if (!correo.contains("@") || !correo.contains(".")) {
            _registerState.value = RegisterState.Error("El correo no tiene un formato válido.")
            return
        }
        if (pin.length < 4) {
            _registerState.value = RegisterState.Error("La contraseña debe tener al menos 4 caracteres.")
            return
        } // TODO: cambiar pin por contraseña
        if (pin != confirmarPin) {
            _registerState.value = RegisterState.Error("Las contraseñas no coinciden.")
            return
        }

        viewModelScope.launch {
            _registerState.value = RegisterState.Loading

            val nuevoUsuario = Usuario(
                mongoId = "", // TODO Cambiar para enviar un formato de ID mongo válido
                usuario = usuario,
                correo = correo.trim().lowercase(),
                role = UserRole(rol)
            )

            // El pin se envía por separado porque el modelo Usuario no lo incluye
            // necesitamos un modelo especial para el registro
            when (val result = repository.registrarUsuario(nuevoUsuario, pin)) {
                is Resource.Success -> {
                    if (result.data != null) {
                        _registerState.value = RegisterState.Success(result.data)
                    } else {
                        _registerState.value = RegisterState.Error("Error inesperado al registrar.")
                    }
                }
                is Resource.Error -> {
                    _registerState.value = RegisterState.Error(
                        result.message ?: "Error desconocido"
                    )
                }
                else -> {}
            }
        }
    }

    fun resetState() {
        _registerState.value = RegisterState.Idle
    }
}