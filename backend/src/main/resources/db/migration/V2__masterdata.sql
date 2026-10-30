-- =====================================================================
-- V2: 기준정보 / 품번 / Rev / PartRelation (Phase 2 Core)
-- 원칙:
--  - Product 는 내부 영구 ID. 고객 품번/Rev 은 별도 엔티티.
--  - 신규 품번 생성 시 과거 데이터 무조건 복사 금지. 관계와 승계만 기록.
-- =====================================================================

-- ---------- 내부 영구 제품/부품 ----------
CREATE TABLE product (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    internal_code  VARCHAR(100) NOT NULL,          -- 내부 영구 코드(불변)
    name           VARCHAR(300) NOT NULL,
    category       VARCHAR(100),
    status         VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE', -- ACTIVE / OBSOLETE
    description    VARCHAR(1000),
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by     VARCHAR(100),
    updated_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by     VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT uq_product_internal_code UNIQUE (internal_code)
);

-- ---------- 고객(OEM) ----------
CREATE TABLE customer (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    code       VARCHAR(50)  NOT NULL,   -- HKMC, VW, GM ...
    name       VARCHAR(200) NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_customer_code UNIQUE (code)
);

-- ---------- 고객별 품번 매핑 (D: 1 Product - N CustomerPart) ----------
CREATE TABLE customer_part (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    product_id          BIGINT       NOT NULL,
    customer_id         BIGINT       NOT NULL,
    customer_part_no    VARCHAR(100) NOT NULL,       -- 고객 품번
    customer_part_name  VARCHAR(300),
    active              BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by          VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT fk_cp_product  FOREIGN KEY (product_id)  REFERENCES product (id),
    CONSTRAINT fk_cp_customer FOREIGN KEY (customer_id) REFERENCES customer (id),
    CONSTRAINT uq_customer_part UNIQUE (customer_id, customer_part_no)
);
CREATE INDEX idx_cp_product ON customer_part (product_id);

-- ---------- 품번 Revision / Index / Version ----------
-- customer_part 단위의 Rev 이력. (A: 동일품번+Rev증가 / C: 품번+Rev 동시변경)
CREATE TABLE part_revision (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    customer_part_id BIGINT       NOT NULL,
    revision         VARCHAR(50)  NOT NULL,      -- 예: A, B, 01, 02 ...
    rev_index        INT          NOT NULL DEFAULT 1, -- 정렬/비교용 순번
    status           VARCHAR(30)  NOT NULL DEFAULT 'DRAFT', -- DRAFT/RELEASED/OBSOLETE
    change_reason    VARCHAR(1000),
    effective_from   DATE,
    effective_to     DATE,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by       VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT fk_pr_customer_part FOREIGN KEY (customer_part_id) REFERENCES customer_part (id),
    CONSTRAINT uq_part_revision UNIQUE (customer_part_id, revision)
);
CREATE INDEX idx_pr_customer_part ON part_revision (customer_part_id);

-- ---------- 품번 관계 (B: 구품번 <-> 신품번) ----------
-- predecessor/successor. 변경 근거와 승계 범위 기록.
CREATE TABLE part_relation (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    predecessor_part_id  BIGINT       NOT NULL,   -- 구 customer_part
    successor_part_id    BIGINT       NOT NULL,   -- 신 customer_part
    relation_type        VARCHAR(50)  NOT NULL DEFAULT 'SUPERSEDE', -- SUPERSEDE/SPLIT/MERGE
    change_basis         VARCHAR(1000),           -- 변경 근거(EO/ECN 등)
    -- 승계 여부 플래그(문서/공정/FMEA/CP/검사기준)
    inherit_document     BOOLEAN      NOT NULL DEFAULT FALSE,
    inherit_process      BOOLEAN      NOT NULL DEFAULT FALSE,
    inherit_fmea         BOOLEAN      NOT NULL DEFAULT FALSE,
    inherit_control_plan BOOLEAN      NOT NULL DEFAULT FALSE,
    inherit_inspection   BOOLEAN      NOT NULL DEFAULT FALSE,
    applicability_note   VARCHAR(1000),           -- 적용 범위 메모
    created_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by           VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT fk_prel_pred FOREIGN KEY (predecessor_part_id) REFERENCES customer_part (id),
    CONSTRAINT fk_prel_succ FOREIGN KEY (successor_part_id)   REFERENCES customer_part (id)
);
CREATE INDEX idx_prel_pred ON part_relation (predecessor_part_id);
CREATE INDEX idx_prel_succ ON part_relation (successor_part_id);
