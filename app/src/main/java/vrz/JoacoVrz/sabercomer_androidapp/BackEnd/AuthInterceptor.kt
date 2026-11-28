package vrz.JoacoVrz.sabercomer_androidapp.BackEnd

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Añade "Authorization: Bearer <token>" a cada petición protegida y,
 * si la API responde 401, cierra la sesión para que la UI vuelva al login.
 */
class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val rutaPublica = esRutaPublica(original.url.encodedPath)
        val token = sessionManager.obtenerToken()

        val request = if (token != null && !rutaPublica) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }

        val response = chain.proceed(request)

        // En el login, 401 significa "correo o contraseña incorrectos", no sesión caducada.
        // TODO: cuando se implemente el cambio de contraseña, un 401 por "passwordActual"
        //  incorrecta no debería cerrar la sesión.
        if (response.code == 401 && !rutaPublica) {
            sessionManager.notificarSesionExpirada()
        }

        return response
    }

    private fun esRutaPublica(ruta: String): Boolean {
        return ruta.endsWith("/users/login") ||
                ruta.endsWith("/users/public-key") ||
                ruta.endsWith("/health")
    }
}
