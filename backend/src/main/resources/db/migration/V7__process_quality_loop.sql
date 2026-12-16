-- =====================================================================
-- V7: Phase 3 Quality Loop 시작 — 공정흐름도(Process Flow) / PFMEA / 관리계획서(Control Plan)
-- 원칙: 버전 보존(덮어쓰기 금지), 상태 전이 DRAFT->UNDER_REVIEW->APPROVED->RELEASED->OBSOLETE,
--       모든 연결은 명시적 ID/FK 관계(텍스트 검색 금지).
-- 모듈 연계: CustomerPart -> ProcessVersion -> ProcessStep -> PFMEA/ControlPlan(Item 이 Step 참조)
-- =====================================================================

-- ---------- 공정흐름도 버전 ----------
CREATE TABLE process_version (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    customer_part_id BIGINT     NOT NULL,
    version        VARCHAR(50)  NOT NULL,
    rev_index      INT          NOT NULL DEFAULT 1,
    status         VARCHAR(30)  NOT NULL DEFAULT 'DRAFT',
    change_reason  VARCHAR(1000),
    effective_from DATE,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by     VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT fk_pv_customer_part FOREIGN KEY (customer_part_id) REFERENCES customer_part (id),
    CONSTRAINT uq_process_version UNIQUE (customer_part_id, version)
);
CREATE INDEX idx_pv_customer_part ON process_version (customer_part_id);

-- ---------- 공정흐름도 단계(공정 스텝) ----------
CREATE TABLE process_step (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    process_version_id BIGINT      NOT NULL,
    step_no            INT          NOT NULL,
    step_name          VARCHAR(300) NOT NULL,
    step_type          VARCHAR(50),           -- INCOMING/MACHINING/ASSEMBLY/INSPECTION/PACKING/OUTGOING ...
    equipment          VARCHAR(200),
    description        VARCHAR(1000),
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by         VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT fk_pstep_version FOREIGN KEY (process_version_id) REFERENCES process_version (id),
    CONSTRAINT uq_process_step UNIQUE (process_version_id, step_no)
);
CREATE INDEX idx_pstep_version ON process_step (process_version_id);

-- ---------- PFMEA ----------
CREATE TABLE pfmea (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    process_version_id BIGINT      NOT NULL,
    version            VARCHAR(50)  NOT NULL,
    rev_index          INT          NOT NULL DEFAULT 1,
    status             VARCHAR(30)  NOT NULL DEFAULT 'DRAFT',
    change_reason      VARCHAR(1000),
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by         VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT fk_fmea_version FOREIGN KEY (process_version_id) REFERENCES process_version (id),
    CONSTRAINT uq_fmea UNIQUE (process_version_id, version)
);
CREATE INDEX idx_fmea_version ON pfmea (process_version_id);

-- ---------- PFMEA 항목(실패모드/영향/원인/관리 + RPN) ----------
CREATE TABLE pfmea_item (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    fmea_id             BIGINT       NOT NULL,
    process_step_id     BIGINT       NOT NULL,
    failure_mode        VARCHAR(500) NOT NULL,
    failure_effect      VARCHAR(500),
    severity            INT          NOT NULL,   -- 1~10
    failure_cause       VARCHAR(500),
    occurrence          INT          NOT NULL,   -- 1~10
    current_control     VARCHAR(500),
    detection           INT          NOT NULL,   -- 1~10
    rpn                 INT          NOT NULL,   -- severity * occurrence * detection
    action_recommended  VARCHAR(1000),
    action_owner        VARCHAR(100),
    action_due_date     DATE,
    action_status       VARCHAR(30)  NOT NULL DEFAULT 'OPEN', -- OPEN/IN_PROGRESS/DONE
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by          VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT fk_fmeaitem_fmea FOREIGN KEY (fmea_id) REFERENCES pfmea (id),
    CONSTRAINT fk_fmeaitem_step FOREIGN KEY (process_step_id) REFERENCES process_step (id)
);
CREATE INDEX idx_fmeaitem_fmea ON pfmea_item (fmea_id);
CREATE INDEX idx_fmeaitem_step ON pfmea_item (process_step_id);

-- ---------- 관리계획서(Control Plan) ----------
CREATE TABLE control_plan (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    process_version_id BIGINT      NOT NULL,
    version            VARCHAR(50)  NOT NULL,
    rev_index          INT          NOT NULL DEFAULT 1,
    status             VARCHAR(30)  NOT NULL DEFAULT 'DRAFT',
    change_reason      VARCHAR(1000),
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by         VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT fk_cp_version FOREIGN KEY (process_version_id) REFERENCES process_version (id),
    CONSTRAINT uq_control_plan UNIQUE (process_version_id, version)
);
CREATE INDEX idx_cp_version ON control_plan (process_version_id);

-- ---------- 관리계획서 항목(관리항목/규격/관리방법/대응계획) ----------
CREATE TABLE control_plan_item (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    control_plan_id  BIGINT       NOT NULL,
    process_step_id  BIGINT       NOT NULL,
    characteristic   VARCHAR(300) NOT NULL,
    specification    VARCHAR(300),
    control_method   VARCHAR(300),
    sample_size      VARCHAR(100),
    frequency        VARCHAR(100),
    reaction_plan    VARCHAR(1000),
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by       VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT fk_cpitem_plan FOREIGN KEY (control_plan_id) REFERENCES control_plan (id),
    CONSTRAINT fk_cpitem_step FOREIGN KEY (process_step_id) REFERENCES process_step (id)
);
CREATE INDEX idx_cpitem_plan ON control_plan_item (control_plan_id);
CREATE INDEX idx_cpitem_step ON control_plan_item (process_step_id);
