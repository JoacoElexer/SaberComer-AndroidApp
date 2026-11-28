package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Usuario
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.repository.SaberComerRepository
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Resource

class CuentaViewModel(private val repository: SaberComerRepository) : ViewModel() {

    // Usuario de la sesión (se muestra al instante con lo guardado y luego se refresca)
    private val _usuario = MutableStateFlow(repository.usuarioActual())
    val usuario: StateFlow<Usuario?> = _usuario

    // ===== Admin: cuentas por aprobar ===== //
    private val _solicitudes = MutableStateFlow<List<Usuario>>(emptyList())
    val solicitudes: StateFlow<List<Usuario>> = _solicitudes

    val totalSolicitudes: StateFlow<Int> =
        _solicitudes.map { it.size }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _cargandoSolicitudes = MutableStateFlow(false)
    val cargandoSolicitudes: StateFlow<Boolean> = _cargandoSolicitudes

    // Id de la cuenta que se está aprobando o rechazando (para desactivar sus botones)
    private val _procesandoId = MutableStateFlow<String?>(null)
    val procesandoId: StateFlow<String?> = _procesandoId

    // Estados de UI
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    val esAdmin: Boolean get() = _usuario.value?.esAdmin == true

    // Refresca el perfil con GET /users/me y, si es admin, las solicitudes
    fun cargarCuenta() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.getMiUsuario()) {
                is Resource.Success -> _usuario.value = result.data
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _isLoading.value = false
            if (esAdmin) cargarSolicitudes()
        }
    }

    // Solo pide las solicitudes (para el globo de notificaciones en Home)
    fun cargarSolicitudesSiEsAdmin() {
        if (esAdmin) cargarSolicitudes()
    }

    fun cargarSolicitudes() {
        if (!esAdmin) return
        viewModelScope.launch {
            _cargandoSolicitudes.value = true
            when (val result = repository.getSolicitudesPendientes()) {
                is Resource.Success -> _solicitudes.value = result.data ?: emptyList()
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _cargandoSolicitudes.value = false
        }
    }

    fun aprobarCuenta(cuenta: Usuario) {
        viewModelScope.launch {
            _procesandoId.value = cuenta.id
            when (val result = repository.aprobarUsuario(cuenta.id)) {
                is Resource.Success -> {
                    _solicitudes.value = _solicitudes.value.filter { it.id != cuenta.id }
                    _successMessage.value = "La cuenta de ${cuenta.usuario} fue aprobada. Ya puede iniciar sesión."
                }
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _procesandoId.value = null
        }
    }

    fun rechazarCuenta(cuenta: Usuario) {
        viewModelScope.launch {
            _procesandoId.value = cuenta.id
            when (val result = repository.rechazarUsuario(cuenta.id)) {
                is Resource.Success -> {
                    _solicitudes.value = _solicitudes.value.filter { it.id != cuenta.id }
                    _successMessage.value = "La cuenta de ${cuenta.usuario} fue rechazada."
                }
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _procesandoId.value = null
        }
    }

    // Cerrar sesión = borrar el token guardado (la API no tiene logout)
    fun cerrarSesion() {
        repository.cerrarSesion()
        _usuario.value = null
        _solicitudes.value = emptyList()
    }

    fun limpiarMensajes() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
