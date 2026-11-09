// 데모 모드: 백엔드 없이 UI 전체 흐름을 확인하기 위한 인메모리 mock 레이어.
// [windows-file-server 브랜치] 실제 /api 백엔드를 쓰므로 기본 비활성화된다.
// ?demo=1 로 켜면(localStorage 에 기록) mock 으로 동작하고, ?demo=0 으로 다시 끈다.
(function () {
  const params = new URLSearchParams(location.search);
  if (params.get('demo') === '1') localStorage.setItem('qms_demo_on', '1');
  if (params.get('demo') === '0') localStorage.removeItem('qms_demo_on');
  if (localStorage.getItem('qms_demo_on') !== '1') return;

  const now = () => new Date().toISOString();
  const ok = (data) => ({ ok: true, status: 200, json: async () => ({ success: true, data }) });
  const fail = (status, error) => ({ ok: false, status, json: async () => ({ success: false, error }) });
  const page = (content) => ({ content, totalElements: content.length, totalPages: 1, number: 0, size: content.length });

  const AUTHORITIES = [
    'masterdata:read', 'masterdata:write',
    'document:read', 'document:write', 'document:approve',
    'change:read', 'change:write', 'change:approve',
    'integration:read', 'integration:run', 'admin:manage',
  ];

  const db = {
    products: [
      { id: 1, internalCode: 'PRD-1001', name: '프론트 범퍼 브래킷', category: 'BODY', status: 'ACTIVE', createdBy: 'admin' },
      { id: 2, internalCode: 'PRD-1002', name: '시트 레일 ASSY', category: 'SEAT', status: 'ACTIVE', createdBy: 'admin' },
      { id: 3, internalCode: 'PRD-1003', name: '도어 힌지', category: 'BODY', status: 'INACTIVE', createdBy: 'admin' },
    ],
    partsByProduct: {
      1: [
        { id: 11, customer: { code: 'HKMC' }, customerPartNo: '86511-ABC00', customerPartName: 'BRKT-FR BUMPER', active: true },
        { id: 12, customer: { code: 'GM' }, customerPartNo: '843-22719', customerPartName: 'BRACKET FRT', active: true },
      ],
      2: [{ id: 13, customer: { code: 'HKMC' }, customerPartNo: '88700-XY100', customerPartName: 'RAIL ASSY-SEAT', active: true }],
      3: [],
    },
    documents: [
      { id: 1, docCode: 'SOP-QA-001', title: '수입검사 표준', docType: 'SOP', status: 'RELEASED' },
      { id: 2, docCode: 'WI-PRS-014', title: '프레스 작업지도서', docType: 'WI', status: 'UNDER_REVIEW' },
      { id: 3, docCode: 'SPEC-MAT-220', title: '소재 사양서 SPCC', docType: 'SPEC', status: 'DRAFT' },
    ],
    revsByDoc: {
      1: [
        { id: 101, revision: 'B', status: 'RELEASED', summary: '검사 주기 수정' },
        { id: 102, revision: 'A', status: 'OBSOLETE', summary: '최초 제정' },
      ],
      2: [{ id: 103, revision: 'A', status: 'UNDER_REVIEW', summary: '신규 라인 반영' }],
      3: [{ id: 104, revision: 'A', status: 'DRAFT', summary: '초안' }],
    },
    changes: [
      { id: 1, changeNo: 'ECN-2026-014', changeType: 'ECN', title: '범퍼 브래킷 두께 1.6→1.8', changePattern: 'B', status: 'IMPACT_ASSESSED' },
      { id: 2, changeNo: 'EO-2026-022', changeType: 'EO', title: '용접 지그 교체', changePattern: 'A', status: 'APPROVED' },
      { id: 3, changeNo: '4M-2026-031', changeType: '4M', title: '작업자 교대 편성 변경', changePattern: 'C', status: 'CLOSED' },
    ],
    historyByChange: {
      1: [
        { fromStatus: null, toStatus: 'REQUESTED', actor: 'engineer', occurredAt: '2026-10-20T09:10:00' },
        { fromStatus: 'REQUESTED', toStatus: 'CLASSIFIED', actor: 'quality', occurredAt: '2026-10-21T13:25:00' },
        { fromStatus: 'CLASSIFIED', toStatus: 'IMPACT_ASSESSED', actor: 'quality', occurredAt: '2026-10-22T10:40:00' },
      ],
      2: [{ fromStatus: 'PPAP_DECIDED', toStatus: 'APPROVED', actor: 'admin', occurredAt: '2026-10-25T08:00:00' }],
      3: [{ fromStatus: 'VERIFYING', toStatus: 'CLOSED', actor: 'quality', occurredAt: '2026-10-18T16:30:00' }],
    },
    errorQueue: [
      { jobId: 5012, errorCode: 'TIMEOUT', errorMsg: 'SAP RFC 응답 지연(30s 초과)', resolved: false },
      { jobId: 5009, errorCode: 'MAPPING', errorMsg: 'MES WorkOrder 필드 매핑 누락', resolved: false },
    ],
    auditByKey: {
      'Product:1': [
        { occurredAt: '2026-10-22T10:41:03', action: 'UPDATE', actor: 'quality', reason: 'ECN-2026-014 반영', beforeValue: '{"thickness":1.6}', afterValue: '{"thickness":1.8}' },
        { occurredAt: '2026-10-10T08:00:00', action: 'CREATE', actor: 'admin', reason: '초기 등록', beforeValue: null, afterValue: '{"internalCode":"PRD-1001"}' },
      ],
    },
  };

  let seq = 9000;
  const nextId = () => ++seq;

  function route(method, path, body) {
    const [rawPath] = path.split('?');
    const qs = new URLSearchParams(path.includes('?') ? path.split('?')[1] : '');
    const p = rawPath;

    if (method === 'POST' && p === '/auth/login') {
      return ok({ accessToken: 'demo-token', username: body.username || 'demo', displayName: '데모 사용자', authorities: AUTHORITIES });
    }
    if (method === 'GET' && p === '/auth/me') {
      return ok({ username: 'demo', displayName: '데모 사용자', authorities: AUTHORITIES });
    }

    if (method === 'GET' && p === '/masterdata/products') {
      const kw = (qs.get('keyword') || '').toLowerCase();
      const list = kw ? db.products.filter(x => (x.internalCode + x.name).toLowerCase().includes(kw)) : db.products;
      return ok(page(list));
    }
    let m = p.match(/^\/masterdata\/products\/(\d+)\/parts$/);
    if (method === 'GET' && m) return ok(db.partsByProduct[m[1]] || []);
    if (method === 'POST' && p === '/masterdata/products') {
      const row = { id: nextId(), internalCode: body.internalCode, name: body.name, category: body.category || '-', status: 'ACTIVE', createdBy: 'demo' };
      db.products.unshift(row); db.partsByProduct[row.id] = [];
      return ok(row);
    }

    if (method === 'GET' && p === '/documents') return ok(page(db.documents));
    m = p.match(/^\/documents\/(\d+)\/revisions$/);
    if (method === 'GET' && m) return ok(db.revsByDoc[m[1]] || []);
    if (method === 'POST' && p === '/documents') {
      const row = { id: nextId(), docCode: body.docCode, title: body.title, docType: body.docType, status: 'DRAFT' };
      db.documents.unshift(row); db.revsByDoc[row.id] = [];
      return ok(row);
    }
    if (method === 'POST' && p === '/documents/revisions') {
      const row = { id: nextId(), revision: body.revision, status: 'DRAFT', summary: body.summary || '' };
      (db.revsByDoc[body.documentId] = db.revsByDoc[body.documentId] || []).unshift(row);
      return ok(row);
    }
    m = p.match(/^\/documents\/revisions\/(\d+)\/transit$/);
    if (method === 'POST' && m) {
      for (const list of Object.values(db.revsByDoc)) {
        const r = list.find(x => x.id === Number(m[1]));
        if (r) { r.status = body.toStatus; return ok(r); }
      }
      return ok({});
    }

    if (method === 'GET' && p === '/changes') return ok(page(db.changes));
    m = p.match(/^\/changes\/(\d+)\/history$/);
    if (method === 'GET' && m) return ok(db.historyByChange[m[1]] || []);
    m = p.match(/^\/changes\/(\d+)$/);
    if (method === 'GET' && m) {
      const c = db.changes.find(x => x.id === Number(m[1]));
      return c ? ok(c) : fail(404, '변경을 찾을 수 없습니다.');
    }
    if (method === 'POST' && p === '/changes') {
      const row = { id: nextId(), changeNo: body.changeNo, changeType: body.changeType, title: body.title, changePattern: 'A', status: 'REQUESTED' };
      db.changes.unshift(row); db.historyByChange[row.id] = [{ fromStatus: null, toStatus: 'REQUESTED', actor: 'demo', occurredAt: now() }];
      return ok(row);
    }
    m = p.match(/^\/changes\/(\d+)\/transit$/);
    if (method === 'POST' && m) {
      const c = db.changes.find(x => x.id === Number(m[1]));
      if (c) {
        (db.historyByChange[c.id] = db.historyByChange[c.id] || []).push({ fromStatus: c.status, toStatus: body.toStatus, actor: 'demo', occurredAt: now() });
        c.status = body.toStatus;
      }
      return ok(c || {});
    }

    if (method === 'GET' && p === '/integration/systems') return ok(['SAP', 'MES', 'ERP']);
    if (method === 'GET' && p === '/integration/error-queue') return ok(db.errorQueue);
    if (method === 'POST' && p === '/integration/pull') {
      return ok({ status: 'SUCCESS', payload: JSON.stringify({ system: body.system, entity: body.entity, rows: 3, note: 'mock demo data' }, null, 2) });
    }

    if (method === 'GET' && p === '/audit') {
      const key = qs.get('entityType') + ':' + qs.get('entityId');
      return ok(page(db.auditByKey[key] || []));
    }

    return fail(404, '데모 mock 미구현 경로: ' + method + ' ' + p);
  }

  const originalFetch = window.fetch.bind(window);
  window.fetch = function (input, init) {
    const url = typeof input === 'string' ? input : (input && input.url) || '';
    const apiIdx = url.indexOf('/api/');
    if (apiIdx === -1) return originalFetch(input, init);

    const path = url.slice(apiIdx + 4);
    const method = ((init && init.method) || 'GET').toUpperCase();
    let body = {};
    try { body = init && init.body ? JSON.parse(init.body) : {}; } catch (e) { body = {}; }

    const res = route(method, path, body);
    return res.json().then((payload) => ({
      ok: res.ok,
      status: res.status || (res.ok ? 200 : 400),
      json: async () => payload,
    }));
  };

  console.info('[QMS] 데모 모드 활성화됨 — 모든 /api 호출이 인메모리 mock 으로 처리됩니다.');
})();
