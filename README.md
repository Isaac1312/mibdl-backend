# MiBDL BackEnd

Servicios REST (Spring Boot, `JdbcTemplate` y PostgreSQL) para MiBDL, Mi Base de Datos de Libros y Cómics.
Organización del código: `controller` (REST), `service` (lógica), `repository` (interfaz + implementación `Jdbc...` con SQL) y `data` (clases de datos).

## Cómo ejecutarlo

1. Instalar PostgreSQL 16 o superior y correr los scripts de `db/` con `psql`:
   `psql -U postgres -f db/creacion_bd.sql` y luego `psql -U postgres -f db/datos.sql`.
2. La conexión se configura en `src/main/resources/application.properties`. La contraseña se lee de la variable de entorno `DB_PASSWORD`; no se escribe en el archivo.
3. Ejecutar `mvn spring-boot:run` desde la carpeta raíz (o abrir `MibdlBackendApplication` desde el IDE). El API queda en `http://localhost:8080`.
4. Probar: `GET /api/salud`.

Todas las rutas empiezan con `/api/v1`. Las fechas van en formato `yyyy-MM-dd`.
El ingreso se hace solo con el nombre de usuario (la contraseña se guarda, pero no se valida todavía).

## Errores

Los errores devuelven JSON con el campo `message`:
`400` datos inválidos o que no cumplen las restricciones, `404` no existe, `409` registro duplicado.

## Endpoints

### Usuarios
| Método | URL | Descripción |
|---|---|---|
| GET | `/usuarios/byusername/{username}` | Usuario por nombre de usuario (ingreso). 404 si no existe. |
| GET | `/usuarios/{id}` | Usuario por id. |
| POST | `/usuarios` | Registrar usuario. Cuerpo: `{"nombreUsuario","nombre","apellidos","correo","contrasena"}`. 201, o 409 si el usuario o el correo ya existen. |

### Catálogo
| Método | URL | Descripción |
|---|---|---|
| GET | `/tipos` | Tipos de libro (novela, comic, manga, ensayo). |
| GET | `/generos` | Géneros. |
| GET | `/formatos` | Formatos (físico, electrónico, audiolibro...). |
| POST | `/formatos` | Crear formato. Cuerpo: `{"nombre"}`. |
| GET | `/autores` | Autores. |
| POST | `/autores` | Crear autor. Cuerpo: `{"nombre","apellidos","alias"}`. |
| GET | `/sagas` | Sagas con sus géneros. |
| POST | `/sagas` | Crear saga. Cuerpo: `{"nombre","descripcion","generoIds":[1,4]}`. |

### Libros y ediciones
| Método | URL | Descripción |
|---|---|---|
| GET | `/libros` | Libros con tipo, saga, autores y géneros (propios más los de su saga). |
| GET | `/libros/{id}` | Un libro. 404 si no existe. |
| POST | `/libros` | Crear libro. Cuerpo: `{"titulo","tipoId","sagaId","volumen","fechaPublicacion","totalCapitulos","autorIds":[],"generoIds":[],"editorial","fechaEdicion","totalPaginas"}`. Solo `titulo` y `tipoId` son obligatorios. Si viene `totalPaginas` se crea también su primera edición. |
| GET | `/libros/{id}/versiones` | Ediciones del libro. |
| POST | `/libros/{id}/versiones` | Crear edición. Cuerpo: `{"editorial","fechaEdicion","totalPaginas"}`. |

### Progreso de lectura (por usuario)
Base: `/usuarios/{usuarioId}`

| Método | URL | Descripción |
|---|---|---|
| GET | `/progresos?estado=` | Lecturas del usuario, con páginas leídas y porcentaje leído. `estado` es opcional: `leyendo`, `pausado`, `abandonado`, `terminado`. |
| POST | `/progresos` | Empezar a leer. Cuerpo: `{"versionId","formatoId","fechaInicio"}`. La fecha por defecto es hoy. |
| PATCH | `/progresos/{progresoId}` | Cambiar estado, calificación (1 a 5) o fecha de fin. Cuerpo: `{"estado","calificacion","fechaFin"}`; los campos que no vienen no cambian. Al pasar a `terminado` sin fecha de fin se usa hoy. |
| DELETE | `/progresos/{progresoId}` | Eliminar la lectura y sus sesiones. 204. |
| GET | `/progresos/{progresoId}/sesiones` | Sesiones de lectura. |
| POST | `/progresos/{progresoId}/sesiones` | Registrar sesión. Cuerpo: `{"fecha","paginaInicio","paginaFin","capituloAlcanzado","minutos"}`. El número de sesión se asigna solo. |
| GET | `/estadisticas/mensual` | Páginas, minutos, sesiones y libros distintos por mes. |

### Lista de lectura futura (por usuario)
| Método | URL | Descripción |
|---|---|---|
| GET | `/usuarios/{usuarioId}/lista-futura` | Libros por leer, ordenados por prioridad. |
| POST | `/usuarios/{usuarioId}/lista-futura` | Agregar libro. Cuerpo: `{"libroId","prioridad"}` (prioridad de 1 a 5). 409 si ya estaba. |
| DELETE | `/usuarios/{usuarioId}/lista-futura/{libroId}` | Quitar libro. 204. |

## Tablas que usa cada funcionalidad

| Tabla | Servicios |
|---|---|
| usuario | usuarios, y todos los servicios por usuario |
| tipo, genero, formato, autor, saga | catálogo |
| saga_genero | crear y listar sagas, géneros de un libro |
| libro, libro_autor, libro_genero | libros |
| version | ediciones, empezar a leer |
| progreso | progresos (vista `vw_progreso_lectura`) |
| sesion_lectura | sesiones, estadísticas (vista `vw_paginas_por_mes`) |
| lista_lectura_futura | lista de lectura futura |
