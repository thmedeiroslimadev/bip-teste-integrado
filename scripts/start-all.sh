#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
FRONTEND_DIR="$REPO_ROOT/frontend"
WILDFLY_VERSION="31.0.0.Final"
WILDFLY_DIR="$REPO_ROOT/wildfly-$WILDFLY_VERSION"
DEPLOYMENTS_DIR="$WILDFLY_DIR/standalone/deployments"
EJB_JAR="$REPO_ROOT/ejb-module/target/ejb-module.jar"
DEPLOYMENT_MARKER="$DEPLOYMENTS_DIR/ejb-module.jar.deployed"
DEPLOYMENT_FAILED="$DEPLOYMENTS_DIR/ejb-module.jar.failed"

START_DATABASE=false
BUILD_EJB=false
SKIP_DEPLOY=false
BACKEND_PORT=8081
FRONTEND_PORT=4200
JAVA_HOME_PARAM=""

while [[ $# -gt 0 ]]; do
    case $1 in
        --start-database)
            START_DATABASE=true
            shift
            ;;
        --build-ejb)
            BUILD_EJB=true
            shift
            ;;
        --skip-deploy)
            SKIP_DEPLOY=true
            shift
            ;;
        --backend-port)
            BACKEND_PORT="$2"
            shift 2
            ;;
        --frontend-port)
            FRONTEND_PORT="$2"
            shift 2
            ;;
        --java-home)
            JAVA_HOME_PARAM="$2"
            shift 2
            ;;
        *)
            echo "Argumento desconhecido: $1"
            exit 1
            ;;
    esac
done

function wait_for_wildfly() {
    echo "Aguardando WildFly iniciar..."
    local retries=30
    local delay=5
    
    for ((i=1; i<=retries; i++)); do
        if timeout 1 bash -c "cat < /dev/null > /dev/tcp/127.0.0.1/8080" 2>/dev/null; then
            echo "WildFly esta em execucao."
            sleep 3
            return 0
        fi
        
        if [ $i -eq 1 ] || [ $((i % 5)) -eq 0 ]; then
            echo "  Tentativa $i de $retries..."
        fi
        
        sleep $delay
    done
    
    echo "Timeout aguardando WildFly iniciar. Verifique os logs."
    return 1
}

function wait_for_deployment() {
    local retries=30
    local delay=2
    
    for ((i=1; i<=retries; i++)); do
        if [ -f "$DEPLOYMENT_FAILED" ]; then
            echo "Falha no deploy do EJB (arquivo .failed encontrado)"
            return 1
        fi
        
        if [ -f "$DEPLOYMENT_MARKER" ]; then
            echo "EJB implantado com sucesso."
            return 0
        fi
        
        sleep $delay
    done
    
    echo "Timeout aguardando WildFly processar o deploy do EJB."
    return 1
}

function ensure_ejb_jar() {
    if [ "$BUILD_EJB" = true ] || [ ! -f "$EJB_JAR" ]; then
        echo "Compilando modulo EJB (mvn clean install -DskipTests -pl ejb-module -am)..."
        cd "$REPO_ROOT"
        mvn clean install -DskipTests -pl ejb-module -am
    fi
    
    if [ ! -f "$EJB_JAR" ]; then
        echo "Arquivo $EJB_JAR nao encontrado apos o build."
        return 1
    fi
}

function deploy_ejb() {
    echo "Realizando deploy do modulo EJB..."
    "$SCRIPT_DIR/deploy-ejb.sh"
    if [ $? -ne 0 ]; then
        echo "deploy-ejb.sh retornou erro"
        return 1
    fi
    wait_for_deployment
}

echo "========================================="
echo "   Iniciando componentes do sistema"
echo "========================================="
echo ""

if [ "$START_DATABASE" = true ]; then
    echo "Provisionando PostgreSQL (Docker Compose)..."
    "$SCRIPT_DIR/setup-database-docker.sh"
fi

echo "Iniciando WildFly em background..."
if [ -n "$JAVA_HOME_PARAM" ]; then
    JAVA_HOME="$JAVA_HOME_PARAM" "$SCRIPT_DIR/start-wildfly.sh" > /tmp/wildfly.log 2>&1 &
else
    "$SCRIPT_DIR/start-wildfly.sh" > /tmp/wildfly.log 2>&1 &
fi
WILDFLY_PID=$!
echo "WildFly iniciado (PID: $WILDFLY_PID, logs: /tmp/wildfly.log)"

wait_for_wildfly
if [ $? -ne 0 ]; then
    echo "Erro ao iniciar WildFly."
    exit 1
fi

if [ "$SKIP_DEPLOY" = false ]; then
    ensure_ejb_jar
    if [ $? -ne 0 ]; then
        echo "Erro ao garantir que ejb-module.jar existe."
        exit 1
    fi
    
    deploy_ejb
    if [ $? -ne 0 ]; then
        echo "Erro ao fazer deploy do EJB."
        exit 1
    fi
else
    echo "Deploy automatico do EJB pulado (--skip-deploy)."
fi

echo "Iniciando Backend Spring Boot em background..."
if [ -n "$JAVA_HOME_PARAM" ]; then
    "$SCRIPT_DIR/start-backend.sh" --port $BACKEND_PORT --java-home "$JAVA_HOME_PARAM" > /tmp/backend.log 2>&1 &
else
    "$SCRIPT_DIR/start-backend.sh" --port $BACKEND_PORT > /tmp/backend.log 2>&1 &
fi
BACKEND_PID=$!
echo "Backend iniciado (PID: $BACKEND_PID, logs: /tmp/backend.log)"

echo "Iniciando Frontend Angular em background..."
cd "$FRONTEND_DIR"
npm start -- --port $FRONTEND_PORT > /tmp/frontend.log 2>&1 &
FRONTEND_PID=$!
echo "Frontend iniciado (PID: $FRONTEND_PID, logs: /tmp/frontend.log)"

echo ""
echo "========================================="
echo "WildFly:     http://localhost:9990"
echo "Backend API: http://localhost:$BACKEND_PORT"
echo "Frontend:    http://localhost:$FRONTEND_PORT"
echo "========================================="
echo ""
echo "Todos os componentes estao iniciando em background."
echo "Logs disponiveis em /tmp/*.log"
echo ""
echo "Para parar todos os servicos, execute:"
echo "  ./scripts/stop-all.sh"
echo ""
echo "PIDs dos processos:"
echo "  WildFly:  $WILDFLY_PID"
echo "  Backend:  $BACKEND_PID"
echo "  Frontend: $FRONTEND_PID"

