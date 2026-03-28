#!/bin/bash

set -e

echo "========================================"
echo "  Novel System - 服务器环境初始化脚本"
echo "========================================"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info() { echo -e "${GREEN}[INFO]${NC} $1"; }
log_warn() { echo -e "${YELLOW}[WARN]${NC} $1"; }
log_error() { echo -e "${RED}[ERROR]${NC} $1"; }

check_root() {
    if [ "$EUID" -ne 0 ]; then
        log_error "请使用 root 用户执行此脚本"
        exit 1
    fi
}

install_jdk21() {
    log_info "安装 JDK 21..."
    if command -v java &> /dev/null; then
        java_version=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
        if [ "$java_version" -ge 21 ]; then
            log_info "JDK 21 已安装"
            return 0
        fi
    fi
    
    cd /tmp
    wget -q https://download.java.net/java/GA/jdk21.0.2/f2283984656d49d69e91c558476027ac/13/GPL/openjdk-21.0.2_linux-x64_bin.tar.gz
    tar -xzf openjdk-21.0.2_linux-x64_bin.tar.gz -C /usr/local/
    rm -f openjdk-21.0.2_linux-x64_bin.tar.gz
    
    cat >> /etc/profile << 'EOF'
export JAVA_HOME=/usr/local/jdk-21.0.2
export PATH=$JAVA_HOME/bin:$PATH
EOF
    
    source /etc/profile
    log_info "JDK 21 安装完成"
}

install_mysql() {
    log_info "安装 MySQL 8.x..."
    if command -v mysql &> /dev/null; then
        log_info "MySQL 已安装"
        return 0
    fi
    
    if [ -f /etc/redhat-release ]; then
        yum install -y mysql-server
        systemctl start mysqld
        systemctl enable mysqld
    elif [ -f /etc/debian_version ]; then
        apt update
        apt install -y mysql-server
        systemctl start mysql
        systemctl enable mysql
    fi
    
    log_info "MySQL 安装完成"
}

install_redis() {
    log_info "安装 Redis..."
    if command -v redis-server &> /dev/null || command -v redis-cli &> /dev/null; then
        log_info "Redis 已安装"
        return 0
    fi
    
    if [ -f /etc/redhat-release ]; then
        yum install -y redis
        systemctl start redis
        systemctl enable redis
    elif [ -f /etc/debian_version ]; then
        apt update
        apt install -y redis-server
        systemctl start redis-server
        systemctl enable redis-server
    fi
    
    log_info "Redis 安装完成"
}

install_nginx() {
    log_info "安装 Nginx..."
    if command -v nginx &> /dev/null; then
        log_info "Nginx 已安装"
        return 0
    fi
    
    if [ -f /etc/redhat-release ]; then
        yum install -y nginx
    elif [ -f /etc/debian_version ]; then
        apt update
        apt install -y nginx
    fi
    
    systemctl start nginx
    systemctl enable nginx
    log_info "Nginx 安装完成"
}

create_directories() {
    log_info "创建应用目录..."
    mkdir -p /opt/novel-system/{backend,frontend,uploads,logs,backup,scripts}
    chmod -R 755 /opt/novel-system
    log_info "目录创建完成"
}

config_firewall() {
    log_info "配置防火墙..."
    if command -v firewall-cmd &> /dev/null; then
        firewall-cmd --permanent --add-port=80/tcp
        firewall-cmd --permanent --add-port=443/tcp
        firewall-cmd --permanent --add-port=22/tcp
        firewall-cmd --reload
        log_info "防火墙配置完成"
    elif command -v ufw &> /dev/null; then
        ufw allow 80/tcp
        ufw allow 443/tcp
        ufw allow 22/tcp
        log_info "防火墙配置完成"
    else
        log_warn "未检测到防火墙，跳过配置"
    fi
}

main() {
    check_root
    
    log_info "开始安装依赖..."
    
    if [ -f /etc/redhat-release ]; then
        yum update -y
        yum install -y wget curl git vim net-tools
    elif [ -f /etc/debian_version ]; then
        apt update
        apt upgrade -y
        apt install -y wget curl git vim net-tools
    fi
    
    install_jdk21
    install_mysql
    install_redis
    install_nginx
    create_directories
    config_firewall
    
    echo ""
    log_info "========================================"
    log_info "  环境初始化完成！"
    log_info "========================================"
    echo ""
    echo "下一步操作："
    echo "1. 配置 MySQL: mysql_secure_installation"
    echo "2. 创建数据库: mysql -u root -p"
    echo "   CREATE DATABASE novel_system DEFAULT CHARACTER SET utf8mb4;"
    echo "3. 运行部署脚本: ./deploy-app.sh"
}

main "$@"
