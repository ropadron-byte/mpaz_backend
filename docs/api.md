# API MPAZ PsicoEvalúa

Base URL local: `http://localhost:8080`

Demo en línea: `https://mpazbackend-production.up.railway.app`

Swagger UI local: `http://localhost:8080/swagger-ui/index.html`
Swagger UI demo: `https://mpazbackend-production.up.railway.app/swagger-ui/index.html`

Todas las fechas de la API son **epoch millis** (`long`) calculados en zona
`America/Santiago`, para que Android no tenga ambigüedad de zona horaria.
Los errores usan siempre el mismo JSON e incluyen un campo `codigo` para programar
la interfaz sin depender del texto.

---

## Autenticación

### `POST /api/v1/auth/login`

Público. Devuelve un JWT de psicólogo válido por 8 horas.

```json
{ "usuario": "psic.demo", "contrasena": "demo1234" }
```

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "expiraEn": 28800000,
  "usuario": { "id": 1, "nombreUsuario": "psic.demo", "nombreVisible": "Psic. Demo" }
}
```

En las rutas protegidas:

```http
Authorization: Bearer <token>
```

### `GET /api/v1/auth/perfil`

Psicólogo. Devuelve `UsuarioResponse`.

### `PUT /api/v1/auth/perfil`

Psicólogo. Todos los campos son opcionales; para cambiar la contraseña se exige la actual.

```json
{
  "nombreVisible": "Psic. Demo Actualizado",
  "contrasenaActual": "demo1234",
  "contrasenaNueva": "NuevaClave123"
}
```

### `POST /api/v1/auth/logout`

Psicólogo. Responde `204`. El token es stateless: el cliente debe descartarlo.
El evento queda en auditoría.

---

## Instrumentos

### `GET /api/v1/psicologo/instrumentos?estado=DISPONIBLE`

Psicólogo. `estado` es opcional (`DISPONIBLE`, `PENDIENTE_AUTORIZACION`, `NO_DISPONIBLE`).

```json
[
  {
    "id": 1,
    "nombre": "Hábitos de estudio (ficticio)",
    "tipo": "Cuestionario educativo",
    "nivelEdad": "5.º a 8.º básico",
    "minutos": 10,
    "estado": "DISPONIBLE",
    "permitePuntaje": true,
    "totalPreguntas": 12
  }
]
```

### `GET /api/v1/psicologo/instrumentos/{id}`

Psicólogo. Devuelve el detalle y registra `CONSULTA_INSTRUMENTO` en auditoría.

```json
{
  "id": 1,
  "nombre": "Hábitos de estudio (ficticio)",
  "tipo": "Cuestionario educativo",
  "nivelEdad": "5.º a 8.º básico",
  "minutos": 10,
  "escalaTexto": "Nunca … Siempre (4 niveles)",
  "estado": "DISPONIBLE",
  "instrucciones": "Lee cada frase y elige la opción que mejor te describa.",
  "permitePuntaje": true,
  "reglaDescripcion": "Cada opción suma de 1 a 4 puntos y se suman todos los ítems.",
  "opciones": [
    { "orden": 1, "texto": "Nunca", "puntos": 1 },
    { "orden": 2, "texto": "A veces", "puntos": 2 },
    { "orden": 3, "texto": "Casi siempre", "puntos": 3 },
    { "orden": 4, "texto": "Siempre", "puntos": 4 }
  ],
  "preguntas": [
    { "id": 1, "orden": 1, "texto": "Reviso mis tareas antes de entregarlas." }
  ]
}
```

### `POST /api/v1/psicologo/instrumentos`

Psicólogo. Responde `201` con el detalle creado.

```json
{
  "nombre": "Cuestionario de ejemplo",
  "tipo": "Cuestionario educativo",
  "nivelEdad": "5.º básico",
  "minutos": 8,
  "escalaTexto": "Nunca … Siempre",
  "estado": "DISPONIBLE",
  "instrucciones": "Responde con sinceridad. No hay respuestas buenas ni malas.",
  "permitePuntaje": true,
  "reglaDescripcion": "Cada opción suma puntos; se suman todos los ítems.",
  "opciones": [
    { "texto": "Nunca", "puntos": 1 },
    { "texto": "A veces", "puntos": 2 },
    { "texto": "Casi siempre", "puntos": 3 },
    { "texto": "Siempre", "puntos": 4 }
  ],
  "preguntas": [
    { "texto": "Me organizo para estudiar." },
    { "texto": "Pido ayuda cuando no entiendo." }
  ]
}
```

Reglas:

- Entre 1 y 10 opciones y entre 1 y 100 preguntas.
- Si `permitePuntaje` es `true`, `reglaDescripcion` es obligatoria y al menos una opción debe sumar puntos.
- Las opciones y preguntas se numeran en el orden enviado.

### `PUT /api/v1/psicologo/instrumentos/{id}`

Psicólogo. Mismo cuerpo que `POST`.

Solo se permite si el instrumento **no** tiene aplicaciones en desarrollo, finalizadas
o revisadas. Si ya tiene, responde `409 REGLA_NEGOCIO`; se debe crear un instrumento nuevo
para no alterar resultados históricos.

---

## Cursos

### `GET /api/v1/psicologo/cursos`

Psicólogo. Catálogo de cursos ficticios usado para filtrar estudiantes.

```json
[
  { "id": 1, "nombre": "Pre-Kínder A" },
  { "id": 12, "nombre": "5.º A" },
  { "id": 13, "nombre": "5.º B" }
]
```

---

## Estudiantes

### `GET /api/v1/psicologo/estudiantes`

Psicólogo. Lista estudiantes ficticios; si se entrega `cursoId`, solo devuelve los del curso.

Parámetros:

| Parámetro | Tipo | Descripción |
|---|---|---|
| `cursoId` | long opcional | Filtra por curso |

```json
[
  {
    "id": "EST-001",
    "nombre": "Sofía Contreras",
    "rut": "99.999.990-5",
    "edad": 10,
    "diagnostico": "Sin diagnóstico registrado",
    "antecedentePie": "Sin antecedentes PIE",
    "cursoId": 13,
    "curso": "5.º B"
  },
  {
    "id": "EST-002",
    "nombre": "Matías Fuentes",
    "rut": "99.999.991-3",
    "edad": 12,
    "diagnostico": "Dificultad de atención (dato de prueba)",
    "antecedentePie": "PIE: apoyo en atención (dato de prueba)",
    "cursoId": 17,
    "curso": "7.º A"
  }
]
```

> Todos los valores son inventados. El endpoint del psicólogo puede incluir RUT, edad,
> diagnóstico y antecedente PIE, pero las rutas del estudiante **nunca** exponen esos campos:
> allí el objeto `estudiante` solo contiene `id`, `nombre` y `curso`.

---

## Aplicaciones (psicólogo)

### `GET /api/v1/psicologo/aplicaciones/resumen`

Psicólogo. Contadores para la pantalla de inicio.

```json
{ "pendientes": 1, "enDesarrollo": 1, "finalizadas": 1, "revisadas": 1 }
```

### `GET /api/v1/psicologo/aplicaciones`

Psicólogo. Monitor e historial, más recientes primero.

Parámetros:

| Parámetro | Tipo | Descripción |
|---|---|---|
| `estado` | enum opcional | `PENDIENTE`, `EN_DESARROLLO`, `FINALIZADA`, `REVISADA` |
| `texto` | string opcional | Busca por ID o nombre del estudiante, curso o nombre del instrumento |
| `pagina` | int, por defecto 0 | Página |
| `tamanio` | int, por defecto 20 | Tamaño, máximo 100 |

```json
{
  "contenido": [
    {
      "id": 4,
      "estudianteId": "EST-004",
      "curso": "8.º B",
      "instrumentoId": 1,
      "instrumentoNombre": "Hábitos de estudio (ficticio)",
      "estado": "PENDIENTE",
      "creadaEn": 1764550000000,
      "venceEn": 1764551800000,
      "vigenciaMinutos": 30,
      "usado": false,
      "respondidas": 0,
      "totalPreguntas": 12
    }
  ],
  "pagina": 0,
  "tamanio": 20,
  "totalElementos": 4,
  "totalPaginas": 1
}
```

### `POST /api/v1/psicologo/aplicaciones`

Psicólogo. Solo acepta instrumentos en estado `DISPONIBLE`. Responde `201`.

```json
{ "instrumentoId": 1, "estudianteId": "EST-001", "vigenciaMinutos": 60 }
```

`vigenciaMinutos` es opcional: define cuántos minutos tiene el estudiante para ingresar
por primera vez. Si se omite vale `30`; el mínimo es `1` y el máximo `43200` (30 días).

```json
{
  "id": 5,
  "estudianteId": "EST-001",
  "curso": "5.º B",
  "instrumentoId": 1,
  "instrumentoNombre": "Hábitos de estudio (ficticio)",
  "estado": "PENDIENTE",
  "creadaEn": 1764550000000,
  "venceEn": 1764551800000,
  "vigenciaMinutos": 60,
  "codigo": "ABCD-EFGH"
}
```

`codigo` es el **único momento** en que se devuelve el código completo. Se guarda un
hash SHA-256, nunca el texto. La vigencia limita solo el **primer ingreso**: si el
estudiante no entra dentro de ese plazo, el código se rechaza como vencido. Una vez que
la actividad está `EN_DESARROLLO`, puede volver a entrar con el mismo código sin límite
de tiempo para responder.

### `POST /api/v1/psicologo/aplicaciones/{id}/codigo`

Psicólogo. Genera un código nuevo y devuelve el mismo cuerpo que la creación.
Solo funciona si la aplicación sigue `PENDIENTE` y sin usar. El código anterior deja de
servir y la vigencia vuelve a empezar con la misma duración elegida al crear la aplicación.

### `GET /api/v1/psicologo/aplicaciones/{id}`

Psicólogo. Revisión completa. Registra `CONSULTA_RESPUESTAS` en auditoría.

Si la aplicación aún está pendiente o en desarrollo, `puntaje` es `null` y las preguntas
aparecen sin respuesta. La app cliente debe avisar que todavía no hay resultados.

```json
{
  "id": 2,
  "estudiante": { "id": "EST-002", "nombre": "Matías Fuentes", "curso": "7.º A" },
  "instrumento": {
    "id": 1,
    "nombre": "Hábitos de estudio (ficticio)",
    "tipo": "Cuestionario educativo",
    "nivelEdad": "5.º a 8.º básico",
    "minutos": 10,
    "escalaTexto": "Nunca … Siempre (4 niveles)",
    "instrucciones": "Lee cada frase...",
    "permitePuntaje": true,
    "reglaDescripcion": "Cada opción suma de 1 a 4 puntos..."
  },
  "estado": "FINALIZADA",
  "creadaEn": 1764540000000,
  "inicio": 1764540300000,
  "fin": 1764541800000,
  "vigenciaMinutos": 30,
  "puntaje": { "obtenido": 31, "maximo": 48 },
  "preguntas": [
    {
      "id": 1,
      "orden": 1,
      "texto": "Reviso mis tareas antes de entregarlas.",
      "opciones": ["Nunca", "A veces", "Casi siempre", "Siempre"],
      "respuestaIndex": 3,
      "respuestaTexto": "Siempre"
    }
  ],
  "observaciones": [
    {
      "texto": "Observación ficticia de ejemplo.",
      "fechaHora": 1764542100000,
      "usuario": "Psic. Demo"
    }
  ]
}
```

### `POST /api/v1/psicologo/aplicaciones/{id}/revisar`

Psicólogo. Solo si está `FINALIZADA`. Pasa a `REVISADA`, registra auditoría y devuelve
la revisión completa.

### `POST /api/v1/psicologo/aplicaciones/{id}/observaciones`

Psicólogo. Solo en aplicaciones `FINALIZADA` o `REVISADA`. Responde `201`.

```json
{ "texto": "Observación ficticia de máximo 500 caracteres." }
```

```json
{
  "texto": "Observación ficticia de máximo 500 caracteres.",
  "fechaHora": 1764550000000,
  "usuario": "Psic. Demo"
}
```

---

## Auditoría

### `GET /api/v1/psicologo/auditoria?pagina=0&tamanio=50`

Psicólogo. Lo más reciente primero.

```json
{
  "contenido": [
    {
      "id": 12,
      "fechaHora": 1764550000000,
      "usuario": "Psic. Demo",
      "aplicacionId": 5,
      "accion": "GENERAR_CODIGO",
      "detalle": "Generó el código ABCD · vence en 60 minutos"
    }
  ],
  "pagina": 0,
  "tamanio": 50,
  "totalElementos": 1,
  "totalPaginas": 1
}
```

Acciones registradas: `INICIO_SESION`, `CIERRE_SESION`, `CONSULTA_INSTRUMENTO`,
`CREAR_INSTRUMENTO`, `ACTUALIZAR_INSTRUMENTO`, `CREAR_APLICACION`, `GENERAR_CODIGO`,
`RENOVAR_CODIGO`, `CONSULTA_RESPUESTAS`, `MARCAR_REVISADA`, `GUARDAR_OBSERVACION`,
`ACCESO_ESTUDIANTE`, `INICIO_ACTIVIDAD`, `FIN_ACTIVIDAD`.

En los códigos solo se guarda el prefijo de 4 caracteres.

---

## Acceso del estudiante

### `POST /api/v1/estudiante/acceso`

Público. Canjea el código por un token de estudiante de 2 horas, atado a esa aplicación.

```json
{ "codigo": "ABCD-EFGH" }
```

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "expiraEn": 7200000,
  "aplicacionId": 5,
  "estado": "PENDIENTE",
  "estudiante": { "id": "EST-001", "nombre": "Sofía Contreras", "curso": "5.º B" },
  "instrumento": {
    "id": 1,
    "nombre": "Hábitos de estudio (ficticio)",
    "tipo": "Cuestionario educativo",
    "nivelEdad": "5.º a 8.º básico",
    "minutos": 10,
    "escalaTexto": "Nunca … Siempre (4 niveles)",
    "instrucciones": "Lee cada frase...",
    "totalPreguntas": 12
  }
}
```

Errores:

| HTTP | `codigo` | Cuándo |
|---|---|---|
| 404 | `CODIGO_INVALIDO` | No existe (o el formato no es `XXXX-XXXX`) |
| 410 | `CODIGO_VENCIDO` | No se ingresó dentro de la vigencia elegida |
| 409 | `CODIGO_USADO` | La aplicación sigue pendiente pero el código ya se usó |
| 409 | `ACTIVIDAD_FINALIZADA` | La actividad ya está `FINALIZADA` o `REVISADA` |

Si la aplicación ya está `EN_DESARROLLO`, el mismo código sirve para **reingresar** y
continuar donde quedó, aunque la vigencia inicial ya haya pasado.

El token de estudiante no incluye nombre, RUT ni identificador de persona.

---

## Actividad del estudiante

Todas estas rutas usan el token de estudiante. **No reciben `aplicacionId`**: el servidor
lo toma del token, así que no se puede acceder a la actividad de otra persona cambiando un id.

### `GET /api/v1/estudiante/actividad`

Devuelve instrucciones, preguntas y las respuestas ya guardadas. Nunca incluye puntajes,
observaciones ni historial.

```json
{
  "aplicacionId": 5,
  "estado": "EN_DESARROLLO",
  "inicio": 1764550100000,
  "fin": null,
  "estudiante": { "id": "EST-001", "nombre": "Sofía Contreras", "curso": "5.º B" },
  "instrumento": {
    "id": 1,
    "nombre": "Hábitos de estudio (ficticio)",
    "tipo": "Cuestionario educativo",
    "nivelEdad": "5.º a 8.º básico",
    "minutos": 10,
    "escalaTexto": "Nunca … Siempre (4 niveles)",
    "instrucciones": "Lee cada frase...",
    "totalPreguntas": 12
  },
  "preguntas": [
    {
      "id": 1,
      "orden": 1,
      "texto": "Reviso mis tareas antes de entregarlas.",
      "opciones": ["Nunca", "A veces", "Casi siempre", "Siempre"],
      "respuestaIndex": 2
    }
  ],
  "respondidas": 1
}
```

### `POST /api/v1/estudiante/actividad/iniciar`

Marca `inicio`, pasa a `EN_DESARROLLO` y consume el código (`usado = true`).
Si ya estaba en desarrollo, es idempotente. Devuelve el mismo cuerpo que `GET`.

### `POST /api/v1/estudiante/actividad/respuestas`

Guarda o reemplaza la respuesta de una pregunta. Solo en estado `EN_DESARROLLO`.

```json
{ "preguntaId": 1, "opcionIndex": 2 }
```

```json
{ "preguntaId": 1, "opcionIndex": 2 }
```

`opcionIndex` es el índice 0-based dentro de `opciones`. El servidor valida que la
pregunta pertenezca al instrumento y que el índice exista.

### `POST /api/v1/estudiante/actividad/finalizar`

Exige que todas las preguntas estén respondidas. Calcula el puntaje de prueba, guarda
`puntajeObtenido` y `puntajeMaximo`, registra `fin` y pasa a `FINALIZADA`.

```json
{
  "aplicacionId": 5,
  "estado": "FINALIZADA",
  "mensaje": "Tus respuestas fueron enviadas. Tu psicólogo las revisará. Aquí no se muestran resultados."
}
```

Si ya estaba finalizada o revisada, responde el mismo mensaje sin modificar los datos
(útil si la app reintenta por mala conexión).

---

## Formato de error

```json
{
  "timestamp": "2026-11-30T15:30:00",
  "status": 409,
  "error": "Conflict",
  "codigo": "REGLA_NEGOCIO",
  "mensaje": "Debes responder todas las preguntas antes de finalizar",
  "ruta": "/api/v1/estudiante/actividad/finalizar",
  "detalles": null
}
```

En errores de validación, `detalles` es un mapa `campo → mensaje` y `codigo` es
`DATOS_INVALIDOS`.
