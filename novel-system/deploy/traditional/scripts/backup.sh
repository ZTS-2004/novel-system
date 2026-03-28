#!/bin/bash

BACKUP_DIR="/opt/novel-system/backup"
DATE=$(date +%Y%m%d_%H%M%S)
DB_NAME="novel_system"
DB_USER="novel"
DB_PASS="Novel@123456"
KEEP_DAYS=7

echo "========================================"
echo "  Novel System - 数据备份脚本"
echo "  时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo "========================================"

mkdir -p ${BACKUP_DIR}

echo "[1/3] 备份 MySQL 数据库..."
mysqldump -u${DB_USER} -p${DB_PASS} --single-transaction --routines --triggers ${DB_NAME} | gzip > ${BACKUP_DIR}/mysql_${DATE}.sql.gz
echo "      数据库备份完成: mysql_${DATE}.sql.gz"

echo "[2/3] 备份上传文件..."
tar -czf ${BACKUP_DIR}/uploads_${DATE}.tar.gz -C /opt/novel-system uploads 2>/dev/null
echo "      文件备份完成: uploads_${DATE}.tar.gz"

echo "[3/3] 清理过期备份..."
find ${BACKUP_DIR} -name "*.gz" -mtime +${KEEP_DAYS} -delete
find ${BACKUP_DIR} -name "*.tar.gz" -mtime +${KEEP_DAYS} -delete
echo "      已清理 ${KEEP_DAYS} 天前的备份"

echo ""
echo "备份完成！"
echo "备份目录: ${BACKUP_DIR}"
ls -lh ${BACKUP_DIR} | tail -5
