# 아키텍처

## 구성도

```
[브라우저]
   │  http (80)
   ▼
[Nginx]  ── 정적(HTML/CSS/JS) 서빙
   │  /api, /swagger-ui, /v3/api-docs → 프록시
   ▼
[Spring Boot 백엔드] (8080)
   │  JDBC
   ▼
[MariaDB] (3306)
```

세 컨테이너는 `qms_net` 브리지 네트워크로 연결되며, 외부에는 Nginx(80)만 노출됩니다.
백엔드와 DB 포트는 공개하지 않습니다(DB는 compose 내부에서만 접근).

## 백엔드 레이어

```
com.qms
├── common/           공통 기반(횡단 관심사)
│   ├── config        SecurityConfig, OpenApiConfig
│   ├── security      JWT 발급/검증 필터, SecurityUtil
│   ├── audit         AuditLog 엔티티 + AuditService(변경 이력)
│   ├── exception     GlobalExceptionHandler + 비즈니스 예외
│   ├── web           ApiResponse 래퍼, TraceIdFilter
│   └── entity        BaseEntity(생성/수정 감사 필드)
├── modules/          업무 모듈(기준정보/문서/변경 + 14개 스텁)
└── integration/      외부 시스템 어댑터(mock) + 작업/오류큐
```

레이어 규칙: `Controller → Service → Repository(JPA)`.
스키마는 **Flyway 가 소유**하며 JPA `ddl-auto=validate`(자동 DDL 금지, 이력 보존 원칙).

## 보안

- **인증**: 자체 JWT. `POST /api/auth/login` 으로 액세스 토큰 발급, 이후 `Authorization: Bearer <token>`.
- **인가**: RBAC.   `@EnableMethodSecurity` + `@PreAuthorize` 로 메서드 단위 권한 검사.
  권한 코드는 `module:action` 형태(예: `document:approve`).
- **세션리스**: 서버 세션 미사용(STATELESS).
- **Secret**: JWT 시크릿/DB 비밀번호/관리자 비밀번호는 전량 환경변수. 소스·마이그레이션에 미저장.

## 관측성

- `TraceIdFilter` 가 요청별 trace id 를 부여하고 응답 헤더/로그에 전파.
- 모든 쓰기성 업무 동작은 `AuditService` 를 통해 `audit_log` 에 사용자·시각·전후값·사유를 기록.

## 외부 연동 안전장치

- `AbstractSystemAdapter` 는 `external-write-enabled=false` 인 동안 외부 쓰기를 차단.
- 기본 모드 `mock`. SAP/MES/ERP 운영 DB 직접 쓰기는 구현/활성화하지 않음.
- 연동은 pull/push 작업 단위로 멱등 처리하고 실패 시 `integration_error_queue` 로 격리 후 재시도.
