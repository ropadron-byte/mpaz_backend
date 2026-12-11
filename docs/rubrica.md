# Cómo cubre el backend la rúbrica

Rúbrica de la Evaluación 3: **Navegación Segura**, perfiles, materiales, asignación con
código, revisión de resultados, ingreso del alumno, registro de respuestas y base de datos.

---

## 1. Navegación segura — 10 puntos

| Evidencia | Dónde |
|---|---|
| Login real con BCrypt y JWT | `AuthService`, `JwtService`, `AuthController` |
| Rutas del psicólogo separadas de las del estudiante | `SecurityConfig` |
| Rutas del estudiante atadas a **una** aplicación | `JwtService.generarTokenEstudiante`, `StudentPrincipal` |
| Token sin datos personales | El subject es `ESTUDIANTE:<idAplicacion>`; no incluye nombre ni RUT |
| El estudiante no puede leer resultados, observaciones, historial ni auditoría | Solo existen DTOs mínimos (`ActividadResponse`, `PreguntaEstudianteResponse`) |
| Fail-closed | `anyRequest().denyAll()` en `SecurityConfig` |
| Errores uniformes 401/403 | `ManejadorErroresSeguridad` + `GlobalExceptionHandler` |

**Demostración:**

1. Sin token, `GET /api/v1/psicologo/aplicaciones` → `401`.
2. Con token de psicólogo, `GET /api/v1/estudiante/actividad` → `403`.
3. Con token de estudiante, `GET /api/v1/psicologo/auditoria` → `403`.
4. El token del estudiante de la aplicación 5 no sirve para la aplicación 6: el id sale
   del token, no de la URL.

---

## 2. Perfiles de alumno y psicólogo — 10 puntos

- **Psicólogo:** `usuario`, `nombreVisible`, hash BCrypt, activo. Login, perfil,
  actualización de nombre/contraseña y cierre de sesión.
- **Estudiante:** no tiene cuenta ni contraseña. Se identifica con un ID ficticio
  (`EST-001`) y un curso (`5.º B`). Ingresa con un código temporal y recibe un token
  de una sola actividad.

| Endpoint | Perfil |
|---|---|
| `POST /api/v1/auth/login` | Psicólogo |
| `GET/PUT /api/v1/auth/perfil` | Psicólogo |
| `POST /api/v1/estudiante/acceso` | Estudiante |

Clases: `Usuario`, `Estudiante`, `UsuarioDetailsService`, `UsuarioActualService`.

---

## 3. El psicólogo crea y modifica materiales — 10 puntos

- `POST /api/v1/psicologo/instrumentos` crea un instrumento con opciones, preguntas,
  puntos, escala, instrucciones y estado.
- `PUT /api/v1/psicologo/instrumentos/{id}` lo modifica.
- Se valida que un instrumento con puntaje tenga regla y opciones con puntos.
- Si ya existen aplicaciones en desarrollo/finalizadas/revisadas, la modificación se
  bloquea para no alterar resultados históricos.

Clases: `InstrumentoService`, `Instrumento`, `OpcionInstrumento`, `Pregunta`.

---

## 4. Asignación de evaluación y código — 5 puntos

- `POST /api/v1/psicologo/aplicaciones` recibe `instrumentoId`, `estudianteId` y la
  `vigenciaMinutos` opcional (1 a 43200; 30 por defecto).
- Solo permite instrumentos `DISPONIBLE`.
- Crea la aplicación en estado `PENDIENTE` y devuelve un código `XXXX-XXXX`.
- El código usa un alfabeto sin `0/O/1/I`, solo se guarda su hash SHA-256 y su vigencia
  limita el primer ingreso. Si la actividad ya está en desarrollo, el mismo código permite
  reingresar para continuar.
- `POST /api/v1/psicologo/aplicaciones/{id}/codigo` renueva el código mientras siga pendiente
  y reinicia la vigencia con la misma duración.

Clases: `AplicacionService`, `CodigoService`.

---

## 5. El psicólogo ve y analiza resultados — 5 puntos

- `GET /api/v1/psicologo/aplicaciones/{id}` devuelve:
  - estudiante e instrumento;
  - estado y fechas de inicio/fin;
  - cada pregunta con la respuesta elegida;
  - puntaje de prueba (`obtenido / máximo`) o `null` si el instrumento no permite puntaje;
  - observaciones.
- `POST /api/v1/psicologo/aplicaciones/{id}/revisar` pasa de `FINALIZADA` a `REVISADA`.
- `POST /api/v1/psicologo/aplicaciones/{id}/observaciones` registra observaciones.
- `GET /api/v1/psicologo/aplicaciones/resumen` y el listado con filtros alimentan el monitor.
- El puntaje se guarda al finalizar; cambios posteriores del instrumento no lo alteran.

Clases: `AplicacionService.construirRevision`, `PuntajeCalculator`.

---

## 6. El alumno ingresa con el código — 10 puntos

- `POST /api/v1/estudiante/acceso` es público y recibe `{ "codigo": "XXXX-XXXX" }`.
- Distingue tres errores con códigos programables:
  - `404 CODIGO_INVALIDO`
  - `410 CODIGO_VENCIDO`
  - `409 CODIGO_USADO`
- Devuelve un token de 2 horas y el estado de la aplicación.
- No devuelve puntajes, respuestas anteriores ni otros instrumentos.

Clases: `AccesoEstudianteService`, `CodigoAccesoException`.

---

## 7. El alumno completa la actividad y registra respuestas — 10 puntos

| Paso | Endpoint |
|---|---|
| Ver instrucciones y avance | `GET /api/v1/estudiante/actividad` |
| Comenzar (consume el código) | `POST /api/v1/estudiante/actividad/iniciar` |
| Guardar/cambiar una respuesta | `POST /api/v1/estudiante/actividad/respuestas` |
| Finalizar | `POST /api/v1/estudiante/actividad/finalizar` |

- Cada respuesta se guarda en el momento (upsert por aplicación + pregunta).
- Se puede cambiar una respuesta mientras la actividad está `EN_DESARROLLO`.
- Al finalizar se exige que todas las preguntas estén respondidas.
- Se guarda `fin`, se calcula el puntaje y la aplicación pasa a `FINALIZADA`.
- Las rutas no reciben `aplicacionId`: se obtiene del token.

Clases: `ActividadEstudianteService`.

---

## 8. Conexión con base de datos — 10 puntos

- MySQL 8.4 con Spring Data JPA e Hibernate.
- Flyway crea 9 tablas con claves foráneas, restricciones e índices.
- `spring.jpa.hibernate.ddl-auto=validate`: la app no arranca si el esquema no coincide.
- Datos demo con fechas relativas y BCrypt creados al arrancar.
- Configuración por variables de entorno; Docker Compose para local y producción.
- Perfil de pruebas con H2 en modo MySQL.

Archivos: `V1__esquema_mpaz.sql`, `V2__datos_demo.sql`, entidades y repositorios,
`application.yaml`, `docker-compose.yml`, `docker-compose.prod.yml`.

---

## Guion corto de demostración

1. `./scripts/dev.sh` y abrir Swagger.
2. Login `psic.demo` / `demo1234` → **Authorize**.
3. Ver catálogo (`GET /instrumentos`).
4. Crear aplicación para `EST-001` y copiar el código.
5. En otra pestaña (sin token de psicólogo), `POST /estudiante/acceso` con el código.
6. **Authorize** con el token del estudiante.
7. `POST /actividad/iniciar`, responder todas las preguntas y `POST /actividad/finalizar`.
8. Volver al token del psicólogo: `GET /aplicaciones/{id}` muestra respuestas y puntaje.
9. `POST /aplicaciones/{id}/revisar` y `POST /aplicaciones/{id}/observaciones`.
10. `GET /auditoria` muestra todo el recorrido.

También se puede probar el código demo de EST-004 que aparece una sola vez en el log al
arrancar. Si el código venció o la aplicación aún está pendiente con el código usado, crea
una aplicación nueva con `POST /api/v1/psicologo/aplicaciones` o renueva el código de una
aplicación pendiente con `POST /api/v1/psicologo/aplicaciones/{id}/codigo`; ambas respuestas
incluyen el código. Si la aplicación ya está en desarrollo, el mismo código sirve para
reingresar.
