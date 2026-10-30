-- =====================================================================
-- V6: 기본 역할/권한 Seed (RBAC)
-- 관리자 계정은 애플리케이션 부팅 시 환경변수 기반으로 생성한다
-- (비밀번호 해시를 SQL 에 하드코딩하지 않기 위함 - Secret 미저장 원칙).
-- =====================================================================

INSERT INTO roles (code, name, description) VALUES
 ('ROLE_ADMIN',    '시스템 관리자', '전체 권한'),
 ('ROLE_QUALITY',  '품질 담당',     '품질 모듈 관리'),
 ('ROLE_ENGINEER', '엔지니어',      '문서/변경/공정 등록'),
 ('ROLE_VIEWER',   '조회자',        '읽기 전용');

INSERT INTO permissions (code, description) VALUES
 ('masterdata:read',   '기준정보 조회'),
 ('masterdata:write',  '기준정보 등록/수정'),
 ('document:read',     '문서 조회'),
 ('document:write',    '문서 등록/수정'),
 ('document:approve',  '문서 승인'),
 ('change:read',       '변경 조회'),
 ('change:write',      '변경 등록/수정'),
 ('change:approve',    '변경 승인'),
 ('integration:read',  '연동 조회'),
 ('integration:run',   '연동 실행'),
 ('admin:manage',      '사용자/권한 관리');

-- ADMIN: 모든 권한
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p WHERE r.code = 'ROLE_ADMIN';

-- QUALITY: 읽기 전반 + 문서/변경 승인
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p
  ON p.code IN ('masterdata:read','document:read','document:write','document:approve',
                'change:read','change:write','change:approve','integration:read')
WHERE r.code = 'ROLE_QUALITY';

-- ENGINEER: 등록/수정 (승인 제외)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p
  ON p.code IN ('masterdata:read','masterdata:write','document:read','document:write',
                'change:read','change:write','integration:read')
WHERE r.code = 'ROLE_ENGINEER';

-- VIEWER: 읽기 전용
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p
  ON p.code IN ('masterdata:read','document:read','change:read','integration:read')
WHERE r.code = 'ROLE_VIEWER';
