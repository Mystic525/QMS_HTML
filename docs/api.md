# REST API 계약

- Base URL: `/api`
- 인증: `Authorization: Bearer <accessToken>` (로그인 제외)
- 응답 포맷: 공통 `ApiResponse` 래퍼(`success`, `data`, `error`, `traceId`)
- 전체 스펙은 기동 후 `http://<서버>/swagger-ui.html` (OpenAPI) 에서 확인

아래는 실제 컨트롤러 매핑에서 추출한 엔드포인트입니다.

## 인증 — `/api/auth`

| 메서드 | 경로 | 설명 | 권한 |
|---|---|---|---|
| POST | `/api/auth/login` | 로그인, JWT 발급 | 공개 |
| GET | `/api/auth/me` | 현재 사용자/권한 조회 | 인증 |

## 기준정보 — `/api/masterdata`

| 메서드 | 경로 | 설명 |
|---|---|---|
| GET | `/api/masterdata/products` | 제품 목록 |
| GET | `/api/masterdata/products/{id}` | 제품 상세 |
| POST | `/api/masterdata/products` | 제품 등록 |
| PUT | `/api/masterdata/products/{id}` | 제품 수정 |
| GET | `/api/masterdata/products/{productId}/parts` | 제품의 부품 |
| POST | `/api/masterdata/parts` | 부품 등록 |
| GET | `/api/masterdata/parts/{partId}/revisions` | 부품 리비전 |
| POST | `/api/masterdata/revisions` | 리비전 등록 |
| POST | `/api/masterdata/relations` | 부품 관계 등록 |
| GET | `/api/masterdata/parts/{partId}/relations` | 부품 관계 조회 |
| GET | `/api/masterdata/customers` | 고객 목록 |
| POST | `/api/masterdata/customers` | 고객 등록 |

쓰기 작업은 `masterdata:write`, 조회는 `masterdata:read` 권한.

## 문서관리 — `/api/documents`

| 메서드 | 경로 | 설명 |
|---|---|---|
| GET | `/api/documents` | 문서 목록 |
| POST | `/api/documents` | 문서 등록 |
| GET | `/api/documents/{documentId}/revisions` | 리비전 목록 |
| POST | `/api/documents/revisions` | 리비전 등록 |
| POST | `/api/documents/revisions/{revisionId}/transit` | 상태 전이(승인 포함) |
| POST | `/api/documents/applicability` | 적용 범위 등록 |
| GET | `/api/documents/revisions/{revisionId}/applicability` | 적용 범위 조회 |
| GET | `/api/documents/for-part/{customerPartId}` | 품번별 적용 문서 |

승인성 전이는 `document:approve` 권한(`@PreAuthorize`).

## 변경관리 — `/api/changes`

| 메서드 | 경로 | 설명 |
|---|---|---|
| GET | `/api/changes` | 변경 목록 |
| GET | `/api/changes/{id}` | 변경 상세 |
| POST | `/api/changes` | 변경 등록 |
| PUT | `/api/changes/{id}/impact` | 영향도 평가 |
| PUT | `/api/changes/{id}/ppap` | PPAP 정보 |
| POST | `/api/changes/{id}/transit` | 상태 전이(9단계 워크플로) |
| GET | `/api/changes/{id}/history` | 전이 이력 |
| POST | `/api/changes/{id}/effectivity` | effectivity 등록 |
| GET | `/api/changes/{id}/effectivity` | effectivity 조회 |

## 연동 — `/api/integration`

| 메서드 | 경로 | 설명 |
|---|---|---|
| GET | `/api/integration/systems` | 등록 어댑터(mock SAP/MES/ERP) |
| POST | `/api/integration/pull` | 외부→내부 수집 |
| POST | `/api/integration/push` | 내부→외부 전송(쓰기는 안전장치로 차단) |
| POST | `/api/integration/jobs/{jobId}/retry` | 실패 작업 재시도 |
| GET | `/api/integration/error-queue` | 오류 큐 조회 |

조회 `integration:read`, 실행 `integration:run`.
외부 쓰기는 `INTEGRATION_WRITE_ENABLED=true` 이전까지 어댑터에서 거부됩니다.

## 감사 — `/api/audit`

| 메서드 | 경로 | 설명 |
|---|---|---|
| GET | `/api/audit` | 감사 이력 조회(필터) |

## 스텁 모듈 — `/api/{module}/status`

아래 14개 모듈은 현재 스텁이며 `GET /status` 가 `verified:false` 를 반환합니다.
`csr, apqp, process-flow, fmea, control-plan, work-standard, inspection, ncr, capa-8d, claim, audit-module, kpi, notification, supplier`
