# AGENTS.md — SaberComer

Contexto de proyecto para agentes de IA (Claude, Copilot, Cursor, etc.).
Leer este archivo al inicio de cualquier sesión antes de sugerir cambios.

---

## ¿Qué es SaberComer?

Ecosistema de gestión clínica para nutriólogos. Un solo desarrollador (Joaco).
Tres componentes: API Node.js, app Android Kotlin/Compose, portal web React/Astro (no iniciado).

---

## Reglas de trabajo

- **Leer el código real antes de sugerir cambios.** Joaco comparte los archivos actuales al inicio de cada sesión. No asumir estructuras del contexto de entrenamiento.
- **Diagnosticar antes de proponer.** Si hay un bug, identificar la causa raíz antes de escribir código.
- **Git como red de seguridad.** Joaco usa `git restore .` cuando un enfoque falla. No acumular cambios sin confirmar que el anterior funcionó.
- **Reemplazos completos, no diffs parciales.** Entregar archivos completos listos para copiar/pegar.
- **Foco secuencial.** Resolver bloqueadores antes de avanzar a nuevas features.
- **Idioma del código:** español para nombres de variables, comentarios y mensajes de usuario. Inglés para nombres de paquetes y convenciones Android/Node.

---

## Stack

### API (`SaberComer-API`, rama: `production`)
```
Node.js + Express
MongoDB Atlas + Mongoose
bcrypt (PIN hashing)
JWT (autenticación)
swagger-jsdoc + swagger-ui-express
Desplegado en Render
```

### Android (`SaberComer-AndroidApp`, rama: `main`)
```
Kotlin + Jetpack Compose
MVVM: ViewModel → Repository → Retrofit → API
StateFlow para estado de UI
Material3 (LightColorScheme forzado — NO dynamic color)
Navigation Compose (NavHost)
Gson para serialización JSON
OkHttp con logging interceptor
```

---

## Modelos Mongoose (API)

```javascript
// AppUser
{ usuario, correo, pin (bcrypt), role: { rol: "dev"|"admin"|"user" },
  estado: "pendiente"|"activo"|"rechazado", protegido: Boolean }

// FichaPaciente
{ id (string custom "N-1234"), nombre, telefono, fechaNacimiento, fechaInicio,
  direccion, ciudad, ocupacion, ahf, apnp, app, ago, cdp, notasAdicionales }

// ControlClinico
{ id (ref FichaPaciente.id), fecha, peso, tx, guia, observaciones,
  calificacion (1-10), opcionesControl: { mesoterapia, acupuntura, ejercicios, agua } }

// RecordMedidas
{ id (ref FichaPaciente.id), fecha, medidas: { busto, abdomenAlto, ombligo, cadera },
  observaciones }
```

> ⚠️ El campo `id` en `ControlClinico` y `RecordMedidas` es una FK lógica al `id` de `FichaPaciente`, no el `_id` de MongoDB.

---

## Modelos Kotlin (Android)

```kotlin
data class Usuario(mongoId, usuario, correo, role: UserRole?, estado)
data class Paciente(id, nombre, telefono, fechaNacimiento, fechaInicio, ...)
data class ControlClinico(mongoId, id, fecha, peso, tx, guia, observaciones, calificacion, opcionesControl)
data class RecordMedidas(mongoId, id, fecha, medidas: MedidasCorporales?, observaciones)
```

---

## Patrones establecidos

### Manejo de estado en ViewModels
```kotlin
private val _errorMessage = MutableStateFlow<String?>(null)
private val _successMessage = MutableStateFlow<String?>(null)
private val _isLoading = MutableStateFlow(false)
// + limpiarMensajes() siempre presente
```

### Diálogos
- `AvisoDialog` — error o éxito, un solo botón "Aceptar"
- `ConfirmacionDialog` — confirmación de eliminación, botones "Cancelar" / "Eliminar"
- Ambos en `AlertDialogComponent.kt` y `ConfirmacionDialogComponent.kt`
- Patrón de activación: `var mostrarDialogo by remember { mutableStateOf(false) }` + `LaunchedEffect(successMessage, errorMessage)`

### Navegación después de éxito
```kotlin
// Flag para navegar solo al cerrar el diálogo, no antes
var navegarAlCerrar by remember { mutableStateOf(false) }
// En onDismiss del diálogo:
if (navegarAlCerrar) navController.popBackStack()
```

### safeApiCall en Repository
```kotlin
// 404 en listas = lista vacía, no error
if (response.code() == 404 && defaultIfNull != null) {
    return Resource.Success(defaultIfNull)
}
// Extrae "message" del JSON de error
```

### Formateo de fechas
```kotlin
DateUtils.formatearFecha(isoString)      // "15 de enero de 2026"
DateUtils.formatearFechaCorta(isoString) // "15/01/2026"
// Maneja tanto ISO 8601 completo como "yyyy-MM-dd"
```

### Tema
```kotlin
// Theme.kt — siempre LightColorScheme, ignorar modo oscuro del sistema
MaterialTheme(colorScheme = LightColorScheme, ...)
// Componentes con colores explícitos: Card, Switch, OutlinedTextField
```

---

## Estructura de navegación Android

```
Login → Home (lista pacientes)
             ├── CrearPaciente
             └── DetallePaciente (3 tabs)
                      ├── Tab 0: Ficha (editable)
                      ├── Tab 1: Control Clínico (lista + ModalBottomSheet)
                      └── Tab 2: Récord de Medidas (lista + ModalBottomSheet)
Register (desde Login)
```

---

## Bloqueadores conocidos

### ModalBottomSheet — cierre inesperado ⚠️
- **Síntoma:** El sheet se cierra al presionar atrás o al cerrar el teclado.
- **Intentos fallidos:** `BackHandler` fuera del sheet, `BackHandler` dentro del contenido, `confirmValueChange = { false }` (congela la app), `SoftwareKeyboardController.hide()`.
- **Estado:** Sin resolver. Joaco revirtió al último commit con `git restore .`.
- **No volver a sugerir** los enfoques ya intentados sin nueva evidencia.

---

## Roles de usuario

| Rol | Descripción |
|---|---|
| `dev` | Cuenta única, protegida, creada directamente en BD (`protegido: true`). No aparece en el selector de registro. No se puede eliminar. |
| `admin` | Puede aprobar/rechazar cuentas pendientes. |
| `user` | Nutriólogo estándar, acceso a pacientes. |

## Flujo de cuentas
```
Registro → estado: "pendiente" → Admin aprueba → estado: "activo"
Login bloqueado si estado != "activo"
```

---

## Features pendientes (no iniciar sin confirmar con Joaco)

- [ ] Panel de notificaciones admin (aprobación de cuentas)
- [ ] Barra de búsqueda en `HomeScreen`
- [ ] Fix definitivo de `ModalBottomSheet`
- [ ] Logout y manejo de 401
- [ ] Migración MongoDB → PostgreSQL (Aiven + Prisma/TypeORM)
- [ ] Portal web React/Astro
- [ ] Modo offline (Room DB)

---

## Lo que NO hacer

- ❌ No sugerir `confirmValueChange = { false }` en `ModalBottomSheet` — congela la app.
- ❌ No usar `dynamicColor = true` — rompe el tema en Android 12+.
- ❌ No eliminar los archivos Mongoose existentes durante la migración a PostgreSQL.
- ❌ No agregar el rol `dev` al selector de registro en la app.
- ❌ No envolver respuestas en diffs parciales — entregar archivos completos.
- ❌ No asumir que el JWT está implementado — el login devuelve el objeto usuario directamente, sin token por ahora.
