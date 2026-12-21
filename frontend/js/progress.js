let prLessons = [];
let prPage = 1;

document.addEventListener('DOMContentLoaded', () => {
    const user = window.EduAPI.requireAuth(['STUDENT', 'ADMIN']);
    if (!user) return;
    window.EduUI.renderNavbar('progress');
    window.EduUI.renderFooter();
    document.getElementById('prStatusFilter').addEventListener('change', () => { prPage = 1; renderLessonsTable(); });
    loadProgress();
});

async function loadProgress() {
    try {
        const d = await window.EduAPI.get('/progress/me');
        document.getElementById('prCompleted').textContent = d.completedLessons;
        document.getElementById('prPending').textContent = d.pendingLessons;
        document.getElementById('prQuizzes').textContent = d.quizzesAttempted;
        document.getElementById('prAvg').textContent = `${d.averageQuizScore}%`;

        prLessons = d.lessons || [];
        renderCharts(d.subjectProgress || [], d.weeklyActivity || []);
        renderLessonsTable();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
}

function renderCharts(subjects, weekly) {
    if (typeof Chart === 'undefined') return;
    new Chart(document.getElementById('prSubjectChart'), {
        type: 'bar',
        data: {
            labels: subjects.map(s => s.subjectName),
            datasets: [{
                label: 'Completion %',
                data: subjects.map(s => s.completionPercentage),
                backgroundColor: ['#2563EB', '#7C3AED', '#4F46E5', '#0D9488', '#059669', '#D97706'],
                borderRadius: 8
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: { y: { beginAtZero: true, max: 100 } },
            plugins: { legend: { display: false } }
        }
    });

    new Chart(document.getElementById('prWeeklyChart'), {
        type: 'line',
        data: {
            labels: weekly.map(w => w.dayLabel),
            datasets: [{
                label: 'Points Earned',
                data: weekly.map(w => w.pointsEarned),
                borderColor: '#7C3AED',
                backgroundColor: 'rgba(124, 58, 237, 0.14)',
                fill: true,
                tension: 0.35,
                pointRadius: 5
            }]
        },
        options: { responsive: true, maintainAspectRatio: false, scales: { y: { beginAtZero: true } } }
    });
}

function renderLessonsTable() {
    const f = document.getElementById('prStatusFilter').value;
    const filtered = prLessons.filter(l => {
        if (f === 'COMPLETED') return l.completionStatus === 'COMPLETED';
        if (f === 'PENDING') return l.completionStatus !== 'COMPLETED';
        return true;
    });
    const { slice, page, totalPages } = window.EduUI.paginate(filtered, prPage, 10);
    prPage = page;
    const tbody = document.getElementById('prLessonsBody');
    if (!slice.length) {
        tbody.innerHTML = `<tr><td colspan="6" class="text-center py-4 text-secondary">${window.EduI18n.t('no_records')}</td></tr>`;
        return;
    }
    tbody.innerHTML = slice.map(l => `
        <tr>
            <td class="fw-semibold">${window.EduUI.esc(l.title)}</td>
            <td>${window.EduUI.esc(l.subjectName)}</td>
            <td><span class="badge rounded-pill theme-blue">${window.EduUI.esc(l.difficultyLevel)}</span></td>
            <td>+${l.pointsReward}</td>
            <td>${l.completionStatus === 'COMPLETED' ? '<span class="badge text-bg-success">Completed</span>' : '<span class="badge text-bg-warning">Pending</span>'}</td>
            <td><a href="lessons.html?lessonId=${l.id}" class="btn btn-sm btn-eq-outline py-1 px-2">${l.completionStatus === 'COMPLETED' ? 'Review' : 'Open'}</a></td>
        </tr>
    `).join('');
    window.EduUI.renderPagination(document.getElementById('prPagination'), page, totalPages, (p) => { prPage = p; renderLessonsTable(); });
}
