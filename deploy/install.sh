#!/usr/bin/env bash
#
# 통합 자동차 QMS 설치 스크립트 (리눅스 서버)
# git clone 후 저장소 루트에서 실행: ./deploy/install.sh
#
# 수행 내용:
#   1) docker / docker compose 존재 확인
#   2) deploy/.env 가 없으면 .env.example 로 생성하고 안전한 임의 비밀값 자동 주입
#   3) 이미지 빌드 + 스택 기동
#   4) 백엔드 헬스 대기 후 접속 정보 출력
#
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ENV_FILE="${SCRIPT_DIR}/.env"
ENV_EXAMPLE="${SCRIPT_DIR}/.env.example"
COMPOSE_FILE="${SCRIPT_DIR}/docker-compose.yml"

log()  { printf '\033[0;32m[install]\033[0m %s\n' "$*"; }
warn() { printf '\033[0;33m[install]\033[0m %s\n' "$*"; }
err()  { printf '\033[0;31m[install]\033[0m %s\n' "$*" >&2; }

if docker compose version >/dev/null 2>&1; then
  COMPOSE="docker compose"
elif command -v docker-compose >/dev/null 2>&1; then
  COMPOSE="docker-compose"
else
  err "docker compose 를 찾을 수 없습니다. Docker Engine + Compose plugin 을 먼저 설치하세요."
  exit 1
fi

if ! docker info >/dev/null 2>&1; then
  err "docker 데몬에 접근할 수 없습니다. 권한(docker 그룹) 또는 데몬 상태를 확인하세요."
  exit 1
fi

rand() {
  # URL-safe, base64 패딩 제거
  openssl rand -base64 "${1:-32}" 2>/dev/null | tr -d '\n=+/' | cut -c1-"${2:-32}"
}

if [[ -f "${ENV_FILE}" ]]; then
  log ".env 가 이미 존재합니다. 기존 값을 사용합니다."
else
  log ".env 가 없어 .env.example 로부터 생성하고 임의 비밀값을 주입합니다."
  cp "${ENV_EXAMPLE}" "${ENV_FILE}"

  DB_PW="$(rand 48 32)"
  ROOT_PW="$(rand 48 32)"
  JWT="$(openssl rand -base64 48 2>/dev/null | tr -d '\n')"
  ADMIN_PW="$(rand 24 16)"

  # macOS/BSD sed 호환을 피하기 위해 임시파일 치환 방식 사용
  python3 - "${ENV_FILE}" "${DB_PW}" "${ROOT_PW}" "${JWT}" "${ADMIN_PW}" <<'PY'
import sys
path, db, root, jwt, admin = sys.argv[1:6]
repl = {
    "DB_PASSWORD": db,
    "DB_ROOT_PASSWORD": root,
    "JWT_SECRET": jwt,
    "ADMIN_PASSWORD": admin,
}
out = []
for line in open(path, encoding="utf-8"):
    key = line.split("=", 1)[0].strip()
    if key in repl:
        out.append(f"{key}={repl[key]}\n")
    else:
        out.append(line)
open(path, "w", encoding="utf-8").writelines(out)
PY
  chmod 600 "${ENV_FILE}"
  warn "생성된 관리자 비밀번호는 deploy/.env 의 ADMIN_PASSWORD 에서 확인하세요."
fi

log "이미지를 빌드합니다 (최초 실행은 수 분 소요)..."
${COMPOSE} -f "${COMPOSE_FILE}" --env-file "${ENV_FILE}" build

log "스택을 기동합니다..."
${COMPOSE} -f "${COMPOSE_FILE}" --env-file "${ENV_FILE}" up -d

HTTP_PORT="$(grep -E '^HTTP_PORT=' "${ENV_FILE}" | cut -d= -f2 | tr -d '[:space:]')"
HTTP_PORT="${HTTP_PORT:-80}"

log "백엔드 기동을 대기합니다..."
for i in $(seq 1 60); do
  if curl -fsS "http://localhost:${HTTP_PORT}/api/auth/me" -o /dev/null 2>&1 \
     || [[ "$(curl -s -o /dev/null -w '%{http_code}' "http://localhost:${HTTP_PORT}/api/auth/me" 2>/dev/null)" =~ ^(401|403|200)$ ]]; then
    log "백엔드 응답 확인."
    break
  fi
  sleep 3
  [[ "${i}" -eq 60 ]] && warn "헬스 확인 타임아웃. 'docker compose logs backend' 로 상태를 확인하세요."
done

log "설치 완료."
log "  웹 UI   : http://<서버IP>:${HTTP_PORT}/"
log "  Swagger : http://<서버IP>:${HTTP_PORT}/swagger-ui.html"
log "  관리자 계정은 deploy/.env (ADMIN_USERNAME / ADMIN_PASSWORD) 참고"
log "중지: ${COMPOSE} -f deploy/docker-compose.yml --env-file deploy/.env down"
