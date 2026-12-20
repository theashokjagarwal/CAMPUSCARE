/* ============================================================================
 * CampusCare — REST API Client
 * File: frontend/js/api.js
 * Purpose: Injects JWT Bearer token, handles JSON / multipart / Blob downloads,
 *          and redirects cleanly to login.html on expired/unauthorized sessions.
 * ============================================================================ */

(function () {
  const TOKEN_KEY = 'cc_token';
  const USER_KEY = 'cc_user';

  const API = {
    getToken() { return sessionStorage.getItem(TOKEN_KEY) || localStorage.getItem(TOKEN_KEY); },
    getUser() {
      try {
        return JSON.parse(sessionStorage.getItem(USER_KEY) || localStorage.getItem(USER_KEY) || 'null');
      } catch { return null; }
    },
    setAuth(token, user, persist = false) {
      sessionStorage.setItem(TOKEN_KEY, token);
      sessionStorage.setItem(USER_KEY, JSON.stringify(user));
      if (persist) {
        localStorage.setItem(TOKEN_KEY, token);
        localStorage.setItem(USER_KEY, JSON.stringify(user));
      } else {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
      }
    },
    clearAuth() {
      sessionStorage.removeItem(TOKEN_KEY);
      sessionStorage.removeItem(USER_KEY);
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
    },
    baseUrl() {
      return (window.CAMPUSCARE_CONFIG?.API_BASE_URL || 'http://localhost:8080/api').replace(/\/$/, '');
    },
    homeForRole(role) {
      const r = String(role || '').toUpperCase();
      if (r === 'ROLE_ADMIN') return '../admin/dashboard.html';
      if (r === 'ROLE_TEACHER') return '../teacher/dashboard.html';
      return '../student/dashboard.html';
    },
    requireAuth(allowedRoles = []) {
      const token = API.getToken();
      const user = API.getUser();
      if (!token || !user) {
        window.location.href = API.inSubfolder() ? '../login.html' : 'login.html';
        return null;
      }
      if (allowedRoles.length && !allowedRoles.includes(user.role)) {
        window.location.href = API.homeForRole(user.role);
        return null;
      }
      return user;
    },
    inSubfolder() {
      return /\/(student|teacher|admin)\//.test(window.location.pathname);
    },
    async request(path, options = {}) {
      const headers = Object.assign({}, options.headers || {});
      const token = API.getToken();
      if (token) headers['Authorization'] = 'Bearer ' + token;
      if (!(options.body instanceof FormData) && options.body !== undefined && !headers['Content-Type']) {
        headers['Content-Type'] = 'application/json';
      }

      const resp = await fetch(API.baseUrl() + path, Object.assign({}, options, { headers }));
      if (resp.status === 401 && !path.startsWith('/auth/login')) {
        API.clearAuth();
        window.location.href = API.inSubfolder() ? '../login.html' : 'login.html';
        throw new Error('Session expired. Please sign in again.');
      }

      if (options.responseType === 'blob') {
        if (!resp.ok) throw new Error('Download failed.');
        return await resp.blob();
      }

      const text = await resp.text();
      let data = null;
      try { data = text ? JSON.parse(text) : null; } catch { data = { message: text }; }
      if (!resp.ok) {
        throw new Error(data?.message || data?.error || `Request failed (${resp.status})`);
      }
      return data;
    },
    get(path) { return API.request(path, { method: 'GET' }); },
    post(path, body) { return API.request(path, { method: 'POST', body: body instanceof FormData ? body : JSON.stringify(body) }); },
    put(path, body) { return API.request(path, { method: 'PUT', body: JSON.stringify(body) }); },
    patch(path, body) { return API.request(path, { method: 'PATCH', body: JSON.stringify(body) }); },
    del(path) { return API.request(path, { method: 'DELETE' }); },
    async download(path, filename) {
      const blob = await API.request(path, { method: 'GET', responseType: 'blob' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
    }
  };

  window.CCAPI = API;
})();
