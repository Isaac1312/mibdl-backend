# MiBDL – Backend

API REST de MiBDL (Mi Base de Datos de Libros y Cómics), proyecto del curso Bases de Datos I. Usa Spring Boot, JdbcTemplate y PostgreSQL con el patrón Repositorio.

## Integrantes

- Isaac Arce Fernández
- Josué David González Alvarado
- María Celeste Sánchez Marín

## Tecnologías

- Java 21
- Spring Boot 3.2.5 con JdbcTemplate
- PostgreSQL 16
- Maven Wrapper (incluido, no hay que instalar Maven)

## Cómo ejecutar

1. Crear la base de datos en Docker:

```sh
docker run --name postgres-mibdl -e POSTGRES_PASSWORD=postgres -p 5433:5432 -d postgres:16
```

2. Crear las tablas y cargar los datos de prueba (desde la carpeta del proyecto):

```sh
docker cp db/creacion_bd.sql postgres-mibdl:/creacion_bd.sql
docker cp db/datos.sql postgres-mibdl:/datos.sql
docker exec postgres-mibdl psql -U postgres -f /creacion_bd.sql
docker exec postgres-mibdl psql -U postgres -f /datos.sql
```

3. Iniciar el backend:

```sh
# Windows
.\mvnw.cmd spring-boot:run

# Linux / Mac
./mvnw spring-boot:run
```

4. Probar en el navegador: `http://localhost:8080/api/v1/libros`

Por defecto se conecta a `localhost:5433`, usuario `postgres` y contraseña `postgres`. Para usar otra base se definen las variables `DB_URL`, `DB_USER` y `DB_PASSWORD`.

## URL base

- `http://localhost:8080`
- Todos los endpoints usan el prefijo `/api/v1`.
- Las solicitudes y respuestas usan JSON (`Content-Type: application/json`).
- Los errores responden con `{"message": "..."}` y su código: `400` datos inválidos, `401` login incorrecto, `404` no existe, `409` registro repetido.

## Endpoints

### Usuarios

- `POST /api/v1/usuarios` – Registra un usuario. `201` con el usuario; `409` si el usuario o el correo ya existen.
- `POST /api/v1/usuarios/login` – Inicia sesión con `nombreUsuario` y `contrasena`. `200` con el usuario; `401` si no coinciden.
- `GET /api/v1/usuarios/{id}` – Obtiene un usuario. `200`; `404` si no existe.
- `GET /api/v1/usuarios/byusername/{username}` – Busca un usuario por su nombre de usuario. `200`; `404` si no existe.
- `GET /api/v1/usuarios/test` – Prueba de conexión. `200` con el texto `ok`.

El usuario nunca se devuelve con la contraseña.

### Catálogo

- `GET /api/v1/tipos` – Tipos de libro (novela, cómic, manga, ensayo).
- `GET /api/v1/generos` – Géneros.
- `GET /api/v1/formatos` – Formatos (físico, electrónico, audiolibro).
- `POST /api/v1/formatos` – Crea un formato. `201`.
- `GET /api/v1/sagas` – Sagas con sus géneros.
- `POST /api/v1/sagas` – Crea una saga con `nombre`, `descripcion` y `generoIds`. `201`.

### Libros

- `GET /api/v1/libros` – Libros del catálogo con autores y géneros. Los géneros incluyen los de su saga.
- `GET /api/v1/libros/{id}` – Un libro. `404` si no existe.
- `POST /api/v1/libros` – Crea un libro con sus autores, géneros y primera edición. `201`; `409` si el volumen ya existe en la saga.
- `GET /api/v1/libros/{id}/versiones` – Ediciones de un libro.
- `POST /api/v1/libros/{id}/versiones` – Agrega una edición. `201`.

### Autores

- `GET /api/v1/autores` – Lista de autores.
- `POST /api/v1/autores` – Crea un autor. `201`.
- `PATCH /api/v1/autores/{id}` – Cambia el nombre con el que publica (`nombre`).
- `GET /api/v1/autores/{autorId}/libros` – Libros del autor, con su primera edición y cuántas personas los leen.
- `DELETE /api/v1/autores/{autorId}/libros/{libroId}` – Quita un libro del autor. Responde `{"retirado": false}` si se borró o `{"retirado": true}` si alguien lo está leyendo y solo se sacó del catálogo.

### Lista de lectura futura

- `GET /api/v1/usuarios/{usuarioId}/lista-futura` – Libros pendientes, ordenados por prioridad.
- `POST /api/v1/usuarios/{usuarioId}/lista-futura` – Agrega un libro con `libroId` y `prioridad` (1 a 5 u omitida). `201` con la lista; `409` si ya estaba.
- `DELETE /api/v1/usuarios/{usuarioId}/lista-futura/{libroId}` – Quita un libro. `204`; `404` si no estaba.

### Progreso y sesiones de lectura

- `GET /api/v1/usuarios/{usuarioId}/progresos` – Lecturas del usuario con páginas leídas y porcentaje. Acepta `?estado=leyendo`.
- `POST /api/v1/usuarios/{usuarioId}/progresos` – Empieza a leer una edición con `versionId` y `formatoId`. `201`.
- `PATCH /api/v1/usuarios/{usuarioId}/progresos/{progresoId}` – Cambia `estado` (`leyendo`, `pausado`, `terminado`, `abandonado`) y `calificacion` (1 a 5).
- `DELETE /api/v1/usuarios/{usuarioId}/progresos/{progresoId}` – Elimina un progreso y sus sesiones. `204`.
- `GET /api/v1/usuarios/{usuarioId}/progresos/{progresoId}/sesiones` – Sesiones de una lectura.
- `POST /api/v1/usuarios/{usuarioId}/progresos/{progresoId}/sesiones` – Registra una sesión. `201`.

### Estadísticas

- `GET /api/v1/usuarios/{usuarioId}/estadisticas/mensual` – Páginas, sesiones, libros y minutos por mes (vista `vw_paginas_por_mes`).

## Ejemplos

Iniciar sesión:

```http
POST /api/v1/usuarios/login
Content-Type: application/json

{
  "nombreUsuario": "lunadepapel",
  "contrasena": "Macondo#1967"
}
```

Agregar un libro a la lista por leer:

```http
POST /api/v1/usuarios/1/lista-futura
Content-Type: application/json

{
  "libroId": 3,
  "prioridad": 2
}
```

Registrar una sesión de lectura:

```http
POST /api/v1/usuarios/1/progresos/2/sesiones
Content-Type: application/json

{
  "fecha": "2026-12-04",
  "paginaInicio": 96,
  "paginaFin": 150,
  "capituloAlcanzado": 7,
  "minutos": 40
}
```

Terminar y calificar un libro:

```http
PATCH /api/v1/usuarios/1/progresos/2
Content-Type: application/json

{
  "estado": "terminado",
  "calificacion": 5
}
```

## Notas

- Los scripts están en `db/`: `creacion_bd.sql` crea las 14 tablas y las vistas; `datos.sql` carga los datos de prueba.
- El porcentaje leído y las páginas leídas salen de la vista `vw_progreso_lectura`.
- `num_sesion` es el número de la sesión dentro de su progreso (`sesion_lectura` es entidad débil).
- Al terminar un libro se guarda la fecha de fin automáticamente.
- Un usuario autor es un usuario que tiene una fila en `autor` con `alias` igual a su nombre de usuario.
- Al quitar un libro que nadie lee, `ON DELETE CASCADE` borra sus ediciones, autores, géneros y su lugar en las listas. Si alguien lo lee, se borran sus autores, géneros y listas, pero el libro se queda para esa lectura y deja de salir en el catálogo.
- Los IDs los genera la base de datos.
