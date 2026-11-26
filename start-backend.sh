#!/usr/bin/env bash

set -e

# Navigate to the project root
cd "$(dirname "$0")"

# Check that the environment file exists
if [ ! -f .env ]; then
    echo "Error: .env file not found."
    echo "Create it using: cp .env.example .env"
    exit 1
fi

# Clear stale database environment variables
unset DB_PASSWORD DB_USER DB_URL

# Load environment variables
set -a
source .env
set +a

# Configure database connection
export DB_URL="${DB_URL:-jdbc:postgresql://127.0.0.1:5432/movepilot}"
export DB_USER="${DB_USER:-movepilot}"

# Verify the database password is configured
if [ -z "${DB_PASSWORD:-}" ]; then
    echo "Error: DB_PASSWORD is not configured."
    exit 1
fi

# Check whether PostgreSQL is accepting connections
if ! docker compose exec -T db pg_isready -U movepilot -d movepilot > /dev/null 2>&1; then
    echo "Error: PostgreSQL is not ready."
    echo "Run: docker compose up -d db"
    exit 1
fi

# Check whether backend port is already in use
if lsof -nP -iTCP:8080 -sTCP:LISTEN > /dev/null 2>&1; then
    echo "Error: Port 8080 is already in use."
    echo "Stop the existing backend before starting a new instance."
    lsof -nP -iTCP:8080 -sTCP:LISTEN
    exit 1
fi

echo "========================================"
echo "       Starting MovePilot Backend"
echo "========================================"
echo "Database: $DB_URL"
echo "Backend:  http://localhost:8080"
echo "========================================"

# Start Spring Boot
cd backend
exec mvn spring-boot:run
