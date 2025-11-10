#!/bin/bash

# Script para executar testes e gerar relatórios de cobertura
# Uso: ./scripts/test-with-reports.sh <modulo>
# Exemplo: ./scripts/test-with-reports.sh backend

MODULE=$1

if [ -z "$MODULE" ]; then
    echo "Uso: $0 {backend|ejb|all}"
    exit 1
fi

test_module() {
    local module_name=$1
    local dockerfile=$2
    
    echo ""
    echo "========================================"
    echo "   Testando: $module_name"
    echo "========================================"
    echo ""
    
    # Executar build até o stage de teste e package (para gerar relatórios)
    echo "Executando testes..."
    if ! docker build --target package -f "$dockerfile" -t "${module_name}-test:latest" . ; then
        echo ""
        echo "❌ Testes FALHARAM no $module_name!"
        return 1
    fi
    
    echo ""
    echo "✅ Testes PASSARAM no $module_name!"
    
    # Criar container temporário para extrair relatórios
    echo ""
    echo "Extraindo relatórios de cobertura..."
    
    container_id=$(docker create "${module_name}-test:latest")
    
    # Criar diretório para relatórios
    report_dir="test-reports/$module_name"
    rm -rf "$report_dir"
    mkdir -p "$report_dir"
    
    # Copiar relatórios Surefire (resumo dos testes)
    docker cp "$container_id:/app/${module_name}-module/target/surefire-reports" "$report_dir/" 2>/dev/null
    
    # Copiar relatórios JaCoCo (cobertura de código) - só backend tem
    if [ "$module_name" = "backend" ]; then
        docker cp "$container_id:/app/${module_name}-module/target/site/jacoco" "$report_dir/" 2>/dev/null
        
        if [ -f "$report_dir/jacoco/index.html" ]; then
            echo "✅ Relatório de cobertura extraído!"
            echo "   Abrir: $report_dir/jacoco/index.html"
        fi
    fi
    
    # Limpar container temporário
    docker rm "$container_id" >/dev/null
    
    if [ -d "$report_dir/surefire-reports" ]; then
        echo "✅ Relatórios de testes extraídos!"
        echo "   Localização: $report_dir/surefire-reports/"
    fi
    
    return 0
}

# Executar testes conforme módulo selecionado
case "$MODULE" in
    backend)
        test_module "backend" "backend-module/Dockerfile" || exit 1
        ;;
    ejb)
        test_module "ejb" "ejb-module/Dockerfile" || exit 1
        ;;
    all)
        test_module "backend" "backend-module/Dockerfile" || exit 1
        test_module "ejb" "ejb-module/Dockerfile" || exit 1
        ;;
    *)
        echo "Módulo inválido: $MODULE"
        echo "Use: backend, ejb ou all"
        exit 1
        ;;
esac

echo ""
echo "========================================"
echo "   ✅ TODOS OS TESTES PASSARAM!"
echo "========================================"
echo ""
echo "Relatórios disponíveis em: test-reports/"
echo ""
echo "Para abrir o relatório de cobertura do backend:"
echo "  xdg-open test-reports/backend/jacoco/index.html"

