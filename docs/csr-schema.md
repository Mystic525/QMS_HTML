# CSR 규칙 스키마 설계 (미하드코딩)

## 배경

CSR(Customer Specific Requirements)은 OEM별로 다릅니다. 현대·기아, 북미 OEM,
유럽 OEM 각각 문서 승인 단계·PPAP 레벨·변경 통지 리드타임·라벨링 규칙 등이 다릅니다.

**작업지시서 원칙**: 실제 CSR/고객 매뉴얼로 확인되기 전에는 OEM별 규칙을 확정 사실로
구현하지 않습니다. 따라서 본 시스템은 규칙 값을 코드에 하드코딩하지 않고,
**규칙을 담을 데이터 구조만** 설계해 두고 비워 둡니다.

## 설계 방향

규칙은 코드가 아니라 **데이터(설정)** 로 표현합니다. 고객 매뉴얼이 확정되면
관리자 화면/시드로 규칙 레코드를 채우는 방식이며, 값이 비어 있으면 기본(중립) 동작을 따릅니다.

### 제안 테이블 (향후 마이그레이션)

```
csr_ruleset
  id, customer_id(FK customer), code, name, effective_from, status, source_ref
  -- source_ref: 근거가 된 고객 문서/매뉴얼 식별자 (검증 추적용)

csr_rule
  id, ruleset_id(FK), domain, key, value_json, mandatory, note
  -- domain: document | change | ppap | labeling | notification ...
  -- key/value_json: 규칙의 파라미터 (예: {"ppap_level": 3})
```

### 핵심 원칙

1. **출처 추적**: 모든 `csr_ruleset` 은 `source_ref`(고객 문서 식별자)를 가집니다.
   출처 없는 규칙은 '미검증'으로 취급합니다.
2. **기본은 비활성**: 규칙이 없으면 OEM 특례 없이 중립 로직으로 동작합니다.
3. **규칙은 데이터**: 분기 로직을 코드에 심지 않고, 서비스가 런타임에 규칙을 조회해 적용합니다.
4. **검증 플래그**: 규칙셋에 검증 상태를 두어, 미검증 규칙은 UI에서 '미검증' 배지로 노출합니다.

## 현재 상태

- `csr_ruleset` / `csr_rule` 테이블: **미생성** (고객 매뉴얼 확정 후 추가)
- `/api/csr` 컨트롤러: 스텁(`verified:false`)
- OEM별 하드코딩 규칙: **없음** (의도된 비구현)

## 확정 필요 사항 (사용자 확인 요청 대상)

실제 구현 착수 전 다음이 필요합니다.

- 대상 OEM 목록과 각 CSR 문서(버전 포함)
- 규칙 도메인 우선순위(문서 승인 / 변경 통지 / PPAP / 라벨링 중 무엇부터)
- 규칙 관리 주체(관리자 UI vs 시드 파일)
