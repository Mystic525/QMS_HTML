# CODEX 작업 지시서 — 통합 자동차 QMS 및 SAP/MES/ERP 연동

## 목표
HTML 기반 모듈형 QMS를 설계·개발한다. IATF 16949, VDA 6.3, 현대기아 품질5스타 및 고객별 CSR을 지원한다. OEM별 요구사항은 하드코딩하지 않고 버전 관리 가능한 Rule/Template으로 구성한다. SAP/MES/ERP는 별도 Integration Layer와 Adapter로 연동한다.

## 개발 원칙
1. 먼저 저장소 구조, 기술스택, 실행법, DB, 인증/권한, 테스트를 조사한다. 기존 기능을 불필요하게 재작성하지 않는다.
2. 작업 전 간단한 계획을 제시한다. 불확실한 사항은 임의 확정하지 말고 `TODO/ASSUMPTION`으로 기록한다.
3. 내부 영구 ID를 사용한다. 고객 품번·Rev/Index·EO/ECN 번호는 별도 엔티티로 관리한다.
4. SAP/MES/ERP 운영 DB 직접 쓰기를 금지한다. 공식 API/BAPI/RFC/OData 또는 승인된 인터페이스를 우선 사용한다.
5. 비밀번호, 토큰, API Secret을 소스/로그/문서에 저장하지 않는다. 환경변수 또는 Secret Manager를 사용한다.
6. 모든 변경은 사용자·시각·변경 전후 값·사유를 Audit Trail로 남긴다. 승인 기록은 덮어쓰지 않고 버전으로 보존한다.
7. 실제 CSR/고객 매뉴얼 확인 전 OEM별 규칙을 확정 사실로 구현하지 않는다.
8. 작은 단위로 구현하고 테스트 결과를 보고한다. 토큰 절약을 위해 전체 파일 반복 출력 대신 변경 요약을 제시한다.

## 핵심 데이터 모델
- `Product`: 내부 영구 제품/부품 ID
- `CustomerPart`: 고객별 품번 매핑
- `PartRevision`: Rev/Index/Version
- `PartRelation`: 구품번↔신품번(predecessor/successor), 변경 근거
- `ChangeEvent`: EO/ECN/4M/EWO/PCR
- `Effectivity`: 적용 일자, 공장, 라인, LOT, Serial
- `CustomerRequirement`: CSR/규격/버전/유효기간
- `Document`, `DocumentRevision`, `DocumentApplicability`, `Approval`, `Distribution`
- `ProcessVersion`, `ProcessStep`, `PFMEA`, `ControlPlan`, `WorkInstruction`, `InspectionStandard`
- `InspectionResult`, `SPC`, `MSA`, `NCR`, `CAPA/8D`, `CustomerClaim`
- `Supplier`, `Audit`, `AuditFinding`, `Evidence`, `IntegrationJob`, `IntegrationLog`

## 품번·변경 처리
고객별 Rule로 다음 패턴을 지원한다.
- A: 동일 품번 + Rev/Index 증가
- B: 변경 시 신규 품번 생성 + 구품번 관계 연결
- C: 품번과 Rev 동시 변경
- D: 하나의 내부 Product에 여러 고객 품번 매핑

신규 품번 생성 시 과거 데이터를 무조건 복사하지 않는다. 원본 이력을 보존하고 문서/공정/FMEA/CP/검사기준의 승계 여부와 적용 범위를 기록한다.
변경 Workflow: 요청 → 유형/영향 판정 → FMEA/CP/표준/검사 영향평가 → PPAP/PPA/ISIR 필요성 판정 → 고객/사내 승인 → Effectivity → 배포 → 초기유동/검증 → 종료.

## 모듈
1. 기준정보/품번/Rev
2. CSR/고객요구사항
3. 문서관리(DMS)
4. Change/EO/ECN/4M
5. APQP/NPI/PPAP/PPA/ISIR
6. Process Flow
7. DFMEA/PFMEA
8. Control Plan
9. 작업표준/검사기준
10. 검사/SPC/MSA/측정기 교정
11. 부적합/NCR/MRB
12. 8D/CAPA
13. 고객 Claim
14. 협력사 품질
15. Audit(IATF, VDA 6.3, HKMC 5-Star 등)
16. KPI/Dashboard
17. 권한/전자결재/알림
18. Integration Center(SAP/MES/ERP)

## 모듈 연계
CSR → 기준정보/변경/APQP → Process Flow → PFMEA → Control Plan → 작업표준·검사기준 → 생산/검사/SPC → NCR → 8D/CAPA → PFMEA·CP·표준 개정.
Audit는 요구사항·문서·기록·실적을 Evidence로 연결한다. 텍스트 검색만 사용하지 말고 명시적 ID/관계 테이블로 연결한다.

## SAP/MES/ERP Integration Layer
시스템별 Adapter를 분리한다: SAP Adapter, MES Adapter, ERP Adapter. 향후 OEM Portal/File Adapter를 추가할 수 있게 한다.

각 인터페이스 명세 필드:
`source_system`, `target_system`, `direction`, `entity`, `field_mapping`, `trigger/schedule`, `auth_method`, `idempotency_key`, `retry_policy`, `timeout`, `error_queue`, `audit_log`, `owner`.

연동 후보(실제 제공 여부 확인 후 확정):
- SAP → QMS: 자재/품번, BOM, Routing, Vendor, 변경번호, 검사계획/Inspection Lot/검사결과
- MES → QMS: 작업지시, LOT/Serial, 공정, 설비, 생산실적, 불량/재작업/폐기, 검사결과, 공정조건
- ERP → QMS: 공급업체, 구매오더, 입고/재고/출하/비용
- QMS → SAP/MES/ERP: 승인된 변경 상태, 검사 요구사항/기준 배포 요청 등. 외부 시스템 쓰기는 승인 및 테스트 환경 검증 전 비활성화한다.

필수 안전장치: 운영 DB 직접 수정 금지, 읽기/쓰기 권한 분리, 테스트 환경 우선, 중복 수신 방지, 재시도 및 오류 큐, 스키마/코드/단위/날짜 검증, 수동 재처리, Secret 미로그, 추적 ID, 사용자 승인 없는 자동 품번 생성/생산 차단 금지.

## 단계별 실행
**Phase 0 — Discovery:** 저장소/기술스택/DB/테스트/기존 기능을 조사하고 요약한다. 대규모 코드 수정은 하지 않는다.
**Phase 1 — Design:** ERD, 메뉴, 권한, 상태 전이, API 계약, CSR Rule schema, Integration Mapping을 설계한다. 연동정보가 없으면 mock adapter를 사용한다.
**Phase 2 — Core:** 기준정보, 품번/Rev/PartRelation, 문서 버전/적용성, Change Workflow, Audit Trail.
**Phase 3 — Quality Loop:** Process Flow, PFMEA, CP, 표준, 검사, NCR, 8D/CAPA 연동.
**Phase 4 — Integration:** mock → 테스트 환경 → 승인된 운영 연결 순으로 진행.
**Phase 5 — Audit/KPI:** CSR Requirement Matrix, Audit Evidence, VDA 6.3/HKMC 평가 및 KPI 연동.

## 완료 기준
- Rev 방식과 신규 품번 방식 모두 이력 손실 없이 처리
- LOT/Serial 기준으로 품번·Rev·공정·FMEA·CP·검사기준 역추적
- 변경 영향 문서/공정/검사기준 조회
- CSR 버전/유효기간 및 요구사항→모듈→Evidence 추적
- Integration의 성공/실패/재시도/중복/수동 재처리 검증
- 자동/수동 테스트 결과 문서화
- 고객 문서나 사내 인터페이스 사양으로 검증되지 않은 기능은 “미검증” 표시

## CODEX 응답 형식
매 작업마다 간결하게 보고한다.
1. 확인한 기존 구조
2. 변경 파일
3. 구현 내용
4. 테스트 명령/결과
5. 미확정 사항/다음 단계

불필요한 프레임워크 교체, 광범위한 리팩터링, 반복 설명, 전체 파일 재출력을 피한다.
