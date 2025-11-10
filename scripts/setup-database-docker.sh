#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

echo "========================================="
echo "   Configurando PostgreSQL via Docker"
echo "========================================="
echo ""

if ! command -v docker &> /dev/null; then
    echo "Docker nao encontrado. Instale o Docker primeiro."
    exit 1
fi

if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
    echo "Docker Compose nao encontrado. Instale o Docker Compose primeiro."
    exit 1
fi

cd "$REPO_ROOT"

echo "Iniciando PostgreSQL com Docker Compose..."
if docker compose version &> /dev/null; then
    docker compose up -d
else
    docker-compose up -d
fi

if [ $? -ne 0 ]; then
    echo "Erro ao iniciar PostgreSQL."
    exit 1
fi

echo ""
echo "Aguardando PostgreSQL iniciar..."
for i in {1..30}; do
    if docker exec bip-postgres pg_isready -U postgres -d beneficios &> /dev/null; then
        echo "PostgreSQL esta pronto!"
        echo ""
        echo "Detalhes da conexao:"
        echo "  Host: localhost"
        echo "  Porta: 5432"
        echo "  Database: beneficios"
        echo "  Usuario: postgres"
        echo "  Senha: postgres"
        exit 0
    fi
    sleep 1
done

echo "Timeout aguardando PostgreSQL. Verifique os logs com 'docker logs bip-postgres'"
exit 1

