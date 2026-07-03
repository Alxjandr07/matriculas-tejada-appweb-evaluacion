# Decisiones técnicas

## 1. Spring Data JPA en lugar de SQL nativo

Toda la persistencia pasa por repositorios de Spring Data JPA (consultas
derivadas como `findByActivaTrueOrderByCodigoAsc`). Bajo el capó, Hibernate
genera sentencias preparadas (`PreparedStatement`), por lo que ningún dato del
usuario se concatena jamás al SQL. Esto cumple la defensa anti-SQLi sin
escribir SQL manual en el código Java: el único SQL del proyecto vive en
`db/schema.sql` y `db/seed.sql`, que son estáticos.

## 2. Migración + seed vía `docker-entrypoint-initdb.d` (y `ddl-auto=none`)

En vez de Flyway/Liquibase (sobredimensionados para dos tablas), los scripts
`db/schema.sql` y `db/seed.sql` se montan en `/docker-entrypoint-initdb.d/`
del contenedor oficial de PostgreSQL, que los ejecuta automáticamente al
inicializar un volumen vacío. Así, `docker compose up -d --build` arranca
desde una BD vacía con esquema y usuario admin listos, y Hibernate queda en
`ddl-auto: none` para que la base de datos (con sus `CHECK`) sea la única
fuente de verdad del esquema.

## 3. Eliminación lógica en la capa de servicio

`MateriaService.eliminarLogicamente` marca `activa = false` y todas las
lecturas filtran por `activa = true` (incluida `obtenerActiva`, que trata una
materia inactiva como inexistente → 404). No existe ningún `DELETE` en el
proyecto, ni físico ni por JPA (`deleteById` nunca se invoca).

## 4. HSTS emitido también sobre HTTP local

Por defecto, Spring Security solo escribe `Strict-Transport-Security` en
peticiones seguras (HTTPS), lo que impediría al docente verificar la cabecera
con `curl -I http://localhost:8080/login`. Se agregó un `StaticHeadersWriter`
para emitirla siempre. En un despliegue real, la cabecera solo tiene efecto
bajo HTTPS, de modo que emitirla sobre HTTP local es inocua y hace el
requisito verificable.

## 5. Cookie de sesión con `SameSite=Strict` y `Secure` parametrizado

`SameSite=Strict` refuerza la defensa CSRF (además del token nativo de Spring
Security en cada formulario POST). `Secure` se controla con la variable de
entorno `COOKIE_SECURE` (por defecto `false`): la evaluación es contra
`http://localhost`, y con `Secure=true` el navegador descartaría la cookie y
el login sería imposible; al desplegar tras HTTPS basta exportar
`COOKIE_SECURE=true`.
