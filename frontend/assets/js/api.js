const QMS = (() => {
  const TOKEN_KEY = 'qms_token';
  const USER_KEY = 'qms_user';
  const base = '/api';

  function setSession(login) {
    localStorage.setItem(TOKEN_KEY, login.accessToken);
    localStorage.setItem(USER_KEY, JSON.stringify({
      username: login.username,
      displayName: login.displayName,
      authorities: login.authorities || [],
    }));
  }

  function clearSession() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  }

  function token() { return localStorage.getItem(TOKEN_KEY); }

  function user() {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  }

  function hasAuthority(code) {
    const u = user();
    return !!u && u.authorities.includes(code);
  }

  function requireAuth() {
    if (!token()) {
      window.location.href = '/modules/login/index.html';
    }
  }

  async function request(method, path, body) {
    const headers = { 'Content-Type': 'application/json' };
    const t = token();
    if (t) headers['Authorization'] = 'Bearer ' + t;

    const res = await fetch(base + path, {
      method,
      headers,
      body: body ? JSON.stringify(body) : undefined,
    });

    if (res.status === 401) {
      clearSession();
      window.location.href = '/modules/login/index.html';
      throw new Error('인증이 필요합니다.');
    }

    const json = await res.json().catch(() => ({ success: false, error: '응답 파싱 실패' }));
    if (!res.ok || json.success === false) {
      throw new Error(json.error || ('요청 실패 (' + res.status + ')'));
    }
    return json.data;
  }

  const get = (p) => request('GET', p);
  const post = (p, b) => request('POST', p, b);
  const put = (p, b) => request('PUT', p, b);

  function toast(message, isError) {
    let wrap = document.getElementById('toast');
    if (!wrap) {
      wrap = document.createElement('div');
      wrap.id = 'toast';
      document.body.appendChild(wrap);
    }
    const el = document.createElement('div');
    el.className = 'toast-item' + (isError ? ' err' : '');
    el.textContent = message;
    wrap.appendChild(el);
    setTimeout(() => el.remove(), 4000);
  }

  function logout() {
    clearSession();
    window.location.href = '/modules/login/index.html';
  }

  return { setSession, clearSession, token, user, hasAuthority, requireAuth,
           get, post, put, toast, logout };
})();
