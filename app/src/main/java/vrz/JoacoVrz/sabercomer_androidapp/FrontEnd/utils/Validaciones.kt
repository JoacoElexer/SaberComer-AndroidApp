package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.utils

import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Paciente
import java.time.LocalDate

// Validaciones locales con las mismas reglas que la API (y algunas de sentido común).
// Sin dependencias de Android para poder probarlas con pruebas unitarias.
// Cada función devuelve el mensaje de error, o null si el valor es válido.
object Validaciones {

    // Claves de los campos con error (para mostrar el mensaje junto al campo)
    object Campo {
        const val NOMBRE = "nombre"
        const val TELEFONO = "telefono"
        const val FECHA_NACIMIENTO = "fechaNacimiento"
        const val PESO_INICIO = "pesoInicio"
        const val PESO_IDEAL = "pesoIdeal"
        const val SU_IDEAL = "suIdeal"
        const val ESTATURA = "estatura"
        const val FECHA = "fecha"
        const val PESO = "peso"
        const val BUSTO = "busto"
        const val ABDOMEN_ALTO = "abdomenAlto"
        const val OMBLIGO = "ombligo"
        const val CADERA = "cadera"
        const val MEDIDAS = "medidas"
    }

    // Rangos razonables para atrapar errores de dedo (no son límites médicos)
    private val RANGO_PESO_KG = 20.0..400.0
    private val RANGO_ESTATURA_M = 0.5..2.5
    private val RANGO_MEDIDA_CM = 20.0..250.0
    private const val EDAD_MAXIMA = 120L

    private val regexCorreo = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")

    // ===== USUARIOS ===== //

    /**
     * Política de la API: entre 8 caracteres y 72 bytes, con al menos una letra y un número.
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

    fun validarCorreo(correo: String): String? {
        val limpio = correo.trim()
        return when {
            limpio.isEmpty() -> "Escribe tu correo."
            !regexCorreo.matches(limpio) -> "El correo no tiene un formato válido."
            else -> null
        }
    }

    // Usuario: 1 a 50 caracteres (regla de la API)
    fun validarUsuario(usuario: String): String? {
        val limpio = usuario.trim()
        return when {
            limpio.isEmpty() -> "Escribe un nombre de usuario."
            limpio.length > 50 -> "El usuario no puede tener más de 50 caracteres."
            else -> null
        }
    }

    // ===== CAMPOS GENERALES ===== //

    // Acepta coma o punto como separador decimal: "79,5" y "79.5" son 79.5
    fun aDecimal(texto: String?): Double? =
        texto?.trim()?.replace(',', '.')?.takeIf { it.isNotEmpty() }?.toDoubleOrNull()

    fun validarNombre(nombre: String): String? {
        val limpio = nombre.trim()
        return when {
            limpio.isEmpty() -> "El nombre es obligatorio."
            limpio.length < 2 -> "El nombre es demasiado corto."
            limpio.length > 100 -> "El nombre no puede tener más de 100 caracteres."
            else -> null
        }
    }

    // Teléfono obligatorio: se cuentan solo los dígitos (espacios y guiones se ignoran)
    fun validarTelefono(telefono: String?): String? {
        val digitos = telefono.orEmpty().count { it.isDigit() }
        val otros = telefono.orEmpty().filterNot { it.isDigit() || it in " -+()" }
        return when {
            digitos == 0 -> "El teléfono es obligatorio."
            otros.isNotEmpty() -> "El teléfono solo puede tener números."
            digitos < 8 -> "El teléfono es demasiado corto."
            digitos > 15 -> "El teléfono es demasiado largo."
            else -> null
        }
    }

    /**
     * Fecha de calendario "AAAA-MM-DD" que no puede estar en el futuro.
     */
    fun validarFechaPasada(fecha: String?, obligatoria: Boolean = true, hoy: LocalDate = LocalDate.now()): String? {
        val texto = fecha?.trim().orEmpty()
        if (texto.isEmpty()) return if (obligatoria) "Elige una fecha." else null
        val dia = try { LocalDate.parse(texto) } catch (e: Exception) { return "La fecha no es válida." }
        return if (dia.isAfter(hoy)) "La fecha no puede ser futura." else null
    }

    fun validarFechaNacimiento(fecha: String?, hoy: LocalDate = LocalDate.now()): String? {
        validarFechaPasada(fecha, obligatoria = true, hoy = hoy)?.let {
            return if (fecha.isNullOrBlank()) "La fecha de nacimiento es obligatoria." else it
        }
        val dia = LocalDate.parse(fecha!!.trim())
        return if (dia.isBefore(hoy.minusYears(EDAD_MAXIMA))) "Revisa el año de nacimiento." else null
    }

    // Número opcional dentro de un rango; null o 0 se consideran "sin dato"
    fun validarRango(valor: Double?, nombre: String, rango: ClosedFloatingPointRange<Double>, unidad: String): String? {
        if (valor == null || valor == 0.0) return null
        return if (valor !in rango) {
            "$nombre debe estar entre ${formatear(rango.start)} y ${formatear(rango.endInclusive)} $unidad."
        } else null
    }

    fun validarPeso(valor: Double?, nombre: String = "El peso"): String? =
        validarRango(valor, nombre, RANGO_PESO_KG, "kg")

    // La API guarda la estatura en metros: 162 seguramente son centímetros
    fun validarEstatura(valor: Double?): String? {
        if (valor == null || valor == 0.0) return null
        if (valor > 3) return "La estatura va en metros, por ejemplo 1.62."
        return validarRango(valor, "La estatura", RANGO_ESTATURA_M, "m")
    }

    fun validarMedida(valor: Double?, nombre: String): String? =
        validarRango(valor, nombre, RANGO_MEDIDA_CM, "cm")

    // Texto de un campo numérico: vacío es válido, letras no
    fun validarTextoNumerico(texto: String): String? =
        if (texto.isNotBlank() && aDecimal(texto) == null) "Escribe un número válido." else null

    // ===== FORMULARIOS ===== //

    /** Ficha del paciente (crear y editar). Devuelve campo -> mensaje. */
    fun validarPaciente(paciente: Paciente, hoy: LocalDate = LocalDate.now()): Map<String, String> = buildMap {
        validarNombre(paciente.nombre)?.let { put(Campo.NOMBRE, it) }
        validarTelefono(paciente.telefono)?.let { put(Campo.TELEFONO, it) }
        validarFechaNacimiento(paciente.fechaNacimiento, hoy)?.let { put(Campo.FECHA_NACIMIENTO, it) }
        validarPeso(paciente.cdp?.pesoInicio, "El peso inicial")?.let { put(Campo.PESO_INICIO, it) }
        validarPeso(paciente.cdp?.pesoIdeal, "El peso ideal")?.let { put(Campo.PESO_IDEAL, it) }
        validarPeso(paciente.cdp?.suIdeal, "El peso ideal del paciente")?.let { put(Campo.SU_IDEAL, it) }
        validarEstatura(paciente.cdp?.estatura)?.let { put(Campo.ESTATURA, it) }
    }

    /** Control clínico: fecha obligatoria, peso opcional. Recibe el texto tal como se escribió. */
    fun validarControl(fecha: String, pesoTexto: String, hoy: LocalDate = LocalDate.now()): Map<String, String> = buildMap {
        validarFechaPasada(fecha, obligatoria = true, hoy = hoy)?.let { put(Campo.FECHA, it) }
        (validarTextoNumerico(pesoTexto) ?: validarPeso(aDecimal(pesoTexto)))?.let { put(Campo.PESO, it) }
    }

    /** Récord de medidas: fecha obligatoria y al menos una medida. */
    fun validarMedidas(
        fecha: String,
        busto: String,
        abdomenAlto: String,
        ombligo: String,
        cadera: String,
        hoy: LocalDate = LocalDate.now()
    ): Map<String, String> = buildMap {
        validarFechaPasada(fecha, obligatoria = true, hoy = hoy)?.let { put(Campo.FECHA, it) }
        val campos = listOf(
            Triple(Campo.BUSTO, busto, "El busto"),
            Triple(Campo.ABDOMEN_ALTO, abdomenAlto, "El abdomen alto"),
            Triple(Campo.OMBLIGO, ombligo, "El ombligo"),
            Triple(Campo.CADERA, cadera, "La cadera")
        )
        campos.forEach { (clave, texto, nombre) ->
            (validarTextoNumerico(texto) ?: validarMedida(aDecimal(texto), nombre))?.let { put(clave, it) }
        }
        if (campos.all { aDecimal(it.second) == null || aDecimal(it.second) == 0.0 } && campos.none { it.first in this }) {
            put(Campo.MEDIDAS, "Escribe al menos una medida.")
        }
    }

    private fun formatear(numero: Double): String =
        if (numero % 1.0 == 0.0) numero.toLong().toString() else numero.toString()
}
