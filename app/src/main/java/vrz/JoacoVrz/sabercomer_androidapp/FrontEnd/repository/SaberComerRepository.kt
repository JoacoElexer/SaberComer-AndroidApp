package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.repository

import android.util.Log
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.ApiService
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.SessionManager
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.EstadoRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.LoginRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.RegistroRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.PaginaDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers.aPaciente
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers.aRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers.aUsuario
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.ControlClinico
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.FiltroPaciente
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Pagina
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Paciente
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.RecordMedidas
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Usuario
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils.Resource
import java.io.IOException

private const val TAMANO_PAGINA = 20

class SaberComerRepository(
    private val api: ApiService,
    private val sessionManager: SessionManager
) {
    // ===== SESIÓN ===== //
    suspend fun login(correo: String, password: String): Resource<Usuario> {
        val resultado = safeApiCall {
            api.loginUser(LoginRequestDto(correo.trim().lowercase(), password))
        }
        return resultado.mapear { respuesta ->
            val usuario = respuesta.user.aUsuario()
            sessionManager.guardarSesion(respuesta.token, respuesta.expiresAt, usuario)
            usuario
        }
    }

    fun usuarioActual(): Usuario? = sessionManager.obtenerUsuario()

    fun haySesionActiva(): Boolean = sessionManager.haySesionActiva()

    fun cerrarSesion() = sessionManager.cerrarSesion()

    // Registro público: la cuenta queda "pendiente" hasta que un admin la apruebe
    suspend fun registrarUsuario(usuario: String, correo: String, password: String): Resource<Usuario> {
        return safeApiCall {
            api.registrarUsuario(
                RegistroRequestDto(
                    usuario = usuario.trim(),
                    correo = correo.trim().lowercase(),
                    password = password
                )
            )
        }.mapear { it.aUsuario() }
    }

    suspend fun getUsuarioPorCorreo(correo: String): Resource<Usuario> {
        return safeApiCall { api.getUserByEmail(correo) }.mapear { it.aUsuario() }
    }

    // ===== PACIENTES ===== //
    /**
     * Una página de pacientes. Sin [valor] devuelve todos (ordenados por nombre);
     * con [valor] aplica el [filtro] de la API:
     *  - NOMBRE: parte del nombre
     *  - TELEFONO: parte del teléfono (se quitan los caracteres que no son dígitos)
     *  - FECHA_INICIO: "AAAA-MM-DD"
     */
    suspend fun getPacientes(
        filtro: FiltroPaciente = FiltroPaciente.NOMBRE,
        valor: String? = null,
        pagina: Int = 1
    ): Resource<Pagina<Paciente>> {
        val busqueda = when (filtro) {
            FiltroPaciente.TELEFONO -> valor?.filter { it.isDigit() }
            else -> valor?.trim()
        }
        val resultado = safeApiCall {
            when {
                busqueda.isNullOrEmpty() ->
                    api.getPacientes(page = pagina, limit = TAMANO_PAGINA)
                filtro == FiltroPaciente.NOMBRE ->
                    api.getPacientesByName(busqueda, page = pagina, limit = TAMANO_PAGINA)
                filtro == FiltroPaciente.TELEFONO ->
                    api.getPacientesByTelefono(busqueda, page = pagina, limit = TAMANO_PAGINA)
                else ->
                    api.getPacientesByFechaInicio(busqueda, page = pagina, limit = TAMANO_PAGINA)
            }
        }
        return resultado.mapear { it.aPagina { dto -> dto.aPaciente() } }
    }

    suspend fun getPacientePorId(id: String): Resource<Paciente> {
        return safeApiCall { api.getPacienteById(id) }.mapear { it.aPaciente() }
    }

    suspend fun crearPaciente(paciente: Paciente): Resource<Paciente> {
        return safeApiCall { api.createPaciente(paciente.aRequestDto()) }.mapear { it.aPaciente() }
    }

    suspend fun actualizarPaciente(id: String, paciente: Paciente): Resource<Paciente> {
        return safeApiCall { api.updatePaciente(id, paciente.aRequestDto()) }.mapear { it.aPaciente() }
    }

    suspend fun borrarPaciente(id: String): Resource<Boolean> {
        return try {
            val response = api.deletePaciente(id)
            if (response.isSuccessful) Resource.Success(true)
            else Resource.Error("Error al eliminar: ${response.code()}")
        } catch (e: Exception) {
            handleException(e)
        }
    }

    // ===== CCONTROL CLINICO ===== //
    suspend fun getControlesDePaciente(pacienteId: String): Resource<List<ControlClinico>> {
        return safeApiCall(defaultIfNull = emptyList()) { api.getControlClinicoById(pacienteId) }
    }

    suspend fun crearControlClinico(pacienteId: String, control: ControlClinico): Resource<ControlClinico> {
        return safeApiCall { api.createControlClinico(pacienteId, control) }
    }

    suspend fun actualizarControlClinico(mongoId: String, control: ControlClinico): Resource<ControlClinico> {
        return safeApiCall { api.updateControlClinico(mongoId, control) }
    }

    suspend fun borrarControlClinico(mongoId: String): Resource<Boolean> {
        return try {
            val response = api.deleteControlClinico(mongoId)
            if (response.isSuccessful) Resource.Success(true)
            else Resource.Error("Error al eliminar control")
        } catch (e: Exception) {
            handleException(e)
        }
    }

    // ===== RECORD DE MEDIDAS ===== //
    suspend fun getMedidasDePaciente(pacienteId: String): Resource<List<RecordMedidas>> {
        return safeApiCall(defaultIfNull = emptyList()) { api.getRecordMedidasById(pacienteId) }
    }

    suspend fun crearRecordMedidas(pacienteId: String, medidas: RecordMedidas): Resource<RecordMedidas> {
        return safeApiCall { api.createRecordMedidas(pacienteId, medidas) }
    }

    suspend fun actualizarRecordMedidas(mongoId: String, medidas: RecordMedidas): Resource<RecordMedidas> {
        return safeApiCall { api.updateRecordMedidas(mongoId, medidas) }
    }

    suspend fun borrarRecordMedidas(mongoId: String): Resource<Boolean> {
        return try {
            val response = api.deleteRecordMedidas(mongoId)
            if (response.isSuccessful) Resource.Success(true)
            else Resource.Error("Error al eliminar medida")
        } catch (e: Exception) {
            handleException(e)
        }
    }

    // ===== HELPERS ===== //
    private suspend fun <T> safeApiCall(
        defaultIfNull: T? = null,
        apiCall: suspend () -> retrofit2.Response<T>
    ): Resource<T> {
        return try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Resource.Success(body)
                } else if (defaultIfNull != null) {
                    Resource.Success(defaultIfNull)
                } else {
                    Resource.Error("Respuesta vacía del servidor")
                }
            } else {
                if (response.code() == 404 && defaultIfNull != null) {
                    return Resource.Success(defaultIfNull)
                }
                val errorBodyString = response.errorBody()?.string()
                val mensajeLimpio = errorBodyString?.let {
                    try {
                        // Si el error es un JSON, buscamos el campo "message" o "error"
                        val jsonObject = org.json.JSONObject(it)
                        jsonObject.optString("message", jsonObject.optString("error", it))
                    } catch (e: Exception) {
                        it
                    }
                } ?: "Error desconocido (${response.code()})"

                Resource.Error(mensajeLimpio)
            }
        } catch (e: Exception) {
            handleException(e)
        }
    }

    // PaginaDto de la API -> Pagina de la app
    private inline fun <D, M> PaginaDto<D>.aPagina(transformar: (D) -> M): Pagina<M> {
        return Pagina(
            elementos = data.orEmpty().map(transformar),
            pagina = page,
            totalPaginas = totalPages,
            total = total
        )
    }

    // Convierte Resource<DTO> en Resource<Modelo> sin repetir el when en cada función
    private inline fun <T, R> Resource<T>.mapear(transformar: (T) -> R): Resource<R> {
        return when (this) {
            is Resource.Success -> {
                val datos = data
                if (datos != null) Resource.Success(transformar(datos))
                else Resource.Error("Respuesta vacía del servidor")
            }
            is Resource.Error -> Resource.Error(message ?: "Error desconocido")
            is Resource.Loading -> Resource.Loading()
        }
    }

    private fun <T> handleException(e: Exception): Resource<T> {
        Log.e("REPOSITORY", "API Error: ", e)
        return when (e) {
            is IOException -> Resource.Error("No se pudo conectar con el servidor. Verifica tu internet; si la app no se usó en un rato, el servidor puede tardar hasta un minuto en despertar.")
            else -> Resource.Error("Error inesperado: ${e.message}")
        }
    }

    // ===== ADMIN ===== //
    suspend fun getSolicitudesPendientes(): Resource<List<Usuario>> {
        return safeApiCall { api.getUsersByEstado("pendiente") }
            .mapear { pagina -> pagina.data.orEmpty().map { it.aUsuario() } }
    }

    suspend fun aprobarUsuario(id: String): Resource<Usuario> {
        return safeApiCall { api.actualizarEstadoUsuario(id, EstadoRequestDto("activo")) }
            .mapear { it.aUsuario() }
    }

    suspend fun rechazarUsuario(id: String): Resource<Usuario> {
        return safeApiCall { api.actualizarEstadoUsuario(id, EstadoRequestDto("rechazado")) }
            .mapear { it.aUsuario() }
    }
}