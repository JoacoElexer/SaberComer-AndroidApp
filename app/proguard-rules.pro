# Reglas de ProGuard/R8 para SaberComer.
# Hoy isMinifyEnabled = false; estas reglas quedan listas por si se activa.

# Conservar números de línea en los stack traces
-keepattributes SourceFile,LineNumberTable

# ===== Gson ===== #
# Gson crea los objetos por reflexión: si R8 renombra los campos, el JSON deja de coincidir.
-keepattributes Signature, *Annotation*, InnerClasses, EnclosingMethod
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# DTOs: copian exactamente el JSON de la API
-keep class vrz.JoacoVrz.sabercomer_androidapp.BackEnd.dto.** { *; }
# Usuario se guarda como JSON en SessionManager
-keep class vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Usuario { *; }

# ===== Retrofit ===== #
# Las interfaces de servicio se leen por reflexión (anotaciones y tipos genéricos)
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, AnnotationDefault
-keep,allowobfuscation interface vrz.JoacoVrz.sabercomer_androidapp.BackEnd.ApiService
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
# Funciones suspend: Retrofit necesita el tipo genérico de Continuation y de Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**
