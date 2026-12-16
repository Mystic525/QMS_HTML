-- =====================================================================
-- V8: Phase 3 Quality Loop 권한(RBAC) Seed
-- 공정흐름도/FMEA/관리계획서 모듈 권한 추가 및 기존 역할에 부여.
-- =====================================================================

INSERT INTO permissions (code, description) VALUES
 ('process-flow:read',    '공정흐름도 조회'),
 ('process-flow:write',   '공정흐름도 등록/수정'),
 ('process-flow:approve', '공정흐름도 승인'),
 ('fmea:read',             'FMEA 조회'),
 ('fmea:write',            'FMEA 등록/수정'),
 ('fmea:approve',          'FMEA 승인'),
 ('controlplan:read',      '관리계획서 조회'),
 ('controlplan:write',     '관리계획서 등록/수정'),
 ('controlplan:approve',   '관리계획서 승인');

-- ADMIN: 신규 권한도 전부 부여(기존 매핑은 V6 에서 이미 처리되어 중복 방지를 위해 신규 코드만 필터)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p
  WHERE r.code = 'ROLE_ADMIN'
    AND p.code IN ('process-flow:read','process-flow:write','process-flow:approve',
                   'fmea:read','fmea:write','fmea:approve',
                   'controlplan:read','controlplan:write','controlplan:approve');

-- QUALITY: 조회/등록/승인
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p
  ON p.code IN ('process-flow:read','process-flow:write','process-flow:approve',
                'fmea:read','fmea:write','fmea:approve',
                'controlplan:read','controlplan:write','controlplan:approve')
WHERE r.code = 'ROLE_QUALITY';

-- ENGINEER: 조회/등록(승인 제외)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p
  ON p.code IN ('process-flow:read','process-flow:write',
                'fmea:read','fmea:write',
                'controlplan:read','controlplan:write')
WHERE r.code = 'ROLE_ENGINEER';

-- VIEWER: 읽기 전용
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p
  ON p.code IN ('process-flow:read','fmea:read','controlplan:read')
WHERE r.code = 'ROLE_VIEWER';
