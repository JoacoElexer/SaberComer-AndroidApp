package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.FiltroPaciente
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Paciente
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.repository.SaberComerRepository
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Resource
import java.time.LocalDate

class PatientsViewModel(private val repository: SaberComerRepository) : ViewModel() {
    // Lista principal (se va llenando página por página)
    private val _pacientes = MutableStateFlow<List<Paciente>>(emptyList())
    val pacientes: StateFlow<List<Paciente>> = _pacientes

    // Paciente seleccionado (para ver detalle o editar)
    private val _pacienteSeleccionado = MutableStateFlow<Paciente?>(null)
    val pacienteSeleccionado: StateFlow<Paciente?> = _pacienteSeleccionado

    // ===== Búsqueda y filtros ===== //
    private val _filtro = MutableStateFlow(FiltroPaciente.NOMBRE)
    val filtro: StateFlow<FiltroPaciente> = _filtro

    // Texto para NOMBRE y TELEFONO
    private val _textoBusqueda = MutableStateFlow("")
    val textoBusqueda: StateFlow<String> = _textoBusqueda

    // Día para FECHA_INICIO
    private val _fechaBusqueda = MutableStateFlow<LocalDate?>(null)
    val fechaBusqueda: StateFlow<LocalDate?> = _fechaBusqueda

    // ===== Paginación ===== //
    private val _hayMasPaginas = MutableStateFlow(false)
    val hayMasPaginas: StateFlow<Boolean> = _hayMasPaginas

    private val _cargandoMas = MutableStateFlow(false)
    val cargandoMas: StateFlow<Boolean> = _cargandoMas

    private val _totalPacientes = MutableStateFlow(0)
    val totalPacientes: StateFlow<Int> = _totalPacientes

    private var paginaActual = 0
    private var trabajoBusqueda: Job? = null
    private var trabajoCarga: Job? = null

    // Estados de UI
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    val hayFiltroActivo: Boolean
        get() = when (_filtro.value) {
            FiltroPaciente.FECHA_INICIO -> _fechaBusqueda.value != null
            else -> _textoBusqueda.value.isNotBlank()
        }

    fun setManualError(mensaje: String) {
        _errorMessage.value = mensaje
    }

    // Recarga desde la página 1 con el filtro actual
    fun cargarPacientes() {
        trabajoBusqueda?.cancel()
        trabajoCarga?.cancel()
        trabajoCarga = viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.getPacientes(_filtro.value, valorBusqueda(), pagina = 1)) {
                is Resource.Success -> {
                    val pagina = result.data!!
                    _pacientes.value = pagina.elementos
                    paginaActual = pagina.pagina
                    _hayMasPaginas.value = pagina.hayMas
                    _totalPacientes.value = pagina.total
                }
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _isLoading.value = false
        }
    }

    // Pide la siguiente página y la agrega al final (scroll infinito)
    fun cargarMasPacientes() {
        if (_cargandoMas.value || _isLoading.value || !_hayMasPaginas.value) return
        viewModelScope.launch {
            _cargandoMas.value = true
            val siguiente = paginaActual + 1
            when (val result = repository.getPacientes(_filtro.value, valorBusqueda(), pagina = siguiente)) {
                is Resource.Success -> {
                    val pagina = result.data!!
                    _pacientes.value = _pacientes.value + pagina.elementos
                    paginaActual = pagina.pagina
                    _hayMasPaginas.value = pagina.hayMas
                    _totalPacientes.value = pagina.total
                }
                is Resource.Error -> {
                    _hayMasPaginas.value = false
                    _errorMessage.value = result.message
                }
                else -> {}
            }
            _cargandoMas.value = false
        }
    }

    fun cambiarFiltro(nuevo: FiltroPaciente) {
        if (nuevo == _filtro.value) return
        val habiaFiltro = hayFiltroActivo
        _filtro.value = nuevo
        _textoBusqueda.value = ""
        _fechaBusqueda.value = null
        if (habiaFiltro) cargarPacientes()
    }

    // Espera a que se deje de escribir para no mandar una petición por cada letra
    fun cambiarTextoBusqueda(texto: String) {
        val limpio = if (_filtro.value == FiltroPaciente.TELEFONO) texto.filter { it.isDigit() } else texto
        _textoBusqueda.value = limpio
        trabajoBusqueda?.cancel()
        trabajoBusqueda = viewModelScope.launch {
            delay(400)
            cargarPacientes()
        }
    }

    fun cambiarFechaBusqueda(fecha: LocalDate?) {
        _fechaBusqueda.value = fecha
        cargarPacientes()
    }

    fun limpiarBusqueda() {
        _textoBusqueda.value = ""
        _fechaBusqueda.value = null
        cargarPacientes()
    }

    private fun valorBusqueda(): String? = when (_filtro.value) {
        FiltroPaciente.FECHA_INICIO -> _fechaBusqueda.value?.toString() // "AAAA-MM-DD"
        else -> _textoBusqueda.value.takeIf { it.isNotBlank() }
    }

    fun cargarDetallePAciente(id: String) {
        if (id.isBlank()) {
            _pacienteSeleccionado.value = null
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.getPacientePorId(id)) {
                is Resource.Success -> _pacienteSeleccionado.value = result.data
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun seleccionarPaciente(paciente: Paciente) {
        _pacienteSeleccionado.value = paciente
    }

    fun crearPaciente(paciente: Paciente) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.crearPaciente(paciente)) {
                is Resource.Success -> {
                    _successMessage.value = "Paciente registrado correctamente"
                }
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun actualizarPaciente(paciente: Paciente) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.actualizarPaciente(paciente.id, paciente)) {
                is Resource.Success -> {
                    _pacienteSeleccionado.value = result.data
                    _successMessage.value = "Paciente actualizado"
                }
                is Resource.Error -> _errorMessage.value = result.message
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun borrarPaciente(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.borrarPaciente(id)) {
                is Resource.Success -> {
                    _successMessage.value = "Paciente eliminado"
                    cargarPacientes()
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
}
