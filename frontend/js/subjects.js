let allSubjects = [];
let subjectModal = null;

document.addEventListener('DOMContentLoaded', () => {
    window.EduUI.renderNavbar('subjects');
    window.EduUI.renderFooter();
    const user = window.EduAPI.getUser();
    const isStaff = user && (user.role === 'TEACHER' || user.role === 'ADMIN');

    if (isStaff) {
        document.getElementById('addSubjectBtn').classList.remove('d-none');
        subjectModal = new bootstrap.Modal(document.getElementById('subjectModal'));
        document.getElementById('addSubjectBtn').addEventListener('click', () => {
            document.getElementById('subjectForm').reset();
            document.getElementById('subId').value = '';
            document.getElementById('subjectModalTitle').textContent = 'Add Subject';
        });
        document.getElementById('subjectForm').addEventListener('submit', saveSubject);
    }

    ['subSearch', 'subLevelFilter', 'subSort'].forEach(id => {
        document.getElementById(id).addEventListener('input', renderSubjects);
        document.getElementById(id).addEventListener('change', renderSubjects);
    });
    window.addEventListener('eduquest:lang-changed', renderSubjects);
    loadSubjects();
});

async function loadSubjects() {
    try {
        allSubjects = await window.EduAPI.get('/subjects');
        renderSubjects();
    } catch (err) {
        document.getElementById('subjectsGrid').innerHTML =
            `<div class="col-12"><div class="alert alert-danger">${window.EduUI.esc(err.message)}</div></div>`;
    }
}

function renderSubjects() {
    const q = document.getElementById('subSearch').value.trim().toLowerCase();
    const level = document.getElementById('subLevelFilter').value;
    const sort = document.getElementById('subSort').value;
    const user = window.EduAPI.getUser();
    const isStaff = user && (user.role === 'TEACHER' || user.role === 'ADMIN');

    let list = allSubjects.filter(s => {
        const matchQ = !q || s.name.toLowerCase().includes(q) || s.code.toLowerCase().includes(q) || s.description.toLowerCase().includes(q);
        const matchL = !level || s.learningLevel === level;
        return matchQ && matchL;
    });

    list.sort((a, b) => {
        if (sort === 'lessons') return b.lessonCount - a.lessonCount;
        if (sort === 'progress') return (b.completionPercentage || 0) - (a.completionPercentage || 0);
        return a.name.localeCompare(b.name);
    });

    const grid = document.getElementById('subjectsGrid');
    if (!list.length) {
        grid.innerHTML = `<div class="col-12 text-center py-5 text-secondary"><i class="bi bi-search fs-2 d-block mb-2"></i>${window.EduI18n.t('no_records')}</div>`;
        return;
    }

    grid.innerHTML = list.map(s => {
        const name = window.EduI18n.localizedField(s, 'name', 'nameTa');
        const desc = window.EduI18n.localizedField(s, 'description', 'descriptionTa');
        return `
            <div class="col-md-6 col-lg-4">
                <div class="eq-card eq-card-hover p-4 h-100 d-flex flex-column">
                    <div class="d-flex justify-content-between align-items-start">
                        <div class="subject-icon-box theme-${window.EduUI.esc(s.colorTheme || 'blue')}">
                            <i class="bi ${window.EduUI.esc(s.iconName || 'bi-book')}"></i>
                        </div>
                        <div class="d-flex gap-1">
                            <span class="badge rounded-pill theme-blue">${window.EduUI.esc(s.code)}</span>
                            <span class="badge rounded-pill theme-purple">${window.EduUI.esc(s.learningLevel)}</span>
                        </div>
                    </div>
                    <h2 class="h5 fw-bold mb-1">${window.EduUI.esc(name)}</h2>
                    <div class="small text-secondary mb-2"><i class="bi bi-person-badge me-1"></i>${window.EduUI.esc(s.teacherName || 'EduQuest Faculty')}</div>
                    <p class="text-secondary small flex-grow-1">${window.EduUI.esc(desc)}</p>
                    ${user && user.role === 'STUDENT' ? `
                        <div class="mb-3">
                            <div class="d-flex justify-content-between small fw-semibold mb-1">
                                <span>Progress</span><span>${s.completedLessons}/${s.lessonCount} (${s.completionPercentage}%)</span>
                            </div>
                            <div class="progress eq-progress"><div class="progress-bar" style="width:${s.completionPercentage}%;"></div></div>
                        </div>` : ''}
                    <div class="d-flex justify-content-between align-items-center pt-3 border-top gap-2">
                        <span class="small text-secondary"><i class="bi bi-journal-text me-1 text-primary"></i>${s.lessonCount} Lessons • ${s.quizCount} Quizzes</span>
                        <div class="d-flex gap-1">
                            ${isStaff ? `
                                <button class="btn btn-sm btn-outline-primary" onclick="editSubject(${s.id})" aria-label="Edit subject"><i class="bi bi-pencil"></i></button>
                                <button class="btn btn-sm btn-outline-danger" onclick="deleteSubject(${s.id})" aria-label="Delete subject"><i class="bi bi-trash"></i></button>
                            ` : ''}
                            <a href="lessons.html?subjectId=${s.id}" class="btn btn-sm btn-eq-primary px-3">${window.EduI18n.t('btn_view_lessons')}</a>
                        </div>
                    </div>
                </div>
            </div>
        `;
    }).join('');
}

window.editSubject = (id) => {
    const s = allSubjects.find(x => x.id === id);
    if (!s) return;
    document.getElementById('subId').value = s.id;
    document.getElementById('subName').value = s.name;
    document.getElementById('subCode').value = s.code;
    document.getElementById('subNameTa').value = s.nameTa || '';
    document.getElementById('subDesc').value = s.description;
    document.getElementById('subLevel').value = s.learningLevel;
    document.getElementById('subColor').value = s.colorTheme || 'blue';
    document.getElementById('subIcon').value = s.iconName || 'bi-book';
    document.getElementById('subjectModalTitle').textContent = 'Edit Subject';
    subjectModal.show();
};

async function saveSubject(e) {
    e.preventDefault();
    const id = document.getElementById('subId').value;
    const payload = {
        name: document.getElementById('subName').value.trim(),
        code: document.getElementById('subCode').value.trim(),
        nameTa: document.getElementById('subNameTa').value.trim(),
        description: document.getElementById('subDesc').value.trim(),
        learningLevel: document.getElementById('subLevel').value,
        colorTheme: document.getElementById('subColor').value,
        iconName: document.getElementById('subIcon').value.trim()
    };
    try {
        if (id) await window.EduAPI.put(`/subjects/${id}`, payload);
        else await window.EduAPI.post('/subjects', payload);
        subjectModal.hide();
        window.EduUI.showToast(id ? 'Subject updated.' : 'Subject created.');
        loadSubjects();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
}

window.deleteSubject = async (id) => {
    if (!confirm('Remove this subject from the active catalog?')) return;
    try {
        await window.EduAPI.del(`/subjects/${id}`);
        window.EduUI.showToast('Subject removed.');
        loadSubjects();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
};
