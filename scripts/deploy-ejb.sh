#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
WILDFLY_VERSION="31.0.0.Final"
WILDFLY_DIR="$REPO_ROOT/wildfly-$WILDFLY_VERSION"
EJB_JAR="$REPO_ROOT/ejb-module/target/ejb-module.jar"
DEPLOYMENTS_DIR="$WILDFLY_DIR/standalone/deployments"

echo "====================================="
echo "Deploy do EJB"
echo "====================================="
echo ""

if [ ! -d "$WILDFLY_DIR" ]; then
    echo "WildFly nao encontrado. Execute: ./scripts/setup-wildfly.sh"
    exit 1
fi

if [ ! -f "$EJB_JAR" ]; then
    echo "Arquivo $EJB_JAR nao encontrado."
    echo "Execute 'mvn clean install' antes de fazer deploy."
    exit 1
fi

cp "$EJB_JAR" "$DEPLOYMENTS_DIR/"
echo "Artefato copiado para $DEPLOYMENTS_DIR"
echo "Acompanhe os logs do WildFly para verificar o deploy."

exit 0

