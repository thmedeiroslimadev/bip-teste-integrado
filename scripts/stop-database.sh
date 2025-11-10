#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

echo "Encerrando PostgreSQL (Docker Compose)..."

cd "$REPO_ROOT"

if docker compose version &> /dev/null; then
    docker compose down
else
    docker-compose down
fi

echo "PostgreSQL encerrado."

