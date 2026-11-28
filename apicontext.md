# Contexto de SaberComer-API para el front-end

Referencia completa de la API para construir el front-end (SaberComer-WebApp). Describe el estado de la rama `develop`. Si algo de aquí no coincide con lo que responde la API, manda la API: revisa el código del backend o su `README.md`.

## Resumen

- API REST en JSON hecha con Express 5, Prisma 7 y PostgreSQL (Aiven).
- Gestiona usuarios del sistema, fichas de pacientes, controles clínicos y registros de medidas de una clínica de nutrición.
- Autenticación con JWT (RS256) en la cabecera `Authorization: Bearer <token>`.
- Todo el texto de la API (mensajes de error, campos) está en español.

## URLs

| Entorno | URL base |
|---|---|
| Local | `http://localhost:3010` |
| Develop (Render) | `https://sabercomer-api-develop.onrender.com` |
| Producción | Aún no desplegada con esta versión |

- La URL base debe ir en una variable de entorno del front (por ejemplo `VITE_API_URL`), nunca escrita en el código.
- **CORS:** la API acepta los orígenes de su variable `WEBAPP_URL`. Fuera de producción también acepta `http://localhost:5173` (Vite). Si el front desplegado recibe errores de CORS, hay que añadir su URL a `WEBAPP_URL` en Render.
- **Plan gratuito de Render:** el servicio se duerme tras unos 15 minutos sin uso. La primera petición después puede tardar 30–60 segundos, así que el front debe mostrar un estado de carga y no dar por caída la API demasiado pronto. `GET /health` sirve para despertarla.

## Autenticación

### Flujo

1. `POST /users/login` con `{ "correo": "...", "password": "..." }`.
2. La respuesta trae `token`, `expiresAt` (fecha ISO) y `user`.
3. Guarda `token`, `expiresAt` y `user`, y envía `Authorization: Bearer <token>` en cada petición protegida.
4. Si una petición responde **401**, la sesión ya no vale (caducó, cambió la contraseña o se desactivó la cuenta): borra la sesión guardada y lleva al login.
5. El token dura 7 días por defecto. No hay tokens de refresco: al caducar, hay que iniciar sesión otra vez.
6. No existe un endpoint de logout: cerrar sesión consiste en borrar el token del front.

```json
// POST /users/login → 200
{
  "message": "Login exitoso",
  "token": "eyJhbGciOiJSUzI1NiIs...",
  "expiresAt": "2026-12-05T06:34:06.000Z",
  "user": {
    "id": "uuid", "usuario": "ana", "correo": "ana@ejemplo.com",
    "rol": "user", "estado": "activo", "protegido": false,
    "createdAt": "...", "updatedAt": "..."
  }
}
```

Errores del login:

| Código | Cuándo | Qué mostrar |
|---|---|---|
| 400 | Falta el correo o la contraseña | Validación del formulario |
| 401 | Correo o contraseña incorrectos (mismo mensaje en los dos casos) | `message` |
| 403 | Cuenta `pendiente` (sin aprobar) o `rechazada` | `message`; por ejemplo "Tu cuenta está pendiente de aprobación." |
| 429 | Más de 10 intentos fallidos en 15 minutos desde la misma IP | `message`; hay que esperar |

### Inicio de sesión sin conexión

El token está firmado con la clave privada del servidor y se puede verificar con su **clave pública**, sin conexión.

- **Obtener la clave:** `GET /users/public-key` devuelve el PEM en texto plano. Se puede descargar en el primer arranque con conexión y guardarla, o incluirla en el build.
- **Verificar:** se recomienda la librería `jose`, que funciona en el navegador:

```js
import { importSPKI, jwtVerify } from 'jose';

const key = await importSPKI(PUBLIC_KEY_PEM, 'RS256');
const { payload } = await jwtVerify(token, key, { issuer: 'sabercomer-api' });
// payload.sub = id del usuario, payload.usuario, payload.correo, payload.rol,
// payload.iat y payload.exp (en segundos)
```

- **Si es válido:** permite entrar en modo sin conexión con los datos de `payload` o del `user` guardado. Si `jwtVerify` lanza un error (token caducado o manipulado), pide iniciar sesión cuando haya conexión.
- **Limitación:** sin conexión no se sabe si la cuenta se desactivó o cambió de contraseña. Al volver la conexión, la primera petición lo comprueba; si responde 401, cierra la sesión.
- **Nunca** pongas la clave privada en el front.

### Roles

| Rol | Puede |
|---|---|
| `user` | Ver y gestionar pacientes, controles y medidas. Editar su propio usuario, correo y contraseña. |
| `admin` | Lo anterior, y además buscar usuarios, aprobar o rechazar cuentas, cambiar roles (sin asignar `dev`), restablecer contraseñas y eliminar usuarios. No puede actuar sobre cuentas `dev`. |
| `dev` | Todo, incluido crear cuentas `dev` o protegidas y marcar cuentas como protegidas. |

- Una cuenta `protegido: true` no se puede eliminar.
- El front puede ocultar opciones según `user.rol`, pero la API comprueba los permisos siempre: una acción no permitida responde 403.

## Formato general

- **Cuerpo:** JSON, con `Content-Type: application/json`. Máximo 100 kb.
- **Errores:** siempre `{ "message": "texto en español" }`, que se puede mostrar al usuario tal cual.
- **Ids:** son UUID. Un id mal formado responde 400 antes de buscar.
- **Fechas en las respuestas:** cadenas ISO en UTC, por ejemplo `"2026-11-20T06:00:00.000Z"`. Muéstralas con la zona del usuario, por ejemplo con `toLocaleDateString('es-MX')`.
- **Campos ignorados en el body:** `id`, `createdAt`, `updatedAt`, `pacienteId` y las relaciones. No hace falta enviarlos.
- **Solo valores simples:** cada campo del body debe ser texto, número, booleano o `null`. Un objeto o un array responde 400.
- **Tipos:** los números van como número (`70.5`, no `"70.5"`) y los booleanos como `true`/`false`. Las excepciones son `telefono`, que acepta número o texto de dígitos, y `calificacion`, que acepta `"9"`.
- **Campos desconocidos:** un campo que no existe en el modelo responde 400 ("Los datos enviados no tienen el formato esperado.").

### Códigos de respuesta

| Código | Significado |
|---|---|
| 200 / 201 | Correcto / creado |
| 400 | Datos o parámetros inválidos |
| 401 | Sin token, token inválido o caducado, o cuenta desactivada: cerrar sesión |
| 403 | Sin permisos, o cuenta pendiente o rechazada al iniciar sesión |
| 404 | No existe el recurso (por ejemplo, la ficha) |
| 409 | El usuario o correo ya está registrado |
| 413 | Body de más de 100 kb |
| 429 | Demasiadas peticiones: esperar (límite general de 300 cada 15 minutos por IP) |
| 500 | Error interno, con un mensaje genérico |
| 503 | Solo `/health`: la base de datos no responde |

### Listas y paginación

Todas las rutas que devuelven varios elementos aceptan `?page=` (por defecto 1) y `?limit=` (por defecto 20, máximo 100):

```json
{ "data": [ ... ], "page": 1, "limit": 20, "total": 57, "totalPages": 3 }
```

- Una lista sin resultados responde **200** con `"data": []` y `"total": 0`. No es un error; muestra un estado vacío.
- Una página fuera de rango también devuelve `data: []`.
- Un `page` o `limit` inválido (0, negativo, decimal o mayor que 100) responde 400.
- Orden de cada lista:
  - Fichas: por `nombre`.
  - Controles y medidas: del más reciente al más antiguo (`fecha`).
  - Usuarios: por `usuario`.

### Fechas y zona horaria

La clínica trabaja en `America/Mexico_City`.

- **Al enviar una fecha de calendario** (nacimiento, día de un control), usa `"AAAA-MM-DD"`. La API la guarda como la medianoche de ese día en México. No la conviertas antes a ISO con `new Date('1990-05-10').toISOString()`: eso la pasa a UTC y puede cambiar el día.
- **Al enviar un momento exacto**, una ISO completa (`"2026-11-20T15:30:00-06:00"`) se guarda tal cual.
- **Al buscar por día** (`/date/:fecha`, `/startdate/:fecha`), usa `AAAA-MM-DD`. Devuelve lo de ese día en hora de México, incluidos los registros de la noche aunque en UTC ya sea el día siguiente.
- **Al mostrar** una fecha de calendario (como `fechaNacimiento`), formatéala en la zona de México para no ver el día anterior:

```js
new Date(ficha.fechaNacimiento).toLocaleDateString('es-MX', { timeZone: 'America/Mexico_City' })
```

## Modelos

### Usuario (respuestas)

La API nunca devuelve la contraseña.

| Campo | Tipo | Notas |
|---|---|---|
| `id` | uuid | |
| `usuario` | string | Único, 1–50 caracteres |
| `correo` | string | Único, se guarda en minúsculas |
| `rol` | `"user"` \| `"admin"` \| `"dev"` | |
| `estado` | `"pendiente"` \| `"activo"` \| `"rechazado"` | Solo `activo` puede iniciar sesión |
| `protegido` | boolean | No se puede eliminar |
| `createdAt`, `updatedAt` | ISO | |

**Contraseña:** entre 8 caracteres y 72 bytes, con al menos una letra y un número. Conviene validarla también en el formulario con estas mismas reglas.

### FichaPaciente

| Campo | Tipo | Obligatorio al crear | Por defecto |
|---|---|---|---|
| `id` | uuid | — | generado |
| `nombre` | string | **sí** | |
| `telefono` | string (solo dígitos) | **sí** | |
| `fechaNacimiento` | fecha | **sí** | |
| `fechaInicio` | fecha | no | ahora |
| `direccion`, `ciudad`, `ocupacion` | string \| null | no | `""` |
| `notasAdicionales` | string \| null | no | `null` |

Antecedentes heredofamiliares (AHF):

| Campo | Tipo | Por defecto |
|---|---|---|
| `ahfHta` | boolean | `false` |
| `ahfDm` | boolean | `false` |
| `ahfCa` | boolean | `false` |
| `ahfTiroides` | boolean | `false` |
| `ahfCardiopatias` | boolean | `false` |
| `ahfOtros` | string \| null | `"Ninguno"` |

Antecedentes personales no patológicos (APNP):

| Campo | Tipo | Por defecto |
|---|---|---|
| `apnpTabaquismo` | boolean | `false` |
| `apnpDrogas` | boolean | `false` |
| `apnpOh` | boolean | `false` |

Antecedentes personales patológicos (APP):

| Campo | Tipo | Por defecto |
|---|---|---|
| `appEnfermedades` | string \| null | `"Ninguna"` |
| `appTraumaticos` | string \| null | `"Ninguno"` |
| `appQuirurgicos` | string \| null | `"Ninguno"` |
| `appAlergiaMeds` | string \| null | `"Ninguna"` |
| `appAlergiaAlim` | string \| null | `"Ninguna"` |

Antecedentes gineco-obstétricos (AGO):

| Campo | Tipo | Por defecto |
|---|---|---|
| `agoG`, `agoP`, `agoC`, `agoA`, `agoFur`, `agoOtros` | string \| null | `""` |

Control de peso (CDP):

| Campo | Tipo | Por defecto |
|---|---|---|
| `cdpAntecedentes` | string \| null | `""` |
| `cdpPesoInicio`, `cdpPesoIdeal`, `cdpSuIdeal` | number \| null | `null` (kg) |
| `cdpEstatura` | number \| null | `null` (metros, por ejemplo `1.62`) |

Más `createdAt` y `updatedAt` (ISO).

### ControlClinico

| Campo | Tipo | Notas |
|---|---|---|
| `id` | uuid | |
| `pacienteId` | uuid | Se toma de la URL al crear |
| `fecha` | fecha | Por defecto, ahora |
| `peso` | number \| null | kg |
| `calificacion` | int \| null | De 0 a 10 |
| `tx`, `guia`, `observaciones` | string \| null | Por defecto `""` |
| `mesoterapia`, `acupuntura`, `ejercicios`, `agua` | boolean | Por defecto `false` |
| `createdAt`, `updatedAt` | ISO | |

### RecordMedidas

| Campo | Tipo | Notas |
|---|---|---|
| `id` | uuid | |
| `pacienteId` | uuid | Se toma de la URL al crear |
| `fecha` | fecha | Por defecto, ahora |
| `busto`, `abdomenAlto`, `ombligo`, `cadera` | number \| null | cm |
| `observaciones` | string \| null | Por defecto `""` |
| `createdAt`, `updatedAt` | ISO | |

## Endpoints

Leyenda de acceso: 🌐 público · 🔒 con sesión · 👑 admin o dev · 🛠 solo dev. "Lista" significa una respuesta paginada `{ data, page, limit, total, totalPages }`.

### General

| Método | Ruta | Acceso | Respuesta |
|---|---|---|---|
| GET | `/health` | 🌐 | `{ "status": "ok" }` o 503. Sirve para despertar el servicio. |

### Usuarios (`/users`)

| Método | Ruta | Acceso | Body | Respuesta |
|---|---|---|---|---|
| POST | `/users/login` | 🌐 | `{ correo, password }` | `{ message, token, expiresAt, user }` |
| GET | `/users/public-key` | 🌐 | — | PEM en texto plano |
| POST | `/users` | 🌐 / 👑 | `{ usuario, correo, password, rol?, protegido? }` | 201 Usuario |
| GET | `/users/me` | 🔒 | — | Usuario de la sesión |
| GET | `/users/email/:email` | 👑 | — | Usuario. Codifica el correo con `encodeURIComponent`. |
| GET | `/users/role/:role` | 👑 | — | Lista de usuarios (`dev`, `admin` o `user`) |
| GET | `/users/estado/:estado` | 👑 | — | Lista de usuarios (`pendiente`, `activo` o `rechazado`) |
| PATCH | `/users/:id` | 🔒 él mismo / 👑 | ver abajo | Usuario |
| PATCH | `/users/estado/:id` | 👑 | `{ estado: "activo" \| "rechazado" }` | Usuario |
| PATCH | `/users/protegido/:id` | 🛠 | `{ protegido: true \| false }` | Usuario |
| DELETE | `/users/:id` | 👑 | — | Usuario eliminado |

Detalles del registro (`POST /users`):
- **Sin sesión** (registro público): siempre crea una cuenta `user` en estado `pendiente`. Hay que mostrar algo como "Tu cuenta está pendiente de aprobación". Enviar `rol` distinto de `user` o `protegido: true` responde 403.
- **Con sesión de admin o dev:** se puede indicar `rol`. Solo un dev puede crear cuentas `dev` o con `protegido: true`; esas nacen ya activas.
- **Límite:** 5 registros públicos por hora desde la misma IP; más allá responde 429.

Detalles de `PATCH /users/:id`:
- **Sobre sí mismo:** se pueden enviar `usuario`, `correo` y `password`.
  - Para cambiar la contraseña hay que enviar también `passwordActual`; si es incorrecta, responde 401.
  - Cambiar la contraseña invalida los tokens anteriores. La respuesta trae `session: { token, expiresAt }`: **sustituye el token guardado por este**, o la siguiente petición responderá 401.
- **Admin o dev sobre otro usuario:** además de esos campos, `rol`.
  - Un admin o dev puede restablecer la contraseña de otro sin `passwordActual`; en ese caso la respuesta no trae `session`.
- **Campos no permitidos:** `estado`, `protegido` u otros responden 403; tienen sus propias rutas.

Pantallas típicas de administración:
- **Cuentas por aprobar:** `GET /users/estado/pendiente` y, por cada una, `PATCH /users/estado/:id` con `{ "estado": "activo" }` o `"rechazado"`.
- **Listado de usuarios:** `GET /users/role/user`, `/role/admin` y `/role/dev`.

### Fichas de pacientes (`/fichaPacientes`, 🔒)

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/fichaPacientes` | Lista de fichas |
| GET | `/fichaPacientes/id/:id` | Ficha (404 si no existe) |
| GET | `/fichaPacientes/name/:nombre` | Lista; busca por parte del nombre, sin distinguir mayúsculas |
| GET | `/fichaPacientes/tel/:telefono` | Lista; busca por parte del teléfono (solo dígitos) |
| GET | `/fichaPacientes/startdate/:fecha` | Lista de fichas iniciadas ese día (`AAAA-MM-DD`). `/day/:fecha` es equivalente. |
| POST | `/fichaPacientes` | 201 Ficha. Requiere `nombre`, `telefono` y `fechaNacimiento`. |
| PATCH | `/fichaPacientes/:id` | Ficha. Solo hace falta enviar los campos que cambian. |
| DELETE | `/fichaPacientes/:id` | Ficha eliminada. **También borra sus controles y medidas**: pide confirmación en el front. |

Nota: para obtener una ficha la ruta es `/fichaPacientes/id/:id`, pero para editar y borrar es `/fichaPacientes/:id`.

### Controles clínicos (`/controlClinico`, 🔒)

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/controlClinico` | Lista de todos los controles |
| GET | `/controlClinico/paciente/:idFicha` | Lista de los controles de un paciente (404 si la ficha no existe) |
| GET | `/controlClinico/:id` | Control |
| GET | `/controlClinico/date/:fecha` | Lista de los controles de ese día |
| GET | `/controlClinico/rating/:calificacion` | Lista de los controles con esa calificación (entero de 0 a 10) |
| POST | `/controlClinico/:idFicha` | 201 Control. **El `:id` de la URL es el de la ficha del paciente.** |
| PATCH | `/controlClinico/:id` | Control (`:id` del control) |
| DELETE | `/controlClinico/:id` | Control eliminado |

### Registros de medidas (`/recordMedidas`, 🔒)

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/recordMedidas` | Lista de todos los registros |
| GET | `/recordMedidas/paciente/:idFicha` | Lista de los registros de un paciente |
| GET | `/recordMedidas/:id` | Registro |
| GET | `/recordMedidas/date/:fecha` | Lista de los registros de ese día |
| POST | `/recordMedidas/:idFicha` | 201 Registro. **El `:id` de la URL es el de la ficha.** |
| PATCH | `/recordMedidas/:id` | Registro |
| DELETE | `/recordMedidas/:id` | Registro eliminado |

## Ejemplos

```js
// Cliente mínimo
const API = import.meta.env.VITE_API_URL;

async function api(path, { method = 'GET', body, token } = {}) {
  const res = await fetch(`${API}${path}`, {
    method,
    headers: {
      ...(body ? { 'Content-Type': 'application/json' } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: body ? JSON.stringify(body) : undefined,
  });
  const data = res.headers.get('content-type')?.includes('json') ? await res.json() : await res.text();
  if (!res.ok) {
    if (res.status === 401) { /* borrar la sesión y llevar al login */ }
    throw Object.assign(new Error(data?.message ?? 'Error de red'), { status: res.status });
  }
  return data;
}
```

```js
// Crear una ficha
await api('/fichaPacientes', { method: 'POST', token, body: {
  nombre: 'María Fernanda Gómez',
  telefono: '5512345678',
  fechaNacimiento: '1988-03-14',   // AAAA-MM-DD, sin convertir a ISO
  ciudad: 'Ciudad de México',
  ahfDm: true,
  cdpPesoInicio: 82.5,             // número, no texto
  cdpEstatura: 1.62
}});

// Historial de controles de un paciente, página 1
const { data, total, totalPages } = await api(`/controlClinico/paciente/${fichaId}?page=1&limit=20`, { token });

// Registrar un control
await api(`/controlClinico/${fichaId}`, { method: 'POST', token, body: {
  fecha: '2026-11-27', peso: 79.6, calificacion: 9, agua: true, ejercicios: true,
  observaciones: 'Buen avance'
}});

// Cambiar la propia contraseña (guardar el token nuevo)
const res = await api(`/users/${user.id}`, { method: 'PATCH', token, body: {
  password: 'NuevaClave2026', passwordActual: 'ClaveActual2026'
}});
saveToken(res.session.token, res.session.expiresAt);
```

## Datos de prueba en develop

- La base de develop se carga con el seed del backend: una cuenta `dev` y 3 pacientes ficticios, cada uno con 3 controles y 3 registros de medidas, uno por semana desde septiembre–octubre de 2026.
- Las credenciales de la cuenta dev están en el `.env` del backend (`SEED_DEV_*`). No las copies al repositorio del front.
- Para probar con otros roles, crea cuentas desde la propia API con la cuenta dev.
