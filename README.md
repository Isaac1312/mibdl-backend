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

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / Mac
./mvnw spring-boot:run
```

El backend queda disponible en `http://localhost:8080`.
