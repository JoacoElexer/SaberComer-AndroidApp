package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.repository

import android.util.Log
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.ApiService
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.SessionManager
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.EstadoRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.LoginRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.RegistroRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.PaginaDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers.aControlClinico
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers.aPaciente
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.mappers.aRecordMedidas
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
private const val LIMITE_MAXIMO = 100   // máximo que acepta la API por página
private const val MAXIMO_PAGINAS = 50   // tope de seguridad al juntar historiales

class SaberComerRepository(
    private val api: ApiService,
    private val sessionManager: SessionManager
) {
    // ===== GENERAL ===== //
    // Render (plan gratuito) se duerme sin uso: una petición a /health lo despierta.
    // No importa la respuesta; solo se dispara para ganar tiempo antes del login.
    suspend fun despertarServidor() {
        try {
            api.health()
        } catch (e: Exception) {
            Log.d("REPOSITORY", "El servidor aún no responde: ${e.message}")
        }
    }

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

    // Datos frescos del usuario de la sesión; también actualiza los guardados
    suspend fun getMiUsuario(): Resource<Usuario> {
        return safeApiCall { api.getMe() }.mapear { dto ->
            val usuario = dto.aUsuario()
            sessionManager.actualizarUsuario(usuario)
            usuario
        }
    }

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
        return borrar { api.deletePaciente(id) }
    }

    // ===== CONTROL CLINICO ===== //
    // Historial completo del paciente (junta todas las páginas)
    suspend fun getControlesDePaciente(pacienteId: String): Resource<List<ControlClinico>> {
        return obtenerTodasLasPaginas(
            pedir = { pagina -> api.getControlesDePaciente(pacienteId, page = pagina, limit = LIMITE_MAXIMO) },
            transformar = { it.aControlClinico() }
        )
    }

    suspend fun crearControlClinico(pacienteId: String, control: ControlClinico): Resource<ControlClinico> {
        return safeApiCall { api.createControlClinico(pacienteId, control.aRequestDto()) }
            .mapear { it.aControlClinico() }
    }

    suspend fun actualizarControlClinico(id: String, control: ControlClinico): Resource<ControlClinico> {
        return safeApiCall { api.updateControlClinico(id, control.aRequestDto()) }
            .mapear { it.aControlClinico() }
    }

    suspend fun borrarControlClinico(id: String): Resource<Boolean> {
        return borrar { api.deleteControlClinico(id) }
    }

    // ===== RECORD DE MEDIDAS ===== //
    // Historial completo del paciente (junta todas las páginas)
    suspend fun getMedidasDePaciente(pacienteId: String): Resource<List<RecordMedidas>> {
        return obtenerTodasLasPaginas(
            pedir = { pagina -> api.getMedidasDePaciente(pacienteId, page = pagina, limit = LIMITE_MAXIMO) },
            transformar = { it.aRecordMedidas() }
        )
    }

    suspend fun crearRecordMedidas(pacienteId: String, medidas: RecordMedidas): Resource<RecordMedidas> {
        return safeApiCall { api.createRecordMedidas(pacienteId, medidas.aRequestDto()) }
            .mapear { it.aRecordMedidas() }
    }

    suspend fun actualizarRecordMedidas(id: String, medidas: RecordMedidas): Resource<RecordMedidas> {
        return safeApiCall { api.updateRecordMedidas(id, medidas.aRequestDto()) }
            .mapear { it.aRecordMedidas() }
    }

    suspend fun borrarRecordMedidas(id: String): Resource<Boolean> {
        return borrar { api.deleteRecordMedidas(id) }
    }

    // ===== HELPERS ===== //
    private suspend fun <T> safeApiCall(
        apiCall: suspend () -> retrofit2.Response<T>
    ): Resource<T> {
        return try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) Resource.Success(body)
                else Resource.Error("Respuesta vacía del servidor")
            } else {
                Resource.Error(extraerMensajeError(response))
            }
        } catch (e: Exception) {
            handleException(e)
        }
    }

    // Para DELETE: la respuesta no se usa, solo importa si fue exitosa
    private suspend fun borrar(apiCall: suspend () -> retrofit2.Response<Void>): Resource<Boolean> {
        return try {
            val response = apiCall()
            if (response.isSuccessful) Resource.Success(true)
            else Resource.Error(extraerMensajeError(response))
        } catch (e: Exception) {
            handleException(e)
        }
    }

    // Pide página tras página hasta tener todos los elementos
    private suspend fun <D, M> obtenerTodasLasPaginas(
        pedir: suspend (pagina: Int) -> retrofit2.Response<PaginaDto<D>>,
        transformar: (D) -> M
    ): Resource<List<M>> {
        val acumulado = mutableListOf<M>()
        var pagina = 1
        while (pagina <= MAXIMO_PAGINAS) {
            when (val resultado = safeApiCall { pedir(pagina) }) {
                is Resource.Success -> {
                    val datos = resultado.data!!
                    acumulado += datos.data.orEmpty().map(transformar)
                    if (datos.page >= datos.totalPages) return Resource.Success(acumulado)
                    pagina++
                }
                is Resource.Error -> return Resource.Error(resultado.message ?: "Error desconocido")
                is Resource.Loading -> return Resource.Error("Error desconocido")
            }
        }
        return Resource.Success(acumulado)
    }

    // La API siempre responde { "message": "texto en español" } en los errores
    private fun extraerMensajeError(response: retrofit2.Response<*>): String {
        val cuerpo = response.errorBody()?.string()
        val mensaje = cuerpo?.let {
            try {
                org.json.JSONObject(it).optString("message").takeIf { m -> m.isNotBlank() }
            } catch (e: Exception) {
                null
            }
        }
        return mensaje ?: when (response.code()) {
            429 -> "Demasiadas peticiones. Espera un momento e intenta de nuevo."
            else -> "Error del servidor (${response.code()})"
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