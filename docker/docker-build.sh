#!/bin/bash

set -e

echo "======================================"
echo "  BIP - Build Docker Images"
echo "======================================"
echo ""

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${YELLOW}0. Preparando arquivos...${NC}"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(dirname "$SCRIPT_DIR")"

if [ ! -f "$ROOT_DIR/ejb-module/postgresql-42.7.1.jar" ]; then
    cp "$ROOT_DIR/tools/postgresql-42.7.1.jar" "$ROOT_DIR/ejb-module/"
    echo -e "   PostgreSQL driver copiado para ejb-module/"
fi

echo -e "${YELLOW}1. Building Maven projects...${NC}"
cd "$ROOT_DIR"
mvn clean package -DskipTests

echo -e "${YELLOW}2. Building Docker images...${NC}"
docker-compose build --no-cache

echo ""
echo -e "${GREEN}✓ Build completed successfully!${NC}"
echo ""
echo "Next steps:"
echo "  1. Run: ./docker-up.sh"
echo "  2. Access: http://localhost:4200"

