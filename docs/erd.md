# 데이터 모델 (ERD)

스키마는 Flyway 마이그레이션(`backend/src/main/resources/db/migration`)이 소유합니다.
아래는 마이그레이션 V1~V6 에 정의된 실제 테이블 목록입니다.

## V1 — 인증 · RBAC · 감사

| 테이블 | 용도 |
|---|---|
| `users` | 사용자 계정(로그인 ID, 비밀번호 해시, 표시명, 활성여부) |
| `roles` | 역할(`ROLE_ADMIN` / `ROLE_QUALITY` / `ROLE_ENGINEER` / `ROLE_VIEWER`) |
| `permissions` | 권한(`module:action` 코드) |
| `user_roles` | 사용자–역할 N:M |
| `role_permissions` | 역할–권한 N:M |
| `audit_log` | 변경 감사 이력(행위자·시각·대상·전후값·사유) |

## V2 — 기준정보(Master Data)

| 테이블 | 용도 |
|---|---|
| `product` | 내부 제품/부품 마스터 |
| `customer` | 고객(OEM) |
| `customer_part` | 고객 품번(고객별 부품 식별) |
| `part_revision` | 품번 리비전 이력 |
| `part_relation` | 부품 간 관계(상위/하위, 대체 등 패턴 A/B/C/D) |

> 복사 금지 원칙: 동일 데이터를 모듈 간 복제하지 않고 관계로 참조합니다.

## V3 — 문서관리(DMS)

| 테이블 | 용도 |
|---|---|
| `document` | 문서 헤더(문서번호, 분류) |
| `document_revision` | 문서 리비전(상태 전이 대상) |
| `document_applicability` | 문서–고객품번 적용 범위 |
| `approval` | 승인 이력 |

## V4 — 변경관리(ECM)

| 테이블 | 용도 |
|---|---|
| `change_event` | 변경 요청/이벤트(9단계 워크플로 상태) |
| `change_transition` | 상태 전이 이력 |
| `effectivity` | 적용 시점(effectivity: date/serial/lot) |
| `change_affected_part` | 변경 영향 품번 |

## V5 — 연동(Integration)

| 테이블 | 용도 |
|---|---|
| `integration_job` | pull/push 작업(멱등 키, 상태) |
| `integration_log` | 연동 실행 로그 |
| `integration_error_queue` | 실패 격리 큐(재시도 대상) |

## V6 — Seed

역할 4종, 권한 11종, 역할–권한 매핑을 삽입합니다.
관리자 계정은 SQL이 아니라 애플리케이션 부팅 시 환경변수 기반으로 생성합니다(비밀번호 해시 비하드코딩).

## 관계 요약

```
users ─< user_roles >─ roles ─< role_permissions >─ permissions

customer ─< customer_part ─< part_revision
product  ─< part_relation (self, 패턴 A/B/C/D)

document ─< document_revision ─< approval
document ─< document_applicability >─ customer_part

change_event ─< change_transition
change_event ─< change_affected_part >─ customer_part
change_event ─< effectivity

integration_job ─< integration_log
integration_job ─< integration_error_queue
```
