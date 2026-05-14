#!/bin/bash
# 墨韵书阁小说系统 - 云服务器一键部署脚本
# 使用方法: bash deploy.sh

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  墨韵书阁小说系统 - 云服务器部署脚本${NC}"
echo -e "${GREEN}========================================${NC}"

# 检查是否为 root 用户
if [ "$EUID" -ne 0 ]; then 
    echo -e "${RED}请使用 root 用户或 sudo 执行此脚本${NC}"
    exit 1
fi

# 配置变量（可根据实际情况修改）
DEPLOY_DIR="/opt/novel-system"
DB_NAME="novel_system"
DB_USER="root"
DB_PASSWORD="123456"
BACKEND_PORT=8130

# 步骤1: 安装基础依赖
echo -e "\n${YELLOW}[1/8] 安装基础依赖...${NC}"
apt-get update
apt-get install -y wget curl unzip nginx mysql-server redis-server openjdk-21-jdk

# 步骤2: 创建部署目录
echo -e "\n${YELLOW}[2/8] 创建部署目录...${NC}"
mkdir -p $DEPLOY_DIR/{backend/uploads,frontend/dist}

# 步骤3: 配置 MySQL
echo -e "\n${YELLOW}[3/8] 配置 MySQL 数据库...${NC}"
systemctl start mysql
systemctl enable mysql

# 创建数据库（如果不存在）
mysql -u$DB_USER -p$DB_PASSWORD -e "CREATE DATABASE IF NOT EXISTS $DB_NAME DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" 2>/dev/null || {
    echo -e "${YELLOW}MySQL root 密码可能不是默认值，请手动导入数据库${NC}"
    echo -e "${YELLOW}命令: mysql -u root -p < backend/sql/novel_system_schema.sql${NC}"
}

# 步骤4: 配置 Redis
echo -e "\n${YELLOW}[4/8] 配置 Redis...${NC}"
systemctl start redis-server
systemctl enable redis-server

# 步骤5: 部署后端
echo -e "\n${YELLOW}[5/8] 部署后端服务...${NC}"
cd $DEPLOY_DIR/backend

# 如果存在源码则编译，否则直接使用 jar 包
if [ -f "pom.xml" ]; then
    echo "编译后端项目..."
    mvn clean package -DskipTests
    JAR_FILE=$(ls target/*.jar 2>/dev/null | head -1)
    if [ -n "$JAR_FILE" ]; then
        cp $JAR_FILE $DEPLOY_DIR/backend/novel-system.jar
    fi
fi

# 创建后端启动脚本
cat > $DEPLOY_DIR/backend/start.sh << 'EOF'
#!/bin/bash
cd /opt/novel-system/backend
nohup java -jar -Dspring.profiles.active=prod novel-system.jar > backend.log 2>&1 &
echo $! > backend.pid
echo "后端服务已启动，PID: $(cat backend.pid)"
EOF

chmod +x $DEPLOY_DIR/backend/start.sh

# 创建后端停止脚本
cat > $DEPLOY_DIR/backend/stop.sh << 'EOF'
#!/bin/bash
if [ -f /opt/novel-system/backend/backend.pid ]; then
    kill $(cat /opt/novel-system/backend/backend.pid)
    rm /opt/novel-system/backend/backend.pid
    echo "后端服务已停止"
else
    echo "后端服务未运行"
fi
EOF

chmod +x $DEPLOY_DIR/backend/stop.sh

# 步骤6: 部署前端
echo -e "\n${YELLOW}[6/8] 部署前端静态资源...${NC}"
cd $DEPLOY_DIR/frontend

# 如果存在源码则编译
if [ -f "package.json" ]; then
    echo "安装前端依赖并构建..."
    npm install
    npm run build
fi

# 步骤7: 配置 Nginx
echo -e "\n${YELLOW}[7/8] 配置 Nginx...${NC}"
# 备份默认配置
cp /etc/nginx/nginx.conf /etc/nginx/nginx.conf.bak 2>/dev/null || true

# 复制项目 Nginx 配置
if [ -f "$DEPLOY_DIR/deploy/nginx.conf" ]; then
    cp $DEPLOY_DIR/deploy/nginx.conf /etc/nginx/conf.d/novel-system.conf
    echo -e "${YELLOW}请编辑 /etc/nginx/conf.d/novel-system.conf 替换 YOUR_DOMAIN_OR_IP 为你的域名或IP${NC}"
fi

# 测试 Nginx 配置
nginx -t && systemctl restart nginx && systemctl enable nginx

# 步骤8: 启动服务
echo -e "\n${YELLOW}[8/8] 启动服务...${NC}"
bash $DEPLOY_DIR/backend/start.sh

# 等待后端启动
echo "等待后端服务启动..."
sleep 5

# 检查服务状态
echo -e "\n${GREEN}========================================${NC}"
echo -e "${GREEN}  部署完成！${NC}"
echo -e "${GREEN}========================================${NC}"

# 检查后端
if curl -s http://localhost:$BACKEND_PORT/actuator/health > /dev/null 2>&1; then
    echo -e "${GREEN}✓ 后端服务运行正常${NC}"
else
    echo -e "${YELLOW}! 后端服务可能未完全启动，请查看日志: tail -f $DEPLOY_DIR/backend/backend.log${NC}"
fi

# 检查 Nginx
if systemctl is-active --quiet nginx; then
    echo -e "${GREEN}✓ Nginx 运行正常${NC}"
else
    echo -e "${RED}✗ Nginx 未运行，请检查配置${NC}"
fi

echo -e "\n${YELLOW}访问地址:${NC}"
echo -e "  前端: http://你的服务器IP"
echo -e "  后端API: http://你的服务器IP/api"
echo -e "  后端日志: tail -f $DEPLOY_DIR/backend/backend.log"
echo -e "\n${YELLOW}管理命令:${NC}"
echo -e "  启动后端: bash $DEPLOY_DIR/backend/start.sh"
echo -e "  停止后端: bash $DEPLOY_DIR/backend/stop.sh"
echo -e "  重启Nginx: systemctl restart nginx"
echo -e "  查看日志: tail -f $DEPLOY_DIR/backend/backend.log"
