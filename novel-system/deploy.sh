#!/bin/bash

set -e

echo "========================================"
echo "  Novel System - Docker Deploy Script"
echo "========================================"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

check_docker() {
    if ! command -v docker &> /dev/null; then
        log_error "Docker is not installed. Please install Docker first."
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
        log_error "Docker Compose is not installed. Please install Docker Compose first."
        exit 1
    fi
    
    log_info "Docker environment check passed."
}

check_env_file() {
    if [ ! -f .env ]; then
        log_warn ".env file not found, creating from .env.example..."
        if [ -f .env.example ]; then
            cp .env.example .env
            log_info ".env file created. Please edit it with your configuration."
            log_warn "IMPORTANT: Change the JWT_SECRET and passwords before production deployment!"
        else
            log_error ".env.example not found. Please create .env file manually."
            exit 1
        fi
    else
        log_info ".env file found."
    fi
}

build_backend() {
    log_info "Building backend JAR package..."
    cd backend
    if command -v mvn &> /dev/null; then
        mvn clean package -DskipTests
    else
        log_error "Maven is not installed. Please build the JAR manually or install Maven."
        exit 1
    fi
    cd ..
    log_info "Backend build completed."
}

build_frontend() {
    log_info "Building frontend static files..."
    cd frontend
    if command -v npm &> /dev/null; then
        npm install
        npm run build
    else
        log_error "npm is not installed. Please build the frontend manually or install Node.js."
        exit 1
    fi
    cd ..
    log_info "Frontend build completed."
}

deploy() {
    log_info "Starting Docker deployment..."
    
    if docker compose version &> /dev/null; then
        docker compose up -d --build
    else
        docker-compose up -d --build
    fi
    
    log_info "Waiting for services to start..."
    sleep 10
    
    log_info "Checking service status..."
    if docker compose version &> /dev/null; then
        docker compose ps
    else
        docker-compose ps
    fi
    
    log_info "Deployment completed!"
    echo ""
    echo "========================================"
    echo "  Access URLs:"
    echo "========================================"
    echo "  Frontend:    http://localhost"
    echo "  Backend API: http://localhost:8103/api"
    echo "  Druid:       http://localhost:8103/api/druid"
    echo "========================================"
}

stop() {
    log_info "Stopping services..."
    if docker compose version &> /dev/null; then
        docker compose down
    else
        docker-compose down
    fi
    log_info "Services stopped."
}

logs() {
    if docker compose version &> /dev/null; then
        docker compose logs -f
    else
        docker-compose logs -f
    fi
}

case "$1" in
    start)
        check_docker
        check_env_file
        deploy
        ;;
    stop)
        stop
        ;;
    restart)
        stop
        check_docker
        check_env_file
        deploy
        ;;
    build)
        build_backend
        build_frontend
        ;;
    logs)
        logs
        ;;
    *)
        echo "Usage: $0 {start|stop|restart|build|logs}"
        echo ""
        echo "Commands:"
        echo "  start   - Build and start all services"
        echo "  stop    - Stop all services"
        echo "  restart - Restart all services"
        echo "  build   - Build backend JAR and frontend static files"
        echo "  logs    - View service logs"
        exit 1
        ;;
esac
