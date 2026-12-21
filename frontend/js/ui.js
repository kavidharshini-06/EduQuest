/* ============================================================================
   EduQuest Shared UI Components (Navbar, Footer, Toasts, Badges, Helpers)
   ============================================================================ */
(function () {
    const i18n = window.EduI18n;

    function esc(str) {
        if (str === null || str === undefined) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function formatDate(iso) {
        if (!iso) return '—';
        try {
            return new Date(iso).toLocaleDateString(i18n.getLang() === 'ta' ? 'ta-IN' : 'en-IN', {
                day: 'numeric', month: 'short', year: 'numeric'
            });
        } catch {
            return String(iso);
        }
    }

    function formatRelative(iso) {
        if (!iso) return '';
        const diffSec = Math.floor((Date.now() - new Date(iso).getTime()) / 1000);
        if (diffSec < 60) return 'Just now';
        if (diffSec < 3600) return `${Math.floor(diffSec / 60)}m ago`;
        if (diffSec < 86400) return `${Math.floor(diffSec / 3600)}h ago`;
        return `${Math.floor(diffSec / 86400)}d ago`;
    }

    function showToast(message, type = 'success', title = '') {
        let container = document.getElementById('eqToastContainer');
        if (!container) {
            container = document.createElement('div');
            container.id = 'eqToastContainer';
            container.className = 'eq-toast-container';
            container.setAttribute('aria-live', 'polite');
            document.body.appendChild(container);
        }
        const iconMap = {
            success: 'bi-check-circle-fill text-success',
            error: 'bi-exclamation-triangle-fill text-danger',
            warning: 'bi-exclamation-circle-fill text-warning',
            reward: 'bi-trophy-fill text-warning',
            info: 'bi-info-circle-fill text-primary'
        };
        const borderMap = {
            success: '#10B981', error: '#DC2626', warning: '#D97706', reward: '#7C3AED', info: '#2563EB'
        };
        const el = document.createElement('div');
        el.className = 'eq-card p-3 d-flex align-items-start gap-2';
        el.style.borderLeft = `4px solid ${borderMap[type] || borderMap.info}`;
        el.style.boxShadow = '0 12px 30px rgba(15,23,42,0.14)';
        el.setAttribute('role', 'status');
        el.innerHTML = `
            <i class="bi ${iconMap[type] || iconMap.info} fs-5 mt-1"></i>
            <div class="flex-grow-1">
                ${title ? `<div class="fw-bold small">${esc(title)}</div>` : ''}
                <div class="small">${esc(message)}</div>
            </div>
            <button type="button" class="btn-close btn-sm" aria-label="Close notification"></button>
        `;
        el.querySelector('button').addEventListener('click', () => el.remove());
        container.appendChild(el);
        setTimeout(() => el.remove(), type === 'reward' ? 6500 : 4500);
    }

    function announceBadges(newBadges) {
        if (!Array.isArray(newBadges) || !newBadges.length) return;
        newBadges.forEach(b => {
            const name = i18n.localizedField(b, 'name', 'nameTa');
            showToast(`Unlocked "${name}" (+${b.pointsBonus} bonus XP)!`, 'reward', 'New Badge Earned!');
        });
    }

    function renderNavbar(activePage) {
        const header = document.getElementById('eqNavbar');
        if (!header) return;
        const user = window.EduAPI.getUser();
        const isPublicHome = activePage === 'home';

        let navItems = '';
        if (!user) {
            navItems = `
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'home' ? 'active' : ''}" href="index.html" data-i18n="nav_home">Home</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link" href="${isPublicHome ? '#about' : 'index.html#about'}" data-i18n="nav_about">About</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'subjects' ? 'active' : ''}" href="subjects.html" data-i18n="nav_courses">Courses</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link" href="${isPublicHome ? '#features' : 'index.html#features'}" data-i18n="nav_features">Features</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'contact' ? 'active' : ''}" href="contact.html" data-i18n="nav_contact">Contact</a></li>
            `;
        } else if (user.role === 'STUDENT') {
            navItems = `
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'student-dashboard' ? 'active' : ''}" href="student-dashboard.html" data-i18n="nav_dashboard">Dashboard</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'subjects' ? 'active' : ''}" href="subjects.html" data-i18n="nav_courses">Courses</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'lessons' ? 'active' : ''}" href="lessons.html" data-i18n="nav_lessons">Lessons</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'quiz' ? 'active' : ''}" href="quiz.html" data-i18n="nav_quizzes">Quizzes</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'rewards' ? 'active' : ''}" href="rewards.html" data-i18n="nav_rewards">Rewards</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'leaderboard' ? 'active' : ''}" href="leaderboard.html" data-i18n="nav_leaderboard">Leaderboard</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'progress' ? 'active' : ''}" href="progress.html" data-i18n="nav_progress">Progress</a></li>
            `;
        } else if (user.role === 'TEACHER') {
            navItems = `
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'teacher-dashboard' ? 'active' : ''}" href="teacher-dashboard.html" data-i18n="nav_dashboard">Dashboard</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'subjects' ? 'active' : ''}" href="subjects.html" data-i18n="nav_courses">Courses</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'lessons' ? 'active' : ''}" href="lessons.html" data-i18n="nav_lessons">Lessons</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'quiz' ? 'active' : ''}" href="quiz.html" data-i18n="nav_quizzes">Quizzes</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'leaderboard' ? 'active' : ''}" href="leaderboard.html" data-i18n="nav_leaderboard">Leaderboard</a></li>
            `;
        } else {
            navItems = `
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'admin-dashboard' ? 'active' : ''}" href="admin-dashboard.html" data-i18n="nav_admin">Admin</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'teacher-dashboard' ? 'active' : ''}" href="teacher-dashboard.html">Faculty View</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'subjects' ? 'active' : ''}" href="subjects.html" data-i18n="nav_courses">Courses</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'lessons' ? 'active' : ''}" href="lessons.html" data-i18n="nav_lessons">Lessons</a></li>
                <li class="nav-item"><a class="nav-link eq-nav-link ${activePage === 'quiz' ? 'active' : ''}" href="quiz.html" data-i18n="nav_quizzes">Quizzes</a></li>
            `;
        }

        const rightActions = user ? `
            <div class="d-flex align-items-center gap-2 mt-2 mt-lg-0">
                <span class="badge rounded-pill text-bg-light border px-3 py-2 d-none d-xl-inline-flex align-items-center gap-2">
                    <span class="eq-avatar" style="width:24px;height:24px;font-size:0.7rem;">${esc(user.initials || 'EQ')}</span>
                    <span class="text-dark fw-semibold">${esc(user.fullName)}</span>
                </span>
                <button id="eqLogoutBtn" class="btn btn-sm btn-outline-danger rounded-3 fw-semibold px-3" type="button">
                    <i class="bi bi-box-arrow-right me-1"></i><span data-i18n="nav_logout">Logout</span>
                </button>
            </div>
        ` : `
            <div class="d-flex align-items-center gap-2 mt-2 mt-lg-0">
                <a href="login.html" class="btn btn-eq-outline btn-sm px-3" data-i18n="nav_login">Login</a>
                <a href="register.html" class="btn btn-eq-primary btn-sm px-3" data-i18n="nav_register">Register</a>
            </div>
        `;

        header.innerHTML = `
            <a class="skip-link" href="#mainContent">Skip to main content</a>
            <nav class="navbar navbar-expand-lg eq-navbar sticky-top" aria-label="Main navigation">
                <div class="container">
                    <a class="eq-brand" href="${user ? window.EduAPI.dashboardPathForRole(user.role) : 'index.html'}">
                        <img src="images/logo.svg" alt="EduQuest logo" width="38" height="38">
                        <span>EduQuest</span>
                    </a>
                    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#eduNavbarMenu"
                            aria-controls="eduNavbarMenu" aria-expanded="false" aria-label="Toggle navigation">
                        <span class="navbar-toggler-icon"></span>
                    </button>
                    <div class="collapse navbar-collapse" id="eduNavbarMenu">
                        <ul class="navbar-nav mx-auto mb-2 mb-lg-0 gap-lg-1">
                            ${navItems}
                        </ul>
                        <div class="d-flex flex-wrap align-items-center gap-2">
                            <div class="lang-switch" role="group" aria-label="Language selector">
                                <button type="button" data-lang="en" aria-pressed="${i18n.getLang() === 'en'}">EN</button>
                                <button type="button" data-lang="ta" aria-pressed="${i18n.getLang() === 'ta'}">தமிழ்</button>
                            </div>
                            ${rightActions}
                        </div>
                    </div>
                </div>
            </nav>
        `;

        header.querySelectorAll('.lang-switch button').forEach(btn => {
            btn.addEventListener('click', () => i18n.setLang(btn.dataset.lang));
        });
        const logoutBtn = document.getElementById('eqLogoutBtn');
        if (logoutBtn) logoutBtn.addEventListener('click', () => window.EduAPI.logout());
        i18n.applyTranslations();
    }

    function renderFooter() {
        const footer = document.getElementById('eqFooter');
        if (!footer) return;
        footer.innerHTML = `
            <footer class="eq-footer">
                <div class="container">
                    <div class="row g-4 pb-4 border-bottom border-secondary border-opacity-25">
                        <div class="col-lg-5">
                            <div class="d-flex align-items-center gap-2 mb-3">
                                <img src="images/logo.svg" alt="EduQuest logo" width="34" height="34">
                                <span class="fs-4 fw-bold text-white">EduQuest</span>
                            </div>
                            <p class="small mb-2" data-i18n="footer_tagline">Making quality, joyful education accessible for every rural learner in English and Tamil.</p>
                            <p class="small text-secondary mb-0">Learn, Play, Grow!</p>
                        </div>
                        <div class="col-6 col-lg-3">
                            <h2 class="h6 text-white fw-bold mb-3" data-i18n="footer_links">Quick Links</h2>
                            <ul class="list-unstyled small d-grid gap-2">
                                <li><a href="index.html" data-i18n="nav_home">Home</a></li>
                                <li><a href="subjects.html" data-i18n="nav_courses">Courses</a></li>
                                <li><a href="leaderboard.html" data-i18n="nav_leaderboard">Leaderboard</a></li>
                                <li><a href="contact.html" data-i18n="nav_contact">Contact</a></li>
                            </ul>
                        </div>
                        <div class="col-6 col-lg-4">
                            <h2 class="h6 text-white fw-bold mb-3" data-i18n="footer_contact">Contact Info</h2>
                            <ul class="list-unstyled small d-grid gap-2">
                                <li><i class="bi bi-envelope me-2 text-primary"></i>support@eduquest.org</li>
                                <li><i class="bi bi-telephone me-2 text-primary"></i>+91 452 248 9012</li>
                                <li><i class="bi bi-geo-alt me-2 text-primary"></i>Rural Education Innovation Hub, Tamil Nadu, India</li>
                            </ul>
                        </div>
                    </div>
                    <div class="pt-3 d-flex flex-wrap justify-content-between align-items-center gap-2 small">
                        <span data-i18n="footer_rights">© 2026 EduQuest — Gamified Learning Platform for Rural Education.</span>
                        <span class="text-secondary">Built with Spring Boot, MySQL &amp; Bootstrap 5</span>
                    </div>
                </div>
            </footer>
        `;
        i18n.applyTranslations();
    }

    // Reusable pagination helper
    function paginate(items, page, pageSize) {
        const total = items.length;
        const totalPages = Math.max(1, Math.ceil(total / pageSize));
        const current = Math.min(Math.max(1, page), totalPages);
        const start = (current - 1) * pageSize;
        return { slice: items.slice(start, start + pageSize), page: current, totalPages, total };
    }

    function renderPagination(container, page, totalPages, onPage) {
        if (!container) return;
        if (totalPages <= 1) {
            container.innerHTML = '';
            return;
        }
        let html = '<nav aria-label="Table pagination"><ul class="pagination pagination-sm justify-content-end mb-0">';
        html += `<li class="page-item ${page === 1 ? 'disabled' : ''}"><button class="page-link" data-page="${page - 1}">Previous</button></li>`;
        for (let i = 1; i <= totalPages; i++) {
            html += `<li class="page-item ${i === page ? 'active' : ''}"><button class="page-link" data-page="${i}">${i}</button></li>`;
        }
        html += `<li class="page-item ${page === totalPages ? 'disabled' : ''}"><button class="page-link" data-page="${page + 1}">Next</button></li>`;
        html += '</ul></nav>';
        container.innerHTML = html;
        container.querySelectorAll('button[data-page]').forEach(btn => {
            btn.addEventListener('click', () => {
                const p = Number(btn.dataset.page);
                if (p >= 1 && p <= totalPages) onPage(p);
            });
        });
    }

    window.EduUI = {
        esc,
        formatDate,
        formatRelative,
        showToast,
        announceBadges,
        renderNavbar,
        renderFooter,
        paginate,
        renderPagination
    };
})();
