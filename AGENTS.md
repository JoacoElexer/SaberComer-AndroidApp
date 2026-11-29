# AGENTS.md — SaberComer

Contexto de proyecto para agentes de IA.
Leer este archivo al inicio de cualquier sesión antes de sugerir cambios.

---

## ¿Qué es SaberComer?

Ecosistema de gestión clínica para nutriólogos. Un solo desarrollador (Joaco).
Tres componentes: API Node.js, app Android Kotlin/Compose, portal web React/Astro (no iniciado).

---

## Reglas de trabajo

- **Leer el código real antes de sugerir cambios.** No asumir estructuras del contexto de entrenamiento.
- **Diagnosticar antes de proponer.** Si hay un bug, identificar la causa raíz antes de escribir código.
- **Git como red de seguridad.** Joaco usa `git restore .` cuando un enfoque falla. No acumular cambios sin confirmar que el anterior funcionó; un commit por fase.
- **Reemplazos completos, no diffs parciales.** Entregar archivos completos listos para copiar/pegar.
- **Foco secuencial.** Resolver bloqueadores antes de avanzar a nuevas features.
- **Idioma del código:** español para nombres de variables, comentarios y mensajes de usuario. Inglés para nombres de paquetes y convenciones Android/Node.
- **Sin atribución de IA en el repo.** Nada de líneas `Co-Authored-By`, "Generated with…" ni menciones a asistentes de IA en commits, PRs, comentarios o archivos.

---

## Stack

### API (`SaberComer-API`)
```
Node.js + Express 5
PostgreSQL (Aiven) + Prisma 7
Contraseñas con bcrypt (política: 8+ caracteres, al menos una letra y un número, máx. 72 bytes)
JWT RS256 en "Authorization: Bearer <token>" (dura 7 días, sin refresh ni logout)
helmet, límites de peticiones (general, login y registro), body máx. 100 kb
Desplegada en Render (plan gratuito: se duerme tras ~15 min, la primera petición tarda hasta ~60 s)
```

> La referencia completa de la API (rutas, modelos, códigos, fechas) está en `apicontext.md`.
> Si algo no coincide con lo que responde la API, manda la API.

| Entorno | URL |
|---|---|
| Local | `http://localhost:3010` (desde el emulador: `http://10.0.2.2:3010/`) |
| Develop (Render) | `https://sabercomer-api-develop.onrender.com/` |
| Producción | Aún no desplegada con la versión nueva |

### Android (`SaberComer-AndroidApp`, rama: `main`)
```
Kotlin + Jetpack Compose
MVVM: ViewModel → Repository → Retrofit → API
StateFlow para estado de UI
Material3 con modo claro y oscuro según el sistema (paleta propia — NO dynamic color)
Navigation Compose (NavHost)
Gson para serialización JSON
OkHttp con AuthInterceptor + logging interceptor (BODY solo en debug)
```

---

## Configuración de la URL (Android)

La URL **no** va escrita en el código. Sale de `BuildConfig.API_BASE_URL`, definida en `app/build.gradle.kts`:

- `debug`: `api.url` de `local.properties` si existe; si no, develop.
- `release`: por ahora también develop (TODO: cambiar cuando exista producción).

```properties
# local.properties (no se sube a git) — para usar la API local desde el emulador
api.url=http://10.0.2.2:3010/
```

---

## Arquitectura de datos (Android): DTOs + mappers

La API responde con modelos **planos**; la app usa modelos con secciones. Se separan así:

```
BackEnd/dto/       → copian exactamente el JSON de la API (UsuarioDto, PacienteDto,
                     ControlClinicoDto, RecordMedidasDto, PaginaDto<T>, *RequestDto)
BackEnd/mappers/   → convierten DTO ↔ modelo (aUsuario(), aPaciente(), aControlClinico(),
                     aRecordMedidas(), aRequestDto())
FrontEnd/models/   → lo que usan ViewModels y pantallas
```

- Las pantallas **nunca** usan DTOs directamente; el repositorio convierte.
- El body de POST/PATCH siempre se arma con un `*RequestDto` plano. La API responde **400** si recibe objetos anidados, arrays o campos desconocidos (como `_id`).
- Gson omite los `null`: en un PATCH, un campo `null` significa "no cambiar".

### Modelos de la app
```kotlin
data class Usuario(id, usuario, correo, rol: String, estado: String, protegido: Boolean)
data class Paciente(id, nombre, telefono, fechaNacimiento, fechaInicio, direccion, ciudad,
                    ocupacion, ahf, apnp, app, ago, cdp, notasAdicionales)
data class ControlClinico(id, pacienteId, fecha, peso, tx, guia, observaciones,
                          calificacion, opcionesControl)
data class RecordMedidas(id, pacienteId, fecha, medidas: MedidasCorporales?, observaciones)
data class Pagina<T>(elementos, pagina, totalPaginas, total)
data class RangoFechas(desde: LocalDate, hasta: LocalDate)
enum class FiltroPaciente { NOMBRE, TELEFONO, FECHA_INICIO }
```

> Todos los ids son **UUID**. En `ControlClinico` y `RecordMedidas`, `id` es el del registro y `pacienteId` es el de la ficha.

---

## Sesión y autenticación (Android)

- `SessionManager` (singleton, SharedPreferences) guarda `token`, `expiresAt` y el `Usuario`.
- `AuthInterceptor` añade `Authorization: Bearer` a toda ruta protegida.
- Si una ruta protegida responde **401**, se borra la sesión y `sesionExpirada` emite → `MainActivity` navega al login. En `/users/login`, un 401 es "credenciales incorrectas" y **no** cierra sesión.
- Al arrancar, si hay token vigente se entra directo a Home.
- Cerrar sesión = `repository.cerrarSesion()` (borrar el token; la API no tiene logout). El botón está en Mi cuenta (`CuentaScreen`, `CuentaViewModel`).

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

### Repository
```kotlin
safeApiCall { api.algo() }            // Resource<DTO>; en error usa el "message" de la API
    .mapear { it.aModelo() }          // Resource<DTO> → Resource<Modelo>
borrar { api.deleteAlgo(id) }         // DELETE → Resource<Boolean>
obtenerTodasLasPaginas(pedir, transformar)  // junta todas las páginas de un historial
```
- **Listas paginadas:** `{ data, page, limit, total, totalPages }`. Una lista vacía responde **200** con `data: []`.
- **Un 404 es un error real** (por ejemplo, la ficha no existe). Ya no se usa "404 = lista vacía".

### Fechas
La clínica trabaja en `America/Mexico_City` (`DateUtils.ZONA_CLINICA`). La API responde ISO en UTC.
```kotlin
DateUtils.formatearFecha(iso)        // "15 de enero de 2026" (en hora de México)
DateUtils.formatearFechaCorta(iso)   // "15/01/2026"
DateUtils.isoAFechaLocal(iso)        // "2026-01-15" para mostrar/editar/enviar
DateUtils.formatearRango(desde, hasta)
```
- **Al enviar** una fecha de calendario: `"AAAA-MM-DD"` tal cual. Nunca convertirla antes a ISO/UTC (puede cambiar el día).
- **Nunca** cortar el ISO con `substring(0, 10)`: un registro de la noche quedaría con el día siguiente.

### Tema y colores (modo claro / oscuro)
- `Theme.kt` sigue `isSystemInDarkTheme()` con esquemas Material3 propios armados desde la paleta. Sin `dynamicColor`.
- `ui/theme/Color.kt` define `ColoresApp` (paleta semántica) en `ColoresClaros` y `ColoresOscuros`.
- En pantallas y componentes **siempre** usar la paleta, nunca colores fijos:
```kotlin
MaterialTheme.coloresApp.fondo            // fondo de pantalla
MaterialTheme.coloresApp.superficie       // Card, diálogos, sheets, campos
MaterialTheme.coloresApp.texto / .textoSecundario
MaterialTheme.coloresApp.borde / .divisor
MaterialTheme.coloresApp.primario / .sobrePrimario
MaterialTheme.coloresApp.peligro
MaterialTheme.coloresApp.encabezadoInicio / .encabezadoFin   // degradado del header
MaterialTheme.coloresApp.fondoAcceso / .campoAcceso / .enlace // login y registro
```
- `Color.White` solo para texto o íconos sobre azul, rojo o el encabezado (es blanco en los dos modos).
- Íconos PNG oscuros: teñirlos con `ColorFilter.tint(MaterialTheme.coloresApp.texto)`.
- `values-night/themes.xml` hace que la ventana arranque oscura en modo oscuro.

---

## Estructura de navegación Android

```
Login → Home (lista de pacientes paginada + buscador)
             ├── CrearPaciente
             └── DetallePaciente (3 tabs)
                      ├── Tab 0: Ficha (editable)
                      ├── Tab 1: Control Clínico (lista + filtro por fechas + ModalBottomSheet)
                      └── Tab 2: Récord de Medidas (lista + filtro por fechas + ModalBottomSheet)
Register (desde Login) → vuelve a Login con aviso de "cuenta pendiente"
Home (avatar del header) → Mi cuenta
             ├── Datos de la cuenta (refrescados con GET /users/me)
             ├── Solicitudes de cuenta (solo admin/dev): aprobar / rechazar
             └── Cerrar sesión → Login sin historial
```
- El avatar de Home muestra un globo rojo con el número de cuentas pendientes (solo admin/dev).

### Búsquedas
- **Home:** solo los filtros que ofrece la API, uno a la vez: nombre (parcial), teléfono (parcial, solo dígitos) y fecha de inicio (un día). Búsqueda con espera de 400 ms; scroll infinito de 20 en 20.
- **Controles y medidas:** la API no tiene ruta "paciente + fecha" (`/date/:fecha` es de **todos** los pacientes). Se descarga el historial completo con `/paciente/{idFicha}` y se filtra **en el teléfono** por `RangoFechas` (un solo día = mismo inicio y fin).

---

## Bloqueadores conocidos

### ModalBottomSheet — cierre inesperado ⚠️
- **Síntoma:** El sheet se cierra al presionar atrás o al cerrar el teclado.
- **Intentos fallidos:** `BackHandler` fuera del sheet, `BackHandler` dentro del contenido, `confirmValueChange = { false }` (congela la app), `SoftwareKeyboardController.hide()`.
- **Causa probable:** el botón del sistema para bajar el teclado envía "atrás", y el sheet lo usa para cerrarse.
- **Intento actual (pendiente de probar):** `properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false)` en los sheets de control y medidas. El sheet se cierra con Cancelar, Guardar, deslizando hacia abajo o tocando fuera; "atrás" ya no lo cierra.
- **Estado:** Sin confirmar en dispositivo.
- **No volver a sugerir** los enfoques ya intentados sin nueva evidencia.

---

## Roles de usuario

| Rol | Descripción |
|---|---|
| `dev` | Cuenta única, protegida (`protegido: true`), creada con el seed de la API. No aparece en el registro. No se puede eliminar. |
| `admin` | Puede aprobar/rechazar cuentas pendientes, cambiar roles (sin asignar `dev`), restablecer contraseñas y eliminar usuarios. |
| `user` | Nutriólogo estándar, acceso a pacientes. |

## Flujo de cuentas
```
Registro público → siempre rol "user", estado "pendiente" → Admin aprueba → estado "activo"
Login con cuenta pendiente o rechazada → 403 con mensaje de la API
```
- El registro de la app **no** tiene selector de rol: la API responde 403 si un registro público envía un rol distinto de `user`.

---

## Features pendientes (no iniciar sin confirmar con Joaco)

- [ ] Probar en emulador las fases de integración con la API nueva (sesión, pacientes, controles, medidas, cuenta)
- [x] Panel de cuenta con solicitudes de admin (aprobar / rechazar) y globo de pendientes en Home
- [x] Botón de cerrar sesión (en Mi cuenta)
- [x] Modo oscuro según el sistema (pendiente de revisar en dispositivo)
- [ ] Cambio de contraseña (guardar el nuevo token de `session`; un 401 por `passwordActual` incorrecta no debe cerrar sesión)
- [ ] Fix definitivo de `ModalBottomSheet`
- [ ] URL de producción cuando se despliegue
- [ ] Portal web React/Astro
- [ ] Modo sin conexión con sincronización (ver "Plan acordado"; el JWT se puede verificar sin conexión con `GET /users/public-key`)
- [ ] Papelera de reciclaje de pacientes (ver "Plan acordado")
- [ ] Notificaciones del sistema con interruptores en Mi cuenta (ver "Plan acordado")
- [ ] Registro desde fotos de hojas en papel con OCR (ver "Plan acordado")

---

## Plan acordado (sin construir todavía)

Decisiones tomadas con Joaco el 2026-11-28. No volver a discutir lo ya decidido; solo preguntar lo marcado como pendiente.

### Modo sin conexión — opción B (app + cambios pequeños en la API)
Rama: `feature/offline-sync`.
- **API:**
  - Aceptar el UUID generado en el teléfono al crear (hoy lo ignora y genera el suyo).
  - Permitir pedir solo cambios: `?actualizadoDesde=<fecha>` (con `updatedAt`).
  - Borrado lógico (`deletedAt`) en lugar de borrado real en cascada.
- **App:**
  - Room como fuente de verdad: las pantallas leen de la base local (buscador y filtros funcionan sin red).
  - Cola de cambios pendientes, enviados en el orden en que se hicieron.
  - Sincronización con WorkManager al volver la red, aunque la app esté cerrada.
  - Barra discreta: "Sin conexión · N cambios pendientes" / "Sincronizado".
  - Sesión: entra sin red si ya hubo login; el primer login y la renovación del token (7 días) necesitan conexión.
- **Conflictos:** gana el último en guardar, pero antes de enviar una edición se compara el `updatedAt` del servidor; si cambió, se avisa en lugar de sobrescribir.
- **Alcance propuesto (pendiente de confirmar):** ver y buscar pacientes, y CRUD de fichas, controles y medidas sin conexión. Registro, aprobación de cuentas y cambio de contraseña solo en línea.
- **Fases:** Room → escritura local y cola → sincronización con WorkManager → barra de estado → conflictos y pruebas.

### Papelera de reciclaje
- Los pacientes eliminados van a una papelera y se pueden recuperar con sus controles y medidas (se apoya en el borrado lógico).
- **Pendiente:** cuánto tiempo se guardan y quién puede restaurar o vaciar la papelera.

### Usuarios simultáneos
- Máximo 5 (caso rarísimo); lo normal es 1 o 2.

### Notificaciones
- Se activan y desactivan desde **Mi cuenta**.
- **Pendiente:** revisar los detalles. Candidatas: solicitudes de cuenta (admin), cambios sin sincronizar, conflictos, sesión por vencer, pacientes sin seguimiento (días por definir), "tu cuenta fue aprobada" (requeriría Firebase o correo).
- Propuesta técnica: empezar con WorkManager (revisión periódica, solo con red) y canales separados; Firebase solo si hace falta. Pedir el permiso de Android 13+ en un momento con sentido, no al abrir la app.

### Registro desde fotos de hojas en papel (escaneo)
Decisiones del 2026-11-29. Rama: `feature/paper-scan`.
- **Formatos:** las hojas son formatos impresos que se llenan a mano en la consulta: ficha clínica, control clínico y récord de medidas.
- **Captura:** una o varias fotos seguidas. Con la cámara activa se elige el tipo de hoja (ficha / control / medidas) o se usa la detección automática por el título impreso; **cuál de las dos queda se decide después de probarlas**. Recorte y enderezado con ML Kit Document Scanner.
- **Paciente:** antes de guardar se elige con un selector/buscador sobre los pacientes existentes. Si la hoja es una ficha clínica, se crea un paciente nuevo (primero la ficha, luego sus controles y medidas).
- **Varios registros por hoja:** el control clínico y el récord de medidas tienen una tabla con varias fechas; una foto genera **varios registros** para confirmar.
- **Revisión:** "Siguiente" abre la revisión hoja por hoja: foto arriba (con zoom) y el formulario de siempre ya llenado abajo, con lo dudoso marcado. **Confirmar** guarda y descarta la foto; **Descartar** la borra sin guardar. Nunca se guarda sin confirmar.
- **Fotos:** solo en la caché de la app, se borran al confirmar o descartar.
- **Lectura (OCR):** empezar con ML Kit Text Recognition en el teléfono (gratis, sin conexión, privado), leyendo por posición gracias al formato fijo. Las casillas marcadas (AHF, opciones del control) se detectan aparte, por cuánto está rellena la casilla. La lectura va detrás de una interfaz intercambiable ("lector de hoja") para poder cambiarla por un OCR en la nube (p. ej. Azure Document Intelligence) si la letra a mano no se lee bien.
- **Pendiente:** Joaco compartirá fotos reales de cada formato (con datos tapados) para un prototipo que mida qué tanto lee el OCR del teléfono antes de construir el resto.

---

## Lo que NO hacer

- ❌ No sugerir `confirmValueChange = { false }` en `ModalBottomSheet` — congela la app.
- ❌ No usar `dynamicColor = true` — rompe los colores de marca en Android 12+.
- ❌ No escribir colores fijos (`Color.White`, `Color.Black`, `Color(0xFF...)`) en pantallas: usar `MaterialTheme.coloresApp`.
- ❌ No agregar el rol `dev` (ni ningún selector de rol) al registro de la app.
- ❌ No escribir la URL de la API en el código: usar `BuildConfig.API_BASE_URL`.
- ❌ No enviar objetos anidados ni campos que la API no conoce: usar los `*RequestDto` planos.
- ❌ No usar DTOs en las pantallas ni modelos de la app en `ApiService`.
- ❌ No envolver respuestas en diffs parciales — entregar archivos completos.
- ❌ No agregar atribución de IA en commits, PRs ni archivos.
