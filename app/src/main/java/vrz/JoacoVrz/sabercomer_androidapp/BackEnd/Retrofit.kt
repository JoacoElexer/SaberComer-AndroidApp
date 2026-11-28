package vrz.JoacoVrz.sabercomer_androidapp.BackEnd

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import vrz.JoacoVrz.sabercomer_androidapp.BuildConfig

object RetrofitClient {

    // La URL viene de build.gradle.kts según el build type (debug / release)
    private val BASE_URL: String = BuildConfig.API_BASE_URL

    @Volatile
    private var apiService: ApiService? = null

    fun obtenerApiService(sessionManager: SessionManager): ApiService {
        return apiService ?: synchronized(this) {
            apiService ?: crearRetrofit(sessionManager).create(ApiService::class.java)
                .also { apiService = it }
        }
    }

    private fun crearRetrofit(sessionManager: SessionManager): Retrofit {
        val logging = HttpLoggingInterceptor().apply {
            // Solo en debug: BODY imprime contraseñas y tokens en Logcat
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("Authorization")
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(logging)
            // Render (plan gratuito) puede tardar hasta ~60 s en despertar la API
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
