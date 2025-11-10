#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
WILDFLY_VERSION="31.0.0.Final"
WILDFLY_DIR="$REPO_ROOT/wildfly-$WILDFLY_VERSION"
WILDFLY_ZIP="$REPO_ROOT/wildfly-$WILDFLY_VERSION.zip"
WILDFLY_URL="https://github.com/wildfly/wildfly/releases/download/$WILDFLY_VERSION/wildfly-$WILDFLY_VERSION.zip"

echo "========================================="
echo "   Configurando WildFly $WILDFLY_VERSION"
echo "========================================="
echo ""

if [ -d "$WILDFLY_DIR" ] && [ "$1" != "--force" ]; then
    echo "WildFly ja esta instalado em: $WILDFLY_DIR"
    echo "Use --force para reinstalar."
    exit 0
fi

if [ "$1" == "--force" ] && [ -d "$WILDFLY_DIR" ]; then
    echo "Removendo instalacao anterior..."
    rm -rf "$WILDFLY_DIR"
    rm -f "$WILDFLY_ZIP"
fi

if [ ! -f "$WILDFLY_ZIP" ]; then
    echo "Baixando WildFly $WILDFLY_VERSION..."
    if command -v wget &> /dev/null; then
        wget -O "$WILDFLY_ZIP" "$WILDFLY_URL"
    elif command -v curl &> /dev/null; then
        curl -L -o "$WILDFLY_ZIP" "$WILDFLY_URL"
    else
        echo "Erro: wget ou curl nao encontrado. Instale um deles."
        exit 1
    fi
    
    if [ $? -ne 0 ]; then
        echo "Erro ao baixar WildFly."
        exit 1
    fi
fi

echo "Extraindo WildFly..."
cd "$REPO_ROOT"
unzip -q "$WILDFLY_ZIP"

if [ ! -d "$WILDFLY_DIR" ]; then
    echo "Erro: diretorio WildFly nao encontrado apos extracao."
    exit 1
fi

echo ""
echo "WildFly configurado com sucesso!"
echo "Diretorio: $WILDFLY_DIR"
echo ""
echo "Proximos passos:"
echo "1. ./scripts/setup-database-docker.sh"
echo "2. ./scripts/configure-datasource.sh"
echo "3. ./scripts/start-wildfly.sh"

