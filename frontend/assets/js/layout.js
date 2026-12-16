const Layout = (() => {
  const nav = [
    { group: '개요', items: [
      { href: '/modules/dashboard/index.html', label: '대시보드', key: 'dashboard' },
    ]},
    { group: 'Phase 2 핵심', items: [
      { href: '/modules/masterdata/index.html', label: '기준정보·품번', key: 'masterdata' },
      { href: '/modules/document/index.html', label: '문서관리(DMS)', key: 'document' },
      { href: '/modules/change/index.html', label: '변경관리', key: 'change' },
    ]},
    { group: 'Phase 3 품질 루프', items: [
      { href: '/modules/processflow/index.html', label: '공정흐름도', key: 'processflow' },
      { href: '/modules/fmea/index.html', label: 'PFMEA', key: 'fmea' },
      { href: '/modules/controlplan/index.html', label: '관리계획서', key: 'controlplan' },
    ]},
    { group: '연동·감사', items: [
      { href: '/modules/integration/index.html', label: 'Integration Center', key: 'integration' },
      { href: '/modules/audit/index.html', label: 'Audit Trail', key: 'audit' },
    ]},
  ];

  function render(activeKey) {
    const u = QMS.user();
    const sidebar = `
      <aside class="sidebar">
        <div class="brand"><span class="logo">Q</span><span>통합 QMS</span></div>
        ${nav.map(g => `
          <div class="nav-group-label">${g.group}</div>
          ${g.items.map(i => `
            <a class="nav-item ${i.key === activeKey ? 'active' : ''}" href="${i.href}">${i.label}</a>
          `).join('')}
        `).join('')}
      </aside>`;

    const topbar = `
      <header class="topbar">
        <strong style="font-weight:600;color:var(--c-text);font-size:14px">자동차 QMS / IATF 16949 · VDA 6.3 · HKMC 5-Star</strong>
        <div class="who">
          <span>${u ? u.displayName + ' (' + u.username + ')' : ''}</span>
          <button class="btn btn-ghost btn-sm" onclick="QMS.logout()">로그아웃</button>
        </div>
      </header>`;

    return { sidebar, topbar };
  }

  return { render };
})();
