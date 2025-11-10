#!/bin/bash

set -e

echo "======================================"
echo "  BIP - Stopping Services"
echo "======================================"
echo ""

docker-compose down

echo ""
echo "Services stopped successfully!"
echo ""
echo "To remove volumes: docker-compose down -v"
echo "To start again: ./docker-up.sh"

