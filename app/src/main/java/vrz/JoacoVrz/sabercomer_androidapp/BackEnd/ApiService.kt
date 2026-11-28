package vrz.JoacoVrz.sabercomer_androidapp.BackEnd

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.EstadoRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.LoginRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.LoginResponseDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.PacienteDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.PacienteRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.PaginaDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.RegistroRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.UsuarioDto
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.ControlClinico
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.RecordMedidas

interface ApiService {
    // ===== GENERAL ===== //
    // Sirve para despertar la API en Render
    @GET("health")
    suspend fun health(): Response<Map<String, String>>

    // ===== USUARIOS ===== //
    // Login (público)
    @POST("users/login")
    suspend fun loginUser(@Body request: LoginRequestDto): Response<LoginResponseDto>
    // Registro público (crea una cuenta "user" en estado "pendiente")
    @POST("users")
    suspend fun registrarUsuario(@Body request: RegistroRequestDto): Response<UsuarioDto>
    // Usuario de la sesión actual
    @GET("users/me")
    suspend fun getMe(): Response<UsuarioDto>
    // Obtener usuario por correo (admin)
    @GET("users/email/{correo}")
    suspend fun getUserByEmail(@Path("correo") correo: String): Response<UsuarioDto>
    // Obtener usuarios por rol (admin, paginado)
    @GET("users/role/{rol}")
    suspend fun getUsersByRole(
        @Path("rol") rol: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<PaginaDto<UsuarioDto>>
    // Obtener usuarios por estado (admin, paginado)
    @GET("users/estado/{estado}")
    suspend fun getUsersByEstado(
        @Path("estado") estado: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<PaginaDto<UsuarioDto>>
    // Aprobar o rechazar cuenta (admin)
    @PATCH("users/estado/{id}")
    suspend fun actualizarEstadoUsuario(
        @Path("id") id: String,
        @Body body: EstadoRequestDto
    ): Response<UsuarioDto>
    // Eliminar usuario (admin)
    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: String): Response<UsuarioDto>

    // ===== PACIENTES ===== //
    // Todas las listas son paginadas: page (desde 1) y limit (máx. 100)
    // Obtener todos los pacientes (ordenados por nombre)
    @GET("fichaPacientes")
    suspend fun getPacientes(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<PaginaDto<PacienteDto>>
    // Obtener paciente por ID (404 si no existe)
    @GET("fichaPacientes/id/{id}")
    suspend fun getPacienteById(@Path("id") id: String): Response<PacienteDto>
    // Buscar por parte del nombre, sin distinguir mayúsculas
    @GET("fichaPacientes/name/{nombre}")
    suspend fun getPacientesByName(
        @Path("nombre") nombre: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<PaginaDto<PacienteDto>>
    // Buscar por parte del teléfono (solo dígitos)
    @GET("fichaPacientes/tel/{telefono}")
    suspend fun getPacientesByTelefono(
        @Path("telefono") telefono: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<PaginaDto<PacienteDto>>
    // Fichas iniciadas ese día ("AAAA-MM-DD")
    @GET("fichaPacientes/startdate/{fechaInicio}")
    suspend fun getPacientesByFechaInicio(
        @Path("fechaInicio") fechaInicio: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<PaginaDto<PacienteDto>>
    // Crear paciente (requiere nombre, telefono y fechaNacimiento)
    @POST("fichaPacientes")
    suspend fun createPaciente(@Body paciente: PacienteRequestDto): Response<PacienteDto>
    // Actualizar paciente (solo hace falta enviar lo que cambia)
    @PATCH("fichaPacientes/{id}")
    suspend fun updatePaciente(@Path("id") id: String, @Body paciente: PacienteRequestDto): Response<PacienteDto>
    // Eliminar paciente (también borra sus controles y medidas)
    @DELETE("fichaPacientes/{id}")
    suspend fun deletePaciente(@Path("id") id: String): Response<Void>

    // ===== CONTROL CLINICO ===== //
    // Obtener todos los controles clínicos
    @GET("controlClinico")
    suspend fun getControlesClinicos(): Response<List<ControlClinico>>
    // Obtener una lista de controles clínicos por ID
    @GET("controlClinico/{id}")
    suspend fun getControlClinicoById(@Path("id") id: String): Response<List<ControlClinico>>
    // Obtiene una lista de controles clínicos por fecha
    @GET("controlClinico/date/{fecha}")
    suspend fun getControlClinicoByDate(@Path("fecha") fecha: String): Response<List<ControlClinico>>
    // Obtiene una lista de controles clínicos por calificación
    @GET("controlClinico/rating/{calificacion}")
    suspend fun getControlClinicoByRating(@Path("calificacion") calificacion: Int): Response<List<ControlClinico>>
    // Crear un control clínico (Necesita que se le de el id de la ficha del paciente al que se le asigna)
    @POST("controlClinico/{id}")
    suspend fun createControlClinico(@Path("id") id: String, @Body controlClinico: ControlClinico): Response<ControlClinico>
    @PATCH("controlClinico/{id}")
    suspend fun updateControlClinico(@Path("id") mongoId: String, @Body controlClinico: ControlClinico): Response<ControlClinico>
    @DELETE("controlClinico/{id}")
    suspend fun deleteControlClinico(@Path("id") mongoId: String): Response<Void>

    // ===== RECORD DE MEDIDAS ===== //
    // Obtener todos los registros de medidas
    @GET("recordMedidas")
    suspend fun getRecordMedidas(): Response<List<RecordMedidas>>
    // Obtener un registro de medidas por ID
    @GET("recordMedidas/{id}")
    suspend fun getRecordMedidasById(@Path("id") id: String): Response<List<RecordMedidas>>
    // Obtener un registro de medidas por fecha
    @GET("recordMedidas/date/{fecha}")
    suspend fun getRecordMedidasByDate(@Path("fecha") fecha: String): Response<List<RecordMedidas>>
    // Crear un registro de medidas (Necesita que se le de el id de la ficha del paciente al que se le asigna)
    @POST("recordMedidas/{id}")
    suspend fun createRecordMedidas(@Path("id") id: String, @Body recordMedidas: RecordMedidas): Response<RecordMedidas>
    // Actualizar un registro de medidas
    @PATCH("recordMedidas/{id}")
    suspend fun updateRecordMedidas(@Path("id") mongoId: String, @Body recordMedidas: RecordMedidas): Response<RecordMedidas>
    // Eliminar un registro de medidas
    @DELETE("recordMedidas/{id}")
    suspend fun deleteRecordMedidas(@Path("id") mongoId: String): Response<Void>

}
