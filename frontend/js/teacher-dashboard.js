let tdStudents = [];
let tdSortField = 'totalPoints';
let tdSortAsc = false;
let tdPage = 1;

document.addEventListener('DOMContentLoaded', () => {
    const user = window.EduAPI.requireAuth(['TEACHER', 'ADMIN']);
    if (!user) return;
    window.EduUI.renderNavbar('teacher-dashboard');
    window.EduUI.renderFooter();

    document.getElementById('tdStudentSearch').addEventListener('input', () => { tdPage = 1; renderStudents(); });
    document.querySelectorAll('th.sortable').forEach(th => {
        th.addEventListener('click', () => {
            const f = th.dataset.sort;
            if (tdSortField === f) tdSortAsc = !tdSortAsc;
            else { tdSortField = f; tdSortAsc = false; }
            renderStudents();
        });
    });
    loadTeacherDashboard();
});

async function loadTeacherDashboard() {
    try {
        const d = await window.EduAPI.get('/teacher/dashboard');
        document.getElementById('tdInitials').textContent = d.profile.initials || 'TC';
        document.getElementById('tdWelcome').textContent = `Welcome, ${d.profile.fullName}`;
        document.getElementById('tdMeta').textContent = `${d.profile.department || 'Faculty'} • ${d.profile.qualification || ''} • ${d.totalQuizzes} Active Quizzes`;
        document.getElementById('tdStudents').textContent = d.totalStudents;
        document.getElementById('tdSubjects').textContent = d.totalSubjects;
        document.getElementById('tdLessons').textContent = d.totalLessons;
        document.getElementById('tdAvgScore').textContent = `${d.averageStudentScore}%`;

        tdStudents = d.studentReports || [];
        renderSubjectChart(d.subjectPerformance || []);
        renderActivities(d.recentStudentActivities || []);
        renderStudents();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
}

function renderSubjectChart(rows) {
    if (typeof Chart === 'undefined') return;
    new Chart(document.getElementById('tdSubjectChart'), {
        type: 'bar',
        data: {
            labels: rows.map(r => r.subjectName),
            datasets: [{
                label: 'Average Quiz Score (%)',
                data: rows.map(r => r.averageQuizScore),
                backgroundColor: 'rgba(37, 99, 235, 0.78)',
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
}

function renderActivities(items) {
    const box = document.getElementById('tdRecentActivities');
    if (!items.length) {
        box.innerHTML = '<p class="text-secondary small">No recent student activity.</p>';
        return;
    }
    box.innerHTML = items.map(a => `
        <div class="p-2 rounded-3 bg-light d-flex align-items-start gap-2">
            <i class="bi ${window.EduUI.esc(a.icon)} text-primary mt-1"></i>
            <div class="small flex-grow-1">
                <div class="fw-semibold">${window.EduUI.esc(a.title)}</div>
                <div class="text-secondary" style="font-size:0.75rem;">${window.EduUI.esc(a.subtitle)} • ${window.EduUI.formatRelative(a.timestamp)}</div>
            </div>
        </div>
    `).join('');
}

function renderStudents() {
    const q = document.getElementById('tdStudentSearch').value.trim().toLowerCase();
    let list = tdStudents.filter(s =>
        !q || s.fullName.toLowerCase().includes(q) || s.email.toLowerCase().includes(q) || (s.villageDistrict || '').toLowerCase().includes(q));
    list.sort((a, b) => tdSortAsc ? a[tdSortField] - b[tdSortField] : b[tdSortField] - a[tdSortField]);

    const { slice, page, totalPages } = window.EduUI.paginate(list, tdPage, 8);
    tdPage = page;
    const tbody = document.getElementById('tdStudentsBody');
    if (!slice.length) {
        tbody.innerHTML = `<tr><td colspan="8" class="text-center py-4 text-secondary">${window.EduI18n.t('no_records')}</td></tr>`;
        return;
    }
    tbody.innerHTML = slice.map(s => `
        <tr>
            <td>
                <div class="fw-bold small">${window.EduUI.esc(s.fullName)}</div>
                <div class="text-secondary" style="font-size:0.75rem;">${window.EduUI.esc(s.email)}</div>
            </td>
            <td class="small">${window.EduUI.esc(s.gradeLevel)}</td>
            <td class="small text-secondary">${window.EduUI.esc(s.villageDistrict)}</td>
            <td>${s.completedLessons}</td>
            <td>${s.quizzesAttempted}</td>
            <td><span class="badge ${s.averageScore >= 70 ? 'text-bg-success' : 'text-bg-warning'}">${s.averageScore}%</span></td>
            <td class="fw-bold text-primary">${s.totalPoints}</td>
            <td><span class="badge rounded-pill theme-purple">${s.badgesEarned}</span></td>
        </tr>
    `).join('');
    window.EduUI.renderPagination(document.getElementById('tdPagination'), page, totalPages, (p) => { tdPage = p; renderStudents(); });
}
