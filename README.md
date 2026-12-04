# mibdl-backend

Backend del proyecto **MiBDL – Mi Base de Datos de Libros y Cómics**, del curso Bases de Datos I.

Expone servicios REST para que el frontend consulte y registre la información de lectura de los usuarios. El acceso a la base de datos se hace con el patrón Repositorio y SQL mediante Spring Framework y JdbcTemplate.

## Integrantes

- Isaac Arce Fernández
- Josué David González Alvarado
- María Celeste Sánchez Marín

## Tecnologías

| Tecnología | Versión |
|---|---|
| Java | 21 o superior |
| Spring Boot | 4.2.0 |
| Spring JDBC (JdbcTemplate) | Incluido en Spring Boot |
| PostgreSQL | Por definir |
| Maven | Incluido (Maven Wrapper) |

## Cómo ejecutar

En la carpeta del proyecto:


# Windows
.\mvnw.cmd spring-boot:run





# MiBDL - Backend

Backend para la aplicación **MiBDL** (Mi Base de Datos de Libros y Cómics), desarrollado con Spring Boot, JdbcTemplate y PostgreSQL.

## Requisitos para ejecutar
* Java 21 (o superior)
* Maven
* PostgreSQL (Base de datos llamada `mibdl`)

##Cómo ejecutar el proyecto
1. Crea la base de datos en PostgreSQL.
2. Ejecuta los scripts de la carpeta `db` en orden:
   * `creacion_bd.sql` (crea las tablas y vistas)
   * `datos.sql` (inserta datos de prueba)
3. Configura tus credenciales de PostgreSQL en el archivo `src/main/resources/application.properties`.
4. Ejecuta la clase principal `MibdlBackendApplication.java` desde tu IDE (IntelliJ) o con el comando `mvn spring-boot:run`.
5. El servidor correrá en `http://localhost:8080`.

---

## Documentación de Endpoints (API REST)

A continuación se detallan los endpoints principales disponibles. Puedes probarlos usando Postman o tu navegador.

### Libros (Catálogo)
| Método | Endpoint | Descripción | Cuerpo (Body) |
| :--- | :--- | :--- | :--- |
| **GET** | `/api/v1/libros` | Obtiene la lista de todos los libros (con autores y géneros). | Ninguno |
| **GET** | `/api/v1/libros/{id}` | Obtiene el detalle de un libro por su ID. | Ninguno |
| **POST** | `/api/v1/libros` | Crea un nuevo libro en la base de datos. | JSON (NuevoLibro) |
| **GET** | `/api/v1/libros/{id}/versiones` | Obtiene las versiones/ediciones de un libro. | Ninguno |
| **POST** | `/api/v1/libros/{id}/versiones` | Agrega una nueva versión a un libro. | JSON (NuevaVersion) |

### Usuarios
| Método | Endpoint | Descripción | Cuerpo (Body) |
| :--- | :--- | :--- | :--- |
| **POST** | `/api/usuarios` | Registra un nuevo usuario. | JSON (nombre, correo, etc.) |
| **POST** | `/api/usuarios/login` | Autentica un usuario. | JSON (usuario, contraseña) |
| **GET** | `/api/usuarios/{id}` | Obtiene los datos de un usuario. | Ninguno |

###Progreso y Sesiones (Lectura)
| Método | Endpoint | Descripción | Cuerpo (Body) |
| :--- | :--- | :--- | :--- |
| **POST** | `/api/progreso` | Inicia el progreso de lectura de un libro. | JSON |
| **GET** | `/api/progreso` | Obtiene todo el progreso de un usuario. | Params: `?usuarioID=1` |
| **POST** | `/api/progreso/{id}/sesiones` | Registra una nueva sesión de lectura. | JSON (páginas, minutos) |

*(Nota: Asegúrate de que los endpoints coincidan exactamente con las anotaciones `@RequestMapping` de tus controladores).*

# Linux / Mac
./mvnw spring-boot:run


El backend queda disponible en `http://localhost:8080`.
