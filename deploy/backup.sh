#!/usr/bin/env bash
# 星槎商城数据库与上传文件备份脚本。
# 用法：cd deploy && ./backup.sh
set -euo pipefail

# 读取 deploy/.env 中的变量（如果存在）。
if [ -f .env ]; then
  set -a
  . ./.env
  set +a
fi

BACKUP_DIR="${BACKUP_DIR:-./backups}"
DB_NAME="${DB_NAME:-xingcha_mall}"
DB_USERNAME="${DB_USERNAME:-xingcha}"
DB_PASSWORD="${DB_PASSWORD:?请先设置 DB_PASSWORD 环境变量}"
STAMP="$(date +%Y%m%d-%H%M%S)"

mkdir -p "$BACKUP_DIR"

docker compose exec -T db mysqldump \
  -u"$DB_USERNAME" -p"$DB_PASSWORD" \
  --single-transaction --routines --triggers \
  "$DB_NAME" | gzip > "$BACKUP_DIR/db-$STAMP.sql.gz"

docker run --rm \
  -v xingcha-mall_uploads:/data \
  -v "$(pwd)/$BACKUP_DIR:/backup" \
  alpine:3.20 \
  tar czf "/backup/uploads-$STAMP.tar.gz" -C /data .

find "$BACKUP_DIR" -type f -name '*.gz' -mtime +7 -delete
echo "backup done: $BACKUP_DIR"
