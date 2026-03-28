#!/bin/bash

set -e

echo "========================================"
echo "  Novel System - 应用部署脚本"
echo "========================================"

APP_DIR="/opt/novel-system"
BACKEND_JAR="novel-system-1.0.0.jar"
DB_NAME="novel_system"
DB_USER="novel"
DB_PASS="Novel@123456"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info() { echo -e "${GREEN}[INFO]${NC} $1"; }
log_warn() { echo -e "${YELLOW}[WARN]${NC} $1"; }
log_error() { echo -e "${RED}[ERROR]${NC} $1"; }

init_database() {
    log_info "初始化数据库..."
    
    mysql -u root -p << EOF
CREATE DATABASE IF NOT EXISTS ${DB_NAME} DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS '${DB_USER}'@'localhost' IDENTIFIED BY '${DB_PASS}';
GRANT ALL PRIVILEGES ON ${DB_NAME}.* TO '${DB_USER}'@'localhost';
FLUSH PRIVILEGES;
EOF
    
    if [ -f "${APP_DIR}/backend/data.sql" ]; then
        mysql -u root -p ${DB_NAME} < ${APP_DIR}/backend/data.sql
        log_info "数据库初始化完成"
    else
        log_warn "未找到 data.sql，跳过数据导入"
    fi
}

deploy_backend() {
    log_info "部署后端服务..."
    
    if [ -f "${APP_DIR}/backend/${BACKEND_JAR}" ]; then
        cp ${APP_DIR}/backend/${BACKEND_JAR} ${APP_DIR}/backup/${BACKEND_JAR}.$(date +%Y%m%d%H%M%S)
    fi
    
    cp -f novel-system-1.0.0.jar ${APP_DIR}/backend/
    
    cp deploy/traditional/systemd/novel-backend.service /etc/systemd/system/
    cp deploy/traditional/config/application-prod.yml ${APP_DIR}/backend/
    
    systemctl daemon-reload
    systemctl enable novel-backend
    
    log_info "后端部署完成"
}

deploy_frontend() {
    log_info "部署前端应用..."
    
    rm -rf ${APP_DIR}/frontend/*
    cp -r frontend/dist/* ${APP_DIR}/frontend/
    
    log_info "前端部署完成"
}

config_nginx() {
    log_info "配置 Nginx..."
    
    cp deploy/traditional/nginx/novel-system.conf /etc/nginx/conf.d/
    
    nginx -t && nginx -s reload
    
    log_info "Nginx 配置完成"
}

start_services() {
    log_info "启动服务..."
    
    systemctl restart novel-backend
    systemctl restart nginx
    
    sleep 5
    
    systemctl status novel-backend --no-pager
    systemctl status nginx --no-pager
    
    log_info "服务启动完成"
}

show_info() {
    echo ""
    log_info "========================================"
    log_info "  部署完成！"
    log_info "========================================"
    echo ""
    echo "访问地址："
    echo "  前端页面:    http://$(hostname -I | awk '{print $1}')"
    echo "  后端 API:    http://$(hostname -I | awk '{print $1}')/api"
    echo "  Druid 监控:  http://$(hostname -I | awk '{print $1}')/api/druid"
    echo ""
    echo "管理命令："
    echo "  查看状态:    systemctl status novel-backend"
    echo "  查看日志:    journalctl -u novel-backend -f"
    echo "  重启服务:    systemctl restart novel-backend"
    echo "  停止服务:    systemctl stop novel-backend"
}

main() {
    init_database
    deploy_backend
    deploy_frontend
    config_nginx
    start_services
    show_info
}

main "$@"
