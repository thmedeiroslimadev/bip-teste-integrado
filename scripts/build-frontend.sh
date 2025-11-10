#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
FRONTEND_DIR="$REPO_ROOT/frontend"

echo "========================================="
echo "   Build do Frontend Angular"
echo "========================================="
echo ""

if [ ! -d "$FRONTEND_DIR" ]; then
    echo "Diretorio frontend nao encontrado!"
    exit 1
fi

cd "$FRONTEND_DIR"

if [ ! -d "node_modules" ]; then
    echo "Instalando dependencias do npm..."
    npm install
    
    if [ $? -ne 0 ]; then
        echo "Erro ao instalar dependencias!"
        exit 1
    fi
fi

echo "Compilando Angular..."
npm run build -- --configuration production

if [ $? -ne 0 ]; then
    echo "Erro ao compilar o frontend!"
    exit 1
fi

DIST_DIR="$FRONTEND_DIR/dist"
if [ -d "$DIST_DIR" ]; then
    echo ""
    echo "Build concluido com sucesso!"
    echo "Artefatos gerados em: $DIST_DIR"
else
    echo "Erro: Diretorio dist nao encontrado!"
    exit 1
fi

