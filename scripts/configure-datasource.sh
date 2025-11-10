#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
WILDFLY_VERSION="31.0.0.Final"
WILDFLY_DIR="$REPO_ROOT/wildfly-$WILDFLY_VERSION"
MODULES_DIR="$WILDFLY_DIR/modules/system/layers/base/org/postgresql/main"
DRIVER_URL="https://jdbc.postgresql.org/download/postgresql-42.7.1.jar"
DRIVER_JAR="postgresql-42.7.1.jar"

echo "========================================="
echo "   Configurando DataSource PostgreSQL"
echo "========================================="
echo ""

if [ ! -d "$WILDFLY_DIR" ]; then
    echo "WildFly nao encontrado. Execute: ./scripts/setup-wildfly.sh"
    exit 1
fi

echo "Criando modulo PostgreSQL..."
mkdir -p "$MODULES_DIR"

if [ ! -f "$MODULES_DIR/$DRIVER_JAR" ]; then
    echo "Baixando driver PostgreSQL..."
    if command -v wget &> /dev/null; then
        wget -O "$MODULES_DIR/$DRIVER_JAR" "$DRIVER_URL"
    elif command -v curl &> /dev/null; then
        curl -L -o "$MODULES_DIR/$DRIVER_JAR" "$DRIVER_URL"
    else
        echo "Erro: wget ou curl nao encontrado."
        exit 1
    fi
fi

cat > "$MODULES_DIR/module.xml" << 'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="org.postgresql">
    <resources>
        <resource-root path="postgresql-42.7.1.jar"/>
    </resources>
    <dependencies>
        <module name="javax.api"/>
        <module name="javax.transaction.api"/>
    </dependencies>
</module>
EOF

echo "Modulo PostgreSQL criado com sucesso."
echo ""
echo "Agora configure o DataSource no WildFly via CLI ou Admin Console."
echo "Para configuracao automatica, certifique-se de que o WildFly esta rodando e execute:"
echo "  ./scripts/configure-datasource-cli.sh"

