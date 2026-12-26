#!/usr/bin/env bash
# =============================================================
# BE-8.7 数据备份脚本（D41：交付脚本，不实际部署到生产服务器）
#
# 用法：
#   DB_HOST=192.168.31.206 DB_PORT=3306 DB_USER=root MYSQL_PWD=xxx \
#   DB_NAME=ruoyi-vue-pro-jdk8 BACKUP_DIR=/data/backup RETENTION_DAYS=7 \
#   bash scripts/backup/mysql-backup.sh
#
# 输出：
#   成功：stdout 输出 SUCCESS|<文件名>|<字节数>
#   失败：stderr 输出 FAILED|<原因>，退出码非 0
#
# 安全：口令仅经 MYSQL_PWD 环境变量传递，不出现在命令行参数与日志中。
# =============================================================
set -euo pipefail

DB_HOST="${DB_HOST:?DB_HOST 未设置}"
DB_PORT="${DB_PORT:-3306}"
DB_USER="${DB_USER:?DB_USER 未设置}"
DB_NAME="${DB_NAME:?DB_NAME 未设置}"
BACKUP_DIR="${BACKUP_DIR:?BACKUP_DIR 未设置}"
RETENTION_DAYS="${RETENTION_DAYS:-7}"

if [[ -z "${MYSQL_PWD:-}" ]]; then
  echo "FAILED|MYSQL_PWD 未设置" >&2
  exit 1
fi

mkdir -p "$BACKUP_DIR"
STAMP="$(date +%Y%m%d_%H%M%S)"
FILE_NAME="${DB_NAME}_${STAMP}.sql.gz"
FILE_PATH="${BACKUP_DIR}/${FILE_NAME}"
TMP_PATH="${FILE_PATH}.tmp"

cleanup() {
  rm -f "$TMP_PATH"
}
trap cleanup EXIT

start_ms="$(date +%s)000"

if ! mysqldump \
  --host="$DB_HOST" \
  --port="$DB_PORT" \
  --user="$DB_USER" \
  --single-transaction \
  --routines \
  --triggers \
  --default-character-set=utf8mb4 \
  "$DB_NAME" | gzip -c > "$TMP_PATH"; then
  echo "FAILED|mysqldump 执行失败（请检查连接参数与权限）" >&2
  exit 1
fi

if [[ ! -s "$TMP_PATH" ]]; then
  echo "FAILED|备份文件为空" >&2
  exit 1
fi

mv "$TMP_PATH" "$FILE_PATH"
FILE_SIZE="$(wc -c < "$FILE_PATH" | tr -d ' ')"
DURATION_MS=$(( $(date +%s)000 - start_ms ))

# 清理过期备份（仅清理本库命名规则的 .sql.gz 文件）
find "$BACKUP_DIR" -maxdepth 1 -type f -name "${DB_NAME}_*.sql.gz" -mtime "+${RETENTION_DAYS}" -delete || true

echo "SUCCESS|${FILE_NAME}|${FILE_SIZE}|${DURATION_MS}"
