# Windows 단일 서버 모드 (파일 DB)

Docker / MariaDB / Nginx 없이 **Windows 한 대에서 Java 프로세스 하나**로 웹 UI + API 를 서비스한다.
DB 는 H2 임베디드 **파일 DB**(MySQL 호환 모드)이며, Flyway 마이그레이션은 기존 MySQL 용 스크립트를 그대로 사용한다.

## 구성

```
windows/
├── install.ps1          최초 설치 (Java 확인, qms.env 생성, 빌드, 데이터 폴더 생성)
├── start.bat / start.ps1  서버 실행 (포그라운드)
├── install-service.ps1  부팅 시 자동 실행(예약 작업) 등록/해제
├── backup.ps1           data\db 백업(zip) / 복원
├── common.ps1           공통 함수
└── qms.env.example      설정 예시 (실제 설정 qms.env 는 .gitignore)
```

- Spring 프로파일 `windows` (`backend/src/main/resources/application-windows.yml`)가 H2 파일 DB 와 정적 프론트(`frontend/`) 서빙을 켠다.
- 프론트엔드 `demo.js`(mock)는 이 브랜치에서 **기본 꺼짐**이다. mock 으로 보려면 주소 뒤에 `?demo=1`.

## 데이터 저장 위치 (`QMS_DATA_DIR`, 기본 `<저장소>\data`)

| 경로 | 내용 |
|---|---|
| `data\db\qms.mv.db` | 전체 데이터(사용자·권한·기준정보·문서·변경·연동·감사 로그) |
| `data\logs\qms.log` | 애플리케이션 로그 |
| `data\backup\*.zip` | `backup.ps1` 결과 |

## 설치 / 실행

사전 요구: **JDK 21** (PATH 에 `java`).

```powershell
powershell -ExecutionPolicy Bypass -File windows\install.ps1
windows\start.bat                     # http://localhost:8080/
# 부팅 시 자동 실행 (관리자 PowerShell)
powershell -ExecutionPolicy Bypass -File windows\install-service.ps1
```

최초 관리자 계정은 `windows\qms.env` 의 `ADMIN_USERNAME` / `ADMIN_PASSWORD`. Windows 방화벽에서 `SERVER_PORT`(기본 8080) 인바운드를 허용해야 다른 PC 에서 접속할 수 있다.

## 백업 / 복원

```powershell
powershell -ExecutionPolicy Bypass -File windows\backup.ps1
powershell -ExecutionPolicy Bypass -File windows\backup.ps1 -Restore D:\QMS\data\backup\qms-20260101-090000.zip
```

## 제약 / 주의

- H2 파일 DB 는 **프로세스 하나만** 열 수 있다(서버 이중 실행 금지). 다중 서버·대용량 동시 접속이 필요하면 기존 Docker + MariaDB 구성을 쓴다.
- `DB_USER`/`DB_PASSWORD` 는 DB 최초 생성 시 확정되므로 이후 변경하지 않는다.
- 이 모드는 `install.sh`(Linux/Docker) 경로와 독립이며, 기본 프로파일(MySQL) 동작은 바꾸지 않는다.
