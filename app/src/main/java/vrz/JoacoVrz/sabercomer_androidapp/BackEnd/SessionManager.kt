package vrz.JoacoVrz.sabercomer_androidapp.BackEnd

import android.content.Context
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Usuario
import java.time.Instant

/**
 * Guarda la sesión (token JWT, fecha de caducidad y usuario) en SharedPreferences.
 * Es un singleton para que el interceptor de OkHttp y la UI compartan la misma instancia.
 */
class SessionManager private constructor(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)
    private val gson = Gson()

    // Se emite cuando la API responde 401: la UI debe volver al login
    private val _sesionExpirada = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sesionExpirada: SharedFlow<Unit> = _sesionExpirada.asSharedFlow()

    fun guardarSesion(token: String, expiresAt: String, usuario: Usuario) {
        prefs.edit()
            .putString(CLAVE_TOKEN, token)
            .putString(CLAVE_EXPIRA, expiresAt)
            .putString(CLAVE_USUARIO, gson.toJson(usuario))
            .apply()
    }

    // Reemplaza los datos del usuario guardado (por ejemplo, después de GET /users/me)
    fun actualizarUsuario(usuario: Usuario) {
        prefs.edit().putString(CLAVE_USUARIO, gson.toJson(usuario)).apply()
    }

    // Reemplaza solo el token (por ejemplo, después de cambiar la contraseña)
    fun actualizarToken(token: String, expiresAt: String) {
        prefs.edit()
            .putString(CLAVE_TOKEN, token)
            .putString(CLAVE_EXPIRA, expiresAt)
            .apply()
    }

    // Devuelve el token solo si no ha caducado
    fun obtenerToken(): String? {
        val token = prefs.getString(CLAVE_TOKEN, null) ?: return null
        return if (tokenCaducado()) null else token
    }

    fun obtenerUsuario(): Usuario? {
        val json = prefs.getString(CLAVE_USUARIO, null) ?: return null
        return try {
            gson.fromJson(json, Usuario::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun haySesionActiva(): Boolean = obtenerToken() != null && obtenerUsuario() != null

    // Cerrar sesión = borrar el token (la API no tiene endpoint de logout)
    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }

    // Llamado por el interceptor cuando una petición protegida responde 401
    fun notificarSesionExpirada() {
        cerrarSesion()
        _sesionExpirada.tryEmit(Unit)
    }

    private fun tokenCaducado(): Boolean {
        val expira = prefs.getString(CLAVE_EXPIRA, null) ?: return true
        return try {
            Instant.parse(expira).isBefore(Instant.now())
        } catch (e: Exception) {
            true
        }
    }

    companion object {
        private const val NOMBRE_PREFS = "sesion_sabercomer"
        private const val CLAVE_TOKEN = "token"
        private const val CLAVE_EXPIRA = "expires_at"
        private const val CLAVE_USUARIO = "usuario"

        @Volatile
        private var instancia: SessionManager? = null

        fun obtener(context: Context): SessionManager {
            return instancia ?: synchronized(this) {
                instancia ?: SessionManager(context).also { instancia = it }
            }
        }
    }
}
