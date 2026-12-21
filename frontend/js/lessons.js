let allLessons = [];
let subjectsList = [];
let activeLessonId = null;
let currentPage = 1;
const PAGE_SIZE = 7;
let lessonModal = null;

document.addEventListener('DOMContentLoaded', async () => {
    const user = window.EduAPI.requireAuth();
    if (!user) return;
    window.EduUI.renderNavbar('lessons');
    window.EduUI.renderFooter();

    const isStaff = user.role === 'TEACHER' || user.role === 'ADMIN';
    if (isStaff) {
        document.getElementById('addLessonBtn').classList.remove('d-none');
        lessonModal = new bootstrap.Modal(document.getElementById('lessonModal'));
        document.getElementById('addLessonBtn').addEventListener('click', () => {
            document.getElementById('lessonForm').reset();
            document.getElementById('lId').value = '';
            document.getElementById('lessonModalTitle').textContent = 'Add New Lesson';
            lessonModal.show();
        });
        document.getElementById('lessonForm').addEventListener('submit', saveLesson);
    }

    ['lesSearch', 'lesSubjectFilter', 'lesDiffFilter', 'lesStatusFilter'].forEach(id => {
        document.getElementById(id).addEventListener('input', () => { currentPage = 1; renderLessonsList(); });
        document.getElementById(id).addEventListener('change', () => { currentPage = 1; renderLessonsList(); });
    });

    await loadSubjectsDropdown();
    const params = new URLSearchParams(window.location.search);
    if (params.get('subjectId')) {
        document.getElementById('lesSubjectFilter').value = params.get('subjectId');
    }
    await loadLessons();
    if (params.get('lessonId')) {
        openLesson(Number(params.get('lessonId')));
    } else if (allLessons.length) {
        const filtered = getFilteredLessons();
        if (filtered.length) openLesson(filtered[0].id);
    }
});

async function loadSubjectsDropdown() {
    subjectsList = await window.EduAPI.get('/subjects');
    const filterSel = document.getElementById('lesSubjectFilter');
    const modalSel = document.getElementById('lSubject');
    subjectsList.forEach(s => {
        filterSel.insertAdjacentHTML('beforeend', `<option value="${s.id}">${window.EduUI.esc(s.name)}</option>`);
        modalSel.insertAdjacentHTML('beforeend', `<option value="${s.id}">${window.EduUI.esc(s.name)}</option>`);
    });
}

async function loadLessons() {
    allLessons = await window.EduAPI.get('/lessons');
    renderLessonsList();
}

function getFilteredLessons() {
    const q = document.getElementById('lesSearch').value.trim().toLowerCase();
    const sid = document.getElementById('lesSubjectFilter').value;
    const diff = document.getElementById('lesDiffFilter').value;
    const st = document.getElementById('lesStatusFilter').value;
    return allLessons.filter(l => {
        const matchQ = !q || l.title.toLowerCase().includes(q) || l.description.toLowerCase().includes(q) || l.category.toLowerCase().includes(q);
        const matchS = !sid || String(l.subjectId) === sid;
        const matchD = !diff || l.difficultyLevel === diff;
        const matchSt = !st || l.completionStatus === st;
        return matchQ && matchS && matchD && matchSt;
    });
}

function renderLessonsList() {
    const filtered = getFilteredLessons();
    document.getElementById('lesCount').textContent = filtered.length;
    const { slice, page, totalPages } = window.EduUI.paginate(filtered, currentPage, PAGE_SIZE);
    currentPage = page;

    const listEl = document.getElementById('lessonsList');
    if (!slice.length) {
        listEl.innerHTML = `<div class="text-center py-4 text-secondary small">${window.EduI18n.t('no_records')}</div>`;
        document.getElementById('lessonsPagination').innerHTML = '';
        return;
    }

    listEl.innerHTML = slice.map(l => {
        const statusBadge = l.completionStatus === 'COMPLETED'
            ? '<span class="badge rounded-pill text-bg-success"><i class="bi bi-check2"></i> Done</span>'
            : (l.completionStatus === 'IN_PROGRESS'
                ? '<span class="badge rounded-pill text-bg-warning">In Progress</span>'
                : `<span class="badge rounded-pill theme-blue">+${l.pointsReward} pts</span>`);
        const isActive = activeLessonId === l.id;
        return `
            <button type="button" class="text-start p-3 rounded-3 border w-100 bg-white ${isActive ? 'border-primary shadow-sm' : ''}"
                    style="${isActive ? 'background:#EFF6FF!important;border-width:2px!important;' : ''}"
                    onclick="openLesson(${l.id})">
                <div class="d-flex justify-content-between align-items-start gap-2 mb-1">
                    <span class="fw-bold small">${window.EduUI.esc(window.EduI18n.localizedField(l, 'title', 'titleTa'))}</span>
                    ${statusBadge}
                </div>
                <div class="text-secondary" style="font-size:0.78rem;">
                    ${window.EduUI.esc(l.subjectName)} • ${window.EduUI.esc(l.category)} • ${l.estimatedMinutes} min
                </div>
            </button>
        `;
    }).join('');

    window.EduUI.renderPagination(document.getElementById('lessonsPagination'), page, totalPages, (p) => {
        currentPage = p;
        renderLessonsList();
    });
}

window.openLesson = async (id) => {
    activeLessonId = id;
    renderLessonsList();
    const reader = document.getElementById('lessonReader');
    reader.innerHTML = '<div class="text-center py-5 text-secondary">Loading lesson...</div>';
    try {
        const l = await window.EduAPI.get(`/lessons/${id}`);
        const idx = allLessons.findIndex(x => x.id === l.id);
        if (idx >= 0) allLessons[idx] = l;
        const user = window.EduAPI.getUser();
        const isStaff = user && (user.role === 'TEACHER' || user.role === 'ADMIN');

        reader.innerHTML = `
            <div class="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-3 pb-3 border-bottom">
                <div>
                    <div class="d-flex flex-wrap gap-2 mb-2">
                        <span class="badge rounded-pill theme-blue">${window.EduUI.esc(l.subjectName)}</span>
                        <span class="badge rounded-pill theme-purple">${window.EduUI.esc(l.difficultyLevel)}</span>
                        <span class="badge rounded-pill text-bg-light border">${window.EduUI.esc(l.category)}</span>
                        <span class="badge rounded-pill text-bg-light border"><i class="bi bi-clock me-1"></i>${l.estimatedMinutes} min</span>
                    </div>
                    <h2 class="h4 fw-bold mb-1">${window.EduUI.esc(window.EduI18n.localizedField(l, 'title', 'titleTa'))}</h2>
                    <p class="text-secondary small mb-0">${window.EduUI.esc(l.description)}</p>
                </div>
                ${isStaff ? `
                    <div class="d-flex gap-1">
                        <button class="btn btn-sm btn-outline-primary" onclick="editLesson(${l.id})"><i class="bi bi-pencil me-1"></i>Edit</button>
                        <button class="btn btn-sm btn-outline-danger" onclick="deleteLesson(${l.id})"><i class="bi bi-trash"></i></button>
                    </div>` : ''}
            </div>

            <div class="lesson-content mb-4">${l.content}</div>

            ${l.resourceUrl ? `
                <div class="p-3 rounded-3 bg-light border d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
                    <span class="small fw-semibold"><i class="bi bi-paperclip text-primary me-1"></i>Additional Study Resource</span>
                    <a href="${window.EduUI.esc(l.resourceUrl)}" target="_blank" rel="noopener noreferrer" class="btn btn-sm btn-eq-outline">Open Resource <i class="bi bi-box-arrow-up-right ms-1"></i></a>
                </div>` : ''}

            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 pt-3 border-top">
                <a href="quiz.html?subjectId=${l.subjectId}" class="btn btn-eq-outline">
                    <i class="bi bi-patch-question me-1"></i>Practice ${window.EduUI.esc(l.subjectName)} Quiz
                </a>
                ${user.role === 'STUDENT' ? (l.completionStatus === 'COMPLETED'
                    ? '<span class="btn btn-success disabled fw-semibold"><i class="bi bi-check-circle-fill me-1"></i>Completed!</span>'
                    : `<button type="button" id="completeLessonBtn" class="btn btn-eq-primary" onclick="completeLesson(${l.id})">
                           <i class="bi bi-check2-circle me-1"></i>Mark as Completed (+${l.pointsReward} pts)
                       </button>`) : ''}
            </div>
        `;
        renderLessonsList();
    } catch (err) {
        reader.innerHTML = `<div class="alert alert-danger mb-0">${window.EduUI.esc(err.message)}</div>`;
    }
};

window.completeLesson = async (id) => {
    const btn = document.getElementById('completeLessonBtn');
    if (btn) btn.disabled = true;
    try {
        const res = await window.EduAPI.post(`/lessons/${id}/complete`, {});
        window.EduUI.showToast(res.message, 'success', 'Great Job!');
        window.EduUI.announceBadges(res.newBadges);
        await openLesson(id);
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
        if (btn) btn.disabled = false;
    }
};

window.editLesson = (id) => {
    const l = allLessons.find(x => x.id === id);
    if (!l) return;
    document.getElementById('lId').value = l.id;
    document.getElementById('lSubject').value = l.subjectId;
    document.getElementById('lCategory').value = l.category;
    document.getElementById('lTitle').value = l.title;
    document.getElementById('lTitleTa').value = l.titleTa || '';
    document.getElementById('lDiff').value = l.difficultyLevel;
    document.getElementById('lDesc').value = l.description;
    document.getElementById('lContent').value = l.content;
    document.getElementById('lResource').value = l.resourceUrl || '';
    document.getElementById('lMinutes').value = l.estimatedMinutes;
    document.getElementById('lPoints').value = l.pointsReward;
    document.getElementById('lessonModalTitle').textContent = 'Edit Lesson';
    lessonModal.show();
};

async function saveLesson(e) {
    e.preventDefault();
    const id = document.getElementById('lId').value;
    const payload = {
        subjectId: Number(document.getElementById('lSubject').value),
        category: document.getElementById('lCategory').value.trim(),
        title: document.getElementById('lTitle').value.trim(),
        titleTa: document.getElementById('lTitleTa').value.trim(),
        difficultyLevel: document.getElementById('lDiff').value,
        description: document.getElementById('lDesc').value.trim(),
        content: document.getElementById('lContent').value.trim(),
        resourceUrl: document.getElementById('lResource').value.trim() || null,
        estimatedMinutes: Number(document.getElementById('lMinutes').value),
        pointsReward: Number(document.getElementById('lPoints').value)
    };
    try {
        const saved = id ? await window.EduAPI.put(`/lessons/${id}`, payload) : await window.EduAPI.post('/lessons', payload);
        lessonModal.hide();
        window.EduUI.showToast(id ? 'Lesson updated.' : 'Lesson created.');
        await loadLessons();
        openLesson(saved.id);
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
}

window.deleteLesson = async (id) => {
    if (!confirm('Delete this lesson?')) return;
    try {
        await window.EduAPI.del(`/lessons/${id}`);
        window.EduUI.showToast('Lesson deleted.');
        activeLessonId = null;
        document.getElementById('lessonReader').innerHTML = '<div class="text-center py-5 text-secondary">Select a lesson to read.</div>';
        await loadLessons();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
};
