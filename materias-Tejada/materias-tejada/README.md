# Micro-sistema de Administración de Materias — Examen Unidad II

Sistema web para la administración de materias de la carrera de Ingeniería de Software (FCCDD, UTEQ), protegido por autenticación y con eliminación lógica.

## 1. Datos del estudiante

| Campo | Valor                        |
|---|------------------------------|
| Apellidos y nombres | Tejada Bajaña Luis Alejandro 
| Cédula | 1207432939                   |
| Paralelo | 5to Sofware A                |
| Fecha del examen | 03/07/2026                   

## 2. Pila tecnológica

| Componente | Versión exacta |
|---|---|
| Java | 21 (LTS, Eclipse Temurin) |
| Spring Boot | 3.3.4 |
| Spring Security | 6.x (gestionada por el parent de Spring Boot) |
| Thymeleaf | 3.1.x (motor de vistas del lado del servidor) |
| PostgreSQL | 16 (alpine, en contenedor) |
| Maven | 3.9 (solo dentro del contenedor de build) |
| Docker Compose | v2 |

## 3. Requisitos previos

- Docker Desktop 4.x (o Docker Engine + plugin `docker compose` en Linux).
- Puerto **8080** libre (aplicación) y **5432** libre (PostgreSQL). Si están ocupados, cambiar `APP_PORT` / `DB_PORT` en el `.env`.
- No se requiere Java, Maven ni PostgreSQL instalados localmente: todo corre en contenedores.

## 4. Arranque en un solo comando

```bash
git clone https://github.com/Alxjandr07/EvPrimerCorteAppWeb.git
cd materias-tejada
cp .env.example .env
docker compose up -d --build
```

Esperar 30–60 segundos (compilación Maven + arranque). La migración del esquema (`db/schema.sql`) y el seed del usuario admin (`db/seed.sql`) se aplican **automáticamente** al iniciar el contenedor de PostgreSQL con volumen vacío.

## 5. Credenciales del usuario semilla

> Estas credenciales existen **únicamente para la evaluación**. No representan un secreto real y no deben usarse en ningún entorno productivo.

| Usuario | Contraseña |
|---|---|
| `admin` | `Admin*2026` |

La contraseña está almacenada en la base de datos como **hash BCrypt** (nunca en texto plano) y se verifica con `BCryptPasswordEncoder.matches` (equivalente a `password_verify`).

## 6. URL local del sistema

Una vez levantado: **http://localhost:8080/login**

Cualquier ruta distinta de `/login` sin sesión válida redirige con **HTTP 302** a `/login`.

## 7. Cómo probar el CRUD

Opción A — Navegador (recomendada):

1. Ir a `http://localhost:8080/login` e iniciar sesión con `admin` / `Admin*2026`.
2. **Listado:** `GET /materias` muestra la tabla de materias activas (incluye 3 materias de ejemplo del seed).
3. **Creación:** botón «Nueva materia» (`GET /materias/nueva` → `POST /materias`).
4. **Edición:** botón «Editar» de cualquier fila (`GET /materias/{id}/editar` → `POST /materias/{id}`).
5. **Eliminación lógica:** botón «Eliminar» (`POST /materias/{id}/eliminar`) pone `activa = false`; el registro **no** se borra físicamente (verificable con `docker compose exec db psql -U materias_user -d materias -c "SELECT * FROM materias;"`).
6. **Logout:** botón «Cerrar sesión» (`POST /logout`) invalida la sesión.

Opción B — `docs/requests.http`: guía paso a paso con `curl` (incluye manejo de cookie de sesión y token CSRF).

## 8. Cómo verificar las defensas de seguridad

**Cabeceras HTTP (OWASP):**

```bash
curl -I http://localhost:8080/login
```

Debe mostrar:

```
Strict-Transport-Security: max-age=31536000; includeSubDomains
X-Frame-Options: DENY
X-Content-Type-Options: nosniff
Content-Security-Policy: default-src 'self'
```

**Redirección 302 sin sesión:**

```bash
curl -I http://localhost:8080/materias
# HTTP/1.1 302  +  Location: http://localhost:8080/login
```

**Anti-CSRF:** todo formulario POST generado con Thymeleaf (`th:action`) incluye un campo oculto `_csrf`; un POST sin token válido es rechazado (403). Verificable con:

```bash
curl -i -X POST http://localhost:8080/logout
# HTTP/1.1 403 (sin token CSRF ni sesión)
```

**Anti-SQLi:** no existe SQL concatenado; toda la persistencia usa Spring Data JPA (consultas derivadas / sentencias preparadas). Verificable con:

```bash
grep -rn "createNativeQuery\|Statement(" src/ || echo "Sin SQL concatenado"
```

**Anti-XSS:** Thymeleaf escapa por defecto toda salida dinámica (`th:text`).

**Cookie de sesión:** emitida con `HttpOnly=true` y `SameSite=Strict` (ver `application.yml`); `Secure=true` se activa vía variable `COOKIE_SECURE` cuando se evalúe contra HTTPS.

**Validación en servidor:** entrada inválida en los formularios devuelve **HTTP 422** con mensajes claros junto a cada campo (la validación HTML5 del cliente es solo ayuda al usuario).

## 9. Hash del último commit

Commit evaluado (≤ 10H45): `

---

**Estructura relevante:** `db/` (DDL + seed), `docs/decisiones.md` (decisiones técnicas), `docs/requests.http` (pruebas), `docs/capturas/` (capturas de respaldo), `src/` (código Spring Boot).
