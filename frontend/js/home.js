document.addEventListener('DOMContentLoaded', () => {
    window.EduUI.renderNavbar('home');
    window.EduUI.renderFooter();
    loadHomeData();
    window.addEventListener('eduquest:lang-changed', loadHomeSubjects);
});

let cachedSubjects = [];

async function loadHomeData() {
    await Promise.all([loadHomeStats(), loadHomeSubjects()]);
}

async function loadHomeStats() {
    try {
        const s = await window.EduAPI.get('/public/stats');
        document.getElementById('statStudents').textContent = s.totalStudents;
        document.getElementById('statTeachers').textContent = s.totalTeachers;
        document.getElementById('statSubjects').textContent = s.totalSubjects;
        document.getElementById('statLessons').textContent = s.totalLessons;
        document.getElementById('statQuizzes').textContent = s.totalQuizzes;
        document.getElementById('statAvgScore').textContent = `${s.averageQuizScore}%`;
    } catch {
        // Keep graceful placeholders if backend is not yet started
        ['statStudents','statTeachers','statSubjects','statLessons','statQuizzes','statAvgScore'].forEach(id => {
            const el = document.getElementById(id);
            if (el) el.textContent = '—';
        });
    }
}

async function loadHomeSubjects() {
    const grid = document.getElementById('homeSubjectsGrid');
    if (!grid) return;
    try {
        if (!cachedSubjects.length) {
            cachedSubjects = await window.EduAPI.get('/subjects');
        }
        if (!cachedSubjects.length) {
            grid.innerHTML = `<div class="col-12 text-center text-secondary py-4">${window.EduI18n.t('no_records')}</div>`;
            return;
        }
        grid.innerHTML = cachedSubjects.slice(0, 6).map(sub => {
            const title = window.EduI18n.localizedField(sub, 'name', 'nameTa');
            const desc = window.EduI18n.localizedField(sub, 'description', 'descriptionTa');
            return `
                <div class="col-md-6 col-lg-4">
                    <div class="eq-card eq-card-hover p-4 h-100 d-flex flex-column">
                        <div class="d-flex justify-content-between align-items-start">
                            <div class="subject-icon-box theme-${window.EduUI.esc(sub.colorTheme || 'blue')}">
                                <i class="bi ${window.EduUI.esc(sub.iconName || 'bi-book')}"></i>
                            </div>
                            <span class="badge rounded-pill theme-purple">${window.EduUI.esc(sub.learningLevel)}</span>
                        </div>
                        <h3 class="h5 fw-bold mb-2">${window.EduUI.esc(title)}</h3>
                        <p class="text-secondary small flex-grow-1">${window.EduUI.esc(desc)}</p>
                        <div class="d-flex justify-content-between align-items-center pt-3 border-top small text-secondary">
                            <span><i class="bi bi-journal-text me-1 text-primary"></i>${sub.lessonCount} Lessons</span>
                            <a href="lessons.html?subjectId=${sub.id}" class="btn btn-sm btn-eq-primary px-3" data-i18n="btn_view_lessons">${window.EduI18n.t('btn_view_lessons')}</a>
                        </div>
                    </div>
                </div>
            `;
        }).join('');
    } catch (err) {
        grid.innerHTML = `<div class="col-12"><div class="alert alert-warning mb-0"><i class="bi bi-info-circle me-2"></i>${window.EduUI.esc(err.message)}</div></div>`;
    }
}
