-- =====================================================================
-- V5: Integration Layer - IntegrationJob / IntegrationLog
-- 원칙: 운영 DB 직접 쓰기 금지. 멱등키/재시도/오류큐/추적ID 보존.
-- =====================================================================

CREATE TABLE integration_job (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    source_system   VARCHAR(30)  NOT NULL,   -- SAP / MES / ERP / QMS
    target_system   VARCHAR(30)  NOT NULL,
    direction       VARCHAR(10)  NOT NULL,   -- IN / OUT
    entity          VARCHAR(100) NOT NULL,   -- Material / BOM / InspectionLot ...
    trigger_type    VARCHAR(30)  NOT NULL DEFAULT 'MANUAL', -- MANUAL/SCHEDULE/EVENT
    idempotency_key VARCHAR(200),            -- 중복 수신 방지
    status          VARCHAR(30)  NOT NULL DEFAULT 'PENDING', -- PENDING/RUNNING/SUCCESS/FAILED/RETRY
    retry_count     INT          NOT NULL DEFAULT 0,
    max_retry       INT          NOT NULL DEFAULT 3,
    payload         TEXT,                    -- 요청/수신 페이로드(JSON)
    trace_id        VARCHAR(100),
    owner           VARCHAR(100),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_integration_idem UNIQUE (source_system, entity, idempotency_key)
);
CREATE INDEX idx_ij_status ON integration_job (status);

CREATE TABLE integration_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    job_id      BIGINT       NOT NULL,
    level       VARCHAR(10)  NOT NULL DEFAULT 'INFO', -- INFO/WARN/ERROR
    message     VARCHAR(2000),
    detail      TEXT,
    logged_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_il_job FOREIGN KEY (job_id) REFERENCES integration_job (id)
);
CREATE INDEX idx_il_job ON integration_log (job_id);

-- 오류 큐(수동 재처리 대상)
CREATE TABLE integration_error_queue (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    job_id      BIGINT       NOT NULL,
    error_code  VARCHAR(100),
    error_msg   VARCHAR(2000),
    payload     TEXT,
    resolved    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_ieq_job FOREIGN KEY (job_id) REFERENCES integration_job (id)
);
