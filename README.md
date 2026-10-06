# SaberComer

> Ecosistema de gestión de pacientes y consultorios para nutriólogos.

SaberComer es una plataforma multi-componente diseñada para facilitar el trabajo clínico diario de nutriólogos: registro de pacientes, historial clínico, seguimiento de medidas corporales y administración de cuentas con flujo de aprobación.

---

## Componentes

| Componente | Stack | Estado |
|---|---|---|
| **SaberComer API** | Node.js · Express · MongoDB/Mongoose | ✅ Desplegado en Render |
| **SaberComer Android** | Kotlin · Jetpack Compose · MVVM | 🔄 MVP ~65% |
| **SaberComer Web** | React / Astro | 📋 Planeado |

---

## Arquitectura general

```
┌─────────────────────┐     ┌─────────────────────┐
│   Android App       │     │   Web Admin Portal   │
│  Kotlin/Compose     │     │   React / Astro      │
│  MVVM + Retrofit    │     │   (Planeado)         │
└────────┬────────────┘     └──────────┬──────────┘
         │                             │
         └──────────┬──────────────────┘
                    │ REST / JWT
         ┌──────────▼──────────┐
         │   SaberComer API    │
         │   Node.js/Express   │
         └──────────┬──────────┘
                    │ Mongoose
         ┌──────────▼──────────┐
         │   MongoDB Atlas     │
         └─────────────────────┘
```

---

## Modelos de datos

### `FichaPaciente`
Datos demográficos y antecedentes médicos del paciente (AHF, APNP, APP, AGO, CDP).

### `ControlClinico`
Registros de control de peso por sesión: peso, TX, guía, calificación, opciones de tratamiento (mesoterapia, acupuntura, ejercicios, agua).

### `RecordMedidas`
Mediciones corporales por sesión: busto, abdomen alto, ombligo, cadera.

### `AppUser`
Usuarios de la app con roles (`dev`, `admin`, `user`), estado de cuenta (`pendiente`, `activo`, `rechazado`) y flag de cuenta protegida.

---

## Endpoints principales

### Pacientes `/fichaPacientes`
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/` | Todos los pacientes |
| GET | `/id/:id` | Por ID |
| GET | `/name/:nombre` | Búsqueda por nombre |
| GET | `/tel/:telefono` | Búsqueda por teléfono |
| POST | `/` | Crear paciente |
| PATCH | `/:id` | Actualizar paciente |
| DELETE | `/:id` | Eliminar paciente |

### Control Clínico `/controlClinico`
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/:id` | Controles de un paciente |
| GET | `/date/:fecha` | Por fecha |
| GET | `/rating/:calificacion` | Por calificación |
| POST | `/:id` | Crear control |
| PATCH | `/:id` | Actualizar control |
| DELETE | `/:id` | Eliminar control |

### Récord de Medidas `/recordMedidas`
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/:id` | Medidas de un paciente |
| GET | `/date/:fecha` | Por fecha |
| POST | `/:id` | Crear registro |
| PATCH | `/:id` | Actualizar registro |
| DELETE | `/:id` | Eliminar registro |

### Usuarios `/users`
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/` | Registrar usuario (estado: pendiente) |
| POST | `/login` | Login (solo cuentas activas) |
| GET | `/email/:correo` | Por correo |
| GET | `/estado/:estado` | Por estado de cuenta |
| PATCH | `/estado/:id` | Aprobar o rechazar cuenta |
| PATCH | `/:id` | Actualizar usuario |
| DELETE | `/:id` | Eliminar usuario (protegido: bloqueado) |

---

## Flujo de registro y aprobación

```
Usuario se registra  →  estado: "pendiente"
        ↓
Admin recibe notificación
        ↓
Admin aprueba → estado: "activo"   ✅
Admin rechaza → estado: "rechazado" ❌
        ↓
Usuario puede iniciar sesión (solo si "activo")
```

---

## Funcionalidades Android (estado actual)

- [x] Login con manejo de errores y diálogos
- [x] Lista de pacientes con búsqueda
- [x] Creación y edición de fichas de paciente
- [x] Pantalla de detalle con 3 tabs (Ficha / Control / Medidas)
- [x] Registro de múltiples controles clínicos y medidas por paciente
- [x] Confirmación antes de eliminar registros
- [x] Formateo de fechas ISO 8601 a español (México)
- [x] Tema claro forzado (sin dynamic color)
- [x] Registro de cuenta con flujo de aprobación
- [ ] Panel de notificaciones para admin (pendiente)
- [ ] Búsqueda en lista de pacientes (pendiente)
- [ ] Modo offline con Room DB (roadmap)

---

## Variables de entorno (API)

```env
PORT=
MONGO_URI=
MONGO_CLUSTER=
JWT_SECRET=
NODE_ENV=
WEBAPP_URL=
```

---

## Scripts

```bash
# API
npm run start       # Producción
npm run api         # Desarrollo con nodemon

# Android
# Compilar y correr desde Android Studio o:
./gradlew assembleDebug
```

---

## Roadmap

- [ ] Migración de MongoDB a PostgreSQL (Aiven) con Prisma o TypeORM
- [ ] Panel web de administración (React/Astro)
- [ ] Modo offline en Android con Room DB
- [ ] Recordatorios por WhatsApp vía Twilio
- [ ] Exportación de reportes a Excel y Word
- [ ] Multi-tenancy SaaS con RBAC
- [ ] Integración de pagos (Stripe / MercadoPago)

---

## Repositorios

- **Android:** [JoacoElexer/SaberComer-AndroidApp](https://github.com/JoacoElexer/SaberComer-AndroidApp)
- **API:** [JoacoElexer/SaberComer-API](https://github.com/JoacoElexer/SaberComer-API)

---

## Autor

Desarrollado por **Joaco** — Ingeniería en Software, Universidad La Salle Bajío.
