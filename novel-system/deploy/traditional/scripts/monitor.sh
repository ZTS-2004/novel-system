#!/bin/bash

APP_DIR="/opt/novel-system"
BACKEND_JAR="novel-system-1.0.0.jar"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info() { echo -e "${GREEN}[INFO]${NC} $1"; }
log_warn() { echo -e "${YELLOW}[WARN]${NC} $1"; }
log_error() { echo -e "${RED}[ERROR]${NC} $1"; }

check_backend() {
    response=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8103/api/novels 2>/dev/null)
    if [ "$response" = "200" ]; then
        echo "[OK] 后端服务正常 (HTTP $response)"
        return 0
    else
        echo "[FAIL] 后端服务异常 (HTTP $response)"
        return 1
    fi
}

check_mysql() {
    if mysqladmin ping -h localhost -u novel -pNovel@123456 --silent 2>/dev/null; then
        echo "[OK] MySQL 服务正常"
        return 0
    else
        echo "[FAIL] MySQL 服务异常"
        return 1
    fi
}

check_redis() {
    if redis-cli ping 2>/dev/null | grep -q "PONG"; then
        echo "[OK] Redis 服务正常"
        return 0
    else
        echo "[FAIL] Redis 服务异常"
        return 1
    fi
}

check_disk() {
    usage=$(df -h / | awk 'NR==2 {print $5}' | sed 's/%//')
    if [ "$usage" -gt 90 ]; then
        echo "[WARN] 磁盘使用率过高: ${usage}%"
    elif [ "$usage" -gt 80 ]; then
        echo "[WARN] 磁盘使用率较高: ${usage}%"
    else
        echo "[OK] 磁盘使用率: ${usage}%"
    fi
}

check_memory() {
    total=$(free -m | awk '/Mem:/ {print $2}')
    used=$(free -m | awk '/Mem:/ {print $3}')
    usage=$((used * 100 / total))
    echo "[INFO] 内存使用: ${used}MB / ${total}MB (${usage}%)"
}

auto_recover() {
    log_warn "尝试自动恢复服务..."
    
    if ! check_mysql; then
        log_info "重启 MySQL..."
        systemctl restart mysqld 2>/dev/null || systemctl restart mysql 2>/dev/null
    fi
    
    if ! check_redis; then
        log_info "重启 Redis..."
        systemctl restart redis 2>/dev/null || systemctl restart redis-server 2>/dev/null
    fi
    
    if ! check_backend; then
        log_info "重启后端服务..."
        systemctl restart novel-backend
        sleep 10
    fi
    
    log_info "自动恢复完成"
}

case "$1" in
    status)
        echo "========================================"
        echo "  服务状态检查"
        echo "========================================"
        check_mysql
        check_redis
        check_backend
        check_disk
        check_memory
        ;;
    recover)
        auto_recover
        ;;
    *)
        echo "用法: $0 {status|recover}"
        echo ""
        echo "命令说明:"
        echo "  status  - 检查所有服务状态"
        echo "  recover - 自动恢复异常服务"
        ;;
esac
