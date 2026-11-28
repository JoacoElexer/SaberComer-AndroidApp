package vrz.JoacoVrz.sabercomer_androidapp.BackEnd

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.ControlClinicoDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.ControlClinicoRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.EstadoRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.LoginRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.LoginResponseDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.PacienteDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.PacienteRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.PaginaDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.RecordMedidasDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.RecordMedidasRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.RegistroRequestDto
import vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.UsuarioDto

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
    // Controles de UN paciente, del más reciente al más antiguo
    @GET("controlClinico/paciente/{idFicha}")
    suspend fun getControlesDePaciente(
        @Path("idFicha") idFicha: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<PaginaDto<ControlClinicoDto>>
    // Un control por su propio id
    @GET("controlClinico/{id}")
    suspend fun getControlClinicoById(@Path("id") id: String): Response<ControlClinicoDto>
    // Controles de ese día ("AAAA-MM-DD") de TODOS los pacientes
    @GET("controlClinico/date/{fecha}")
    suspend fun getControlesByDate(
        @Path("fecha") fecha: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<PaginaDto<ControlClinicoDto>>
    // Controles con esa calificación (0 a 10) de TODOS los pacientes
    @GET("controlClinico/rating/{calificacion}")
    suspend fun getControlesByRating(
        @Path("calificacion") calificacion: Int,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<PaginaDto<ControlClinicoDto>>
    // Crear un control. OJO: el id de la URL es el de la ficha del paciente
    @POST("controlClinico/{idFicha}")
    suspend fun createControlClinico(
        @Path("idFicha") idFicha: String,
        @Body control: ControlClinicoRequestDto
    ): Response<ControlClinicoDto>
    // Actualizar un control (id del control)
    @PATCH("controlClinico/{id}")
    suspend fun updateControlClinico(
        @Path("id") id: String,
        @Body control: ControlClinicoRequestDto
    ): Response<ControlClinicoDto>
    // Eliminar un control (id del control)
    @DELETE("controlClinico/{id}")
    suspend fun deleteControlClinico(@Path("id") id: String): Response<Void>

    // ===== RECORD DE MEDIDAS ===== //
    // Registros de UN paciente, del más reciente al más antiguo
    @GET("recordMedidas/paciente/{idFicha}")
    suspend fun getMedidasDePaciente(
        @Path("idFicha") idFicha: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<PaginaDto<RecordMedidasDto>>
    // Un registro por su propio id
    @GET("recordMedidas/{id}")
    suspend fun getRecordMedidasById(@Path("id") id: String): Response<RecordMedidasDto>
    // Registros de ese día ("AAAA-MM-DD") de TODOS los pacientes
    @GET("recordMedidas/date/{fecha}")
    suspend fun getMedidasByDate(
        @Path("fecha") fecha: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100
    ): Response<PaginaDto<RecordMedidasDto>>
    // Crear un registro. OJO: el id de la URL es el de la ficha del paciente
    @POST("recordMedidas/{idFicha}")
    suspend fun createRecordMedidas(
        @Path("idFicha") idFicha: String,
        @Body medidas: RecordMedidasRequestDto
    ): Response<RecordMedidasDto>
    // Actualizar un registro (id del registro)
    @PATCH("recordMedidas/{id}")
    suspend fun updateRecordMedidas(
        @Path("id") id: String,
        @Body medidas: RecordMedidasRequestDto
    ): Response<RecordMedidasDto>
    // Eliminar un registro (id del registro)
    @DELETE("recordMedidas/{id}")
    suspend fun deleteRecordMedidas(@Path("id") id: String): Response<Void>
}
