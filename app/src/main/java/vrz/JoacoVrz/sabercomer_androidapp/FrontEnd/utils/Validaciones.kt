package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils

// Validaciones locales con las mismas reglas que la API.
// Sin dependencias de Android para poder probarlas con pruebas unitarias.
object Validaciones {

    /**
     * Política de la API: entre 8 caracteres y 72 bytes, con al menos una letra y un número.
     * Devuelve el mensaje de error, o null si la contraseña es válida.
     */
    fun validarPassword(password: String): String? {
        return when {
            password.length < 8 ->
                "La contraseña debe tener al menos 8 caracteres."
            password.toByteArray(Charsets.UTF_8).size > 72 ->
                "La contraseña es demasiado larga."
            !password.any { it.isLetter() } || !password.any { it.isDigit() } ->
                "La contraseña debe tener al menos una letra y un número."
            else -> null
        }
    }
}
