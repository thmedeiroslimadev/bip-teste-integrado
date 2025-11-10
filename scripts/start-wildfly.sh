#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
WILDFLY_VERSION="31.0.0.Final"
WILDFLY_DIR="$REPO_ROOT/wildfly-$WILDFLY_VERSION"

echo "========================================="
echo "   Iniciando WildFly"
echo "========================================="
echo ""

if [ ! -d "$WILDFLY_DIR" ]; then
    echo "WildFly nao encontrado. Execute: ./scripts/setup-wildfly.sh"
    exit 1
fi

if [ -z "$JAVA_HOME" ]; then
    if [ -d "$REPO_ROOT/java/jdk-17.0.15" ]; then
        export JAVA_HOME="$REPO_ROOT/java/jdk-17.0.15"
        echo "JAVA_HOME configurado para: $JAVA_HOME"
    elif command -v java &> /dev/null; then
        JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
        if [ "$JAVA_VERSION" -ge 17 ]; then
            echo "Usando Java do PATH (versao $JAVA_VERSION)"
        else
            echo "Aviso: Java 17+ recomendado, encontrado Java $JAVA_VERSION"
        fi
    else
        echo "Erro: Java nao encontrado. Configure JAVA_HOME ou instale JDK 17+"
        exit 1
    fi
fi

if [ -n "$JAVA_HOME" ]; then
    export PATH="$JAVA_HOME/bin:$PATH"
fi

cd "$WILDFLY_DIR"
echo "Iniciando WildFly..."
echo "Acesse o console em: http://localhost:9990"
echo ""

exec ./bin/standalone.sh

