package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.ControlClinico
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.RangoFechas
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.repository.SaberComerRepository
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ControlClinicoViewModel(private val repository: SaberComerRepository) : ViewModel() {
    // Historial completo del paciente, tal como llega de la API
    private val _todosLosControles = MutableStateFlow<List<ControlClinico>>(emptyList())

    // Rango de fechas elegido (null = sin filtro)
    private val _rangoFechas = MutableStateFlow<RangoFechas?>(null)
    val rangoFechas: StateFlow<RangoFechas?> = _rangoFechas

    // Lo que se muestra: el historial filtrado por el rango, en el teléfono
    val controles: StateFlow<List<ControlClinico>> =
        combine(_todosLosControles, _rangoFechas) { lista, rango ->
            if (rango == null) lista else lista.filter { rango.contiene(it.fecha) }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val totalControles: StateFlow<Int> =
        _todosLosControles.map { it.size }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    private var currentPacienteId: String? = null

    private val _mostrarBottomSheet = MutableStateFlow(false)
    val mostrarBottomSheet: StateFlow<Boolean> = _mostrarBottomSheet

    fun cargarControles(pacienteId: String) {
        currentPacienteId = pacienteId
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.getControlesDePaciente(pacienteId)) {
                is Resource.Success -> _todosLosControles.value = result.data ?: emptyList()
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _isLoading.value = false
        }
    }

    // ===== Filtro por fecha (no llama a la API) ===== //
    fun aplicarRangoFechas(rango: RangoFechas) {
        _rangoFechas.value = rango
    }

    fun quitarRangoFechas() {
        _rangoFechas.value = null
    }

    fun crearControl(control: ControlClinico) {
        val pId = currentPacienteId ?: control.pacienteId
        if (pId.isBlank()) {
            _errorMessage.value = "Error: No hay paciente seleccionado"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.crearControlClinico(pId, control)) {
                is Resource.Success -> {
                    _successMessage.value = "Control registrado"
                    cargarControles(pId) // Recargar lista
                }
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun actualizarControl(control: ControlClinico) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.actualizarControlClinico(control.id, control)) {
                is Resource.Success -> {
                    _successMessage.value = "Control actualizado"
                    currentPacienteId?.let { cargarControles(it) }
                }
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun borrarControl(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.borrarControlClinico(id)) {
                is Resource.Success -> {
                    _successMessage.value = "Control eliminado"
                    currentPacienteId?.let { cargarControles(it) }
                }
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun limpiarMensajes() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun mostrarBottomSheet() {
        _mostrarBottomSheet.value = true
    }

    fun ocultarBottomSheet() {
        _mostrarBottomSheet.value = false
    }
}
