# TOEFL Practice Simulator

## 1. Descripción del proyecto

**TOEFL Practice Simulator** es una aplicación web diseñada para que estudiantes universitarios puedan practicar y evaluar sus conocimientos de inglés mediante simulaciones de exámenes inspirados en la estructura de pruebas TOEFL.

El sistema permitirá realizar exámenes divididos en cuatro secciones:

- Listening
- Grammar
- Reading
- Speaking

Al finalizar el examen, el estudiante recibirá una evaluación de su desempeño por habilidad, utilizando como referencia los niveles del **Marco Común Europeo de Referencia para las Lenguas (CEFR)**: A1, A2, B1, B2, C1 y C2.

La evaluación de Speaking será realizada mediante inteligencia artificial, analizando tanto las características del audio como el contenido de la respuesta.

> **Importante:** Este proyecto es una herramienta de práctica académica. No es un examen oficial de TOEFL, no está afiliado a ETS y no otorga certificaciones oficiales. Los niveles CEFR mostrados son estimaciones del sistema y no equivalencias oficiales de puntuaciones TOEFL.

---

## 2. Objetivo general

Desarrollar una aplicación web que permita a los estudiantes realizar simulaciones de exámenes de inglés de dos niveles de dificultad, evaluar sus habilidades lingüísticas y consultar resultados, retroalimentación e historial de intentos.

El sistema debe proporcionar una experiencia organizada, intuitiva y cercana a la de un examen real, respetando los tiempos establecidos para cada sección.

---

## 3. Tecnologías

### Backend

- Java
- Spring Boot
- Spring Security
- JWT para autenticación.
- Spring Data JPA / Hibernate.
- API REST.
- Maven.

### Frontend

- React
- JavaScript
- HTML5
- CSS3
- React Router para navegación.
- Axios o Fetch API para las peticiones HTTP.

### Base de datos

- MySQL.

### Infraestructura y despliegue

- Docker.
- Docker Compose.
- Jenkins para integración continua.
- Variables de entorno para configuraciones y credenciales.

### Evaluación mediante inteligencia artificial

Se utilizará un servicio externo para analizar las grabaciones de Speaking.

La solución deberá separar la evaluación acústica de la evaluación del contenido:

- Servicio de reconocimiento y evaluación de voz: pronunciación, fluidez, precisión y características del habla.
- Modelo de lenguaje (LLM): gramática, vocabulario, coherencia, relevancia y calidad de la respuesta.

La integración debe realizarse mediante una capa de servicios para permitir cambiar de proveedor sin modificar la lógica principal del sistema.

No se debe entrenar un modelo de inteligencia artificial propio para esta primera versión.

---

## 4. Tipos de usuarios

El sistema tendrá dos roles:

### 4.1 Estudiante

Es el usuario principal de la aplicación.

Podrá:

- Registrarse e iniciar sesión.
- Consultar los niveles de examen disponibles.
- Seleccionar el nivel que desea presentar.
- Realizar simulaciones de examen.
- Responder preguntas de opción múltiple.
- Escuchar audios.
- Leer textos de comprensión.
- Grabar sus respuestas de Speaking.
- Consultar sus resultados cuando termine la evaluación.
- Revisar sus respuestas correctas e incorrectas.
- Consultar su historial de exámenes.

### 4.2 Administrador

El administrador tendrá funcionalidades básicas de consulta.

Podrá:

- Iniciar sesión.
- Consultar la lista de estudiantes registrados.
- Consultar la información de un estudiante.
- Consultar los exámenes realizados por cada estudiante.
- Revisar los resultados e historial de intentos.

**Fuera del alcance del MVP:** administración de preguntas, edición de contenidos, estadísticas avanzadas y gestión compleja de usuarios.

Las preguntas y los recursos de los exámenes estarán precargados directamente en la base de datos.

---

## 5. Niveles de examen

La aplicación tendrá dos niveles de dificultad.

### 5.1 Level 1 — Intermediate to Advanced

Orientado a estudiantes que desean practicar contenidos de nivel intermedio a avanzado.

- Mayor cantidad de preguntas.
- Vocabulario académico y técnico.
- Textos científicos y académicos.
- Audios más largos y complejos.
- Estructuras gramaticales avanzadas.
- Situaciones de Speaking con mayor complejidad.

Rango de referencia institucional: A1–C1.

**Duración aproximada: 2 horas y 10 minutos**, incluyendo Speaking.

### 5.2 Level 2 — High-beginner to Intermediate

Orientado a estudiantes que desean practicar contenidos de nivel básico alto a intermedio.

- Menor cantidad de preguntas.
- Vocabulario cotidiano.
- Situaciones comunes.
- Textos generales.
- Audios más cortos.
- Estructuras gramaticales fundamentales e intermedias.

Rango de referencia institucional: A2–B1.

**Duración aproximada: 1 hora y 25 minutos**, incluyendo Speaking.

### Consideración importante

Los niveles anteriores representan la dificultad de los exámenes, no el resultado garantizado del estudiante.

Un estudiante puede presentar Level 1 y obtener un resultado B1 en Reading, A2 en Speaking y B2 en Listening, por ejemplo.

Las duraciones y cantidades de preguntas deberán ser configurables para cada nivel, evitando valores fijos dispersos en el código.

---

## 6. Estructura del examen

Todos los exámenes estarán compuestos por cuatro secciones, en el siguiente orden:

1. Listening.
2. Grammar.
3. Reading.
4. Speaking.

El sistema seleccionará preguntas aleatorias de un banco previamente almacenado en MySQL.

### Reglas generales

- Cada intento debe tener una selección de preguntas propia.
- No deben repetirse preguntas dentro del mismo intento.
- Se debe procurar no seleccionar preguntas que el estudiante haya contestado recientemente.
- Las opciones de respuesta deben mostrarse en orden aleatorio cuando corresponda.
- Las preguntas que compartan un mismo audio o texto deben conservar su relación.
- El estudiante no podrá modificar sus respuestas una vez finalizado el intento.
- Los intentos serán ilimitados.
- Cada intento debe conservar sus propias respuestas y resultados históricos.

---

## 7. Secciones del examen

### 7.1 Listening

Esta sección evalúa la comprensión auditiva del estudiante.

Se dividirá en tres partes:

**Part A — Short Conversations / Monologues**

- Audios cortos.
- Una persona puede realizar un comentario o presentar información.
- Preguntas relacionadas con la información escuchada.

**Part B — Conversations**

- Conversaciones cortas entre dos personas.
- Preguntas sobre el significado de lo que dicen.
- Identificación de sugerencias, opiniones, desacuerdos e intenciones.

**Part C — Long Conversations**

- Conversaciones más extensas.
- Aproximadamente cuatro preguntas relacionadas con un mismo audio.
- Se evalúa la comprensión de información general y específica.

Características:

- Las preguntas serán de opción múltiple.
- Las respuestas podrán utilizar paráfrasis.
- Los audios estarán almacenados como recursos del banco de preguntas.
- Las preguntas asociadas a un audio deben mantenerse agrupadas.

Para simular las condiciones del examen, no se permitirá pausar, retroceder ni reproducir nuevamente el audio durante el intento. Esta regla debe implementarse de forma consistente.

### 7.2 Grammar

Esta sección evalúa conocimientos gramaticales.

Tendrá dos tipos de ejercicios:

**Sentence Completion**

El estudiante deberá seleccionar la palabra o expresión que complete correctamente una oración.

Ejemplo:

She _____ to the university every day.

- A) go
- B) goes
- C) going
- D) gone

**Error Identification**

El estudiante deberá identificar la parte incorrecta de una oración.

Las preguntas de Level 2 evaluarán estructuras fundamentales e intermedias.

Las preguntas de Level 1 incluirán estructuras más avanzadas.

### 7.3 Reading

Esta sección evalúa la comprensión lectora.

Características:

- Se presentará uno o varios textos dependiendo del nivel.
- El texto permanecerá visible mientras el estudiante responde.
- Cada texto tendrá un conjunto de preguntas relacionadas.
- Las preguntas serán de opción múltiple.

Tipos de preguntas:

- Main Idea.
- Supporting Details.
- Inference.
- Vocabulary in Context.
- Author's Purpose.
- Reference Questions.

Level 2 utilizará textos generales y situaciones cotidianas.

Level 1 utilizará textos académicos, científicos y vocabulario más especializado.

### 7.4 Speaking

Esta sección evalúa la producción oral del estudiante mediante grabaciones de audio.

La aplicación utilizará el micrófono del dispositivo y la API `MediaRecorder` del navegador.

Las grabaciones se enviarán al backend y se almacenarán asociadas al intento y a la actividad correspondiente.

Se contemplan cuatro actividades:

**Task 1 — Read Aloud**

- Se mostrará un texto en pantalla.
- Se reproducirá un audio de referencia que lea el mismo texto.
- El estudiante deberá leerlo en voz alta dentro del tiempo establecido.
- Se evaluarán pronunciación, fluidez, ritmo y entonación.

**Task 2 — Independent Speaking**

- Se presentará una pregunta o situación.
- El estudiante tendrá un tiempo de preparación.
- Posteriormente deberá expresar su opinión o respuesta.

**Task 3 — Independent Speaking**

- Se presentará un segundo caso diferente.
- El estudiante deberá desarrollar su respuesta y justificar sus ideas.
- Tendrá tiempo de preparación y tiempo de respuesta.

**Task 4 — Integrated Speaking**

- Se presentará una situación en la que dos personas tienen un problema.
- El estudiante deberá proponer una solución.
- Deberá justificar su propuesta y explicar por qué sería adecuada.

#### Tiempos de Speaking

Cada actividad tendrá:

- Tiempo de preparación.
- Tiempo de respuesta.

Como valores iniciales de configuración se pueden utilizar 30 segundos de preparación y 60 segundos de respuesta para las tareas independientes e integradas. Los tiempos deberán poder configurarse según la actividad.

La actividad Read Aloud tendrá una duración relacionada con el audio de referencia.

Estos tiempos son parámetros del simulador y no deben presentarse como tiempos oficiales de ETS.

#### Evaluación automática de Speaking

La evaluación se realizará cuando el estudiante termine el examen completo.

Se deberán analizar los siguientes criterios:

| Criterio | Descripción |
|---|---|
| Pronunciation | Claridad y pronunciación de las palabras. |
| Fluency | Continuidad y naturalidad del habla. |
| Grammar | Uso correcto de estructuras gramaticales. |
| Vocabulary | Variedad y pertinencia del vocabulario. |
| Coherence | Organización y conexión de las ideas. |
| Task Relevance | Pertinencia de la respuesta respecto a la actividad. |

La evaluación acústica debe utilizar el audio original. No es suficiente utilizar únicamente una transcripción para determinar pronunciación, ritmo o fluidez.

La IA deberá generar:

- Puntuación por criterio.
- Nivel CEFR estimado para Speaking.
- Fortalezas.
- Aspectos por mejorar.
- Retroalimentación clara y comprensible.

La evaluación debe ser consistente y utilizar una rúbrica definida. Las puntuaciones y niveles deben considerarse estimaciones, no certificaciones oficiales.

---

## 8. Resultados y niveles CEFR

El sistema mostrará los resultados por habilidad, sin calcular un promedio general de CEFR.

Las habilidades y sus resultados serán:

- Listening.
- Reading.
- Speaking.
- Grammar.

Los niveles posibles serán:

- A1.
- A2.
- B1.
- B2.
- C1.
- C2.
- Below A2, cuando el desempeño esté por debajo del umbral establecido para A2.

**Nota:** Grammar se mostrará como un indicador complementario de conocimientos gramaticales, no como una de las cuatro habilidades comunicativas oficiales del CEFR.

### Ejemplo de resultados

| Habilidad | Resultado |
|---|---|
| Listening | B1 |
| Reading | B2 |
| Speaking | A2 |
| Grammar | B1 |

El sistema deberá mostrar también el puntaje obtenido y una explicación del desempeño.

### Conversión de puntuaciones

Se deberán establecer rangos de puntuación para estimar los niveles CEFR.

Estos rangos serán provisionales y deberán documentarse como criterios internos del simulador.

No se deben presentar como equivalencias oficiales del CEFR o de TOEFL.

La asignación de niveles debe realizarse mediante una configuración centralizada, para poder ajustar los umbrales sin modificar múltiples clases.

### Retroalimentación

Al terminar el examen, el estudiante podrá:

- Consultar su resultado por sección.
- Revisar las respuestas incorrectas.
- Ver cuál era la respuesta correcta.
- Leer una explicación de por qué era correcta.
- Identificar el tema o habilidad relacionada.
- Consultar fortalezas y recomendaciones para Speaking.

---

## 9. Flujo de un examen

El flujo principal será el siguiente:

1. El estudiante inicia sesión.
2. Accede a su dashboard.
3. Selecciona Level 1 o Level 2.
4. El sistema genera un nuevo intento.
5. Se seleccionan las preguntas aleatorias.
6. El estudiante realiza Listening.
7. El estudiante realiza Grammar.
8. El estudiante realiza Reading.
9. El estudiante realiza Speaking.
10. El sistema guarda las respuestas y grabaciones.
11. El backend califica automáticamente Listening, Grammar y Reading.
12. El backend inicia la evaluación de todas las grabaciones de Speaking.
13. El intento cambia al estado `EVALUATING`.
14. Cuando todas las evaluaciones terminan correctamente, se calculan y guardan los resultados finales.
15. El intento cambia al estado `COMPLETED`.
16. El estudiante puede consultar sus resultados completos.

### Estados del intento

| Estado | Significado |
|---|---|
| IN_PROGRESS | El estudiante está realizando el examen. |
| EVALUATING | El examen terminó y la IA está procesando Speaking. |
| COMPLETED | Todas las secciones fueron evaluadas. Los resultados están disponibles. |
| EVALUATION_ERROR | Ocurrió un error durante la evaluación automática. |

### Reglas del procesamiento

- Los resultados completos no deben mostrarse mientras Speaking siga en evaluación.
- El sistema debe esperar a que todas las grabaciones hayan sido evaluadas.
- Si una grabación falla, se deberá permitir reintentar su evaluación sin volver a realizar todo el examen.
- No se debe perder la información de las grabaciones ni las respuestas.
- El estudiante debe poder salir de la pantalla de espera y consultar el resultado posteriormente.
- El frontend debe consultar el estado del intento para saber cuándo los resultados están disponibles.

---

## 10. Control de tiempo

Cada sección tendrá un límite de tiempo definido según el nivel seleccionado.

Los tiempos deben ser configurables.

Reglas:

- El backend será la fuente de verdad del tiempo.
- El frontend mostrará un contador visual.
- El estudiante no podrá reiniciar el tiempo recargando la página.
- Si el tiempo termina, el sistema deberá finalizar automáticamente la sección.
- Las respuestas guardadas hasta ese momento deberán conservarse.
- El backend debe validar que no se acepten respuestas fuera del tiempo permitido.
- Se debe contemplar la recuperación de un intento activo después de una recarga o desconexión, cuando sea posible.

No depender exclusivamente de un contador de JavaScript para controlar la duración real del examen.

---

## 11. Arquitectura propuesta

Se utilizará una arquitectura cliente-servidor.

**Frontend: React**

Responsable de:

- Interfaz de usuario.
- Navegación.
- Formularios.
- Visualización de preguntas.
- Reproducción de audios.
- Grabación de Speaking.
- Temporizadores visuales.
- Consulta de resultados.

**Backend: Spring Boot**

Responsable de:

- Autenticación y autorización.
- Administración de usuarios.
- Generación de intentos.
- Selección aleatoria de preguntas.
- Validación de respuestas.
- Control de tiempos.
- Calificación automática.
- Almacenamiento de grabaciones.
- Integración con servicios de IA.
- Generación de resultados CEFR.

**Base de datos: MySQL**

Almacenará:

- Usuarios.
- Roles.
- Preguntas.
- Opciones de respuesta.
- Textos de Reading.
- Referencias a audios.
- Actividades de Speaking.
- Intentos.
- Respuestas.
- Resultados.
- Referencias a grabaciones.

**Almacenamiento de audio**

Los archivos de audio no deberán almacenarse directamente como datos binarios en MySQL.

Se utilizará almacenamiento de archivos externo al motor de base de datos. Para el MVP puede utilizarse un volumen persistente de Docker, dejando una abstracción para migrar posteriormente a almacenamiento de objetos.

La base de datos almacenará la referencia del archivo y sus metadatos.

---

## 12. Entidades principales

La siguiente estructura es una propuesta inicial. Se puede ajustar durante la implementación, siempre que se mantengan las reglas de negocio.

| Entidad | Responsabilidad |
|---|---|
| User | Información de los usuarios. |
| Role | Roles de estudiante y administrador. |
| ExamLevel | Configuración de cada nivel de examen. |
| Question | Preguntas del banco. |
| QuestionOption | Opciones de respuesta. |
| ReadingPassage | Textos de comprensión lectora. |
| ListeningAudio | Audios de Listening. |
| SpeakingTask | Actividades de Speaking. |
| ExamAttempt | Intentos realizados por los estudiantes. |
| AttemptAnswer | Respuestas registradas en un intento. |
| SpeakingResponse | Grabaciones y estado de evaluación. |
| SkillResult | Resultados individuales por habilidad. |

### Consideraciones de persistencia

- Un usuario puede tener múltiples intentos.
- Cada intento pertenece a un nivel de examen.
- Un intento contiene las preguntas seleccionadas.
- Cada respuesta debe quedar asociada al intento y a la pregunta correspondiente.
- Cada grabación de Speaking debe asociarse a su actividad y al intento.
- Cada habilidad tendrá un resultado independiente.
- Los resultados históricos deben conservarse aunque el banco de preguntas cambie.
- La selección de preguntas de un intento debe persistirse para evitar que cambie al recargar la página.

---

## 13. Organización sugerida del backend

Se recomienda organizar el backend por funcionalidades o módulos.

```text
backend/
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── simulator/
        │           ├── auth/
        │           ├── user/
        │           ├── role/
        │           ├── question/
        │           ├── exam/
        │           ├── attempt/
        │           ├── listening/
        │           ├── grammar/
        │           ├── reading/
        │           ├── speaking/
        │           ├── evaluation/
        │           ├── result/
        │           └── config/
        └── resources/
            ├── application.yml
            └── db/
                └── migration/
```

Cada módulo deberá mantener una separación razonable de responsabilidades entre:

- Controller.
- Service.
- Repository.
- Entity.
- DTO.
- Mapper, cuando sea necesario.

Se debe evitar colocar toda la lógica de negocio en los controladores.

---

## 14. Organización sugerida del frontend

```text
frontend/
└── src/
    ├── assets/
    ├── components/
    ├── layouts/
    ├── pages/
    │   ├── auth/
    │   ├── dashboard/
    │   ├── exam/
    │   ├── results/
    │   └── admin/
    ├── features/
    │   ├── listening/
    │   ├── grammar/
    │   ├── reading/
    │   └── speaking/
    ├── services/
    ├── hooks/
    ├── routes/
    └── styles/
```

Se recomienda separar la lógica de consumo de API de los componentes visuales.

La interfaz debe ser responsive, clara y sencilla de utilizar.

---

## 15. Seguridad

Se deberán implementar las siguientes medidas:

- Autenticación mediante Spring Security y JWT.
- Contraseñas almacenadas mediante hashing seguro.
- Rutas protegidas según el rol del usuario.
- Validación de datos tanto en frontend como en backend.
- Validación de propiedad de los intentos: un estudiante solo puede consultar sus propios intentos.
- Los administradores podrán consultar los resultados de los estudiantes.
- Las claves de servicios externos nunca deberán exponerse en React.
- Los archivos de audio deberán tener acceso controlado.
- No almacenar credenciales directamente en el repositorio.
- Utilizar variables de entorno para secretos y configuraciones.

---

## 16. API REST propuesta

Los endpoints son una guía inicial y pueden ajustarse durante el desarrollo.

### Autenticación

```http
POST /api/auth/register
POST /api/auth/login
GET  /api/auth/me
```

### Exámenes

```http
GET  /api/exams/levels
POST /api/exams/attempts
GET  /api/exams/attempts/{attemptId}
```

### Intentos y respuestas

```http
GET  /api/attempts/{attemptId}/current-section
POST /api/attempts/{attemptId}/answers
POST /api/attempts/{attemptId}/finish-section
POST /api/attempts/{attemptId}/finish
GET  /api/attempts/{attemptId}/status
```

### Speaking

```http
POST /api/attempts/{attemptId}/speaking-responses
GET  /api/attempts/{attemptId}/speaking-responses/status
```

### Resultados

```http
GET /api/attempts/{attemptId}/results
GET /api/users/me/attempts
```

### Administración

```http
GET /api/admin/users
GET /api/admin/users/{userId}
GET /api/admin/users/{userId}/attempts
GET /api/admin/attempts/{attemptId}/results
```

Los endpoints deben utilizar DTOs y validar la identidad y los permisos del usuario en cada operación.

---

## 17. Docker y Jenkins

El proyecto deberá poder ejecutarse mediante Docker Compose.

Se contemplan los siguientes servicios:

- `frontend`: aplicación React.
- `backend`: aplicación Spring Boot.
- `mysql`: base de datos.
- Volumen persistente para MySQL.
- Volumen persistente para grabaciones de Speaking.

Se deberán crear:

- Dockerfile para frontend.
- Dockerfile para backend.
- `docker-compose.yml`.
- Archivo `.env`.
- Jenkinsfile.

### Pipeline de Jenkins

El pipeline deberá contemplar, como mínimo:

1. Obtener el código del repositorio.
2. Preparar el entorno.
3. Ejecutar pruebas del backend.
4. Construir el backend.
5. Ejecutar pruebas y build del frontend.
6. Construir las imágenes Docker.
7. Validar la configuración de Docker Compose.

El despliegue automatizado podrá agregarse si el tiempo lo permite.

---

## 18. Pruebas

Se deberán implementar pruebas para los procesos principales.

### Backend

- Registro e inicio de sesión.
- Autorización por roles.
- Creación de intentos.
- Selección aleatoria de preguntas.
- Validación de respuestas.
- Calificación de Listening, Grammar y Reading.
- Control de tiempo.
- Finalización de intentos.
- Procesamiento de Speaking.
- Generación de resultados.

### Frontend

- Navegación.
- Inicio de sesión.
- Selección de nivel.
- Visualización de preguntas.
- Temporizadores.
- Grabación de audio.
- Consulta de resultados.
- Historial de intentos.

### Integración

- Comunicación entre React y Spring Boot.
- Persistencia en MySQL.
- Almacenamiento de grabaciones.
- Integración con el proveedor de IA.
- Ejecución mediante Docker Compose.

---

## 19. Alcance del MVP

Debido a que el proyecto debe desarrollarse en aproximadamente una semana, es importante mantener un alcance controlado.

### Funcionalidades obligatorias

- [ ] Registro e inicio de sesión.
- [ ] Roles de estudiante y administrador.
- [ ] Selección entre Level 1 y Level 2.
- [ ] Banco de preguntas precargado.
- [ ] Generación aleatoria de exámenes.
- [ ] Sección Listening.
- [ ] Sección Grammar.
- [ ] Sección Reading.
- [ ] Sección Speaking.
- [ ] Temporizadores por sección y actividad.
- [ ] Grabación de respuestas mediante el navegador.
- [ ] Evaluación automática de Speaking mediante IA.
- [ ] Calificación automática de las secciones objetivas.
- [ ] Resultados CEFR estimados por habilidad.
- [ ] Retroalimentación de Speaking.
- [ ] Historial de intentos.
- [ ] Revisión de respuestas incorrectas.
- [ ] Docker y Docker Compose.
- [ ] Pipeline básico de Jenkins.

### Funcionalidades secundarias

- [ ] Panel de administración para consultar estudiantes.
- [ ] Consulta de resultados e historial desde el panel de administración.
- [ ] Mejoras visuales adicionales.
- [ ] Despliegue automatizado.

### Fuera del alcance

- CRUD de preguntas desde la interfaz.
- Administración avanzada del banco de preguntas.
- Ranking de estudiantes.
- Estadísticas avanzadas.
- Certificados oficiales.
- Entrenamiento de modelos de IA propios.
- Evaluación manual de Speaking.
- Recomendaciones personalizadas mediante IA.

---

## 20. Plan de desarrollo de una semana

Se propone la siguiente distribución:

| Día | Actividades |
|---|---|
| Día 1 | Configuración del proyecto, arquitectura, base de datos, entidades y autenticación. Probar desde el inicio la integración con el proveedor de IA. |
| Día 2 | Banco de preguntas, generación aleatoria de intentos, persistencia de respuestas y endpoints principales. |
| Día 3 | Frontend y backend de Listening, Grammar y Reading. Temporizadores y calificación automática. |
| Día 4 | Speaking, grabación de audio, almacenamiento e integración con IA. |
| Día 5 | Resultados CEFR, retroalimentación, historial y panel básico de administración. |
| Día 6 | Docker, Docker Compose, Jenkins y pruebas de integración. |
| Día 7 | Pruebas generales, corrección de errores, integración final y documentación. |

La integración con IA es uno de los mayores riesgos técnicos. Debe probarse durante el primer día, no dejarse para el final.

Si el proveedor de IA presenta dificultades, se deberá implementar una alternativa de evaluación simulada para desarrollo y pruebas, claramente identificada como tal y sin presentarla como una evaluación real.

---

## 21. Instrucciones para el desarrollo con Claude

Claude deberá utilizar este README como documento principal de requisitos del proyecto.

### Reglas de trabajo

1. Antes de implementar una funcionalidad, revisar su relación con los requisitos establecidos.
2. Mantener el proyecto organizado y modular.
3. Evitar implementar funcionalidades que no formen parte del MVP.
4. No agregar tecnologías innecesarias.
5. Mantener separadas las responsabilidades del frontend y backend.
6. Utilizar DTOs para la comunicación mediante API REST.
7. Mantener la lógica de negocio en los servicios del backend.
8. Utilizar variables de entorno para las configuraciones.
9. No exponer claves de servicios de IA en el frontend.
10. Implementar validaciones y manejo de errores.
11. Crear pruebas para las funcionalidades importantes.
12. Mantener la documentación actualizada.
13. No reemplazar implementaciones funcionales sin justificar el cambio.
14. Antes de modificar archivos existentes, revisar su contenido y respetar la arquitectura actual.
15. No inventar resultados de IA ni presentar evaluaciones simuladas como reales.

### Forma de trabajo

Desarrollar el proyecto de forma incremental.

Antes de comenzar cada módulo:

- Explicar brevemente qué se va a implementar.
- Identificar los archivos que se crearán o modificarán.
- Identificar las dependencias necesarias.
- Explicar cómo se relaciona con los demás módulos.

Después de cada módulo:

- Indicar qué se implementó.
- Explicar cómo probarlo.
- Ejecutar las pruebas correspondientes.
- Indicar qué falta para completar la funcionalidad.

No intentar construir todo el proyecto en una sola modificación.

### Prioridades

La prioridad es conseguir un flujo funcional de principio a fin:

**Registro → Inicio de sesión → Selección de nivel → Examen → Grabaciones → Evaluación de IA → Resultados CEFR → Historial.**

La aplicación debe funcionar antes de enfocarse en detalles visuales o funcionalidades secundarias.

---

## 22. Criterios de aceptación generales

El MVP se considerará funcional cuando:

- Un estudiante pueda registrarse e iniciar sesión.
- Pueda seleccionar cualquiera de los dos niveles.
- El sistema genere un examen con preguntas almacenadas en MySQL.
- Pueda completar las cuatro secciones.
- Las secciones objetivas se califiquen automáticamente.
- Speaking permita grabar y almacenar las respuestas.
- La IA evalúe todas las grabaciones.
- El sistema mantenga el intento en estado `EVALUATING` hasta que todas las evaluaciones terminen.
- Los resultados completos solo estén disponibles cuando el intento esté en estado `COMPLETED`.
- Se muestren resultados separados por habilidad.
- El estudiante pueda consultar sus intentos anteriores.
- La aplicación pueda ejecutarse mediante Docker Compose.
- Jenkins pueda ejecutar las etapas básicas de construcción y pruebas.

---

## 23. Referencia de formato de examen

Se toma como referencia general la preparación para TOEFL ITP:

https://www.ets.org/toefl/itp/prepare.html

Esta referencia sirve para orientar la estructura y los tipos de ejercicios. El simulador tendrá sus propios contenidos, tiempos, criterios de evaluación y rangos de puntuación.