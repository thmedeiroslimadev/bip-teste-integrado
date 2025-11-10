#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
BACKEND_DIR="$REPO_ROOT/backend-module"
PORT=8081

while [[ $# -gt 0 ]]; do
    case $1 in
        --port)
            PORT="$2"
            shift 2
            ;;
        --java-home)
            JAVA_HOME="$2"
            shift 2
            ;;
        *)
            echo "Argumento desconhecido: $1"
            exit 1
            ;;
    esac
done

echo "========================================="
echo "   Iniciando Backend Spring Boot"
echo "========================================="
echo ""

if [ ! -d "$BACKEND_DIR" ]; then
    echo "Diretorio backend-module nao encontrado."
    exit 1
fi

if [ -z "$JAVA_HOME" ]; then
    if [ -d "$REPO_ROOT/java/jdk-17.0.15" ]; then
        export JAVA_HOME="$REPO_ROOT/java/jdk-17.0.15"
        echo "JAVA_HOME configurado para: $JAVA_HOME"
    elif command -v java &> /dev/null; then
        JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
        if [ "$JAVA_VERSION" -lt 17 ]; then
            echo "Aviso: Java 17+ recomendado, encontrado Java $JAVA_VERSION"
        fi
    fi
fi

if [ -n "$JAVA_HOME" ]; then
    export PATH="$JAVA_HOME/bin:$PATH"
fi

cd "$BACKEND_DIR"

echo "Iniciando backend na porta $PORT..."
echo "Backend API estara disponivel em: http://localhost:$PORT"
echo ""

export SERVER_PORT=$PORT
exec mvn spring-boot:run

