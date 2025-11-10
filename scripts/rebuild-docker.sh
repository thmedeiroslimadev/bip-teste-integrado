#!/bin/bash

SERVICE="all"
NO_BUILD=false
SKIP_LOGS=false

while [[ $# -gt 0 ]]; do
    case $1 in
        --service)
            SERVICE="$2"
            shift 2
            ;;
        --no-build)
            NO_BUILD=true
            shift
            ;;
        --skip-logs)
            SKIP_LOGS=true
            shift
            ;;
        *)
            echo "Uso: $0 [--service backend|wildfly|frontend|all] [--no-build] [--skip-logs]"
            exit 1
            ;;
    esac
done

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

echo "========================================="
echo "   Rebuild Docker Images"
echo "========================================="
echo ""

cd "$REPO_ROOT"

if [ "$NO_BUILD" = false ]; then
    echo "ETAPA 1: Compilando artefatos..."
    echo ""
    
    case $SERVICE in
        backend)
            "$SCRIPT_DIR/build-backend.sh"
            if [ $? -ne 0 ]; then exit 1; fi
            ;;
        wildfly)
            "$SCRIPT_DIR/build-ejb.sh"
            if [ $? -ne 0 ]; then exit 1; fi
            ;;
        frontend)
            "$SCRIPT_DIR/build-frontend.sh"
            if [ $? -ne 0 ]; then exit 1; fi
            ;;
        all)
            "$SCRIPT_DIR/build-all.sh"
            if [ $? -ne 0 ]; then exit 1; fi
            ;;
    esac
    
    echo ""
    echo "Artefatos compilados com sucesso!"
    echo ""
fi

echo "ETAPA 2: Rebuild das imagens Docker..."
echo ""

if [ "$SERVICE" = "all" ]; then
    echo "Rebuilding todas as imagens (sem cache)..."
    docker compose build --no-cache
else
    echo "Rebuilding imagem do $SERVICE (sem cache)..."
    docker compose build --no-cache "$SERVICE"
fi

if [ $? -ne 0 ]; then
    echo "Erro ao fazer rebuild da imagem!"
    exit 1
fi

echo ""
echo "ETAPA 3: Recriando containers..."
echo ""

if [ "$SERVICE" = "all" ]; then
    docker compose up -d --force-recreate
else
    docker compose up -d --force-recreate "$SERVICE"
fi

if [ $? -ne 0 ]; then
    echo "Erro ao recriar containers!"
    exit 1
fi

echo ""
echo "========================================="
echo "Rebuild concluido com sucesso!"
echo "========================================="
echo ""

if [ "$SKIP_LOGS" = false ]; then
    echo "Exibindo logs (Ctrl+C para sair)..."
    echo ""
    sleep 2
    
    if [ "$SERVICE" = "all" ]; then
        docker compose logs -f
    else
        docker compose logs -f "$SERVICE"
    fi
fi

