#!/usr/bin/env bash
# 本地开发统一入口：所有动作最终都落到 docker compose 与 ./mvnw，不在脚本里重写启动逻辑。
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

COMPOSE="docker compose"
LOG_DIR="$ROOT/logs"
APP_PID="$LOG_DIR/app.pid"
APP_LOG="$LOG_DIR/app.log"

info() { printf '\033[32m›\033[0m %s\n' "$*"; }
warn() { printf '\033[33m!\033[0m %s\n' "$*"; }
die() { printf '\033[31m✗\033[0m %s\n' "$*" >&2; exit 1; }

app_port() { grep -E '^APP_PORT=' .env 2>/dev/null | cut -d= -f2 | tr -d '\r' || true; }
PORT="${APP_PORT:-}"

ensure_env() {
  if [ ! -f .env ]; then
    cp .env.example .env
    warn ".env 不存在，已从 .env.example 复制；生产密钥请自行替换"
  fi
  PORT="$(app_port)"
  PORT="${PORT:-8090}"
}

require_docker() {
  command -v docker >/dev/null 2>&1 || die "未找到 docker，请先安装 Docker Desktop"
  docker info >/dev/null 2>&1 || die "Docker 未运行，请先启动 Docker Desktop"
}

compose_running() { [ -n "$($COMPOSE ps -q postgres 2>/dev/null)" ]; }

check_ports() {
  compose_running && return 0
  local busy=0 p
  for p in 5432 29000 29001 "$PORT"; do
    local owner=""
    owner="$(lsof -nP -iTCP:"$p" -sTCP:LISTEN 2>/dev/null | awk 'NR==2{print $1" (pid "$2")"}' || true)"
    if [ -n "$owner" ]; then
      warn "端口 $p 已被占用：$owner"
      busy=1
    fi
  done
  [ "$busy" -eq 0 ] || die "先释放上面的端口，或改 .env 里的 APP_PORT / docker-compose.yml 的映射"
}

health() {
  local body
  body="$(curl -fsS --max-time 3 "http://127.0.0.1:${PORT}/actuator/health" 2>/dev/null)" || { echo "不可达"; return 0; }
  printf '%s' "$body" | grep -o '"status":"[A-Z]*"' | head -1 | cut -d'"' -f4
}

wait_health() {
  local i
  for i in $(seq 1 60); do
    if curl -fsS --max-time 2 "http://127.0.0.1:${PORT}/actuator/health" 2>/dev/null | grep -q '"status":"UP"'; then
      return 0
    fi
    sleep 1
  done
  return 1
}

app_pid() { [ -f "$APP_PID" ] && cat "$APP_PID"; }

app_alive() {
  local pid; pid="$(app_pid || true)"
  [ -n "${pid:-}" ] && kill -0 "$pid" 2>/dev/null
}

cmd_up() {
  ensure_env; require_docker; check_ports
  info "启动 postgres / rustfs"
  $COMPOSE up -d --wait
  $COMPOSE ps --format 'table {{.Name}}\t{{.Status}}'
  info "数据库就绪。本地起应用：scripts/dev.sh app"
}

cmd_app() {
  ensure_env; require_docker
  compose_running || die "基础设施未启动，先跑 scripts/dev.sh up"
  app_alive && die "应用已在运行（pid $(app_pid)），先 scripts/dev.sh down"
  info "构建 rag-server"
  ./mvnw -q -B -pl rag-server -am package -DskipTests -Dspotless.check.skip=true
  local jar; jar="$(ls -1t rag-server/target/rag-server-*.jar | head -1)"
  mkdir -p "$LOG_DIR"
  info "启动应用：${jar}（端口 ${PORT}）"
  nohup java -jar "$jar" --server.port="$PORT" >"$APP_LOG" 2>&1 &
  echo $! >"$APP_PID"
  if wait_health; then
    info "应用就绪：http://127.0.0.1:${PORT}/actuator/health"
    info "日志：$APP_LOG"
  else
    warn "60 秒内未就绪，最后 20 行日志："
    tail -20 "$APP_LOG" || true
    die "启动失败，完整日志见 $APP_LOG"
  fi
}

cmd_status() {
  ensure_env
  echo "== 容器 =="
  $COMPOSE ps --format 'table {{.Name}}\t{{.Status}}' 2>/dev/null || echo "未启动"
  echo "== 应用 =="
  if app_alive; then
    echo "pid $(app_pid)  健康：$(health)"
  else
    echo "未以脚本方式运行（健康探测：$(health)）"
  fi
  echo "== 向量扩展 =="
  if compose_running; then
    $COMPOSE exec -T postgres psql -U "${POSTGRES_USER:-rag}" -d "${POSTGRES_DB:-rag}" \
      -tAc "select 'pgvector ' || extversion from pg_extension where extname='vector'" 2>/dev/null || echo "查询失败"
  else
    echo "基础设施未启动"
  fi
}

cmd_logs() {
  local svc="${1:-}"
  if [ -n "$svc" ] && [ "$svc" != "app" ]; then
    $COMPOSE logs -f --tail=100 "$svc"
  elif [ "$svc" = "app" ]; then
    [ -f "$APP_LOG" ] || die "还没有应用日志，先 scripts/dev.sh app"
    tail -n 100 -f "$APP_LOG"
  else
    $COMPOSE logs -f --tail=100
  fi
}

cmd_down() {
  ensure_env
  if app_alive; then
    info "停止应用 pid $(app_pid)"
    kill "$(app_pid)" 2>/dev/null || true
    rm -f "$APP_PID"
  fi
  info "停止容器（保留数据卷）"
  $COMPOSE down
}

cmd_reset() {
  ensure_env
  cat <<EOF
将删除以下内容，不可恢复：
  - 容器与网络
  - 数据卷 pgdata（rag 库全部数据）、objects（对象存储文件）
保留：.env、logs/
EOF
  printf '确认请输入 yes：'
  read -r answer
  [ "$answer" = "yes" ] || die "已取消"
  app_alive && kill "$(app_pid)" 2>/dev/null || true
  rm -f "$APP_PID"
  $COMPOSE down -v
  info "已重置。重新初始化：scripts/dev.sh up"
}

usage() {
  cat <<EOF
用法：scripts/dev.sh <命令>

  up             起 postgres + rustfs（等健康检查通过）
  app            本地起 rag-server，就绪后返回
  status         容器 / 应用 / pgvector 版本
  logs [svc]     跟随日志：postgres | rustfs | app，省略则全部
  down           停应用与容器，保留数据卷
  reset          停并删除数据卷（需输入 yes）
EOF
}

case "${1:-}" in
  up) cmd_up ;;
  app) cmd_app ;;
  status) cmd_status ;;
  logs) shift; cmd_logs "${1:-}" ;;
  down) cmd_down ;;
  reset) cmd_reset ;;
  *) usage; exit 1 ;;
esac