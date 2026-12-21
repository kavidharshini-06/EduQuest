let lbData = [];
let lbSortField = 'totalPoints';
let lbSortAsc = false;
let lbPage = 1;

document.addEventListener('DOMContentLoaded', () => {
    const user = window.EduAPI.requireAuth();
    if (!user) return;
    window.EduUI.renderNavbar('leaderboard');
    window.EduUI.renderFooter();

    document.getElementById('lbSearch').addEventListener('input', () => { lbPage = 1; renderTable(); });
    document.querySelectorAll('th.sortable').forEach(th => {
        th.addEventListener('click', () => {
            const f = th.dataset.sort;
            if (lbSortField === f) lbSortAsc = !lbSortAsc;
            else { lbSortField = f; lbSortAsc = false; }
            renderTable();
        });
    });
    loadLeaderboard();
});

async function loadLeaderboard() {
    try {
        lbData = await window.EduAPI.get('/leaderboard');
        renderPodium(lbData.slice(0, 3));
        renderTable();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
}

function renderPodium(top) {
    const colors = ['rank-1', 'rank-2', 'rank-3'];
    const labels = ['🥇 1st Place', '🥈 2nd Place', '🥉 3rd Place'];
    document.getElementById('podiumGrid').innerHTML = top.map((s, i) => `
        <div class="col-md-4">
            <div class="eq-card p-4 text-center h-100 ${i === 0 ? 'border-warning border-2 shadow' : ''}">
                <div class="badge rounded-pill ${colors[i]} px-3 py-1 mb-3">${labels[i]}</div>
                <div class="eq-avatar eq-avatar-lg mx-auto mb-2">${window.EduUI.esc(s.initials)}</div>
                <h2 class="h5 fw-bold mb-0">${window.EduUI.esc(s.studentName)}</h2>
                <div class="small text-secondary mb-2">${window.EduUI.esc(s.villageDistrict)}</div>
                <div class="fs-4 fw-bold text-primary">${s.totalPoints} XP</div>
                <div class="small text-secondary">Level ${s.currentLevel} • ${s.badgesCount} badges</div>
            </div>
        </div>
    `).join('');
}

function renderTable() {
    const q = document.getElementById('lbSearch').value.trim().toLowerCase();
    let list = lbData.filter(s => !q || s.studentName.toLowerCase().includes(q) || (s.villageDistrict || '').toLowerCase().includes(q));
    list.sort((a, b) => lbSortAsc ? a[lbSortField] - b[lbSortField] : b[lbSortField] - a[lbSortField]);

    const { slice, page, totalPages } = window.EduUI.paginate(list, lbPage, 10);
    lbPage = page;
    const tbody = document.getElementById('lbTableBody');
    if (!slice.length) {
        tbody.innerHTML = `<tr><td colspan="8" class="text-center py-4 text-secondary">${window.EduI18n.t('no_records')}</td></tr>`;
        return;
    }
    tbody.innerHTML = slice.map(s => {
        const pill = s.rank <= 3 ? `rank-${s.rank}` : 'rank-other';
        return `
            <tr class="${s.currentUser ? 'table-primary' : ''}">
                <td><span class="rank-pill ${pill}">${s.rank}</span></td>
                <td>
                    <div class="d-flex align-items-center gap-2">
                        <span class="eq-avatar" style="width:36px;height:36px;font-size:0.8rem;">${window.EduUI.esc(s.initials)}</span>
                        <div>
                            <div class="fw-bold">${window.EduUI.esc(s.studentName)} ${s.currentUser ? '<span class="badge text-bg-primary ms-1">You</span>' : ''}</div>
                        </div>
                    </div>
                </td>
                <td class="small">${window.EduUI.esc(s.gradeLevel)}</td>
                <td class="small text-secondary">${window.EduUI.esc(s.villageDistrict)}</td>
                <td>${s.completedLessons}</td>
                <td><span class="badge rounded-pill theme-amber">${s.badgesCount}</span></td>
                <td><span class="badge rounded-pill theme-indigo">Lv. ${s.currentLevel}</span></td>
                <td class="fw-bold text-primary">${s.totalPoints} XP</td>
            </tr>
        `;
    }).join('');
    window.EduUI.renderPagination(document.getElementById('lbPagination'), page, totalPages, (p) => { lbPage = p; renderTable(); });
}
