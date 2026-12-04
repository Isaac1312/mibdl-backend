# División sugerida de commits

Este paquete contiene únicamente el backend de MIBDL. No incluye el frontend.

## Antes de empezar
1. Cloná tu repositorio `mibdl-backend`.
2. Copiá el contenido de esta carpeta dentro de la raíz del repositorio clonado.
3. Conservá la carpeta `.git` que ya existe en el repositorio.
4. Revisá `git status` y asegurate de no tener cambios tuyos que no querás incluir.
5. Ejecutá `./crear_commits.sh` desde la raíz del repositorio (en Git Bash, Linux o macOS).

En Windows también podés ejecutar el script desde Git Bash.

## Orden de commits
1. `build: configurar proyecto Spring Boot` — `pom.xml`, propiedades y clase principal.
2. `feat: agregar modelos de datos` — clases del paquete `data`.
3. `feat: implementar repositorios` — interfaces y persistencia JDBC.
4. `feat: agregar servicios` — lógica de negocio.
5. `feat: implementar controladores REST` — controladores y configuración.
6. `docs: agregar scripts SQL y documentación` — scripts de base de datos y README.

El script crea cada commit solo si encuentra cambios preparados para ese grupo. Revisá los cambios antes de ejecutarlo; no hace push a GitHub.
