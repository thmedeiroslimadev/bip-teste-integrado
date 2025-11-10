#!/bin/bash

set -e

echo "======================================"
echo "  BIP - Starting Services"
echo "======================================"
echo ""

if [ ! -f .env ]; then
    echo "Creating .env from env.example..."
    cp env.example .env
fi

echo "Starting Docker services..."
docker-compose up -d

echo ""
echo "Waiting for services to be healthy..."
echo ""

sleep 5

docker-compose ps

echo ""
echo "======================================"
echo "  Services Started!"
echo "======================================"
echo ""
echo "Frontend:  http://localhost:4200"
echo "Backend:   http://localhost:8081"
echo "WildFly:   http://localhost:8080"
echo "PostgreSQL: localhost:5432"
echo ""
echo "Logs: docker-compose logs -f [service-name]"
echo "Stop: ./docker-down.sh"

