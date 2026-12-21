/* ============================================================================
   EduQuest REST API Client & Auth Helper
   ============================================================================ */
(function () {
    const cfg = window.EDUQUEST_CONFIG;

    function getToken() {
        return localStorage.getItem(cfg.TOKEN_KEY);
    }

    function getUser() {
        try {
            const raw = localStorage.getItem(cfg.USER_KEY);
            return raw ? JSON.parse(raw) : null;
        } catch {
            return null;
        }
    }

    function saveSession(token, user) {
        localStorage.setItem(cfg.TOKEN_KEY, token);
        localStorage.setItem(cfg.USER_KEY, JSON.stringify(user));
    }

    function clearSession() {
        localStorage.removeItem(cfg.TOKEN_KEY);
        localStorage.removeItem(cfg.USER_KEY);
    }

    function isAuthenticated() {
        return Boolean(getToken() && getUser());
    }

    function dashboardPathForRole(role) {
        if (role === 'ADMIN') return 'admin-dashboard.html';
        if (role === 'TEACHER') return 'teacher-dashboard.html';
        return 'student-dashboard.html';
    }

    async function request(path, options = {}) {
        const headers = Object.assign({ 'Content-Type': 'application/json' }, options.headers || {});
        const token = getToken();
        if (token) {
            headers['Authorization'] = 'Bearer ' + token;
        }

        let response;
        try {
            response = await fetch(cfg.API_BASE_URL + path, Object.assign({}, options, { headers }));
        } catch (networkErr) {
            throw new Error('Unable to connect to the EduQuest server. Please ensure Spring Boot backend is running on port 8080.');
        }

        const contentType = response.headers.get('content-type') || '';
        const data = contentType.includes('application/json') ? await response.json() : await response.text();

        if (!response.ok) {
            const msg = (data && typeof data === 'object' && data.message) ? data.message : `Request failed (${response.status})`;
            if (response.status === 401 && !path.startsWith('/auth/login')) {
                clearSession();
            }
            const err = new Error(msg);
            err.status = response.status;
            err.details = data && data.details ? data.details : null;
            throw err;
        }
        return data;
    }

    function requireAuth(allowedRoles) {
        const user = getUser();
        if (!getToken() || !user) {
            window.location.href = 'login.html?redirect=' + encodeURIComponent(window.location.pathname.split('/').pop() + window.location.search);
            return null;
        }
        if (allowedRoles && allowedRoles.length && !allowedRoles.includes(user.role)) {
            window.location.href = dashboardPathForRole(user.role);
            return null;
        }
        return user;
    }

    async function logout() {
        try {
            if (getToken()) {
                await request('/auth/logout', { method: 'POST' });
            }
        } catch { /* ignore */ }
        clearSession();
        window.location.href = 'login.html';
    }

    window.EduAPI = {
        getToken,
        getUser,
        saveSession,
        clearSession,
        isAuthenticated,
        dashboardPathForRole,
        request,
        get: (p) => request(p, { method: 'GET' }),
        post: (p, body) => request(p, { method: 'POST', body: JSON.stringify(body) }),
        put: (p, body) => request(p, { method: 'PUT', body: JSON.stringify(body) }),
        patch: (p, body) => request(p, { method: 'PATCH', body: body ? JSON.stringify(body) : undefined }),
        del: (p) => request(p, { method: 'DELETE' }),
        requireAuth,
        logout
    };
})();
