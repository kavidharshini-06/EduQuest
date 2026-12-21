let allQuizzes = [];
let activeQuiz = null;
let timerInterval = null;
let quizModal = null;
let questionModal = null;

document.addEventListener('DOMContentLoaded', async () => {
    const user = window.EduAPI.requireAuth();
    if (!user) return;
    window.EduUI.renderNavbar('quiz');
    window.EduUI.renderFooter();

    const isStaff = user.role === 'TEACHER' || user.role === 'ADMIN';
    if (isStaff) {
        document.getElementById('addQuizBtn').classList.remove('d-none');
        quizModal = new bootstrap.Modal(document.getElementById('quizModal'));
        questionModal = new bootstrap.Modal(document.getElementById('questionModal'));
        document.getElementById('addQuizBtn').addEventListener('click', () => quizModal.show());
        document.getElementById('createQuizForm').addEventListener('submit', createQuiz);
        document.getElementById('addQuestionForm').addEventListener('submit', addQuestion);
    }

    document.getElementById('qzSearch').addEventListener('input', renderQuizzes);
    document.getElementById('qzSubjectFilter').addEventListener('change', renderQuizzes);
    document.getElementById('backToQuizzesBtn').addEventListener('click', showCatalog);
    document.getElementById('resultBackBtn').addEventListener('click', showCatalog);
    document.getElementById('quizAttemptForm').addEventListener('submit', submitQuizAttempt);

    await loadSubjects();
    const params = new URLSearchParams(window.location.search);
    if (params.get('subjectId')) document.getElementById('qzSubjectFilter').value = params.get('subjectId');
    await loadQuizzes();
    if (user.role === 'STUDENT') loadQuizHistory();
    if (params.get('quizId')) startQuiz(Number(params.get('quizId')));
});

async function loadSubjects() {
    const subjects = await window.EduAPI.get('/subjects');
    const f = document.getElementById('qzSubjectFilter');
    const nq = document.getElementById('nqSubject');
    subjects.forEach(s => {
        f.insertAdjacentHTML('beforeend', `<option value="${s.id}">${window.EduUI.esc(s.name)}</option>`);
        nq.insertAdjacentHTML('beforeend', `<option value="${s.id}">${window.EduUI.esc(s.name)}</option>`);
    });
}

async function loadQuizzes() {
    allQuizzes = await window.EduAPI.get('/quizzes');
    renderQuizzes();
}

function renderQuizzes() {
    const q = document.getElementById('qzSearch').value.trim().toLowerCase();
    const sid = document.getElementById('qzSubjectFilter').value;
    const user = window.EduAPI.getUser();
    const isStaff = user.role === 'TEACHER' || user.role === 'ADMIN';

    const list = allQuizzes.filter(qz => {
        const mq = !q || qz.title.toLowerCase().includes(q) || (qz.description || '').toLowerCase().includes(q);
        const ms = !sid || String(qz.subjectId) === sid;
        return mq && ms;
    });

    const grid = document.getElementById('quizzesGrid');
    if (!list.length) {
        grid.innerHTML = `<div class="col-12 text-center py-5 text-secondary">${window.EduI18n.t('no_records')}</div>`;
        return;
    }

    grid.innerHTML = list.map(qz => `
        <div class="col-md-6 col-lg-4">
            <div class="eq-card eq-card-hover p-4 h-100 d-flex flex-column">
                <div class="d-flex justify-content-between align-items-start mb-2">
                    <span class="badge rounded-pill theme-blue">${window.EduUI.esc(qz.subjectName)}</span>
                    <span class="badge rounded-pill theme-purple">${window.EduUI.esc(qz.difficultyLevel)}</span>
                </div>
                <h2 class="h5 fw-bold mb-1">${window.EduUI.esc(window.EduI18n.localizedField(qz, 'title', 'titleTa'))}</h2>
                <p class="text-secondary small flex-grow-1">${window.EduUI.esc(qz.description || '')}</p>
                <div class="small text-secondary mb-3 d-flex flex-wrap gap-3">
                    <span><i class="bi bi-list-check text-primary me-1"></i>${qz.questionCount} Questions</span>
                    <span><i class="bi bi-clock text-primary me-1"></i>${qz.timeLimitMinutes} min</span>
                    <span><i class="bi bi-star-fill text-warning me-1"></i>+${qz.pointsPerQuestion}/correct</span>
                </div>
                ${qz.bestScorePercentage !== null && qz.bestScorePercentage !== undefined
                    ? `<div class="mb-3"><span class="badge text-bg-success px-3 py-1">Best Score: ${qz.bestScorePercentage}% (${qz.attemptCount} attempts)</span></div>` : ''}
                <div class="d-flex justify-content-between align-items-center pt-3 border-top gap-2">
                    ${isStaff ? `
                        <button class="btn btn-sm btn-outline-primary" onclick="manageQuestions(${qz.id})"><i class="bi bi-list-ul me-1"></i>Questions</button>
                        <button class="btn btn-sm btn-outline-danger" onclick="deleteQuiz(${qz.id})" aria-label="Delete quiz"><i class="bi bi-trash"></i></button>
                    ` : `<small class="text-secondary">Pass: ${qz.passingPercentage}%</small>
                        <button class="btn btn-sm btn-eq-primary px-3" onclick="startQuiz(${qz.id})" ${qz.questionCount === 0 ? 'disabled' : ''}>
                            <i class="bi bi-play-fill me-1"></i>${qz.attemptCount ? 'Retake Quiz' : 'Start Quiz'}
                        </button>`}
                </div>
            </div>
        </div>
    `).join('');
}

async function loadQuizHistory() {
    try {
        const history = await window.EduAPI.get('/quizzes/history');
        const section = document.getElementById('quizHistorySection');
        const tbody = document.getElementById('quizHistoryBody');
        if (!history.length) {
            section.classList.add('d-none');
            return;
        }
        section.classList.remove('d-none');
        tbody.innerHTML = history.map(r => `
            <tr>
                <td class="fw-semibold">${window.EduUI.esc(r.quizTitle)}</td>
                <td>${window.EduUI.esc(r.subjectName)}</td>
                <td><strong>${r.scoreMarks}/${r.totalMarks}</strong> (${Math.round(r.percentage)}%)</td>
                <td><span class="text-success fw-semibold">${r.correctAnswers} ✓</span> / <span class="text-danger fw-semibold">${r.incorrectAnswers} ✗</span></td>
                <td><span class="badge rounded-pill theme-purple">+${r.pointsEarned} pts</span></td>
                <td>${r.passed ? '<span class="badge text-bg-success">Passed</span>' : '<span class="badge text-bg-warning">Try Again</span>'}</td>
                <td class="small text-secondary">${window.EduUI.formatDate(r.attemptedAt)}</td>
            </tr>
        `).join('');
    } catch { /* ignore */ }
}

function showCatalog() {
    clearInterval(timerInterval);
    document.getElementById('quizCatalogView').classList.remove('d-none');
    document.getElementById('quizAttemptView').classList.add('d-none');
    document.getElementById('quizResultView').classList.add('d-none');
    loadQuizzes();
    if (window.EduAPI.getUser().role === 'STUDENT') loadQuizHistory();
}

window.startQuiz = async (id) => {
    try {
        activeQuiz = await window.EduAPI.get(`/quizzes/${id}`);
        if (!activeQuiz.questions || !activeQuiz.questions.length) {
            window.EduUI.showToast('This quiz has no questions yet.', 'warning');
            return;
        }
        document.getElementById('quizCatalogView').classList.add('d-none');
        document.getElementById('quizResultView').classList.add('d-none');
        document.getElementById('quizAttemptView').classList.remove('d-none');

        document.getElementById('activeQuizSubject').textContent = activeQuiz.subjectName;
        document.getElementById('activeQuizTitle').textContent = activeQuiz.title;
        document.getElementById('activeQuizDesc').textContent = activeQuiz.description || '';

        const container = document.getElementById('quizQuestionsContainer');
        container.innerHTML = activeQuiz.questions.map((q, idx) => `
            <fieldset class="p-3 p-md-4 rounded-4 bg-light border">
                <legend class="h6 fw-bold mb-3 float-none w-auto">Q${idx + 1}. ${window.EduUI.esc(q.questionText)}</legend>
                ${['A', 'B', 'C', 'D'].map(letter => `
                    <label class="quiz-option-card" data-qid="${q.id}" data-opt="${letter}">
                        <input type="radio" class="visually-hidden" name="q_${q.id}" value="${letter}">
                        <span class="option-letter">${letter}</span>
                        <span>${window.EduUI.esc(q['option' + letter])}</span>
                    </label>
                `).join('')}
            </fieldset>
        `).join('');

        container.querySelectorAll('.quiz-option-card').forEach(label => {
            label.addEventListener('click', () => {
                const qid = label.dataset.qid;
                container.querySelectorAll(`.quiz-option-card[data-qid="${qid}"]`).forEach(x => x.classList.remove('selected'));
                label.classList.add('selected');
                const answered = new Set([...container.querySelectorAll('input:checked')].map(i => i.name)).size;
                document.getElementById('quizProgressMeta').textContent = `${answered}/${activeQuiz.questions.length} answered`;
            });
        });
        document.getElementById('quizProgressMeta').textContent = `0/${activeQuiz.questions.length} answered`;

        // Countdown timer
        clearInterval(timerInterval);
        let remaining = (activeQuiz.timeLimitMinutes || 15) * 60;
        const timerEl = document.getElementById('quizTimer');
        const tick = () => {
            const m = String(Math.floor(remaining / 60)).padStart(2, '0');
            const s = String(remaining % 60).padStart(2, '0');
            timerEl.innerHTML = `<i class="bi bi-stopwatch me-1"></i>${m}:${s}`;
            if (remaining <= 0) {
                clearInterval(timerInterval);
                window.EduUI.showToast('Time is up! Submitting your quiz...', 'warning');
                submitQuizAttempt();
            }
            remaining--;
        };
        tick();
        timerInterval = setInterval(tick, 1000);
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
};

async function submitQuizAttempt(e) {
    if (e) e.preventDefault();
    clearInterval(timerInterval);
    const answers = {};
    activeQuiz.questions.forEach(q => {
        const checked = document.querySelector(`input[name="q_${q.id}"]:checked`);
        if (checked) answers[q.id] = checked.value;
    });

    const btn = document.getElementById('submitQuizBtn');
    btn.disabled = true;
    try {
        const res = await window.EduAPI.post(`/quizzes/${activeQuiz.id}/submit`, { answers });
        window.EduUI.announceBadges(res.newBadges);
        renderQuizResult(res);
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    } finally {
        btn.disabled = false;
    }
}

function renderQuizResult(r) {
    document.getElementById('quizAttemptView').classList.add('d-none');
    document.getElementById('quizResultView').classList.remove('d-none');
    const card = document.getElementById('quizResultCard');
    card.innerHTML = `
        <div class="text-center pb-4 mb-4 border-bottom">
            <div class="eq-stat-icon ${r.passed ? 'theme-emerald' : 'theme-warning'} mx-auto mb-3" style="width:72px;height:72px;font-size:2rem;">
                <i class="bi ${r.passed ? 'bi-trophy-fill' : 'bi-arrow-repeat'}"></i>
            </div>
            <h2 class="h3 fw-bold mb-1">${r.passed ? 'Congratulations! You Passed!' : 'Keep Practicing!'}</h2>
            <p class="text-secondary mb-3">${window.EduUI.esc(r.quizTitle)} • ${window.EduUI.esc(r.subjectName)}</p>
            <div class="row g-3 justify-content-center" style="max-width:680px;margin:0 auto;">
                <div class="col-6 col-md-3"><div class="p-3 rounded-3 bg-light"><div class="fs-4 fw-bold text-primary">${Math.round(r.percentage)}%</div><div class="small text-secondary">Score</div></div></div>
                <div class="col-6 col-md-3"><div class="p-3 rounded-3 bg-light"><div class="fs-4 fw-bold text-success">${r.correctAnswers}</div><div class="small text-secondary">Correct</div></div></div>
                <div class="col-6 col-md-3"><div class="p-3 rounded-3 bg-light"><div class="fs-4 fw-bold text-danger">${r.incorrectAnswers}</div><div class="small text-secondary">Incorrect</div></div></div>
                <div class="col-6 col-md-3"><div class="p-3 rounded-3 bg-light"><div class="fs-4 fw-bold" style="color:var(--eq-purple);">+${r.pointsEarned}</div><div class="small text-secondary">XP Earned</div></div></div>
            </div>
            ${r.newBadges && r.newBadges.length ? `<div class="mt-3"><span class="badge rounded-pill text-bg-warning px-3 py-2">New Badge(s): ${r.newBadges.map(b => window.EduUI.esc(b.name)).join(', ')}</span></div>` : ''}
        </div>
        <h3 class="h5 fw-bold mb-3">Detailed Answer Review</h3>
        <div class="d-grid gap-3">
            ${r.details.map((d, idx) => `
                <div class="p-3 rounded-3 border ${d.correct ? 'border-success bg-success bg-opacity-10' : 'border-danger bg-danger bg-opacity-10'}">
                    <div class="fw-bold small mb-1">${d.correct ? '✓' : '✗'} Q${idx + 1}. ${window.EduUI.esc(d.questionText)}</div>
                    <div class="small">Your Answer: <strong>${d.selectedOption || 'Not answered'}</strong> • Correct Answer: <strong>${d.correctOption}</strong></div>
                    ${d.explanation ? `<div class="small text-secondary mt-1"><i class="bi bi-lightbulb me-1"></i>${window.EduUI.esc(d.explanation)}</div>` : ''}
                </div>
            `).join('')}
        </div>
        <div class="mt-4 d-flex gap-2 justify-content-center">
            <button class="btn btn-eq-primary" onclick="startQuiz(${r.quizId})">Retake Quiz</button>
            <a href="leaderboard.html" class="btn btn-eq-outline">View Leaderboard</a>
        </div>
    `;
}

// Teacher / Admin Quiz & Question Management
async function createQuiz(e) {
    e.preventDefault();
    try {
        await window.EduAPI.post('/quizzes', {
            subjectId: Number(document.getElementById('nqSubject').value),
            title: document.getElementById('nqTitle').value.trim(),
            description: document.getElementById('nqDesc').value.trim(),
            difficultyLevel: document.getElementById('nqDiff').value,
            timeLimitMinutes: Number(document.getElementById('nqTime').value),
            passingPercentage: Number(document.getElementById('nqPass').value),
            pointsPerQuestion: 15
        });
        quizModal.hide();
        document.getElementById('createQuizForm').reset();
        window.EduUI.showToast('Quiz created successfully.');
        loadQuizzes();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
}

window.manageQuestions = async (quizId) => {
    document.getElementById('mqQuizId').value = quizId;
    const quiz = await window.EduAPI.get(`/quizzes/${quizId}`);
    const box = document.getElementById('mqExistingQuestions');
    box.innerHTML = quiz.questions.length ? quiz.questions.map((q, i) => `
        <div class="p-2 px-3 rounded-3 bg-light border mb-2 d-flex justify-content-between align-items-start gap-2">
            <div class="small">
                <strong>Q${i + 1}.</strong> ${window.EduUI.esc(q.questionText)}
                <div class="text-success fw-semibold">Answer: ${q.correctOption}</div>
            </div>
            <button class="btn btn-sm btn-outline-danger" onclick="removeQuestion(${q.id}, ${quizId})"><i class="bi bi-trash"></i></button>
        </div>
    `).join('') : '<p class="text-secondary small">No questions added yet.</p>';
    questionModal.show();
};

async function addQuestion(e) {
    e.preventDefault();
    const quizId = Number(document.getElementById('mqQuizId').value);
    try {
        await window.EduAPI.post(`/quizzes/${quizId}/questions`, {
            questionText: document.getElementById('qqText').value.trim(),
            optionA: document.getElementById('qqA').value.trim(),
            optionB: document.getElementById('qqB').value.trim(),
            optionC: document.getElementById('qqC').value.trim(),
            optionD: document.getElementById('qqD').value.trim(),
            correctOption: document.getElementById('qqCorrect').value,
            explanation: document.getElementById('qqExp').value.trim(),
            marks: 1
        });
        document.getElementById('addQuestionForm').reset();
        window.EduUI.showToast('Question added.');
        manageQuestions(quizId);
        loadQuizzes();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
}

window.removeQuestion = async (qId, quizId) => {
    try {
        await window.EduAPI.del(`/quizzes/questions/${qId}`);
        window.EduUI.showToast('Question removed.');
        manageQuestions(quizId);
        loadQuizzes();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
};

window.deleteQuiz = async (id) => {
    if (!confirm('Delete this quiz?')) return;
    try {
        await window.EduAPI.del(`/quizzes/${id}`);
        window.EduUI.showToast('Quiz deleted.');
        loadQuizzes();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
};
