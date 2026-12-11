# MPAZ PsicoEvalúa · Backend

Backend del MVP académico **MPAZ PsicoEvalúa** para la Escuela Escritora Marcela Paz.
Permite que un psicólogo PIE cree materiales, asigne evaluaciones con un código temporal,
revise respuestas y registre observaciones, y que un estudiante ingrese con ese código,
responda la actividad y la finalice.

> **Aviso académico:** proyecto con datos 100 % ficticios. No emite diagnósticos,
> interpretaciones clínicas ni recomendaciones automáticas. Todo puntaje es un
> *puntaje de prueba*.

---

## Demo en línea

| Recurso | URL |
|---|---|
| API | <https://mpazbackend-production.up.railway.app> |
| Swagger UI | <https://mpazbackend-production.up.railway.app/swagger-ui/index.html> |
| OpenAPI JSON | <https://mpazbackend-production.up.railway.app/v3/api-docs> |
| Salud | <https://mpazbackend-production.up.railway.app/actuator/health> |

Credenciales de demostración: `psic.demo` / `demo1234`.

> El código de acceso del alumno se genera desde el panel del psicólogo. Al crear la
> aplicación se elige cuántos minutos tiene para ingresar por primera vez (30 por
> defecto). En una base nueva, el código de `EST-004` se imprime una sola vez en los
> logs del servidor.

---

## 1. Stack

| Pieza | Versión / decisión |
|---|---|
| Java | 21 |
| Spring Boot | 4.1.1 (Web MVC, Data JPA, Security, Validation, Actuator, Flyway) |
| Base de datos | MySQL 8.4 |
| Migraciones | Flyway (`V1` esquema, `V2` catálogo y estudiantes demo) |
| Autenticación | JWT firmado con HMAC-SHA256 |
| Contraseñas | BCrypt |
| Documentación | Swagger UI / OpenAPI 3 (`springdoc`) |
| Pruebas | JUnit 5, Mockito, MockMvc, H2 en modo MySQL |

---

## 2. Inicio rápido (local)

Requisitos: **Java 21**, **Docker** y **Docker Compose**.

```bash
cp .env.example .env
# Edita .env: cambia DB_PASSWORD y genera un JWT_SECRET de al menos 32 caracteres.
#   openssl rand -hex 32
./scripts/dev.sh
```

El script levanta MySQL en el puerto **3307**, espera a que esté sano y arranca Spring Boot
con el perfil `local` en <http://localhost:8080>.

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>
- Salud: <http://localhost:8080/actuator/health>

En Windows: `.\scripts\dev.ps1`.

### Credenciales de demostración

| Perfil | Usuario | Contraseña |
|---|---|---|
| Psicólogo | `psic.demo` | `demo1234` |

### Código del estudiante demo

Al primer arranque se crean 4 aplicaciones de ejemplo. La de **EST-004** queda pendiente
con un código de 30 minutos (la vigencia por defecto). El código completo se imprime
**una sola vez** en el log:

```bash
docker compose logs -f db        # no muestra el código
# El código aparece en la consola donde corre Spring Boot:
# Código de demostración para EST-004: XXXX-XXXX (vigente 30 minutos)
```

Si el código venció, esa aplicación ya se usó o quieres cambiar la vigencia, puedes crear
una aplicación nueva con `POST /api/v1/psicologo/aplicaciones` (la respuesta incluye el
código completo) o renovar el código de una aplicación pendiente:

```text
GET  /api/v1/psicologo/aplicaciones?estado=PENDIENTE   → elige el id
POST /api/v1/psicologo/aplicaciones/{id}/codigo        → devuelve un código nuevo
```

---

## 3. Flujo de prueba completo

1. **Login psicólogo**: `POST /api/v1/auth/login`
   ```json
   { "usuario": "psic.demo", "contrasena": "demo1234" }
   ```
   Copia el `token` y pulsa **Authorize** en Swagger.

2. **Catálogo**: `GET /api/v1/psicologo/instrumentos`.

3. **Crear aplicación**:
   `POST /api/v1/psicologo/aplicaciones`
   ```json
   { "instrumentoId": 1, "estudianteId": "EST-001", "vigenciaMinutos": 60 }
   ```
   `vigenciaMinutos` es opcional (30 por defecto, máximo 43200 = 30 días) y limita solo
   el primer ingreso. La respuesta incluye el código completo (`XXXX-XXXX`) y su
   vencimiento. El código no se vuelve a mostrar: solo se guarda su hash.

4. **Ingreso del estudiante**: `POST /api/v1/estudiante/acceso`
   ```json
   { "codigo": "XXXX-XXXX" }
   ```
   Devuelve un token de estudiante atado a esa aplicación.

5. **Comenzar**: `POST /api/v1/estudiante/actividad/iniciar`.
   El código queda usado y la aplicación pasa a *En desarrollo*.

6. **Responder**: `POST /api/v1/estudiante/actividad/respuestas`
   ```json
   { "preguntaId": 1, "opcionIndex": 2 }
   ```
   Cada respuesta se guarda al instante y se puede cambiar.

7. **Finalizar**: `POST /api/v1/estudiante/actividad/finalizar`.
   La aplicación pasa a *Finalizada* y se calcula el puntaje de prueba.

8. **Revisar como psicólogo**: `GET /api/v1/psicologo/aplicaciones/{id}`.
   Incluye respuestas, puntaje, fechas y observaciones.

9. **Marcar revisada**: `POST /api/v1/psicologo/aplicaciones/{id}/revisar`.

10. **Observación**: `POST /api/v1/psicologo/aplicaciones/{id}/observaciones`
    ```json
    { "texto": "Observación ficticia de ejemplo." }
    ```

11. **Auditoría**: `GET /api/v1/psicologo/auditoria`.

---

## 4. Endpoints

La referencia detallada con cuerpos y respuestas está en [`docs/api.md`](docs/api.md).

| Método | Ruta | Acceso | Para qué |
|---|---|---|---|
| POST | `/api/v1/auth/login` | Público | Login del psicólogo |
| GET | `/api/v1/auth/perfil` | Psicólogo | Ver perfil |
| PUT | `/api/v1/auth/perfil` | Psicólogo | Cambiar nombre o contraseña |
| POST | `/api/v1/auth/logout` | Psicólogo | Registrar cierre de sesión |
| GET | `/api/v1/psicologo/instrumentos` | Psicólogo | Catálogo, filtro por estado |
| GET | `/api/v1/psicologo/instrumentos/{id}` | Psicólogo | Detalle + auditoría |
| POST | `/api/v1/psicologo/instrumentos` | Psicólogo | Crear material |
| PUT | `/api/v1/psicologo/instrumentos/{id}` | Psicólogo | Modificar material |
| GET | `/api/v1/psicologo/estudiantes` | Psicólogo | Estudiantes ficticios |
| GET | `/api/v1/psicologo/aplicaciones/resumen` | Psicólogo | Contadores del inicio |
| GET | `/api/v1/psicologo/aplicaciones` | Psicólogo | Monitor e historial |
| POST | `/api/v1/psicologo/aplicaciones` | Psicólogo | Asignar y generar código |
| POST | `/api/v1/psicologo/aplicaciones/{id}/codigo` | Psicólogo | Renovar código |
| GET | `/api/v1/psicologo/aplicaciones/{id}` | Psicólogo | Revisar respuestas |
| POST | `/api/v1/psicologo/aplicaciones/{id}/revisar` | Psicólogo | Marcar revisada |
| POST | `/api/v1/psicologo/aplicaciones/{id}/observaciones` | Psicólogo | Registrar observación |
| GET | `/api/v1/psicologo/auditoria` | Psicólogo | Trazabilidad |
| POST | `/api/v1/estudiante/acceso` | Público | Canjear código |
| GET | `/api/v1/estudiante/actividad` | Estudiante | Ver actividad y avance |
| POST | `/api/v1/estudiante/actividad/iniciar` | Estudiante | Comenzar |
| POST | `/api/v1/estudiante/actividad/respuestas` | Estudiante | Guardar respuesta |
| POST | `/api/v1/estudiante/actividad/finalizar` | Estudiante | Finalizar |

### Códigos de error útiles

| HTTP | `codigo` | Situación |
|---|---|---|
| 401 | `CREDENCIALES_INVALIDAS` | Usuario o contraseña incorrectos |
| 401 | `NO_AUTENTICADO` | Falta el token o es inválido |
| 403 | `ACCESO_DENEGADO` | El rol no permite la ruta |
| 404 | `CODIGO_INVALIDO` | El código no existe |
| 410 | `CODIGO_VENCIDO` | No se ingresó dentro de la vigencia elegida |
| 409 | `CODIGO_USADO` | La aplicación sigue pendiente pero el código ya se usó |
| 409 | `ACTIVIDAD_FINALIZADA` | La actividad ya está finalizada o revisada |
| 409 | `REGLA_NEGOCIO` | Transición de estado no permitida |
| 400 | `DATOS_INVALIDOS` | Validación del cuerpo |

---

## 5. Seguridad y privacidad

- **Separación de perfiles:** las rutas `/api/v1/psicologo/**` exigen rol `PSICOLOGO`;
  las rutas `/api/v1/estudiante/**` (salvo `/acceso`) exigen rol `ESTUDIANTE`.
- **Token de estudiante:** dura 2 horas y está atado a **una sola aplicación**. Las rutas
  del estudiante no reciben un id de aplicación, así que no se puede cambiar por el de otra persona.
- **Token de psicólogo:** dura 8 horas; se vuelve a consultar la base en cada petición,
  de modo que un usuario desactivado pierde el acceso.
- **Códigos:** `XXXX-XXXX`, alfabeto sin caracteres ambiguos (`0`, `O`, `1`, `I`),
  vigencia configurable de 1 a 43200 minutos (30 por defecto), guardados como hash
  SHA-256. La vigencia limita solo el primer ingreso; si la actividad ya está en
  desarrollo, el mismo código permite reingresar sin límite de tiempo. El código completo
  solo se devuelve al crearlo o renovarlo. En auditoría solo queda el prefijo.
- **El estudiante nunca recibe** puntajes, observaciones, historial ni auditoría.
- **Puntajes históricos:** se calculan y guardan al finalizar. Editar un instrumento
  después no cambia resultados anteriores. Además, un instrumento con aplicaciones
  en desarrollo, finalizadas o revisadas no se puede modificar.
- **Contraseñas:** BCrypt; nunca se devuelven ni se guardan en texto plano.
- **Auditoría:** login, logout, consulta de instrumento, creación de aplicación,
  generación/renovación de código, consulta de respuestas, marcación de revisada y observaciones.
- **Fail-closed:** cualquier ruta nueva sin regla explícita queda denegada por defecto.

---

## 6. Base de datos

Migraciones en `src/main/resources/db/migration/`:

| Tabla | Contenido |
|---|---|
| `usuario` | Cuenta del psicólogo (usuario, nombre visible, hash BCrypt) |
| `estudiante` | ID ficticio y curso |
| `instrumento` | Material: nombre, tipo, nivel, estado, instrucciones, regla |
| `opcion_instrumento` | Alternativas de respuesta y sus puntos |
| `pregunta` | Ítems del instrumento |
| `aplicacion` | Asignación, estado, código hasheado, fechas, puntaje |
| `respuesta` | Respuesta por pregunta |
| `observacion` | Observaciones del psicólogo |
| `auditoria` | Trazabilidad de acciones |

Datos demo de `V2`: 4 instrumentos y 4 estudiantes ficticios. Las 4 aplicaciones de
ejemplo y el psicólogo se crean al arrancar (`DatosInicialesService`) porque necesitan
fechas relativas, BCrypt y códigos hasheados.

---

## 7. Pruebas

```bash
./mvnw test
```

Incluye:

- `CodigoServiceTest`: formato, normalización, hash y prefijo.
- `PuntajeCalculatorTest`: suma, máximo, preguntas sin responder e instrumentos sin puntaje.
- `AuthServiceTest`: login correcto/incorrecto, usuario inactivo y cambio de contraseña.
- `AuthControllerTest`: validación, 401, 403 y login público.
- `SeguridadApiTest`: rutas protegidas, acceso público con código y token de estudiante.
- `MpazApplicationTests`: carga del contexto con H2 y perfil `test`.

Las pruebas de contexto usan H2 en modo MySQL y **no** ejecutan Flyway
(`src/test/resources/application-test.yaml`).

---

## 8. Docker de producción

```bash
cp .env.example .env
# Completa DB_PASSWORD, MIGRATOR_PASSWORD, APP_DB_PASSWORD y JWT_SECRET.
docker compose -f docker-compose.prod.yml up -d --build --wait --wait-timeout 600
```

- `mpaz_migrator` crea el esquema con Flyway.
- `mpaz_app` solo tiene `SELECT`, `INSERT`, `UPDATE` y `DELETE` sobre `mpaz.*`.
- La base no se publica fuera de la red de Docker.
- El backend queda en `http://localhost:8080`.
- En producción conviene desactivar Swagger (`SPRING_PROFILES_ACTIVE=prod` ya lo hace)
  y servir la API detrás de HTTPS (Nginx, Caddy o similar).
- Con `MPAZ_DEMO=false` no se crean el psicólogo ni las aplicaciones de ejemplo. La base
  queda limpia, pero hay que insertar manualmente un usuario con hash BCrypt para poder
  entrar. Para la entrega académica se recomienda dejar los datos demo activos.

> Si el servidor usa SELinux, los montajes ya llevan `:z` / `:Z` en el compose de producción.

---

## 9. Estructura

```text
mpaz_backend/
├── src/main/java/com/mpaz/backend/
│   ├── config/         OpenAPI, CORS, validación, datos iniciales
│   ├── controller/     Rutas REST del psicólogo y del estudiante
│   ├── dto/            Contratos de entrada y salida
│   ├── entity/         Modelo JPA
│   ├── exception/      Errores uniformes con código
│   ├── repository/     Acceso a datos
│   ├── security/       JWT, códigos, filtros y reglas de acceso
│   ├── service/        Lógica de negocio
│   └── util/           Fechas, mapper y cálculo de puntaje
├── src/main/resources/
│   ├── application*.yaml
│   └── db/migration/   Flyway
├── src/test/
├── docs/               API y mapeo de rúbrica
├── docker/             Inicialización de MySQL en producción
├── scripts/            Arranque local Linux/Windows
├── Dockerfile
├── docker-compose.yml
└── docker-compose.prod.yml
```

---

## 10. Alcance y límites

- Solo datos ficticios; no hay integración con registros PIE reales.
- Una sola cuenta de psicólogo; no hay registro público de usuarios.
- El bloqueo de 3 intentos / 30 segundos es responsabilidad de la app cliente.
- Los instrumentos disponibles usan una escala compartida de cuatro niveles.
- Si un estudiante abandona la actividad, el código ya quedó usado; el psicólogo debe
  crear una nueva aplicación.
- La app Android todavía no consume esta API; el contrato está listo para conectarla.
