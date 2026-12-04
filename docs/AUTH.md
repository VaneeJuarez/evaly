# evaly. — Autenticación

Explica cómo funciona el inicio de sesión de evaly y cómo probarlo.

> Resumen: el JWT lo genera y lo valida Spring Security. Viaja **solo** en una cookie `HttpOnly`, que el navegador envía sola en cada petición. El JavaScript de la página nunca ve el token, y ninguna respuesta lo incluye en el cuerpo. Las operaciones que modifican información exigen además un token CSRF y un origen permitido.

---

## 1. Piezas

| Pieza | Archivo | Qué hace |
|---|---|---|
| Emisión del JWT | `auth/security/JwtService.java` | `JwtEncoder` (Nimbus, HS256). Claims: `iss=evaly`, `sub=<id del usuario>`, `role`, `iat`, `exp`. |
| Validación del JWT | `config/JwtConfig.java` | `NimbusJwtDecoder` con la misma clave. Valida la firma, la expiración y el emisor. |
| Lectura desde la cookie | `auth/security/CookieBearerTokenResolver.java` | Toma el JWT de la cookie `EVALY_AUTH` e ignora el encabezado `Authorization`. |
| Cookie de sesión | `auth/security/AuthCookieService.java` | La crea al iniciar sesión y la expira al cerrarla. |
| CSRF | `config/SecurityConfig.java` | `CookieCsrfTokenRepository`: cookie `EVALY_XSRF` (HttpOnly) más el encabezado `X-XSRF-TOKEN`. |
| Validación de origen | `auth/security/OriginValidationFilter.java` | Rechaza las peticiones `POST`, `PUT`, `PATCH` y `DELETE` desde orígenes no permitidos. |
| Endpoints | `auth/controller/AuthController.java` | `csrf`, `register`, `login`, `logout` y `me`. |
| Administrador inicial | `auth/service/AdminInitializer.java` | Lo crea al arrancar si no existe ninguno, con las variables de entorno. |
| Cliente | `client/src/services/apiClient.js` | Axios con `withCredentials` y el manejo del token CSRF. |
| Sesión en React | `client/src/context/AuthContext.jsx` | Al cargar la app pregunta a `/auth/me` si hay sesión. |

---

## 2. Cookies

| Atributo | `EVALY_AUTH` (sesión) | `EVALY_XSRF` (CSRF) |
|---|---|---|
| Contenido | JWT firmado | Token CSRF aleatorio |
| `HttpOnly` | Sí | Sí |
| `Secure` | Sí en TEST y PROD; no en desarrollo (`http://localhost`) | Igual |
| `SameSite` | `Lax` | `Lax` |
| `Domain` | **No se envía**: la cookie queda limitada al host exacto | Igual |
| `Path` | `/api/` en desarrollo, `/api-evaly-test/` en TEST y `/api-evaly/` en PROD | Igual |
| `Max-Age` | Duración del JWT (`EVALY_JWT_TTL`, 8 h por defecto) | De sesión del navegador |

**Por qué el `Path` aísla TEST de PROD.** Los dos entornos comparten dominio. El navegador solo envía una cookie a las rutas que empiezan con su `Path`, así que una sesión de TEST nunca viaja a la API de PROD y viceversa. Por la misma razón, los otros proyectos de la EC2 (`/pmng/`, etc.) no reciben las cookies de evaly.

**Por qué el `Path` es la ruta pública.** El navegador solo conoce la ruta pública (`/api-evaly/...`). Nginx la convierte en `/api/...` antes de pasarla al backend, pero la cookie se decide en el navegador.

---

## 3. Flujos

### 3.1 Registro e inicio de sesión

```
Navegador                                   Backend
   │  GET /auth/csrf ─────────────────────────►│  crea el token CSRF
   │◄── 200 {headerName, token}                │
   │    Set-Cookie: EVALY_XSRF=...; HttpOnly   │
   │                                           │
   │  POST /auth/login                         │
   │    Origin: https://<dominio>         ────►│  1. ¿origen permitido?    (si no: 403 ORIGIN_NOT_ALLOWED)
   │    X-XSRF-TOKEN: <token>                  │  2. ¿token = cookie?      (si no: 403 CSRF_INVALID)
   │    Cookie: EVALY_XSRF=...                 │  3. ¿contraseña correcta? (si no: 401 INVALID_CREDENTIALS)
   │◄── 200 {id, fullName, email, role}        │  4. emite el JWT
   │    Set-Cookie: EVALY_AUTH=<jwt>; HttpOnly; SameSite=Lax; Path=...; Max-Age=28800
   │    Set-Cookie: EVALY_XSRF=; Max-Age=0     │  5. descarta el token CSRF anterior
```

El registro sigue el mismo flujo, responde `201` y siempre crea un **estudiante**. Al registrarse, el usuario queda con sesión iniciada.

### 3.2 Peticiones autenticadas

El navegador agrega la cookie `EVALY_AUTH` por sí solo. Spring la lee con `CookieBearerTokenResolver`, valida el JWT y convierte el claim `role` en `ROLE_STUDENT` o `ROLE_ADMIN`. Las rutas `/api/admin/**` exigen `ROLE_ADMIN`.

Si la cookie falta, venció o está alterada, la respuesta es `401 UNAUTHENTICATED`.

### 3.3 Recarga de la página

React no guarda nada en el navegador. Al cargar, `AuthContext` llama a `GET /auth/me`:
- si la cookie sigue siendo válida, recupera al usuario;
- si responde `401`, muestra el login.

### 3.4 Cierre de sesión

`POST /auth/logout`, con el token CSRF, responde `204` con dos cookies expiradas:

```
Set-Cookie: EVALY_AUTH=; Path=...; Max-Age=0; ...
Set-Cookie: EVALY_XSRF=; Path=...; Max-Age=0; ...
```

El navegador las borra. El endpoint funciona aunque el JWT ya haya vencido.

> **Limitación conocida (MVP, sin refresh tokens ni lista de revocación):** si alguien copiara el JWT antes del logout, seguiría siendo válido hasta su expiración. Como la cookie es `HttpOnly`, un script no puede leerla. Para reducir esa ventana, se puede acortar `EVALY_JWT_TTL`.

---

## 4. Protección CSRF y validación de origen

Son tres capas, y cada una cubre lo que la otra podría dejar pasar:

1. **`SameSite=Lax`:** el navegador no envía la cookie de sesión en peticiones `POST` iniciadas desde otro sitio.
2. **Token CSRF sincronizado:** cada `POST`, `PUT`, `PATCH` o `DELETE` debe traer el encabezado `X-XSRF-TOKEN` con el mismo valor que la cookie `EVALY_XSRF`. Una página externa no puede leer ese valor.
   - Al ser `HttpOnly`, la cookie no se lee desde JavaScript; el frontend obtiene el token con `GET /auth/csrf` y lo guarda **solo en memoria**.
   - Al iniciar o cerrar sesión, el backend expira la cookie CSRF y el frontend pide un token nuevo. Si una petición recibe `CSRF_INVALID`, Axios renueva el token y reintenta una vez.
3. **Validación de origen:** en esos métodos, el encabezado `Origin` (o, si falta, `Referer`) debe estar en `EVALY_ALLOWED_ORIGINS`.
   - Si no viene ninguno de los dos, se deja pasar, porque los navegadores actuales siempre envían `Origin` en estas peticiones y los clientes que no son navegador, como curl, no lo envían. El token CSRF sigue siendo obligatorio en ese caso.

**Riesgo residual documentado:** otro proyecto alojado en el mismo dominio comparte origen con evaly. Si tuviera una falla XSS, su JavaScript podría pedir un token CSRF y hacer peticiones a la API de evaly. **No podría leer el JWT**, que es `HttpOnly`. La solución definitiva sería alojar evaly en su propio subdominio.

---

## 5. Configuración por entorno

| Variable | Desarrollo | TEST | PROD |
|---|---|---|---|
| Perfil de Spring | `dev` | `test` | `prod` |
| `EVALY_COOKIE_PATH` | `/api/` (en `application-dev.yml`) | `/api-evaly-test/` (en `application-test.yml`) | `/api-evaly/` (en `application-prod.yml`) |
| `EVALY_COOKIE_SECURE` | `false` | `true` | `true` |
| `EVALY_ALLOWED_ORIGINS` | `http://localhost:5173` | `https://<dominio>` | `https://<dominio>` |
| `EVALY_JWT_SECRET` | En `.env` local | Credencial de Jenkins | Credencial de Jenkins, **distinta** de la de TEST |
| `EVALY_JWT_TTL` | `8h` | `8h` | `8h` |
| `VITE_API_BASE` (frontend) | `/api` | `/api-evaly-test` | `/api-evaly` |

- Si falta `EVALY_JWT_SECRET`, o tiene menos de 32 bytes, el backend no arranca.
- En desarrollo, Vite reenvía `/api` al backend (`localhost:8080`). Así el navegador ve un solo origen, igual que en la EC2 detrás de Nginx.

---

## 6. Cómo probarlo

### 6.1 Pruebas automáticas

```bash
cd service
./mvnw test      # 9 pruebas unitarias (resolución de cookie y validación de origen). Sin Docker.
./mvnw verify    # además, 10 pruebas de integración con MySQL real (Testcontainers). Requiere Docker.
```

Las pruebas de integración (`AuthFlowIT`) comprueban:

- que un `POST` sin token CSRF se rechaza y que un origen ajeno también;
- los atributos de la cookie y que el token **no** aparece en el cuerpo;
- el correo duplicado y los errores de validación por campo;
- el flujo login → `/me` → logout, incluida la cookie expirada;
- que una cookie vencida no impide iniciar sesión;
- que las rutas de administración exigen ese rol;
- la creación del administrador desde las variables de entorno.

```bash
cd client
npm test         # cliente Axios (cookies, token CSRF, reintento) y validación del registro
```

### 6.2 Prueba manual con curl (backend local)

```bash
docker compose -p evaly-dev up -d mysql
cd service && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

En otra terminal:

```bash
B=http://localhost:8080/api/auth; O="Origin: http://localhost:5173"
T=$(curl -s -c jar.txt -b jar.txt $B/csrf | sed -E 's/.*"token":"([^"]+)".*/\1/')
curl -i -c jar.txt -b jar.txt -H "$O" -H "X-XSRF-TOKEN: $T" -H "Content-Type: application/json" \
     -d '{"fullName":"Ana","email":"ana@evaly.local","password":"password-123"}' $B/register
curl -s -b jar.txt $B/me
```

Qué esperar:

- El registro responde `201` con un `Set-Cookie: EVALY_AUTH=...; HttpOnly; SameSite=Lax` y un cuerpo **sin** token.
- `/me` devuelve tus datos.
- Si repites el registro sin el encabezado `X-XSRF-TOKEN`, recibes `403 CSRF_INVALID`.
- Si cambias `Origin` por otro dominio, recibes `403 ORIGIN_NOT_ALLOWED`.

### 6.3 Prueba en el navegador

1. Arranca el backend (paso anterior) y luego `cd client && npm run dev`. Abre `http://localhost:5173`.
2. Regístrate y abre DevTools → **Application** → **Cookies**. Deberías ver `EVALY_AUTH` con **HttpOnly ✓** y **SameSite Lax**. En **Local Storage** y **Session Storage** no debe haber nada de evaly.
3. En **Console**, `document.cookie` **no** debe mostrar `EVALY_AUTH`.
4. Recarga la página: la sesión se mantiene.
5. Cierra la sesión: la cookie desaparece y las rutas protegidas te devuelven al login.
