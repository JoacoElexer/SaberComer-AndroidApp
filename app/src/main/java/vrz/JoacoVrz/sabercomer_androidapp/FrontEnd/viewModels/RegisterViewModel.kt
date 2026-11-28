package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Usuario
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

    // El registro público siempre crea una cuenta "user" en estado "pendiente".
    // El rol lo asigna después un admin.
    fun registrar(
        usuario: String,
        correo: String,
        password: String,
        confirmarPassword: String
    ) {
        // Validaciones locales antes de llamar a la API (mismas reglas que la API)
        if (usuario.isBlank() || correo.isBlank() || password.isBlank()) {
            _registerState.value = RegisterState.Error("Todos los campos son obligatorios.")
            return
        }
        if (usuario.trim().length > 50) {
            _registerState.value = RegisterState.Error("El usuario no puede tener más de 50 caracteres.")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()) {
            _registerState.value = RegisterState.Error("El correo no tiene un formato válido.")
            return
        }
        val errorPassword = validarPassword(password)
        if (errorPassword != null) {
            _registerState.value = RegisterState.Error(errorPassword)
            return
        }
        if (password != confirmarPassword) {
            _registerState.value = RegisterState.Error("Las contraseñas no coinciden.")
            return
        }

        viewModelScope.launch {
            _registerState.value = RegisterState.Loading

            when (val result = repository.registrarUsuario(usuario, correo, password)) {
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

    // Política de la API: entre 8 caracteres y 72 bytes, con al menos una letra y un número
    private fun validarPassword(password: String): String? {
        return when {
            password.length < 8 ->
                "La contraseña debe tener al menos 8 caracteres."
            password.toByteArray(Charsets.UTF_8).size > 72 ->
                "La contraseña es demasiado larga."
            !password.any { it.isLetter() } || !password.any { it.isDigit() } ->
                "La contraseña debe tener al menos una letra y un número."
            else -> null
        }
    }

    fun resetState() {
        _registerState.value = RegisterState.Idle
    }
}
