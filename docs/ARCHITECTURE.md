# evaly. — Arquitectura del MVP

> Documento vivo. Complementa al [README](../README.md), que sigue siendo el documento principal de requisitos.
>
> Estados de las decisiones:
> - ✅ **Aprobada**: decidida, se implementa así.
> - 🟡 **Provisional**: se implementa con estos valores, pero son configurables y se revisarán.
> - 🔍 **Por comprobar**: depende de una verificación técnica o de infraestructura.
> - ❓ **Pendiente**: necesita una respuesta del equipo.
>
> Ninguna cifra provisional de este documento representa una evaluación académica calibrada ni una equivalencia oficial de TOEFL, ETS o el CEFR.
>
> Última actualización: 2026-12-03.

---

## 1. Visión general

evaly. es un **monolito modular**: un frontend React (`client/`), un backend Spring Boot (`service/`) y una base de datos MySQL.

```
Navegador ──HTTPS──► Nginx global de la EC2 ──► evaly-client-<env>   (archivos estáticos de React)
                          │
                          └──/api-evaly*/──────► evaly-service-<env> (Spring Boot)
                                                   │
                       ┌───────────────────────────┼──────────────────────────────┐
                FileStorageService          Programador de evaluaciones     Evaluación local (sin costo)
          ├ content/audio  (banco, solo lectura)  (cola en base de datos)   ├ voz: Vosk | simulado
          └ volumen evaly-recordings-<env>                                   └ texto: LanguageTool + reglas | simulado
                                                   │
                                        MySQL compartido de la EC2 (evaly_test / evaly_prod)
```

En desarrollo local, `docker-compose.yml` levanta su propio MySQL y el nginx del contenedor `client` hace de proxy.

### Principios

- **Lógica de negocio en servicios.** Los controladores son delgados y la API usa DTOs.
- **El backend controla el tiempo.** El frontend solo muestra los deadlines que calcula el servidor.
- **Sin binarios en MySQL.** Los audios se guardan detrás de la interfaz `FileStorageService`; la base de datos solo guarda la ruta y los metadatos.
- **Sin servicios de IA de pago:** la evaluación corre dentro del backend (A6). Si en el futuro se agregara un servicio externo, sus claves vivirían solo en el backend, nunca en React ni en el repositorio.
- **Fuera del MVP:** refresh tokens, MapStruct, colas de mensajes, Redis, librerías de componentes de UI y almacenamiento de objetos.

---

## 2. Decisiones

### 2.1 ✅ Aprobadas

| # | Decisión |
|---|---|
| A1 | Spring Boot + React + MySQL, como monolito modular, en un **monorepo** con las carpetas `client/` y `service/` (cada una con su Dockerfile), y los archivos Compose y el `Jenkinsfile` en la raíz. |
| A2 | Docker Compose desde el día 1. |
| A3 | Flyway para las migraciones. El banco se precarga con migraciones SQL. |
| A4 | Evaluación de Speaking asíncrona, con **la base de datos como cola**: estados, reintentos, toma atómica de cada grabación y recuperación tras reinicio (§6). |
| A5 | Cada grabación se guarda en cuanto termina su tarea. |
| A6 | **Evaluación local con herramientas de código abierto, sin servicios de pago** (decisión del 2026-12-04, **cambio respecto al README**, que pedía IA: no hay presupuesto ni claves). **Vosk** transcribe el audio y da tiempos y confianza por palabra; **LanguageTool** detecta errores gramaticales; **reglas configurables** estiman vocabulario, coherencia y relevancia; la retroalimentación sale de **plantillas** por criterio y banda. Todo corre dentro del backend, sin red. La interfaz lo presenta como *"estimación automática con herramientas de código abierto"*. Se mantienen las interfaces de proveedor, así que un proveedor de IA podría sustituirlo más adelante. Los proveedores simulados existen solo para desarrollo y pruebas automáticas, y siempre se identifican como tales (§6.3). |
| A7 | Resultados ocultos hasta que el intento esté en `COMPLETED`. |
| A8 | Se puede volver a preguntas anteriores dentro de la sección actual, pero no a secciones finalizadas. |
| A9 | Listening, opción B: el backend registra la reproducción de cada audio y no lo vuelve a servir. |
| A10 | Speaking: no se puede saltar la preparación ni volver a grabar. Task 4 se presenta mediante texto. |
| A11 | Dos reintentos automáticos antes de `EVALUATION_ERROR`. Después, **el estudiante (sobre su propio intento) y el administrador** pueden solicitar un nuevo intento de evaluación, sin repetir el examen ni volver a grabar (§6). |
| A12 | Java 21 + Spring Boot 4.2.0 + Node 24 LTS (§9). |
| A13 | JWT con Spring Security OAuth2 Resource Server: Nimbus valida los tokens y `JwtEncoder` los genera (§5). |
| A14 | El administrador se crea con un mecanismo de inicialización controlado. Su correo y contraseña vienen de variables de entorno, y **no hay credenciales predeterminadas en el repositorio** (§5). |
| A15 | Una tarea de Speaking sin grabación queda como `NO_RESPONSE`, con el puntaje mínimo y **sin llamar al evaluador**. Se distingue de una falla técnica de captura o subida (§7.3). |
| A16 | La estructura del examen vive en la base de datos. Los umbrales CEFR y la rúbrica viven en configuración centralizada. |
| A17 | Docker Compose **no usa producción por defecto**. TEST y PROD tienen configuraciones explícitas e independientes. La falta del modelo de voz solo impide arrancar el entorno que lo necesita (TEST y PROD), nunca las pruebas unitarias ni el desarrollo con proveedores simulados (§8). |
| A18 | Audios del banco en `content/audio/`, montados como solo lectura. Las grabaciones van en un volumen independiente por entorno. |
| A19 | Tolerancia de latencia de **5 s**, configurable. Una sección que el backend ya cerró no acepta respuestas, aunque se esté dentro de la tolerancia (§7.1). |
| A20 | Se excluyen las preguntas del **intento inmediatamente anterior** del estudiante en el mismo nivel. Si el contenido no alcanza, se aplica el comportamiento alternativo de §4.3. |
| A21 | El contenido inicial es **provisional y de prueba**, está identificado como tal y se puede sustituir sin cambiar la lógica (§4.4). |
| A22 | En la EC2 se usa el **MySQL compartido existente**. TEST y PROD tienen contenedores, imágenes, variables, credenciales y bases de datos independientes. No se generan configuraciones que puedan detener o modificar los otros proyectos (§10). |
| A23 | El nombre visible del sistema es **evaly.** |

### 2.2 🟡 Provisionales (valores iniciales configurables)

| # | Tema | Dónde |
|---|---|---|
| V1 | Estructura del examen y tamaño del banco de demostración | §4.1–4.2 |
| V2 | Distribución de tiempos por sección | §7.2 |
| V3 | Preparación de 30 s y respuesta de 60 s en Speaking; fórmula de Read Aloud | §7.3 |
| V4 | Rúbrica de Speaking | §6.4 |
| V5 | Umbrales CEFR por habilidad y nivel | §6.5 |

### 2.3 🔍 Por comprobar

| # | Qué hay que comprobar | Cómo | Bloquea |
|---|---|---|---|
| ~~C1~~ | ✅ **Ya no aplica:** sin servicios de pago (A6). | — | — |
| C2 | ✅ **Prueba técnica hecha (2026-12-04).** Vosk 0.3.45 (Java, modelo `vosk-model-small-en-us-0.15`, 68 MB) transcribió sin errores un audio de Piper con tiempos y confianza por palabra. LanguageTool 6.8 (`language-en`) detectó los 3 errores sembrados: carga inicial ~8 s, luego ~70 ms por texto. **Pico de memoria del proceso: 341 MB.** Falta confirmar en el contenedor Linux (glibc, ffmpeg) y la convivencia con las dependencias de Boot 4. | Al construir la imagen del backend. | Despliegue |
| C3 | Pruebas de integración con Testcontainers. **Técnicamente viable:** Jenkins tiene acceso a Docker, y Testcontainers solo elimina los contenedores que él mismo crea (etiquetados con su `sessionId`). **Falta decidir por memoria:** depende de la RAM de la instancia elegida (§8.3, §10.2). | Elección de la instancia. | El pipeline |
| C4 | MySQL compartido: **todavía no existe** (§10.1). Falta saber quién lo crea, cuándo, con qué versión y red, y que no publique el puerto 3306. | Acuerdo del equipo al preparar la infraestructura común. | Despliegue |
| C5 | Nginx y Certbot: ubicación, rutas actuales, uso de `proxy_pass` y conflictos con `/front-evaly*` y `/api-evaly*`. | Inspección (etapa 3). | Despliegue |
| C6 | ✅ **Inspeccionado.** Jenkins 2.580.2 con los plugins necesarios; credenciales con alcance GLOBAL. Propuesta: carpeta `evaly` con credenciales propias y Multibranch Pipeline. Ver [INFRAESTRUCTURA-EC2.md §5](INFRAESTRUCTURA-EC2.md). | Repetir la verificación en la instancia definitiva. | — |
| C7 | **Memoria de la EC2**: hay 1.9 GiB en total, unos 860 MiB disponibles y sin swap (§10). | Inspección y conversación con el equipo. | Despliegue de TEST y PROD |

### 2.4 ❓ Pendientes (requieren respuesta)

| # | Pregunta | Propuesta |
|---|---|---|
| ~~Q1~~ | ✅ **Resuelta (2026-12-04): cookie HttpOnly**, con `SameSite=Lax`, `Secure` en HTTPS, sin `Domain` y con `Path` por entorno. Está implementada: ver [AUTH.md](AUTH.md). | — |
| ~~Q2~~ | ✅ **Resuelta:** TEST y PROD usan la misma evaluación local (A6). No hay claves ni costos. | — |
| ~~Q3~~ | ✅ **Resuelta (2026-12-04): Piper TTS**, gratuito y sin conexión, usado **fuera del sistema** con un script. Voces `en_US-lessac-medium` (mujer) y `en_US-ryan-medium` (hombre). Los guiones y los WAV resultantes van en `content/audio/provisional/` y se marcan como contenido de prueba. | — |
| ~~Q4~~ | ✅ **Resuelta (2026-12-04): 30 s**, configurable, para terminar de **subir** una grabación después de su límite de respuesta. No da más tiempo para hablar (§7.3). | — |
| ~~Q5~~ | ✅ **Resuelta (2026-12-04): sí**, con confirmación. Al terminarla, la sección queda cerrada (A8). | — |
| Q6 | Plan de memoria para la EC2 compartida (swap, límites por contenedor, ¿TEST siempre encendido?). | Ver §10.3. Es una decisión que afecta a los cuatro proyectos. |

---

## 3. Estructura del repositorio

```text
evaly/
├── client/                      React (Vite)
│   ├── package.json · vite.config.js · Dockerfile · nginx.conf
│   └── src/ assets/ components/ layouts/ context/ routes/ styles/
│            pages/{auth,dashboard,exam,results,admin}/
│            features/{listening,grammar,reading,speaking}/
│            services/ (apiClient + un servicio por dominio)
│            hooks/ (useAuth, useServerCountdown, useMediaRecorder, useAttemptStatusPolling)
├── service/                     Spring Boot
│   ├── pom.xml · mvnw · Dockerfile
│   └── src/main/java/com/simulator/
│       auth/ user/ role/ exam/ question/ attempt/ listening/ grammar/ reading/
│       speaking/ evaluation/ result/ admin/ storage/ common/ config/
│     src/main/resources/
│       application.yml · application-dev.yml · application-test.yml · application-prod.yml
│       evaluation/speaking-rubric.md
│       db/migration/   V1__auth.sql · V2__exam_structure.sql · V3__provisional_content.sql (generada)
├── content/provisional/bank.json   banco provisional (fuente) · content/tools/build-provisional.mjs (Piper + SQL)
├── content/audio/provisional/     audios generados con Piper (WAV)
├── docker-compose.yml           solo desarrollo local (incluye MySQL)
├── compose.test.yml             entorno TEST (sin MySQL propio)
├── compose.prod.yml             entorno PROD (sin MySQL propio)
├── .env.example                 solo nombres de variables, sin valores reales
├── Jenkinsfile
└── docs/
```

Las carpetas vacías `backend/` y `frontend/` que existen hoy se renombrarán a `service/` y `client/` al generar el proyecto.

---

## 4. Banco de preguntas y generación de exámenes

### 4.1 🟡 Estructura de un examen (provisional, demostración)

Los valores viven en `level_part_config` y pueden cambiarse con una migración, sin tocar la lógica.

| Parte | Nivel 1 | Nivel 2 |
|---|---|---|
| Listening A: audios cortos de 1 pregunta | 4 | 3 |
| Listening B: conversaciones de 1 pregunta | 3 | 2 |
| Listening C: conversaciones largas de 4 preguntas | 2 (8 preguntas) | 1 (4 preguntas) |
| **Total de Listening** | **15 preguntas, 9 audios** | **9 preguntas, 6 audios** |
| Grammar: Sentence Completion | 8 | 6 |
| Grammar: Error Identification | 6 | 4 |
| Reading: pasajes de 5 preguntas | 2 (10 preguntas) | 1 (5 preguntas) |
| Speaking: Tasks 1 a 4 | 4 | 4 |

Es una estructura pequeña, pensada para demostrar el flujo. Cuando exista contenido real, una nueva migración ajustará las cantidades.

### 4.2 🟡 Banco provisional

**Recorte aprobado (2026-12-04):** para llegar a la entrega, el banco tiene **solo lo de un intento por nivel**, no el doble. Desde el segundo intento del mismo nivel se aplica el comportamiento alternativo de §4.3: se repiten unidades y queda registrado en `exam_attempts.reused_units`. Ampliar el banco solo requiere una migración nueva, sin tocar la lógica.

| Contenido | Nivel 1 | Nivel 2 | Total |
|---|---|---|---|
| Audios de Listening (A/B/C) | 4 / 3 / 2 = 9 | 3 / 2 / 1 = 6 | 15 audios |
| Preguntas de Listening | 15 | 9 | 24 |
| Preguntas de Grammar (SC/EI) | 8 / 6 = 14 | 6 / 4 = 10 | 24 |
| Pasajes de Reading (preguntas) | 2 (10) | 1 (5) | 3 pasajes (15) |
| Tareas de Speaking | 4 | 4 | 8 |
| Audios de referencia de Read Aloud | 1 | 1 | 2 audios |

**Total:** 63 preguntas con explicación, 3 pasajes, 8 tareas y **17 archivos de audio**, generados con Piper (Q3).

**Otros recortes aprobados:** la administración se limita a ver intentos y reintentar evaluaciones fallidas; PROD se despliega solo si hay tiempo (TEST es suficiente para la entrega).

### 4.3 Selección aleatoria

1. Para cada parte, el algoritmo trabaja con **unidades**: una pregunta suelta, o un audio o pasaje junto con todas sus preguntas. Así los grupos nunca se separan.
2. Candidatos: unidades activas del nivel que **no** aparecieron en el intento inmediatamente anterior del estudiante en ese nivel.
3. Si hay suficientes candidatos, se eligen al azar.
4. **Comportamiento alternativo:** si no alcanzan, se toman todos los candidatos y el faltante se completa al azar con unidades del intento anterior. Dentro de un mismo intento nunca hay repetidos (`UNIQUE`). El caso queda registrado en el log y en `exam_attempts.reused_units`.
5. Si ni siquiera el banco completo alcanza para la estructura, el intento **no se crea**. Se responde con un error claro y queda registrado en el log; esto indica un error de configuración.
6. Las opciones se mezclan cuando `shuffle_options = true`. En Error Identification **no** se mezclan, porque siguen el orden de los segmentos de la oración. El orden queda guardado en `attempt_questions.option_order`.

### 4.4 Contenido provisional y su sustitución

- Las tablas `listening_audios`, `reading_passages`, `questions` y `speaking_tasks` tienen la columna `content_source` con los valores `PROVISIONAL` u `OFFICIAL`.
- El contenido provisional se escribe en `content/provisional/bank.json`. El script `content/tools/build-provisional.mjs` genera con Piper los audios en `content/audio/provisional/` y la migración `V3__provisional_content.sql`, con las duraciones medidas. Se numera V3 (y no V100) porque Flyway rechaza por defecto migraciones con versión menor a la última aplicada. **Una vez aplicada en TEST o PROD, V3 no se regenera**: los cambios van en una migración nueva.
- Para sustituirlo, una nueva migración marca lo provisional como `active = false` e inserta el contenido real. Nada se borra, así que el historial sigue funcionando.
- Error Identification se modela como opción múltiple: cada opción es un segmento subrayado de la oración.

### 4.5 ✅ API del examen (implementada el 2026-12-04)

Todas las rutas `/api/attempts/**` exigen el rol `STUDENT`, y cada estudiante solo ve sus intentos (si no, `404 ATTEMPT_NOT_FOUND`).

| Método y ruta | Qué hace | Errores principales |
|---|---|---|
| `GET /api/exams/levels` | Niveles activos con sus secciones y duraciones. | — |
| `POST /api/attempts` `{levelCode}` | Crea el intento y persiste la selección completa: preguntas, orden de opciones y tareas de Speaking. | `409 ATTEMPT_IN_PROGRESS` (solo un intento en curso por estudiante), `404 LEVEL_NOT_FOUND`, `503 BANK_INSUFFICIENT` |
| `GET /api/attempts/current` | Intento en curso, para continuarlo; `204` si no hay. | — |
| `GET /api/attempts/{id}/current-section` | Sección actual. **Si no había empezado, la inicia** y el servidor fija `deadlineAt`. Incluye `serverTime` para que el frontend corrija el desfase de su reloj. Nunca incluye respuestas correctas ni explicaciones. Si el intento ya no está en curso, `section` es `null`. | — |
| `PUT /api/attempts/{id}/answers/{attemptQuestionId}` `{optionId}` | Guarda o cambia la respuesta dentro de la sección en curso. | `409 SECTION_CLOSED`, `400 INVALID_OPTION` |
| `POST /api/attempts/{id}/sections/{section}/finish` | Cierra la sección (Q5). **La siguiente no arranca** hasta que el estudiante entra, así que el frontend puede mostrar una pantalla de transición. Repetirlo sobre una sección cerrada no falla. Al cerrar Speaking, el intento pasa a `EVALUATING`. | `409 SECTION_NOT_CURRENT` |
| `GET /api/attempts/{id}/listening-audios/{audioId}` | Entrega el audio **una sola vez** (A9). El frontend lo descarga completo y lo reproduce sin controles. | `410 AUDIO_ALREADY_PLAYED`, `409 SECTION_CLOSED` |

Decisiones de implementación:

- **La respuesta vive en `attempt_questions`** (columnas `selected_option_id`, `is_correct` y `answered_at`), en lugar de una tabla `attempt_answers` aparte, porque la relación es 1 a 1. `is_correct` se calcula al responder, pero solo se muestra en los resultados (A7).
- **Reproducción única:** el audio se registra como entregado en la misma transacción en que se sirve; la restricción `UNIQUE(attempt_id, listening_audio_id)` cubre dos solicitudes simultáneas. Si la descarga falla a medio camino, el audio no se vuelve a servir. Es un riesgo aceptado para mantener la regla del README.
- **Entre secciones**, el intento queda en pausa hasta que el estudiante entra a la siguiente. El README no prohíbe esa pausa.
- Todas las fechas se guardan en UTC. El reloj del backend es un bean (`Clock`) que las pruebas reemplazan para simular el paso del tiempo.

---

## 5. Autenticación

### 5.1 ✅ JWT con OAuth2 Resource Server

- **Emisión:** en `POST /api/auth/login`, Spring verifica la contraseña (BCrypt) y `JwtEncoder` (`NimbusJwtEncoder`, HS256) emite el token. El token incluye `sub` (id del usuario), `email`, `role`, `iat` y `exp`. Su duración es configurable.
- **Validación:** `oauth2ResourceServer().jwt()` con `NimbusJwtDecoder`, usando la misma clave secreta. Un `JwtAuthenticationConverter` convierte el claim `role` en `ROLE_STUDENT` o `ROLE_ADMIN`.
- **Clave:** `EVALY_JWT_SECRET`, de al menos 256 bits, leída del entorno. Es distinta en dev, TEST y PROD, y si falta el backend no arranca.
- **Sin refresh tokens.** Cuando el token expira, el usuario vuelve a iniciar sesión.
- La implementación se documentará en `docs/AUTH.md` cuando se construya.

### 5.2 ✅ Dónde se guarda el token (Q1, resuelta)

> **Decisión final:** cookie HttpOnly con `SameSite=Lax` (no `Strict`). El funcionamiento detallado y las pruebas están en [AUTH.md](AUTH.md). La tabla siguiente se conserva como justificación.

**Propuesta: cookie HttpOnly.**

| | Cookie HttpOnly | `localStorage` |
|---|---|---|
| XSS en evaly o en **otro proyecto del mismo dominio** | El JavaScript no puede leer el token. | Cualquier script del mismo origen lo lee, incluidos los de los otros tres proyectos. |
| TEST y PROD en el mismo dominio | Se aíslan con `Path=/api-evaly-test/` y `Path=/api-evaly/`. | Comparten almacenamiento; harían falta claves distintas. |
| CSRF | Requiere protección. | No aplica. |
| Audios | La cookie viaja sola en cada petición. | El header se agrega a mano (con Axios). |

**Cómo funcionaría:**

- Cookie `EVALY_AUTH` con `HttpOnly`, `Secure` y `SameSite=Strict`, la misma duración que el token y `Path` configurable por entorno.
- Un `BearerTokenResolver` personalizado lee la cookie.
- Protección CSRF con `CookieCsrfTokenRepository`: cookie `XSRF-TOKEN` y header `X-XSRF-TOKEN`. Axios ya implementa este patrón.
- Se agrega `POST /api/auth/logout`, porque JavaScript no puede borrar una cookie HttpOnly.
- `Secure` funciona en `http://localhost` en los navegadores actuales.
- **Riesgo residual documentado:** JavaScript de otro proyecto del mismo dominio podría hacer peticiones a `/api-evaly/` con la cookie, aunque no pueda leerla. Se mitiga con la protección CSRF.

**Costo estimado:** unas 2 o 3 horas más que `localStorage`. Si se descarta, se usará `localStorage` con claves por entorno, una Content-Security-Policy estricta en el nginx de `client` y ningún `dangerouslySetInnerHTML`, y se documentará el riesgo.

### 5.3 ✅ Administrador inicial

- Un `ApplicationRunner` crea el administrador **solo si no existe ninguno** y si `EVALY_ADMIN_EMAIL` y `EVALY_ADMIN_PASSWORD` están definidas. Si faltan, no crea nada y lo registra en el log.
- Se usa un `ApplicationRunner` y no una migración SQL porque así la contraseña se cifra con BCrypt en tiempo de ejecución y nunca queda un hash en el repositorio.
- No hay credenciales predeterminadas.

---

## 6. Evaluación de Speaking

### 6.1 Estados

`speaking_responses.eval_status` puede valer:

| Estado | Significado |
|---|---|
| `NOT_RECORDED` | Todavía no hay grabación. |
| `UPLOADED` | La grabación se subió. |
| `PENDING` | Espera evaluación. |
| `PROCESSING` | Se está evaluando. |
| `EVALUATED` | Evaluada correctamente. |
| `FAILED` | La evaluación falló después de los reintentos. |
| `NO_RESPONSE` | El estudiante no grabó nada. |
| `CAPTURE_FAILED` | Falla técnica de grabación o subida. |

### 6.2 La base de datos como cola

1. `POST /finish`: el intento pasa a `EVALUATING` y las grabaciones `UPLOADED` pasan a `PENDING`.
2. Un `@Scheduled` (intervalo configurable) busca las grabaciones `PENDING` con `next_retry_at <= now`.
3. **Toma atómica:** `UPDATE speaking_responses SET eval_status='PROCESSING', processing_started_at=now() WHERE id=? AND eval_status='PENDING'`. Solo quien obtiene `1 fila afectada` procesa esa grabación, así que dos procesos nunca evalúan la misma.
4. **Evaluación:** el audio se convierte con ffmpeg a WAV 16 kHz mono. Luego `SpeechAssessmentProvider` (Vosk) produce la transcripción, pronunciation y fluency, y `LanguageEvaluationProvider` (LanguageTool + reglas) produce grammar, vocabulary, coherence, task relevance y la retroalimentación por plantillas (§6.4). La transcripción se guarda.
5. **Si funciona:** `EVALUATED`, con los puntajes y el `evaluation_mode`.
6. **Si falla:** `eval_attempts` sube. Si es menor que `max-attempts` (3 = intento inicial + 2 reintentos), vuelve a `PENDING` con `next_retry_at` a futuro. Si no, pasa a `FAILED` y el intento a `EVALUATION_ERROR`.
7. Cuando no quedan grabaciones `PENDING` ni `PROCESSING` y ninguna está en `FAILED`, el resultado se consolida en una transacción (`skill_results`) y el intento pasa a `COMPLETED`.
8. **Recuperación al arrancar:** las grabaciones en `PROCESSING` cuyo `processing_started_at` superó un tiempo máximo vuelven a `PENDING`, y se consolidan los intentos `EVALUATING` que ya terminaron.
9. **Reintento manual (A11):**
   - Estudiante: `POST /api/attempts/{id}/evaluation/retry`, solo sobre su propio intento.
   - Administrador: `POST /api/admin/attempts/{id}/evaluation/retry`.
   - Solo se permite si el intento está en `EVALUATION_ERROR`. Las grabaciones `FAILED` vuelven a `PENDING` con `eval_attempts = 0` y el intento vuelve a `EVALUATING`.
   - Se usan las grabaciones ya guardadas, así que no hay que repetir el examen ni volver a grabar.

Supone **una sola instancia del backend por entorno**. La toma atómica igual evita evaluaciones dobles si alguna vez hubiera dos.

### 6.3 Proveedores y modos

- `evaly.evaluation.mode=local`: Vosk + LanguageTool + reglas. Exige la ruta del modelo de Vosk (`EVALY_VOSK_MODEL_PATH`); si no existe, el arranque falla. Es obligatorio en TEST y PROD. El modelo (68 MB) se incluye en la imagen del backend al construirla y **no** se sube al repositorio.
- `evaly.evaluation.mode=simulated`: solo se permite con el perfil `dev` y en las pruebas automáticas. Con los perfiles `test` o `prod`, el arranque falla.
- Cada grabación guarda su `evaluation_mode`.
  - `local`: la interfaz muestra *"Estimación automática con herramientas de código abierto. No es una calificación oficial."*
  - `simulated`: la API devuelve `simulated: true` y la interfaz muestra *"Resultado simulado — entorno de desarrollo, no es una evaluación real"*.
- LanguageTool y el modelo de Vosk se cargan una sola vez al arrancar y se reutilizan. Las grabaciones se evalúan de una en una para acotar la memoria.

### 6.4 🟡 Rúbrica provisional de Speaking

> Rúbrica interna y provisional del simulador. **No es una rúbrica oficial de TOEFL ni de ETS.**
> Está en `evaly.speaking.rubric` (pesos, métricas y cortes) y en `resources/evaluation/feedback-templates` (textos de retroalimentación por criterio y banda).
> Las métricas son **aproximaciones automáticas**: miden señales observables (confianza del reconocedor, ritmo, pausas, errores detectados, palabras clave), no la calidad lingüística como lo haría un evaluador humano.

**Escala:** cada métrica se convierte en una banda de 0 a 5 con cortes configurables, y la banda se multiplica por 20 para obtener 0–100. Los cortes iniciales son provisionales y se ajustarán con grabaciones de prueba.

| Criterio | Fuente | Métrica (provisional) | Peso (tareas 2–4) | Peso (Read Aloud) |
|---|---|---|---|---|
| Pronunciation | Vosk | Confianza media por palabra. En Read Aloud, además, coincidencia entre la transcripción y el texto de referencia (tasa de error por palabra). | 0.20 | 0.50 |
| Fluency | Vosk | Palabras por minuto y proporción y número de pausas largas, a partir de los tiempos por palabra. | 0.20 | 0.50 |
| Grammar | LanguageTool | Errores gramaticales por cada 100 palabras (se ignoran ortografía y mayúsculas, que no aplican a una transcripción). | 0.15 | — |
| Vocabulary | Reglas | Diversidad léxica (palabras distintas / total) y cantidad de palabras de contenido. | 0.15 | — |
| Coherence | Reglas | Conectores de una lista configurable (*because, however, first, for example…*) y longitud de la respuesta. | 0.15 | — |
| Task Relevance | Reglas | Coincidencia con las palabras clave definidas para cada tarea en el banco. | 0.15 | — |

Si la transcripción tiene menos de un mínimo configurable de palabras, los criterios de contenido quedan en la banda 0–1, para no premiar respuestas casi vacías.

En Read Aloud el texto es fijo, así que solo se evalúan los criterios acústicos. Al arrancar se valida que los pesos de cada tipo de tarea sumen 1.

**Descriptores de las bandas** (las bandas 4 y 2 son intermedias). Son la base de las plantillas de retroalimentación: el estudiante recibe el descriptor de su banda en cada criterio, más los errores concretos que encontró LanguageTool.

| Criterio | 5 | 3 | 1 | 0 |
|---|---|---|---|---|
| Grammar | Estructuras variadas y complejas; errores raros que no afectan el significado. | Estructuras simples correctas; errores frecuentes en las complejas; el significado se entiende. | Errores constantes, incluso en estructuras básicas; el significado se pierde a menudo. | No hay lenguaje evaluable. |
| Vocabulary | Amplio y preciso, adecuado al contexto. | Suficiente para la tarea; repetitivo o con imprecisiones. | Muy limitado; impide expresar las ideas. | No hay lenguaje evaluable. |
| Coherence | Ideas organizadas, con conectores variados y una progresión clara. | Organización básica; conectores simples; algunos saltos. | Ideas sueltas, sin relación clara. | No hay lenguaje evaluable. |
| Task Relevance | Responde por completo a la tarea y justifica con detalles pertinentes. | Responde parcialmente o con poco desarrollo. | Apenas relacionada con la tarea. | Sin relación o sin respuesta. |

**Puntajes:**

- Puntaje de una tarea = suma ponderada de sus criterios.
- Puntaje de Speaking = promedio simple de las 4 tareas.
- `NO_RESPONSE` y `CAPTURE_FAILED` cuentan como 0 en esa tarea y se muestran con su motivo.
- El nivel CEFR se obtiene de los umbrales de §6.5. **El nivel nunca lo decide el evaluador automático por sí solo.**

### 6.5 🟡 Umbrales CEFR provisionales

> Criterios internos y provisionales del simulador. **No son equivalencias oficiales del CEFR ni de TOEFL.**
> Se aplican sobre el porcentaje de 0 a 100 de cada habilidad. La configuración admite valores distintos por habilidad y por nivel; los valores iniciales son iguales entre habilidades.

**Nivel 1** (rango institucional A1–C1):

| Porcentaje | 0–24 | 25–44 | 45–64 | 65–84 | 85–100 |
|---|---|---|---|---|---|
| Nivel | A1 | A2 | B1 | B2 | C1 |

**Nivel 2** (rango institucional A2–B1):

| Porcentaje | 0–39 | 40–69 | 70–100 |
|---|---|---|---|
| Nivel | Below A2 | A2 | B1 |

**Notas:**

- Un examen no asigna niveles fuera de su rango. Nivel 2 no puede afirmar A1 ni B2, así que usa *Below A2* como piso y B1 como techo.
- **C2 no se asigna** en el MVP, porque ningún nivel cubre ese rango.
- Grammar se muestra como indicador complementario, no como habilidad del CEFR.

```yaml
evaly:
  cefr:
    LEVEL_1:
      LISTENING: [ {min: 0, level: A1}, {min: 25, level: A2}, {min: 45, level: B1}, {min: 65, level: B2}, {min: 85, level: C1} ]
      # READING, GRAMMAR, SPEAKING: mismos valores iniciales
    LEVEL_2:
      LISTENING: [ {min: 0, level: BELOW_A2}, {min: 40, level: A2}, {min: 70, level: B1} ]
```

---

## 7. Control de tiempo

### 7.1 Secciones

- Al iniciar una sección, el servidor guarda `started_at` y `deadline_at = started_at + duración`.
- **Una respuesta se acepta solo si se cumplen las dos condiciones:**
  1. la sección sigue abierta (`IN_PROGRESS`), y
  2. llegó antes de `deadline_at + 5 s` (tolerancia configurable).
- **La sección se cierra** de forma definitiva (`FINISHED` o `EXPIRED`) en cualquiera de estos casos:
  - el estudiante la termina (Q5);
  - el frontend llama a `finish-section` cuando el contador llega a 0;
  - llega cualquier petición después de `deadline_at + tolerancia` (cierre perezoso).
- Una vez cerrada, no acepta ninguna respuesta, aunque se esté dentro de la tolerancia.
- **Recarga de página:** `current-section` devuelve las mismas preguntas, el mismo orden de opciones y el deadline original.

### 7.2 🟡 Distribución de tiempos

Los totales de referencia del README están confirmados. La distribución es provisional y vive en `level_section_config`.

| Sección | Nivel 1 | Nivel 2 |
|---|---|---|
| Listening | 35 min | 25 min |
| Grammar | 25 min | 18 min |
| Reading | 58 min | 32 min |
| Speaking (límite de la sección) | 12 min | 10 min |
| **Total** | **130 min (2 h 10 min)** | **85 min (1 h 25 min)** |

Con el banco de demostración (§4.1) estos tiempos funcionan como límites holgados. Están pensados para la estructura final.

### 7.3 Speaking

**Tareas 2 a 4 (provisional):**

1. Preparación de 30 s, que no se puede saltar.
2. La grabación empieza sola.
3. Respuesta de 60 s.

Los valores viven en `speaking_tasks.prep_seconds` y `response_seconds`.

**Read Aloud:**

1. **Escucha:** se muestra el texto y el audio de referencia se reproduce una vez, sin controles. Su duración `d` está guardada en `speaking_tasks.reference_audio_seconds`.
2. **Preparación:** 30 s (provisional).
3. **Respuesta:** `clamp(redondear_hacia_arriba_a_5(d × 1.5), 30, 90)` segundos.
   - El factor 1.5 da margen porque el estudiante lee más despacio que la grabación de referencia.
   - Factor, mínimo y máximo viven en `evaly.speaking.read-aloud.*`.
   - Ejemplo: con `d = 28 s`, 28 × 1.5 = 42, que se redondea a **45 s**.

**Límites y ventana de subida:**

- El servidor fija `response_deadline_at = prep_started_at + (d) + preparación + respuesta`. El término `d` solo existe en Read Aloud.
- Una grabación terminada a tiempo se acepta hasta `response_deadline_at + ventana de subida` (Q4: 30 s, configurable). Después se rechaza.
- Se permite una sola subida por tarea.

**Cómo se distinguen los casos sin grabación (A15):**

| Situación | Estado | ¿Se evalúa? |
|---|---|---|
| El estudiante no habló, o no llegó ninguna grabación ni ningún reporte al terminar la sección | `NO_RESPONSE` | No |
| El frontend reporta una falla con `POST …/speaking-tasks/{taskId}/capture-failure`, con `reason` = `MIC_DENIED`, `RECORDER_ERROR` o `UPLOAD_FAILED`. La subida se reintenta 3 veces antes de reportar. | `CAPTURE_FAILED` (guarda el motivo) | No |

Las dos cuentan como 0 en esa tarea, pero en los resultados y en el panel de administración se muestran con su motivo.

---

## 8. Entornos, configuración y pruebas

### 8.1 ✅ Perfiles y archivos Compose

| Entorno | Perfil de Spring | Archivo Compose | MySQL | Evaluación |
|---|---|---|---|---|
| Desarrollo local | `dev` | `docker-compose.yml` | Contenedor propio | `simulated` por defecto; `local` si se descarga el modelo de Vosk |
| Pruebas automáticas | configuración en `src/test/resources` | — | Ver §8.3 | Simulada; las reglas de puntuación se prueban con transcripciones fijas |
| TEST (EC2) | `test` | `compose.test.yml`, proyecto `evaly-test` | Compartido, base `evaly_test` | `local`, obligatoria |
| PROD (EC2) | `prod` | `compose.prod.yml`, proyecto `evaly-prod` | Compartido, base `evaly_prod` | `local`, obligatoria |

- **Ningún archivo usa producción por defecto.** En la EC2 siempre se indica de forma explícita `-p evaly-<env> -f compose.<env>.yml`.
- Los secretos de TEST y PROD son distintos y viven fuera del repositorio. El mecanismo se define tras la inspección: archivo en la EC2 o credenciales de Jenkins.
- **Variables:** `EVALY_DB_URL`, `EVALY_DB_USER`, `EVALY_DB_PASSWORD`, `EVALY_JWT_SECRET`, `EVALY_ADMIN_EMAIL`, `EVALY_ADMIN_PASSWORD`, `EVALY_EVALUATION_MODE`, `EVALY_VOSK_MODEL_PATH` y `EVALY_COOKIE_PATH`. No hay claves de servicios externos.

### 8.2 Rutas del frontend

- La ruta base es configurable al construir la imagen: `VITE_BASE_PATH`, que se usa como `base` de Vite y `basename` de React Router, y `VITE_API_BASE`.
- Valores: TEST `/front-evaly-test/` y `/api-evaly-test/`; PROD `/front-evaly/` y `/api-evaly/`.
- Por eso las imágenes de `client` son distintas por entorno (`evaly-client:test` y `evaly-client:prod`).

### 8.3 🔍 Pruebas de integración (C3)

- **Pruebas unitarias:** sin base de datos ni red, con proveedores simulados. Se ejecutan siempre.
- **Pruebas de integración:**
  - **Opción 1, Testcontainers:** solo si la inspección de Jenkins confirma que el agente tiene acceso a Docker y **memoria suficiente**. Testcontainers solo elimina los contenedores que él mismo crea (identificados por etiqueta), así que en principio no toca los de otros proyectos. Con unos 860 MiB libres y sin swap, un MySQL efímero y Maven al mismo tiempo pueden disparar el OOM killer del sistema, que podría terminar procesos de otros proyectos.
  - **Opción 2 (alternativa preliminar):** usar una base dedicada `evaly_ci` en el MySQL compartido, con un usuario limitado a esa base, y limpiarla por esquema en cada ejecución. En local, las pruebas usan el MySQL de `docker-compose.yml`.

---

## 9. Versiones validadas (2026-12-03)

Fuentes: Spring Initializr, Maven Central y npm.

| Componente | Versión |
|---|---|
| Java | 21 LTS |
| Spring Boot | 4.2.0 (gestiona Spring 7.1, Security 7.2, Hibernate 7.4, Jackson 3.1, Flyway 12.11, Testcontainers 2.0.5 y JUnit 6.1) |
| Node | 24 LTS |
| Frontend | React 19.3.1 · **react-router 7.18.7** · Vite 8.4.1 · @vitejs/plugin-react 6.3.1 · Vitest 5.1.2 · **jsdom 27.4.0** · Testing Library 16.3.3 · axios 1.22.0. Se fijaron react-router 7 y jsdom 27 porque funcionan tanto en el Node 22.13 actual como en Node 24; react-router 8 y jsdom 31 exigen Node ≥ 22.22. ESLint se pospone. |
| EC2 | Ubuntu 26.04 LTS · Docker 29.8.1 · Compose v5.5.1 |

**Notas:**

- El `pom.xml` se genera con Spring Initializr, porque Spring Boot 4 reorganizó sus starters (por ejemplo, Flyway necesita su propio starter).
- Evaluación local: `com.alphacephei:vosk` 0.3.45 y `org.languagetool:language-en` 6.8 (probadas en C2); ffmpeg en la imagen del backend.
- **Entorno local:**
  - `java` en el PATH apunta a Java 8, aunque `JAVA_HOME` apunta al JDK 21; el Maven Wrapper usa `JAVA_HOME`.
  - Node local 22.13.1: hay que actualizarlo a 24 LTS.
  - Maven no está instalado; se usa el Maven Wrapper.
  - El proyecto todavía no es un repositorio git.

---

## 10. EC2 compartida

El inventario completo se documentará en `docs/INFRAESTRUCTURA-EC2.md` al terminar la inspección, sin secretos.

### 10.1 Hallazgos de la etapa 1

| Elemento | Hallazgo |
|---|---|
| Sistema | Ubuntu 26.04 LTS |
| Disco | 30 GB; 17 GB libres (45 % usado) |
| Memoria | **1.9 GiB en total; unos 860 MiB disponibles; sin swap** |
| Docker | 29.8.1 · Compose v5.5.1 |
| Proyectos Compose | `environment`, en `/home/ubuntu/environment`, con 2 contenedores activos; y `pmng`, desplegado desde el workspace de Jenkins en `/var/lib/jenkins/workspace/pmng`. |
| Nginx y Certbot | **Corren en contenedores** (`nginx` con `nginx:latest`, y `certbot` con `certbot/certbot:latest`), activos y probablemente parte del proyecto `environment`. Solo `nginx` publica puertos en el host (80 y 443). |
| Jenkins | **Instalado directamente en el sistema** (proceso `java` del usuario `jenkins`, unos 450 MiB). Despliega con `docker compose` desde su workspace. |
| MySQL | **No hay ningún MySQL activo.** Existen `pmng-mysql` (`mysql:8.0`, detenido hace 2 días) y `pmng-persistance` (`mysql:8.0`, detenido hace 9 días, creado hace 6 semanas y fuera de cualquier proyecto Compose listado). Ningún contenedor publica el puerto 3306. |
| Proyectos | **Solo existe `pmng`**: `pmng-pmng-cliente-1` detenido, `pmng-back` en un ciclo de reinicios y `pmng-mysql` detenido. No hay contenedores de otros proyectos (`front-1`, `api-1`, etc.). |
| Memoria en uso | Jenkins usa unos 450 MiB, dockerd 70 MiB, nginx 5 MiB y certbot 3 MiB. |

#### Proyecto `environment` (Nginx y Certbot), en `/home/ubuntu/environment`

| Elemento | Hallazgo |
|---|---|
| Nginx | `nginx:latest` publica 80 y 443. Una sola configuración: `./nginx/default.conf` → `/etc/nginx/conf.d/default.conf`, montada como solo lectura. |
| Certificados | `./certbot/conf` → `/etc/letsencrypt` (solo lectura en Nginx). El desafío ACME se resuelve con webroot: `./certbot/www` → `/var/www/certbot`. |
| Renovación | El contenedor `certbot` ejecuta `certbot renew --webroot` cada 12 h. |
| Cómo llega Nginx a las aplicaciones | `extra_hosts: host.docker.internal:host-gateway`. Nginx **no comparte red Docker** con las aplicaciones: les hace proxy a través de **puertos publicados en el host**. |

**Consecuencias de este patrón:**

- Cada contenedor al que Nginx le hace proxy necesita un **puerto propio en el host**. Por eso evaly define sus puertos con variables (`EVALY_CLIENT_PORT` y `EVALY_SERVICE_PORT`, distintos en TEST y PROD), y hay que asignarlos sin choques entre los cuatro proyectos.
- Esos puertos no pueden publicarse solo en `127.0.0.1`, porque Nginx los alcanza por la IP del puente Docker. Quedan escuchando en todas las interfaces, y lo único que los protege de internet es el Security Group. Cualquier cambio en el Security Group que abra un rango de puertos los dejaría expuestos.
- **Alternativa a proponer al equipo:** una red Docker externa compartida (por ejemplo `proxy`) a la que se conecten Nginx y los contenedores de cada proyecto. Nginx haría proxy por nombre de contenedor y no se publicaría ningún puerto. Es un cambio global en `environment`, así que requiere acuerdo.

#### `default.conf` (rutas actuales)

- **Servidor en el puerto 80:** responde el desafío ACME en `/.well-known/acme-challenge/` y redirige todo lo demás a HTTPS con un 301.
- **Servidor en el puerto 443:** certificado en `/etc/letsencrypt/live/<dominio>/`. Las rutas de la práctica son:

  | Ruta | Destino | Puerto en el host |
  |---|---|---|
  | `/pmng/` | frontend | 5173 |
  | `/pmng/api/` | backend | 8089 |

- **`proxy_pass` con barra final** (`http://host.docker.internal:8089/`): Nginx **quita el prefijo**. Por ejemplo, `/pmng/api/users` le llega al backend como `/users`.
- Al usar `location` con barra final y `proxy_pass`, Nginx redirige solo `/pmng` a `/pmng/`.
- **No define `client_max_body_size`.** El valor por defecto es **1 MB**, y una subida mayor recibe `413`.

#### Rutas propuestas para evaly (pendientes de aplicar; no se tocan ahora)

```nginx
# TEST (en PROD es igual, con /front-evaly/, /api-evaly/ y sus puertos)
location /front-evaly-test/ {
    proxy_pass http://host.docker.internal:<EVALY_CLIENT_PORT_TEST>/;
    # mismos proxy_set_header que /pmng/
}
location /api-evaly-test/ {
    client_max_body_size 15m;                                           # grabaciones de Speaking
    proxy_pass http://host.docker.internal:<EVALY_SERVICE_PORT_TEST>/api/;  # /api-evaly-test/x → /api/x
    # mismos proxy_set_header que /pmng/
}
```

- **El backend siempre recibe `/api/...`** en local, TEST y PROD, porque Nginx sustituye el prefijo público por `/api/`. El código de Spring no cambia entre entornos.
- **Frontend:** Nginx quita `/front-evaly-test/` y el nginx del contenedor `client` sirve el build en `/`. El build se genera con `base=/front-evaly-test/` para que las URLs de los assets incluyan el prefijo, y usa `try_files … /index.html` para las rutas de React Router.
- **Cookie de autenticación:** su `Path` es la ruta **pública** (`/api-evaly-test/`), no `/api/`, porque el navegador solo ve la ruta pública.
- **Límites de subida:** las grabaciones (unos 60 s, entre 0.5 y 2 MB según el navegador) superan el límite por defecto de 1 MB. El límite de 15 MB debe coincidir con `spring.servlet.multipart.max-file-size` y con la validación del backend.
- **Conflictos:** ninguno con `/pmng/`. Los prefijos de los compañeros se revisarán cuando existan.
- **Puertos a evitar:** 5173 y 8089 (práctica), 8080 (Jenkins), 80 y 443 (Nginx) y 3306. Los puertos libres se confirman con `ss -tlnp` antes de asignarlos.

#### Jenkins y puertos

| Elemento | Hallazgo |
|---|---|
| Jenkins | Servicio systemd `jenkins.service`, activo y habilitado al arranque, con un drop-in `/etc/systemd/system/jenkins.service.d/override.conf`. Escucha en `*:8080`. |
| Acceso a Docker | El usuario `jenkins` **pertenece al grupo `docker`**: cualquier pipeline puede ejecutar cualquier comando de Docker sobre **todos** los contenedores de la instancia. Pertenecer al grupo `docker` equivale a tener permisos de root en el host. |
| Puertos en escucha | 22 (sshd), 80 y 443 (docker-proxy de Nginx), 8080 (Jenkins), 53 (DNS local, solo loopback). **Nada escucha en 3306**, aunque el Security Group lo tiene abierto. |

| Opciones de Java | `override.conf` solo define `-Djava.awt.headless=true` y `-Djava.io.tmpdir=/var/lib/jenkins/tmp`. **No fija `-Xmx`**, así que la JVM puede crecer hasta su máximo por defecto (alrededor del 25 % de la RAM). |
| Jobs | Uno solo: `pmng`, de tipo *Pipeline from SCM*. Usa un repositorio de GitHub por HTTPS, construye **una sola rama** (`*/test`) y lee el `Jenkinsfile` de la raíz del repositorio. |
| Memoria | Sin eventos de OOM desde el último arranque. La instancia llevaba 7 min encendida al revisarlo, así que no hay historial anterior. |

**Implicación para el pipeline de evaly:** el flujo `develop` → `test` → `prod` con un solo Jenkinsfile encaja mejor en un **Multibranch Pipeline**: un único job `evaly` que descubre las ramas, con `when { branch '…' }` en cada etapa. El job de `pmng` es de una sola rama. Falta confirmar que el plugin esté instalado y cómo se gestionan las credenciales.

**Puertos propuestos para evaly** (por variables de entorno; se confirman con el equipo cuando exista un registro de puertos común):

| | TEST | PROD |
|---|---|---|
| `client` | 8110 | 8120 |
| `service` | 8111 | 8121 |

**Riesgos detectados (solo documentados, sin cambios):**

1. **Nginx no se recarga después de renovar los certificados.** Certbot renueva el archivo, pero Nginx sigue sirviendo el certificado que cargó al arrancar. Si el contenedor no se reinicia en unos 90 días, el sitio quedará con un certificado vencido. Solución típica: un `--deploy-hook` o una recarga periódica de Nginx.
2. **Imágenes sin versión fija** (`nginx:latest`, `certbot:latest`). Un `docker compose pull` o una recreación podría cambiar de versión sin aviso.
3. **Un solo `default.conf` para todos los proyectos.** Un error de sintaxis al agregar las rutas de un proyecto impide recargar Nginx y afecta a todos. Antes de recargar hay que validar siempre con `nginx -t`.

**Aclaración del equipo (2026-12-04):** todo lo que hay hoy en la instancia (`pmng`, sus MySQL y probablemente `environment`) son **prácticas**, no proyectos de compañeros. Todavía no se ha decidido qué instancia usará el equipo. Si se elige esta, su contenido actual se eliminará.

**Consecuencias para evaly:**

- **El "MySQL compartido" todavía no existe.** Se creará cuando el equipo prepare la infraestructura común. Hasta entonces, el diseño de evaly no depende de nombres concretos: la URL, el usuario y la contraseña de la base llegan por variables de entorno (`EVALY_DB_*`), y la red Docker externa se configura por variable en `compose.test.yml` y `compose.prod.yml`.
- **Las rutas `/front-N/` y `/api-N/` de los compañeros todavía no existen.** Falta confirmar que no habrá conflictos cuando se definan.
- **Lo que sí vale la pena inspeccionar** es lo que probablemente sirva de base: Nginx y Certbot en contenedores y Jenkins instalado en el sistema. Los contenedores de `pmng` no se analizan.
- **La memoria (§10.2) es un criterio para elegir la instancia.** Con 1.9 GiB, sin swap y con Jenkins usando unos 450 MiB, cuatro proyectos con backend Java no caben de forma confiable.
- **evaly no elimina ni modifica nada de la instancia.** La limpieza de las prácticas le corresponde a su dueño, cuando el equipo lo decida.

### 10.2 ⚠️ Riesgo principal: memoria

evaly agregaría dos JVM (TEST y PROD), dos nginx y compilaciones de Maven y npm en Jenkins. Con la evaluación local (Vosk + LanguageTool, 341 MB de pico en la prueba técnica), **cada backend de evaly necesitaría unos 550–650 MB**. En la instancia actual solo cabe un entorno con evaluación a la vez: TEST tendría que estar apagado cuando no se use. Sin swap, si la memoria se agota, el OOM killer del kernel termina procesos, y el más grande suele ser MySQL o Jenkins. **Eso afectaría a los cuatro proyectos.**

### 10.3 Opciones a discutir con el equipo (Q6, sin ejecutar nada)

- Agregar swap a la instancia. Es un cambio global, así que requiere acuerdo.
- Poner límites de memoria a los contenedores de evaly (`mem_limit`) y a la JVM (`-Xmx`, `MaxRAMPercentage`).
- Construir las imágenes de una en una y nunca en paralelo.
- Mantener TEST apagado cuando no se use (`docker compose -p evaly-test stop`).
- Cambiar a una instancia más grande. Es una decisión del equipo y tiene costo.

### 10.4 Nombres y reglas de aislamiento

| Recurso | TEST | PROD |
|---|---|---|
| Proyecto Compose | `evaly-test` | `evaly-prod` |
| Base de datos | `evaly_test` | `evaly_prod` |
| Contenedores | `evaly-client-test` · `evaly-service-test` | `evaly-client-prod` · `evaly-service-prod` |
| Imágenes | `evaly-client:test` · `evaly-service:test` | `evaly-client:prod` · `evaly-service:prod` |
| Volumen de grabaciones | `evaly-recordings-test` | `evaly-recordings-prod` |
| Rutas | `/front-evaly-test/` · `/api-evaly-test/` | `/front-evaly/` · `/api-evaly/` |

Los nombres se ajustarán si la inspección encuentra conflictos.

**Prohibido:**

- Detener contenedores ajenos.
- Usar `prune` de cualquier tipo.
- Usar `docker compose down -v` como procedimiento normal.
- Recrear el MySQL compartido.
- Tocar archivos `.env` o credenciales de otros proyectos.
- Usar puertos del host ocupados.
- Cambiar la configuración global sin revisar antes sus consecuencias.

### 10.5 Ramas y pipeline (definitivo después de C6)

| Rama | Etapas |
|---|---|
| `main` | Rama base. |
| `develop` | Pruebas unitarias. |
| `test` | Pruebas de integración y despliegue en TEST. |
| `prod` | Despliegue en PROD. |

Todos los comandos del pipeline van limitados con `-p evaly-<env>`.

---

## 11. Plan de implementación

Cada módulo se valida antes de continuar con el siguiente.

| Día | Módulo | Requiere |
|---|---|---|
| 1 | Esqueleto (`client/`, `service/`), `git init`, Compose local, autenticación (§5) | Q1 |
| 2 | exam, question y attempt: selección, tiempos, respuestas; migraciones de estructura y contenido provisional | Q5 |
| 3 | Listening, Grammar y Reading en el frontend, temporizadores, reproducción única, calificación objetiva | Audios provisionales con Piper |
| 4 | Speaking, storage, evaluation (cola, simulado, reintentos) y evaluación local con Vosk + LanguageTool | Q4 |
| 5 | Resultados CEFR, espera con polling, revisión de respuestas, historial, admin | — |
| 6 | Dockerfiles, archivos Compose de TEST y PROD, Jenkinsfile, despliegue en TEST | C2–C7, Q6 |
| 7 | Colchón, corrección de errores, documentación | — |

La inspección de la EC2 avanza en paralelo con los días 1 a 5.
