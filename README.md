# 통합 자동차 QMS (Quality Management System)

IATF 16949 / VDA 6.3 / 현대·기아 5-Star 품질 체계를 지원하는 통합 자동차 부품 품질관리 시스템.

- **백엔드**: Java 21 · Spring Boot 3.3 · Spring Security(JWT + RBAC) · JPA · Flyway · MySQL/MariaDB
- **프론트엔드**: 순수 HTML + CSS + Vanilla JS (빌드 도구 없음, 모듈별 폴더 구성)
- **배포**: Docker Compose (MariaDB + 백엔드 + Nginx) · `install.sh` 원커맨드 설치

> 현재 범위: **Phase 2 Core 4개 모듈(기준정보 · 문서관리 · 변경관리 · 연동)** 완전 구현,
> 나머지 14개 모듈은 `/status` 를 반환하는 스텁 상태(`verified:false`)입니다.
> 상세는 [`docs/modules.md`](docs/modules.md) 참고.

---

## 저장소 구조

```
.
├── backend/     Spring Boot 애플리케이션 (Gradle, 패키지 분리)
├── frontend/    순수 HTML/CSS/JS + Nginx Dockerfile
├── deploy/      docker-compose.yml, nginx.conf, install.sh, .env.example
└── docs/        아키텍처 · ERD · API 계약 · CSR 스키마 설계
```

---

## 빠른 시작 (리눅스 서버)

사전 요구: Docker Engine + Docker Compose plugin.

```bash
git clone <저장소-URL> qms && cd qms
./deploy/install.sh
```

`install.sh` 는 다음을 수행합니다.

1. Docker / Compose 설치 여부 확인
2. `deploy/.env` 가 없으면 `.env.example` 로 생성하고 **임의 비밀값(DB/JWT/관리자)을 자동 주입**
3. 이미지 빌드 후 스택 기동
4. 백엔드 헬스 대기 후 접속 정보 출력

설치 후:

| 항목 | URL |
|---|---|
| 웹 UI | `http://<서버IP>/` |
| Swagger UI | `http://<서버IP>/swagger-ui.html` |
| OpenAPI | `http://<서버IP>/v3/api-docs` |

최초 관리자 계정은 `deploy/.env` 의 `ADMIN_USERNAME` / `ADMIN_PASSWORD` 에서 확인합니다.

중지 / 재기동:

```bash
docker compose -f deploy/docker-compose.yml --env-file deploy/.env down
docker compose -f deploy/docker-compose.yml --env-file deploy/.env up -d
```

---

## Windows 단일 서버 (파일 DB, `windows-file-server` 브랜치)

Docker/DB 서버 없이 Windows 에서 Java 프로세스 하나로 실행하며 데이터는 `data\` 폴더의 파일로 저장됩니다.
`windows\install.ps1` → `windows\start.bat`. 자세한 내용은 [`docs/windows.md`](docs/windows.md).

---

## 로컬 테스트 (`Local` 브랜치, 서버 불필요)

> 이 브랜치(`windows-file-server`)에서는 mock 이 기본 꺼져 있어 `?demo=1` 을 붙여야 동작합니다.

백엔드·DB·Docker 없이 UI 전체 흐름을 확인할 수 있습니다. Python 3 만 있으면 됩니다.

```bash
./run-local.sh        # 기본 http://localhost:8000/ (포트 변경: ./run-local.sh 9000)
```

- 로그인 화면에서 **아무 아이디/비밀번호**나 입력하면 로그인됩니다.
- 모든 `/api` 호출은 `frontend/assets/js/demo.js` 의 인메모리 mock 이 처리하며, 새로고침하면 데이터가 초기화됩니다.
- 실제 백엔드를 붙여 확인하려면 주소 뒤에 `?demo=0`, 다시 mock 으로 돌리려면 `?demo=1` 을 붙입니다.

---

## 수동 설치 (install.sh 미사용)

```bash
cp deploy/.env.example deploy/.env
# deploy/.env 를 열어 DB_PASSWORD / DB_ROOT_PASSWORD / JWT_SECRET / ADMIN_PASSWORD 를 실제 값으로 교체
docker compose -f deploy/docker-compose.yml --env-file deploy/.env up -d --build
```

---

## 환경변수

`deploy/.env` 로만 주입합니다(비밀값은 소스/이미지에 저장하지 않음).

| 키 | 기본값 | 설명 |
|---|---|---|
| `DB_NAME` / `DB_USER` | `qms` / `qms` | 데이터베이스/계정명 |
| `DB_PASSWORD` | (필수) | 애플리케이션 DB 비밀번호 |
| `DB_ROOT_PASSWORD` | (필수) | MariaDB root 비밀번호 |
| `JWT_SECRET` | (필수) | JWT 서명 키, **최소 32바이트** |
| `JWT_TTL` | `28800` | 액세스 토큰 TTL(초, 기본 8h) |
| `ADMIN_USERNAME` / `ADMIN_PASSWORD` | `admin` / (필수) | 부팅 시 생성할 관리자 계정 |
| `INTEGRATION_WRITE_ENABLED` | `false` | **외부 시스템 쓰기 안전장치**(검증 전 비활성 유지) |
| `INTEGRATION_MODE` | `mock` | `mock` / `test` / `prod` |
| `HTTP_PORT` | `80` | Nginx 노출 포트 |

---

## 설계 원칙 (작업지시서 준수)

- 비밀번호·토큰·Secret 을 소스/로그/문서에 저장하지 않음 → 전량 환경변수 주입
- SAP/MES/ERP 운영 DB **직접 쓰기 금지** → `INTEGRATION_WRITE_ENABLED=false` 기본 + 어댑터 가드
- 모든 변경에 사용자·시각·변경 전후 값·사유를 Audit Trail 로 기록
- 실제 CSR/고객 매뉴얼 확인 전 OEM별 규칙을 확정 사실로 구현하지 않음 → [`docs/csr-schema.md`](docs/csr-schema.md) 참고(데이터 모델만, 규칙 비하드코딩)
- 검증되지 않은 기능은 **미검증(`verified:false`)** 으로 표시

---

## 문서

- [`docs/architecture.md`](docs/architecture.md) — 시스템 구성 · 레이어 · 보안
- [`docs/erd.md`](docs/erd.md) — 데이터 모델 / 테이블
- [`docs/api.md`](docs/api.md) — REST API 계약
- [`docs/modules.md`](docs/modules.md) — 18개 모듈 구현 현황
- [`docs/csr-schema.md`](docs/csr-schema.md) — CSR 규칙 스키마 설계(미하드코딩)
