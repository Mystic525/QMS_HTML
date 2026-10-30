-- =====================================================================
-- V3: 문서관리(DMS) - Document / DocumentRevision / Applicability / Approval
-- 원칙: 문서 버전 보존, 적용성(어떤 품번/Rev 에 적용) 명시적 관계로 연결.
--       승인 기록은 버전으로 보존(덮어쓰기 금지).
-- =====================================================================

CREATE TABLE document (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    doc_code     VARCHAR(100) NOT NULL,     -- 문서번호(내부 영구)
    title        VARCHAR(300) NOT NULL,
    doc_type     VARCHAR(50)  NOT NULL,     -- SOP/WI/SPEC/DRAWING/FORM ...
    owner        VARCHAR(100),
    status       VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by   VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT uq_document_code UNIQUE (doc_code)
);

CREATE TABLE document_revision (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    document_id    BIGINT       NOT NULL,
    revision       VARCHAR(50)  NOT NULL,
    rev_index      INT          NOT NULL DEFAULT 1,
    -- DRAFT -> UNDER_REVIEW -> APPROVED -> RELEASED -> OBSOLETE
    status         VARCHAR(30)  NOT NULL DEFAULT 'DRAFT',
    file_path      VARCHAR(500),            -- 저장 경로/참조(바이너리는 외부 저장)
    summary        VARCHAR(1000),
    change_reason  VARCHAR(1000),
    effective_from DATE,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by     VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT fk_docrev_document FOREIGN KEY (document_id) REFERENCES document (id),
    CONSTRAINT uq_document_revision UNIQUE (document_id, revision)
);
CREATE INDEX idx_docrev_document ON document_revision (document_id);

-- 문서 리비전의 적용성: 어떤 customer_part / part_revision 에 적용되는가
CREATE TABLE document_applicability (
    id                   BIGINT NOT NULL AUTO_INCREMENT,
    document_revision_id BIGINT NOT NULL,
    customer_part_id     BIGINT,
    part_revision_id     BIGINT,
    note                 VARCHAR(500),
    PRIMARY KEY (id),
    CONSTRAINT fk_docapp_rev  FOREIGN KEY (document_revision_id) REFERENCES document_revision (id),
    CONSTRAINT fk_docapp_cp   FOREIGN KEY (customer_part_id)     REFERENCES customer_part (id),
    CONSTRAINT fk_docapp_pr   FOREIGN KEY (part_revision_id)     REFERENCES part_revision (id)
);
CREATE INDEX idx_docapp_rev ON document_applicability (document_revision_id);

-- 승인 기록(버전 보존). 대상은 document_revision 외에도 확장 가능하도록 일반화.
CREATE TABLE approval (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    subject_type   VARCHAR(50)  NOT NULL,   -- DOCUMENT_REVISION / CHANGE_EVENT ...
    subject_id     BIGINT       NOT NULL,
    step_no        INT          NOT NULL DEFAULT 1,
    approver       VARCHAR(100),
    decision       VARCHAR(30)  NOT NULL DEFAULT 'PENDING', -- PENDING/APPROVED/REJECTED
    comment        VARCHAR(1000),
    decided_at     TIMESTAMP,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);
CREATE INDEX idx_approval_subject ON approval (subject_type, subject_id);
