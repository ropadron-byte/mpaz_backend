#!/usr/bin/env bash
# Levanta MySQL en el puerto 3307 y arranca el backend con el perfil local.
# Uso: ./scripts/dev.sh [argumentos extra para spring-boot:run]
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

if [ ! -f .env ]; then
    echo "ERROR: falta el archivo .env. Copia .env.example y completa las claves." >&2
    exit 1
fi

# Spring no lee .env: exportamos sus variables al proceso Java.
set -a
# shellcheck disable=SC1091
source .env
set +a

export SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-local}"
export DB_URL="${DB_URL:-jdbc:mysql://localhost:3307/mpaz}"
export DB_USER="${DB_USER:-root}"

for variable in DB_PASSWORD JWT_SECRET; do
    valor="${!variable:-}"
    if [ -z "$valor" ] || [[ "$valor" == *CAMBIAR* ]]; then
        echo "ERROR: $variable falta o conserva un valor de ejemplo. Edita .env antes de continuar." >&2
        exit 1
    fi
done

if [ "${#JWT_SECRET}" -lt 32 ]; then
    echo "ERROR: JWT_SECRET debe tener al menos 32 caracteres." >&2
    exit 1
fi

# No arranca el backend hasta que MySQL esté healthy.
docker compose up -d --wait db

exec ./mvnw spring-boot:run "$@"
