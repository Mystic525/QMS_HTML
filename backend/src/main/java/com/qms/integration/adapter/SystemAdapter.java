package com.qms.integration.adapter;

import java.util.List;
import java.util.Map;

/**
 * 외부 시스템 연동 어댑터 인터페이스.
 * 원칙:
 *  - 운영 DB 직접 쓰기 금지. 공식 API/BAPI/RFC/OData 또는 승인된 인터페이스만 사용.
 *  - 외부 쓰기(push)는 승인/테스트 검증 전까지 비활성(설정으로 강제).
 *  - 구현체: SapAdapter, MesAdapter, ErpAdapter (현재는 mock).
 */
public interface SystemAdapter {

    /** 시스템 식별자 (SAP / MES / ERP). */
    String systemCode();

    /**
     * 외부 -> QMS 데이터 조회(pull). 읽기 전용.
     *
     * @param entity 조회 대상 엔티티(Material, BOM, InspectionLot, ...)
     * @param params 조회 파라미터
     * @return 외부 시스템 레코드 목록
     */
    List<Map<String, Object>> pull(String entity, Map<String, Object> params);

    /**
     * QMS -> 외부 데이터 전송(push). 승인된 변경 상태/검사기준 배포 등.
     * 설정상 외부 쓰기가 비활성이면 구현체에서 거부해야 한다.
     *
     * @param entity  전송 대상 엔티티
     * @param payload 전송 데이터
     * @return 처리 결과(멱등키, 상태 등)
     */
    Map<String, Object> push(String entity, Map<String, Object> payload);
}
