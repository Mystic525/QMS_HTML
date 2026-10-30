-- =====================================================================
-- V1: 인증 / 권한(RBAC) / 감사(Audit Trail) 기반 스키마
-- 원칙: 모든 변경은 사용자·시각·변경 전후·사유를 Audit Trail 로 보존.
-- MySQL 8 / MariaDB 호환. (H2 는 MODE=MySQL 로 테스트)
-- =====================================================================

-- ---------- 사용자 ----------
CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    display_name  VARCHAR(200) NOT NULL,
    email         VARCHAR(200),
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_users_username UNIQUE (username)
);

-- ---------- 역할(Role) ----------
CREATE TABLE roles (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    code        VARCHAR(50)  NOT NULL,   -- ROLE_ADMIN, ROLE_QUALITY, ...
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    PRIMARY KEY (id),
    CONSTRAINT uq_roles_code UNIQUE (code)
);

-- ---------- 권한(Permission) : 모듈별 action ----------
CREATE TABLE permissions (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    code        VARCHAR(100) NOT NULL,   -- masterdata:read, document:approve, ...
    description VARCHAR(500),
    PRIMARY KEY (id),
    CONSTRAINT uq_permissions_code UNIQUE (code)
);

-- ---------- 매핑 테이블 ----------
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES roles (id)
);

CREATE TABLE role_permissions (
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES roles (id),
    CONSTRAINT fk_rp_perm FOREIGN KEY (permission_id) REFERENCES permissions (id)
);

-- ---------- 감사 로그(Audit Trail) ----------
-- 변경 전/후 값은 JSON 문자열로 보존. 승인 기록은 덮어쓰지 않음.
CREATE TABLE audit_log (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    entity_type   VARCHAR(100) NOT NULL,   -- Product, Document, ChangeEvent ...
    entity_id     VARCHAR(100),            -- 대상 PK (문자열로 보존)
    action        VARCHAR(30)  NOT NULL,   -- CREATE / UPDATE / DELETE / APPROVE / REJECT
    actor         VARCHAR(100) NOT NULL,   -- 사용자 username
    reason        VARCHAR(1000),           -- 변경 사유
    before_value  TEXT,                    -- 변경 전 (JSON)
    after_value   TEXT,                    -- 변경 후 (JSON)
    trace_id      VARCHAR(100),            -- 추적 ID
    occurred_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);
CREATE INDEX idx_audit_entity ON audit_log (entity_type, entity_id);
CREATE INDEX idx_audit_actor  ON audit_log (actor);
CREATE INDEX idx_audit_time   ON audit_log (occurred_at);
