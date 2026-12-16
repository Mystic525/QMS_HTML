# 모듈 구현 현황

총 18개 모듈 중 Phase 2 Core 4개(+ Integration) + Phase 3 품질 루프 3개는 완전 구현, 나머지 11개는 스텁입니다.
스텁은 `GET /api/{module}/status` 에서 `verified:false` 를 반환합니다.
(작업지시서 원칙: 검증되지 않은 기능은 '미검증'으로 표시)

## 완전 구현

| 모듈 | 경로 | 핵심 기능 |
|---|---|---|
| 인증/RBAC | `/api/auth` | JWT 로그인, 권한 조회, 부팅 admin seed |
| 기준정보 | `/api/masterdata` | 제품/고객/고객품번/리비전/부품관계(패턴 A~D), Audit 기록 |
| 문서관리(DMS) | `/api/documents` | 문서/리비전/적용범위, 상태 전이 규칙, 승인 권한 |
| 변경관리(ECM) | `/api/changes` | 9단계 워크플로, 영향도/PPAP, effectivity, 전이 이력 |
| 연동 | `/api/integration` | mock SAP/MES/ERP 어댑터, pull/push, 멱등·재시도·오류큐 |
| 감사 | `/api/audit` | 변경 이력 조회 |
| 공정흐름도 | `/api/process-flow` | 고객품번 단위 공정버전·공정스텝, DRAFT→UNDER_REVIEW→APPROVED→RELEASED→OBSOLETE 전이, Audit 기록 |
| PFMEA | `/api/fmea` | 공정버전 단위 PFMEA·항목(실패모드/영향/원인/현관리), RPN(심각도×발생도×검출도) 서버 계산, 상위 리스크 조회, 개선조치 상태 갱신 |
| 관리계획서 | `/api/control-plan` | 공정버전 단위 관리계획서·관리항목(관리특성/규격/관리방법/주기/대응계획), 공정스텝 FK 참조 무결성 검증 |

## 스텁 (Phase 3+ 예정)

다음 11개는 컨트롤러 + `/status` 만 존재하며 비즈니스 로직은 미구현입니다.

| 모듈 | 경로 |
|---|---|
| CSR 관리 | `/api/csr` |
| APQP | `/api/apqp` |
| 작업표준 | `/api/work-standard` |
| 검사 | `/api/inspection` |
| 부적합(NCR) | `/api/ncr` |
| CAPA/8D | `/api/capa-8d` |
| 클레임 | `/api/claim` |
| 심사(Audit) | `/api/audit-module` |
| KPI | `/api/kpi` |
| 알림 | `/api/notification` |
| 협력사 | `/api/supplier` |

> 스텁은 의도적으로 로직 없이 남겨두었습니다. 실제 고객 규칙/사양 확정 전
> 임의 구현을 하지 않는다는 원칙에 따른 것입니다.
