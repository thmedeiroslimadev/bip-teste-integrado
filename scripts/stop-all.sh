#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
WILDFLY_VERSION="31.0.0.Final"
WILDFLY_DIR="$REPO_ROOT/wildfly-$WILDFLY_VERSION"
INCLUDE_DATABASE=false

while [[ $# -gt 0 ]]; do
    case $1 in
        --include-database)
            INCLUDE_DATABASE=true
            shift
            ;;
        *)
            echo "Argumento desconhecido: $1"
            exit 1
            ;;
    esac
done

echo "========================================="
echo "   Encerrando componentes do sistema"
echo "========================================="
echo ""

echo "Encerrando frontend Angular..."
pkill -f "ng serve" 2>/dev/null || pkill -f "webpack-dev-server" 2>/dev/null || true
echo "Processos frontend finalizados."

echo "Encerrando backend Spring Boot..."
pkill -f "backend-module.*spring-boot:run" 2>/dev/null || pkill -f "BackendApplication" 2>/dev/null || true
echo "Processos backend finalizados."

if [ -d "$WILDFLY_DIR" ]; then
    CLI="$WILDFLY_DIR/bin/jboss-cli.sh"
    if [ -f "$CLI" ]; then
        echo "Solicitando shutdown do WildFly..."
        "$CLI" --connect --command=:shutdown --timeout=5 2>/dev/null || true
        sleep 5
    fi
    
    echo "Finalizando processos WildFly restantes..."
    pkill -f "wildfly-$WILDFLY_VERSION" 2>/dev/null || pkill -f "org.jboss.as.standalone" 2>/dev/null || true
    echo "Processos WildFly finalizados."
else
    echo "WildFly nao encontrado no repositorio."
fi

if [ "$INCLUDE_DATABASE" = true ]; then
    echo ""
    echo "Encerrando PostgreSQL (Docker Compose)..."
    "$SCRIPT_DIR/stop-database.sh"
fi

echo ""
echo "Encerramento concluido."

