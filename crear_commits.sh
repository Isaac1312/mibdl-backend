#!/usr/bin/env bash
set -e

# Ejecutar desde la raíz del repositorio Git después de copiar aquí
# el contenido de esta carpeta (sin reemplazar la carpeta .git).

if ! git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  echo "Error: ejecutá este script desde la raíz de tu repositorio Git."
  exit 1
fi

commit_si_hay_cambios() {
  mensaje="$1"
  shift
  git add -- "$@"
  if ! git diff --cached --quiet; then
    git commit -m "$mensaje"
  else
    echo "Sin cambios para: $mensaje"
  fi
}

commit_si_hay_cambios "build: configurar proyecto Spring Boot" \
  pom.xml \
  src/main/resources/application.properties \
  src/main/java/cr/ac/tec/mibdl/MibdlBackendApplication.java

commit_si_hay_cambios "feat: agregar modelos de datos" \
  src/main/java/cr/ac/tec/mibdl/data

commit_si_hay_cambios "feat: implementar repositorios" \
  src/main/java/cr/ac/tec/mibdl/repository

commit_si_hay_cambios "feat: agregar servicios" \
  src/main/java/cr/ac/tec/mibdl/service

commit_si_hay_cambios "feat: implementar controladores REST" \
  src/main/java/cr/ac/tec/mibdl/controller \
  src/main/java/cr/ac/tec/mibdl/config

commit_si_hay_cambios "docs: agregar scripts SQL y documentación" \
  db \
  README.md

echo "Listo. Commits creados:" 
git --no-pager log -6 --oneline
