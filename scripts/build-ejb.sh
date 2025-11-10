#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

echo "========================================="
echo "   Build do EJB Module"
echo "========================================="
echo ""

cd "$REPO_ROOT"

echo "Compilando ejb-module..."
mvn clean package -DskipTests -pl ejb-module -am

if [ $? -ne 0 ]; then
    echo "Erro ao compilar o EJB!"
    exit 1
fi

JAR_FILE="$REPO_ROOT/ejb-module/target/ejb-module.jar"
if [ -f "$JAR_FILE" ]; then
    echo ""
    echo "Build concluido com sucesso!"
    echo "JAR gerado: $JAR_FILE"
    
    SIZE=$(du -h "$JAR_FILE" | cut -f1)
    echo "Tamanho: $SIZE"
else
    echo "Erro: JAR nao encontrado!"
    exit 1
fi

