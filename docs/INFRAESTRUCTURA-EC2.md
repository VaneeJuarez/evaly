# evaly. — Infraestructura EC2 y guía de operación

> Guía de referencia para desplegar y operar evaly en la instancia EC2 compartida **sin afectar a los demás proyectos**.
>
> - **Inspección:** 2026-12-03 y 2026-12-04, solo con comandos de lectura. No se modificó nada.
> - **Estado:** la instancia inspeccionada solo contiene prácticas, que se eliminarán si el equipo la elige. Todavía no existen el MySQL compartido ni los proyectos de los compañeros.
> - **Sin secretos:** este documento no contiene contraseñas, tokens ni claves. El dominio aparece como `<dominio>`.
>
> Leyenda:
> - ✅ verificado en la instancia
> - 📋 propuesta (todavía no aplicada)
> - ⚠️ el comando modifica algo; léelo antes de ejecutarlo

---

## 1. Arquitectura actual

```
                         Internet
                            │
            Security Group de AWS: 22 · 80 · 443 · 8080 · 3306
                            │
┌───────────────────────────┼──────────────────── EC2 (Ubuntu 26.04, 1.9 GiB RAM, sin swap) ──┐
│                           │                                                                  │
│   ┌───────────── proyecto Compose "environment" (/home/ubuntu/environment) ───────────┐      │
│   │  nginx   (nginx:latest)         publica 80 y 443                                  │      │
│   │     ├─ lee nginx/default.conf     (solo lectura)                                  │      │
│   │     ├─ lee certbot/conf           (certificados, solo lectura)                    │      │
│   │     └─ proxy ─► host.docker.internal:<puerto>  (sale al host y entra por ahí)     │      │
│   │  certbot (certbot/certbot:latest)  "certbot renew" cada 12 h                      │      │
│   └───────────────────────────────────────────────────────────────────────────────────┘      │
│                           │                                                                  │
│                 puertos publicados en el host                                                │
│                           │                                                                  │
│   ┌──────── proyecto Compose "pmng" (práctica, detenido) ────────┐                           │
│   │  frontend :5173   backend :8089   mysql (sin publicar)       │                           │
│   └──────────────────────────────────────────────────────────────┘                           │
│                                                                                              │
│   Jenkins 2.580.2 (servicio systemd, usuario "jenkins" en el grupo "docker")  :8080          │
│     └─ job "pmng": clona GitHub (rama test) ─► docker compose -p pmng ... up -d             │
└──────────────────────────────────────────────────────────────────────────────────────────────┘
```

---

## 2. Inventario

### 2.1 Sistema ✅

| Elemento | Valor |
|---|---|
| Sistema operativo | Ubuntu 26.04 LTS |
| Disco | 30 GB, con 17 GB libres |
| Memoria | 1.9 GiB, con unos 860 MiB disponibles; **sin swap** |
| Docker | 29.8.1, con Compose v5.5.1 |
| Jenkins | 2.580.2 |

### 2.2 Contenedores ✅

| Contenedor | Imagen | Proyecto Compose | Estado | Puertos |
|---|---|---|---|---|
| `nginx` | `nginx:latest` | `environment` | Activo | 80, 443 |
| `certbot` | `certbot/certbot:latest` | `environment` | Activo | — |
| `pmng-pmng-cliente-1` | `frontend:v1.0` | `pmng` | Detenido | (5173) |
| `pmng-back` | `backend:v1.0` | `pmng` | Reiniciándose en ciclo | (8089) |
| `pmng-mysql` | `mysql:8.0` | `pmng` | Detenido | — |
| `pmng-persistance` | `mysql:8.0` | ninguno visible | Detenido | — |

> Las redes y los volúmenes de `pmng` no se inventariaron porque son de la práctica y se eliminarán. Se revisará el inventario completo cuando exista la infraestructura común.

### 2.3 Puertos en escucha ✅

| Puerto | Proceso |
|---|---|
| 22 | sshd |
| 80, 443 | docker-proxy (Nginx) |
| 8080 | java (Jenkins) |
| 53 | systemd-resolved (solo local) |

**Nada escucha en 3306.**

---

## 3. Nginx y Certbot ✅

### 3.1 Dónde vive cada archivo

| En la EC2 | Dentro del contenedor | Para qué |
|---|---|---|
| `/home/ubuntu/environment/docker-compose.yml` | — | Define `nginx` y `certbot` |
| `/home/ubuntu/environment/nginx/default.conf` | `/etc/nginx/conf.d/default.conf` (solo lectura) | **Todas** las rutas de todos los proyectos |
| `/home/ubuntu/environment/certbot/conf/` | `/etc/letsencrypt` | Certificados y llaves privadas. 🔒 **Nunca deben copiarse a un repositorio.** |
| `/home/ubuntu/environment/certbot/www/` | `/var/www/certbot` | Archivos temporales del desafío de Let's Encrypt |

### 3.2 Cómo funciona

- **Puerto 80:** responde el desafío de Let's Encrypt (`/.well-known/acme-challenge/`) y redirige todo lo demás a HTTPS con un 301.
- **Puerto 443:** termina TLS con el certificado de `<dominio>` y reparte las peticiones por prefijo de ruta.
- **Proxy:** Nginx alcanza las aplicaciones a través del host (`host.docker.internal`, configurado con `extra_hosts: host-gateway`). Por eso cada aplicación debe **publicar un puerto en el host**.
- **Renovación:** `certbot renew --webroot` se ejecuta cada 12 h y solo renueva cuando faltan menos de 30 días para el vencimiento.

### 3.3 La barra final en `proxy_pass`

Cambia la ruta que recibe la aplicación:

| Configuración | El navegador pide | La aplicación recibe |
|---|---|---|
| `location /pmng/api/ { proxy_pass http://host.docker.internal:8089/; }` | `/pmng/api/users` | `/users` (se quita el prefijo) |
| `location /pmng/api/ { proxy_pass http://host.docker.internal:8089; }` (sin barra) | `/pmng/api/users` | `/pmng/api/users` (se conserva) |
| `location /api-evaly/ { proxy_pass http://host.docker.internal:8121/api/; }` 📋 | `/api-evaly/auth/login` | `/api/auth/login` (se sustituye el prefijo) |

evaly usa la tercera forma. Así el backend recibe siempre `/api/...`, en cualquier entorno.

### 3.4 Rutas existentes y conflictos

| Ruta | Proyecto | ¿Conflicto con evaly? |
|---|---|---|
| `/pmng/` y `/pmng/api/` | Práctica | No |
| `/front-N/` y `/api-N/` | Compañeros (todavía no existen) | Se revisará cuando existan |

📋 Rutas de evaly: `/front-evaly-test/`, `/api-evaly-test/`, `/front-evaly/` y `/api-evaly/`.

---

## 4. MySQL

### 4.1 Estado actual ✅

**No hay ningún MySQL compartido.** Los dos contenedores MySQL que existen son de la práctica, están detenidos y no publican puertos.

### 4.2 Recomendaciones para el MySQL compartido 📋

Para cuando el equipo lo cree:

| Recomendación | Motivo |
|---|---|
| Un proyecto Compose propio (por ejemplo `shared-db`) o dentro de `environment`, con `container_name` fijo. | Que no dependa del ciclo de vida de ningún proyecto. |
| Imagen con versión fija, por ejemplo `mysql:8.4`. | Evitar actualizaciones sorpresa. |
| Volumen con nombre para `/var/lib/mysql`. | Que los datos sobrevivan a la recreación del contenedor. |
| **Sin publicar el 3306.** | Que no se pueda llegar a la base desde internet. |
| Red Docker externa (por ejemplo `shared-db-net`) a la que se unan los backends; se conectan con `jdbc:mysql://<contenedor-mysql>:3306/...`. | Comunicación privada entre contenedores. |
| Una base y un usuario por proyecto y entorno, con permisos solo sobre su base. | Aislamiento: un proyecto no puede leer ni borrar los datos de otro. |
| Usuario `root` solo para el administrador del MySQL. | Que ninguna aplicación tenga permisos totales. |
| Para administrar desde tu computadora, un túnel SSH en vez de abrir el 3306. | Seguridad. |

### 4.3 Bases de datos de evaly 📋 (no ejecutar todavía)

Cuando exista el MySQL compartido, el administrador ejecutará algo así **dentro del cliente interactivo de MySQL**. Así la contraseña no queda en el historial de la terminal ni aparece en los procesos:

```bash
docker exec -it <contenedor-mysql> mysql -u root -p     # pide la contraseña sin mostrarla
```

```sql
CREATE DATABASE evaly_test CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER 'evaly_test'@'%' IDENTIFIED BY '<contraseña generada, guardada en el gestor del equipo>';
GRANT ALL PRIVILEGES ON evaly_test.* TO 'evaly_test'@'%';
-- Lo mismo con evaly_prod y una contraseña DISTINTA
```

- `ALL PRIVILEGES ON evaly_test.*` se limita a esa base. Flyway necesita crear y modificar tablas, así que hacen falta esos permisos.
- `'%'` es aceptable solo si el 3306 **no** está publicado. En ese caso únicamente los contenedores de la misma red pueden conectarse.

---

## 5. Jenkins ✅

| Elemento | Valor |
|---|---|
| Ejecución | Servicio systemd `jenkins.service`, habilitado al arranque |
| Personalización | `/etc/systemd/system/jenkins.service.d/override.conf`: solo modo sin interfaz y directorio temporal. **No limita la memoria (`-Xmx`).** |
| Acceso a Docker | El usuario `jenkins` está en el grupo `docker`, así que **puede controlar todos los contenedores** de la instancia. |
| Plugins relevantes | `workflow-multibranch`, `github-branch-source`, `git`, `github`, `credentials-binding` (todos instalados) |
| Credenciales | `GITHUB_TOKEN` (token de GitHub) y `pmng-env` (archivo de variables). Las dos tienen alcance **GLOBAL**. |
| Jobs | `pmng`: *Pipeline from SCM*, rama `*/test`, `Jenkinsfile` en la raíz |

### 5.1 Cómo despliega la práctica `pmng`

```
1. docker compose -p pmng ... down                (detiene la aplicación)
2. docker rmi <imágenes del proyecto>
3. docker compose -p pmng ... build --no-cache
4. docker compose -p pmng ... up -d
```

**Lo que evaly reutiliza:**

- Limitar **todos** los comandos con `-p <proyecto>`.
- Pasar las variables con un archivo secreto de Jenkins (`credentials('...')` y `--env-file`), sin `.env` en el repositorio.

**Lo que evaly hace distinto:**

| Práctica `pmng` | evaly | Motivo |
|---|---|---|
| `down` antes de construir | Construir primero y después `up -d` | Si la construcción falla, la versión anterior sigue funcionando. `up -d` solo recrea los contenedores que cambiaron. |
| `build --no-cache` | `build` con caché | Más rápido y con menos uso de memoria. |
| Imágenes `frontend:v1.0` y `backend:v1.0` | `evaly-client:<env>` y `evaly-service:<env>` | Con nombres genéricos, dos proyectos que usen `backend:v1.0` se pisan entre sí, y el `docker rmi` de uno borra la imagen del otro. |
| Sin pruebas | Pruebas según la rama | Requisito del proyecto. |

### 5.2 Organización propuesta para evaly 📋

```
Jenkins
└── carpeta "evaly"                          (credenciales propias, visibles solo aquí)
    ├── credencial evaly-github               (token con acceso solo al repositorio de evaly, o reutilizar GITHUB_TOKEN)
    ├── credencial evaly-test-env             (archivo secreto: variables de TEST)
    ├── credencial evaly-prod-env             (archivo secreto: variables de PROD)
    └── Multibranch Pipeline "evaly"          (descubre develop, test y prod; lee el Jenkinsfile de la raíz)
```

| Rama | Etapas del Jenkinsfile |
|---|---|
| `develop` | Pruebas unitarias del backend y del frontend |
| `test` | Pruebas unitarias y de integración → construir `evaly-*:test` → `up -d` en `evaly-test` → healthcheck |
| `prod` | Construir `evaly-*:prod` → `up -d` en `evaly-prod` → healthcheck |
| `main` | Sin etapas de despliegue |

- **Pruebas y builds dentro de contenedores** (por ejemplo `eclipse-temurin:21-jdk` y `node:24`), con límite de memoria (`--memory`). Así el host no necesita JDK 21 ni Node 24.
- **Etiqueta `project=evaly`** en todas las imágenes, para poder limpiarlas sin tocar las de otros proyectos (§9.5).

---

## 6. Recursos

### 6.1 Que evaly reutiliza

| Recurso | Cómo |
|---|---|
| Nginx global | Se agregan 4 bloques `location` en `default.conf` (§8.2) |
| Certificado de `<dominio>` | Ya cubre las nuevas rutas porque es el mismo dominio |
| Jenkins y sus plugins | Carpeta y Multibranch Pipeline propios |
| MySQL compartido | Cuando exista: bases y usuarios propios |

### 6.2 Que evaly crea 📋

| Recurso | TEST | PROD |
|---|---|---|
| Proyecto Compose | `evaly-test` | `evaly-prod` |
| Contenedores | `evaly-client-test`, `evaly-service-test` | `evaly-client-prod`, `evaly-service-prod` |
| Imágenes | `evaly-client:test`, `evaly-service:test` | `evaly-client:prod`, `evaly-service:prod` |
| Puertos en el host | 8110 (client), 8111 (service) | 8120 (client), 8121 (service) |
| Volumen de grabaciones | `evaly-recordings-test` | `evaly-recordings-prod` |
| Base de datos y usuario | `evaly_test` | `evaly_prod` |
| Credencial de Jenkins | `evaly-test-env` | `evaly-prod-env` |
| Rutas de Nginx | `/front-evaly-test/`, `/api-evaly-test/` | `/front-evaly/`, `/api-evaly/` |

---

## 7. Seguridad

Riesgos y recomendaciones. **No se aplicó ningún cambio.**

| # | Riesgo | Gravedad | Recomendación |
|---|---|---|---|
| S1 | **Jenkins se usa por HTTP en el 8080.** El usuario y la contraseña de Jenkins viajan sin cifrar. | Alta | Restringir el 8080 a las IPs del equipo y entrar por túnel SSH, o publicar Jenkins detrás de Nginx con HTTPS. |
| S2 | **El 8080 está abierto a todo internet.** | Alta | Restringirlo a IPs de confianza. Si se usan webhooks de GitHub, permitir sus rangos (publicados en `api.github.com/meta`) o cambiar a revisión periódica del repositorio. |
| S3 | **El 3306 está abierto en el Security Group sin necesidad.** Hoy no escucha nada, pero un futuro MySQL que publique el puerto quedaría expuesto. | Alta | Cerrar el 3306. Para administrar, usar un túnel SSH. |
| S4 | **El grupo `docker` equivale a root.** Cualquier pipeline puede detener o borrar contenedores de otros proyectos. | Media | Acuerdo del equipo: todos los comandos con `-p <proyecto>`, nunca usar `prune`, y revisar los Jenkinsfile entre todos. |
| S5 | **Credenciales de Jenkins con alcance GLOBAL.** Cualquier job puede leer el `.env` de otro proyecto. | Media | Carpeta por proyecto con credenciales propias (§5.2). |
| S6 | **Los puertos de las aplicaciones escuchan en todas las interfaces.** Solo el Security Group los protege. | Media | No abrir rangos de puertos en el Security Group. A futuro, red Docker compartida con Nginx y sin publicar puertos. |
| S7 | **Nginx no se recarga después de renovar los certificados.** El certificado podría vencer en unos 90 días. | Media | `--deploy-hook` en Certbot o una recarga periódica de Nginx. |
| S8 | **Imágenes `:latest` en Nginx y Certbot.** | Baja | Fijar sus versiones. |
| S9 | **Un solo `default.conf` para todos.** Un error de sintaxis afecta a todos los proyectos. | Media | Validar siempre con `nginx -t` antes de recargar (§8.2). Respaldar el archivo antes de editarlo. |
| S10 | **Las llaves privadas TLS están en `environment/certbot/conf`.** | Alta si se suben a un repositorio | Si `environment` se versiona en git, agregar `certbot/` al `.gitignore`. Nunca copiar `privkey.pem`. |
| S11 | **Memoria: 1.9 GiB y sin swap.** Si se agota, el kernel mata procesos (MySQL, Jenkins) y afecta a todos los proyectos. | Alta | Swap, límites de memoria por contenedor, `-Xmx` en Jenkins, o una instancia más grande. Decisión del equipo. |
| S12 | **SSH (22) abierto a internet.** | Media | Restringirlo a IPs del equipo y usar solo llaves, sin contraseña. |
| S13 | **Secretos de TEST y PROD.** | — | Contraseñas distintas en cada entorno, guardadas solo en credenciales de Jenkins. Nunca en el repositorio, el chat ni los comandos. |

---

## 8. Procedimiento de despliegue aislado 📋

### 8.1 Preparación inicial (una sola vez, cuando exista la infraestructura común)

1. Crear las bases y los usuarios (§4.3).
2. Crear en Jenkins la carpeta `evaly`, sus credenciales y el Multibranch Pipeline (§5.2).
3. Confirmar que los puertos 8110, 8111, 8120 y 8121 están libres:
   ```bash
   sudo ss -tlnp | grep -E ':(8110|8111|8120|8121) '
   ```
   Si no imprime nada, están libres.
4. Agregar las rutas a Nginx (§8.2).

### 8.2 Agregar las rutas a Nginx

⚠️ Este paso modifica la configuración global. Sigue el orden exacto.

```bash
# 1. Respaldo con fecha
cp /home/ubuntu/environment/nginx/default.conf /home/ubuntu/environment/nginx/default.conf.bak-$(date +%F)

# 2. Editar: agregar los bloques location DENTRO del server que escucha en 443
nano /home/ubuntu/environment/nginx/default.conf

# 3. Validar la sintaxis. Debe responder "syntax is ok" y "test is successful".
docker exec nginx nginx -t

# 4. Solo si el paso 3 fue exitoso: recargar sin cortar las conexiones activas
docker exec nginx nginx -s reload
```

Si el paso 3 falla, **no recargues**. Corrige el archivo o restaura el respaldo con `cp …bak-<fecha> default.conf`. Mientras no recargues, Nginx sigue funcionando con la configuración anterior.

Bloques que hay que agregar (TEST; en PROD se cambian las rutas y los puertos):

```nginx
location /front-evaly-test/ {
    proxy_pass http://host.docker.internal:8110/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
}

location /api-evaly-test/ {
    client_max_body_size 15m;                               # grabaciones de Speaking
    proxy_pass http://host.docker.internal:8111/api/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
}
```

### 8.3 Despliegue normal (lo hace Jenkins)

1. Haces push a la rama `test` (o `prod`) en GitHub.
2. Jenkins ejecuta las pruebas y construye las imágenes. Los contenedores anteriores siguen funcionando mientras tanto.
3. `docker compose -p evaly-test -f compose.test.yml --env-file <secreto> up -d` recrea solo lo que cambió.
4. Jenkins espera al healthcheck del backend. Si falla, el job se marca en rojo y hay que revisar los logs (§9.2).

### 8.4 Despliegue manual de emergencia (si Jenkins no está disponible)

Ejecuta los comandos desde la carpeta del workspace de evaly, con el archivo de variables en una ruta privada fuera del repositorio y con permisos `600`.

```bash
docker compose -p evaly-test -f compose.test.yml --env-file /ruta/privada/evaly-test.env build
docker compose -p evaly-test -f compose.test.yml --env-file /ruta/privada/evaly-test.env up -d
```

---

## 9. Comandos de operación exclusivos de evaly

Todos los comandos llevan `-p evaly-<env>` o el nombre de un contenedor de evaly. **Ninguno toca otros proyectos.** Los ejemplos usan TEST; para PROD, cambia `test` por `prod`.

### 9.1 Diagnóstico (solo lectura)

```bash
docker compose -p evaly-test ps
```
Muestra los contenedores de evaly en TEST y su estado. Esperas `running` o `healthy`.

```bash
docker stats --no-stream evaly-client-test evaly-service-test
```
Muestra el uso de memoria y CPU de cada contenedor en ese momento.

```bash
curl -s http://localhost:8111/actuator/health
```
Consulta la salud del backend directamente, sin pasar por Nginx. Esperas `{"status":"UP"}`.

```bash
curl -sI https://<dominio>/front-evaly-test/
```
Comprueba la ruta completa a través de Nginx. Esperas `HTTP/1.1 200`. Si recibes `502`, Nginx no alcanza el contenedor.

```bash
docker volume inspect evaly-recordings-test --format '{{.Mountpoint}}'
```
Muestra en qué carpeta de la EC2 están guardadas las grabaciones.

### 9.2 Logs (solo lectura)

```bash
docker logs --tail 200 evaly-service-test
```
Muestra las últimas 200 líneas del log del backend.

```bash
docker logs -f --since 10m evaly-service-test
```
Sigue el log en vivo, empezando por los últimos 10 minutos. Para salir, presiona `Ctrl+C`; el contenedor no se detiene.

```bash
docker compose -p evaly-test logs --tail 100
```
Muestra los logs de todos los contenedores de evaly en TEST.

```bash
docker logs evaly-service-test 2>&1 | grep -E "ERROR|EVALUATION" | tail -50
```
Filtra los errores y los mensajes de evaluación.

### 9.3 Reinicio ⚠️ (interrumpe evaly unos segundos)

```bash
docker restart evaly-service-test
```
Reinicia solo el backend. Las evaluaciones en curso se retoman solas gracias a la recuperación tras reinicio.

```bash
docker compose -p evaly-test restart
```
Reinicia todos los contenedores de evaly en TEST.

```bash
docker compose -p evaly-test stop
docker compose -p evaly-test start
```
Detiene y vuelve a arrancar TEST, por ejemplo para liberar memoria cuando no se usa. Los datos se conservan.

### 9.4 Retirar los contenedores ⚠️

```bash
docker compose -p evaly-test down
```
Elimina los contenedores y la red de evaly en TEST. **Conserva** las imágenes y el volumen de grabaciones, así que se puede volver a levantar con `up -d`.

> 🚫 **Nunca** uses `docker compose down -v` como procedimiento normal. La opción `-v` **borra las grabaciones de los estudiantes**.

### 9.5 Limpieza de imágenes de evaly ⚠️

```bash
docker image ls --filter label=project=evaly
```
Lista solo las imágenes de evaly. Es de solo lectura.

```bash
docker image ls --filter label=project=evaly --filter dangling=true -q | xargs -r docker image rm
```
Elimina solo las imágenes **huérfanas** de evaly: versiones antiguas que quedaron sin nombre después de un build. No toca imágenes de otros proyectos ni imágenes en uso.

```bash
docker image rm evaly-client:test evaly-service:test
```
Elimina las imágenes de TEST. Solo funciona si sus contenedores ya fueron retirados.

### 9.6 Respaldo de grabaciones

Este comando crea un archivo y no modifica el volumen:

```bash
docker run --rm -v evaly-recordings-prod:/data:ro -v "$PWD":/backup alpine \
  tar czf /backup/evaly-recordings-prod-$(date +%F).tgz -C /data .
```
Empaqueta el volumen de grabaciones de PROD en un archivo `.tgz` dentro de la carpeta actual. El volumen se monta en modo solo lectura.

### 9.7 Base de datos (cuando exista el MySQL compartido)

```bash
docker exec -it <contenedor-mysql> mysql -u evaly_test -p evaly_test
```
Abre una consola con el usuario de evaly. La contraseña se pide sin mostrarse y ese usuario solo ve su propia base.

```sql
SELECT status, COUNT(*) FROM exam_attempts GROUP BY status;
SELECT eval_status, COUNT(*) FROM speaking_responses GROUP BY eval_status;
```
Consultas de diagnóstico: cuántos intentos y cuántas grabaciones hay en cada estado.

---

## 10. Comandos prohibidos en la instancia compartida

| Comando | Por qué no |
|---|---|
| `docker system prune`, `docker container prune`, `docker image prune`, `docker volume prune`, `docker network prune`, `docker builder prune` | Actúan sobre **todos** los proyectos. |
| `docker compose down -v` | Borra volúmenes de datos. |
| `docker stop $(docker ps -q)` o cualquier comando sobre "todos los contenedores" | Detiene a los demás proyectos. |
| `docker rm -f <contenedor que no es de evaly>` | Rompe otro proyecto. |
| `docker compose ...` sin `-p evaly-<env>` | Podría tomar el nombre de proyecto equivocado. |
| `docker restart nginx` o editar `default.conf` sin `nginx -t` | Puede tumbar todas las rutas. |
| `docker rm` o recrear el contenedor MySQL compartido | Afecta las bases de todos. |
| `mysql -u ... -p<contraseña>` | Deja la contraseña en el historial y en la lista de procesos. |
| `systemctl restart jenkins` sin avisar | Interrumpe los pipelines de todos. |

---

## 11. Pendientes

- Que el equipo decida qué instancia se usará y su tamaño de memoria (S11).
- Infraestructura común: MySQL compartido (§4.2) y, opcionalmente, una red compartida con Nginx.
- Medidas de seguridad S1 a S12, a decidir entre todos.
- Lista común de puertos por proyecto.
- Repetir esta inspección en la instancia definitiva antes del primer despliegue.
