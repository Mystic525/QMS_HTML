-- =====================================================================
-- V4: 변경관리 - ChangeEvent(EO/ECN/4M/EWO/PCR) + Effectivity
-- Workflow: 요청 -> 유형/영향 판정 -> 영향평가 -> PPAP/ISIR 판정
--           -> 승인 -> Effectivity -> 배포 -> 초기유동/검증 -> 종료
-- =====================================================================

CREATE TABLE change_event (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    change_no       VARCHAR(100) NOT NULL,     -- 내부 변경번호(영구)
    change_type     VARCHAR(30)  NOT NULL,     -- EO/ECN/4M/EWO/PCR
    title           VARCHAR(300) NOT NULL,
    description     VARCHAR(2000),
    -- 상태 전이(Workflow)
    -- REQUESTED -> CLASSIFIED -> IMPACT_ASSESSED -> PPAP_DECIDED
    --           -> APPROVED -> EFFECTIVE -> DISTRIBUTED -> VERIFYING -> CLOSED
    -- (REJECTED 로 종료 가능)
    status          VARCHAR(30)  NOT NULL DEFAULT 'REQUESTED',
    -- 품번 변경 패턴 판정: A/B/C/D
    change_pattern  VARCHAR(10),
    -- 영향평가 플래그
    impact_document     BOOLEAN NOT NULL DEFAULT FALSE,
    impact_process      BOOLEAN NOT NULL DEFAULT FALSE,
    impact_fmea         BOOLEAN NOT NULL DEFAULT FALSE,
    impact_control_plan BOOLEAN NOT NULL DEFAULT FALSE,
    impact_inspection   BOOLEAN NOT NULL DEFAULT FALSE,
    -- PPAP/PPA/ISIR 필요성
    requires_ppap   BOOLEAN,
    requires_isir   BOOLEAN,
    requires_ppa    BOOLEAN,
    -- 대상 제품(선택)
    product_id      BIGINT,
    requested_by    VARCHAR(100),
    requested_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    closed_at       TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_change_no UNIQUE (change_no),
    CONSTRAINT fk_change_product FOREIGN KEY (product_id) REFERENCES product (id)
);
CREATE INDEX idx_change_status ON change_event (status);
CREATE INDEX idx_change_type   ON change_event (change_type);

-- 변경 상태 전이 이력(감사용, 덮어쓰기 금지)
CREATE TABLE change_transition (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    change_event_id BIGINT       NOT NULL,
    from_status     VARCHAR(30),
    to_status       VARCHAR(30)  NOT NULL,
    actor           VARCHAR(100),
    comment         VARCHAR(1000),
    occurred_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_ct_change FOREIGN KEY (change_event_id) REFERENCES change_event (id)
);
CREATE INDEX idx_ct_change ON change_transition (change_event_id);

-- 적용(Effectivity): 적용일/공장/라인/LOT/Serial
CREATE TABLE effectivity (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    change_event_id BIGINT       NOT NULL,
    effective_date  DATE,
    plant           VARCHAR(100),
    line            VARCHAR(100),
    lot_no          VARCHAR(100),
    serial_from     VARCHAR(100),
    serial_to       VARCHAR(100),
    note            VARCHAR(500),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_eff_change FOREIGN KEY (change_event_id) REFERENCES change_event (id)
);
CREATE INDEX idx_eff_change ON effectivity (change_event_id);

-- 변경이 영향을 주는 대상 품번(다대다)
CREATE TABLE change_affected_part (
    change_event_id  BIGINT NOT NULL,
    customer_part_id BIGINT NOT NULL,
    PRIMARY KEY (change_event_id, customer_part_id),
    CONSTRAINT fk_cap_change FOREIGN KEY (change_event_id)  REFERENCES change_event (id),
    CONSTRAINT fk_cap_part   FOREIGN KEY (customer_part_id) REFERENCES customer_part (id)
);
