#!/usr/bin/env bash
# 서버(백엔드/DB/Docker) 없이 프론트엔드만 로컬에서 실행한다.
# 모든 /api 호출은 frontend/assets/js/demo.js 의 인메모리 mock 이 처리한다.
# 사용: ./run-local.sh [포트]   →   http://localhost:8000/  (아무 아이디/비밀번호로 로그인)
set -euo pipefail
PORT="${1:-8000}"
cd "$(dirname "$0")/frontend"
echo "QMS 로컬 모드: http://localhost:${PORT}/  (종료: Ctrl+C)"
exec python3 -B -m http.server "$PORT"
