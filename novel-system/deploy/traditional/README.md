# 小说阅读系统 - 传统部署指南

## 一、服务器环境要求

| 配置项 | 最低配置 | 推荐配置 |
|-------|---------|---------|
| CPU | 2核 | 4核+ |
| 内存 | 4GB | 8GB+ |
| 硬盘 | 50GB SSD | 100GB SSD |
| 系统 | CentOS 7+ / Ubuntu 20.04+ | CentOS 8+ / Ubuntu 22.04+ |

## 二、部署文件清单

```
deploy/traditional/
├── config/
│   └── application-prod.yml    # 生产环境配置
├── nginx/
│   ├── nginx.conf              # Nginx 主配置
│   └── novel-system.conf       # 站点配置
├── scripts/
│   ├── init-server.sh          # 服务器环境初始化
│   ├── deploy-app.sh           # 应用部署脚本
│   ├── backup.sh               # 数据备份脚本
│   └── monitor.sh              # 服务监控脚本
└── systemd/
    └── novel-backend.service   # 后端服务配置
```

## 三、部署步骤

### 步骤 1：上传项目到服务器

```bash
# 方式一：Git 克隆
git clone <your-repo-url> /opt/novel-system-src
cd /opt/novel-system-src

# 方式二：SCP 上传
scp -r d:\code\novel-system root@your-server-ip:/opt/novel-system-src
```

### 步骤 2：初始化服务器环境

```bash
cd /opt/novel-system-src
chmod +x deploy/traditional/scripts/*.sh

# 执行环境初始化脚本（安装 JDK、MySQL、Redis、Nginx）
./deploy/traditional/scripts/init-server.sh
```

### 步骤 3：配置 MySQL

```bash
# 安全配置
mysql_secure_installation

# 登录 MySQL 创建数据库
mysql -u root -p
```

```sql
CREATE DATABASE novel_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'novel'@'localhost' IDENTIFIED BY 'Novel@123456';
GRANT ALL PRIVILEGES ON novel_system.* TO 'novel'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### 步骤 4：导入初始数据

```bash
mysql -u root -p novel_system < backend/src/main/resources/data.sql
```

### 步骤 5：构建并部署应用

```bash
# 构建后端（在本地或服务器执行）
cd backend
mvn clean package -DskipTests
cd ..

# 构建前端（在本地或服务器执行）
cd frontend
npm install && npm run build
cd ..

# 执行部署脚本
./deploy/traditional/scripts/deploy-app.sh
```

### 步骤 6：验证部署

```bash
# 检查服务状态
systemctl status novel-backend
systemctl status nginx

# 测试接口
curl http://localhost/api/novels

# 查看日志
journalctl -u novel-backend -f
```

## 四、常用管理命令

### 服务管理

```bash
# 启动服务
systemctl start novel-backend

# 停止服务
systemctl stop novel-backend

# 重启服务
systemctl restart novel-backend

# 查看状态
systemctl status novel-backend

# 查看日志
journalctl -u novel-backend -f
tail -f /opt/novel-system/logs/novel-system.log
```

### Nginx 管理

```bash
# 测试配置
nginx -t

# 重载配置
nginx -s reload

# 重启服务
systemctl restart nginx
```

### 监控检查

```bash
# 检查服务状态
/opt/novel-system/scripts/monitor.sh status

# 自动恢复异常服务
/opt/novel-system/scripts/monitor.sh recover
```

### 数据备份

```bash
# 手动备份
/opt/novel-system/scripts/backup.sh

# 设置定时备份（每天凌晨 3 点）
crontab -e
# 添加：
0 3 * * * /opt/novel-system/scripts/backup.sh >> /opt/novel-system/logs/backup.log 2>&1
```

## 五、配置修改

### 修改数据库密码

1. 编辑配置文件：
```bash
vim /opt/novel-system/backend/application-prod.yml
```

2. 修改数据库连接信息：
```yaml
spring:
  datasource:
    username: novel
    password: YourNewPassword
```

3. 重启服务：
```bash
systemctl restart novel-backend
```

### 修改 JWT 密钥

```bash
# 生成新密钥
openssl rand -base64 64

# 修改配置
vim /opt/novel-system/backend/application-prod.yml
# 修改 jwt.secret

# 重启服务
systemctl restart novel-backend
```

## 六、常见问题

### 问题 1：后端启动失败

```bash
# 查看详细错误
journalctl -u novel-backend -n 100

# 常见原因：
# 1. MySQL 未启动：systemctl start mysqld
# 2. Redis 未启动：systemctl start redis
# 3. 数据库连接失败：检查用户名密码
```

### 问题 2：前端页面空白

```bash
# 检查 Nginx 配置
nginx -t

# 检查前端文件
ls -la /opt/novel-system/frontend/

# 查看 Nginx 错误日志
tail -f /var/log/nginx/error.log
```

### 问题 3：文件上传失败

```bash
# 检查上传目录权限
ls -la /opt/novel-system/uploads/
chmod -R 755 /opt/novel-system/uploads/
```

## 七、安全加固

### 防火墙配置

```bash
# CentOS (firewalld)
firewall-cmd --permanent --add-port=80/tcp
firewall-cmd --permanent --add-port=443/tcp
firewall-cmd --reload

# Ubuntu (ufw)
ufw allow 80/tcp
ufw allow 443/tcp
ufw enable
```

### 限制 Druid 访问

编辑 Nginx 配置，添加访问限制：

```nginx
location /api/druid {
    allow 10.0.0.0/8;
    deny all;
    proxy_pass http://backend;
}
```

## 八、访问地址

| 服务 | 地址 |
|-----|------|
| 前端页面 | http://your-server-ip |
| 后端 API | http://your-server-ip/api |
| Druid 监控 | http://your-server-ip/api/druid |
