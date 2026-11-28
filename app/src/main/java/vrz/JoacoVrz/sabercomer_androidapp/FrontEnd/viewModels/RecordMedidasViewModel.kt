package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.RangoFechas
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.RecordMedidas
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.repository.SaberComerRepository
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Resource

class RecordMedidasViewModel(private val repository: SaberComerRepository) : ViewModel() {
    // Historial completo del paciente, tal como llega de la API
    private val _todasLasMedidas = MutableStateFlow<List<RecordMedidas>>(emptyList())

    // Rango de fechas elegido (null = sin filtro)
    private val _rangoFechas = MutableStateFlow<RangoFechas?>(null)
    val rangoFechas: StateFlow<RangoFechas?> = _rangoFechas

    // Lo que se muestra: el historial filtrado por el rango, en el teléfono
    val medidasList: StateFlow<List<RecordMedidas>> =
        combine(_todasLasMedidas, _rangoFechas) { lista, rango ->
            if (rango == null) lista else lista.filter { rango.contiene(it.fecha) }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val totalMedidas: StateFlow<Int> =
        _todasLasMedidas.map { it.size }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    private var currentPacienteId: String? = null

    private val _mostrarBottomSheet = MutableStateFlow(false)
    val mostrarBottomSheet: StateFlow<Boolean> = _mostrarBottomSheet

    fun cargarMedidas(pacienteId: String) {
        currentPacienteId = pacienteId
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.getMedidasDePaciente(pacienteId)) {
                is Resource.Success -> _todasLasMedidas.value = result.data ?: emptyList()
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

    fun crearMedida(medidas: RecordMedidas) {
        val pId = currentPacienteId ?: medidas.pacienteId
        if (pId.isBlank()) {
            _errorMessage.value = "Error: No hay paciente seleccionado"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.crearRecordMedidas(pId, medidas)) {
                is Resource.Success -> {
                    _successMessage.value = "Medidas registradas"
                    cargarMedidas(pId)
                }
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun actualizarMedida(medidas: RecordMedidas) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.actualizarRecordMedidas(medidas.id, medidas)) {
                is Resource.Success -> {
                    _successMessage.value = "Medidas actualizadas"
                    currentPacienteId?.let { cargarMedidas(it) }
                }
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun borrarMedida(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.borrarRecordMedidas(id)) {
                is Resource.Success -> {
                    _successMessage.value = "Registro eliminado"
                    currentPacienteId?.let { cargarMedidas(it) }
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
