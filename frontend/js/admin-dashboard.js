let adUsers = [];

document.addEventListener('DOMContentLoaded', () => {
    const user = window.EduAPI.requireAuth(['ADMIN']);
    if (!user) return;
    window.EduUI.renderNavbar('admin-dashboard');
    window.EduUI.renderFooter();
    document.getElementById('adUserSearch').addEventListener('input', renderUsers);
    loadAdminOverview();
});

async function loadAdminOverview() {
    try {
        const d = await window.EduAPI.get('/admin/overview');
        document.getElementById('adUsers').textContent = d.totalUsers;
        document.getElementById('adRoles').textContent = `${d.totalStudents} / ${d.totalTeachers}`;
        document.getElementById('adContent').textContent = `${d.totalSubjects} / ${d.totalLessons}`;
        document.getElementById('adMessages').textContent = d.totalContactMessages;
        adUsers = d.users || [];
        renderUsers();
        renderMessages(d.messages || []);
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
}

function renderUsers() {
    const q = document.getElementById('adUserSearch').value.trim().toLowerCase();
    const list = adUsers.filter(u => !q || u.fullName.toLowerCase().includes(q) || u.email.toLowerCase().includes(q) || u.role.toLowerCase().includes(q));
    const tbody = document.getElementById('adUsersBody');
    if (!list.length) {
        tbody.innerHTML = `<tr><td colspan="5" class="text-center py-3 text-secondary">${window.EduI18n.t('no_records')}</td></tr>`;
        return;
    }
    tbody.innerHTML = list.map(u => `
        <tr>
            <td class="fw-semibold">${window.EduUI.esc(u.fullName)}</td>
            <td class="small text-secondary">${window.EduUI.esc(u.email)}</td>
            <td><span class="badge rounded-pill ${u.role === 'ADMIN' ? 'text-bg-dark' : u.role === 'TEACHER' ? 'theme-purple' : 'theme-blue'}">${u.role}</span></td>
            <td>${u.active ? '<span class="badge text-bg-success">Active</span>' : '<span class="badge text-bg-danger">Disabled</span>'}</td>
            <td>
                ${u.role !== 'ADMIN' ? `
                    <button class="btn btn-sm btn-outline-warning me-1" onclick="toggleUser(${u.id}, ${!u.active})">${u.active ? 'Disable' : 'Enable'}</button>
                    <button class="btn btn-sm btn-outline-danger" onclick="removeUser(${u.id})"><i class="bi bi-trash"></i></button>
                ` : '<span class="small text-secondary">Protected</span>'}
            </td>
        </tr>
    `).join('');
}

function renderMessages(messages) {
    const tbody = document.getElementById('adMessagesBody');
    if (!messages.length) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center py-3 text-secondary">No contact messages yet.</td></tr>';
        return;
    }
    tbody.innerHTML = messages.map(m => `
        <tr>
            <td><div class="fw-semibold small">${window.EduUI.esc(m.name)}</div><div class="text-secondary" style="font-size:0.75rem;">${window.EduUI.esc(m.email)}</div></td>
            <td class="small fw-semibold">${window.EduUI.esc(m.subject)}</td>
            <td class="small text-secondary" style="max-width:300px;">${window.EduUI.esc(m.message)}</td>
            <td class="small text-secondary">${window.EduUI.formatDate(m.createdAt)}</td>
            <td><span class="badge ${m.status === 'RESOLVED' ? 'text-bg-success' : 'text-bg-primary'}">${m.status}</span></td>
            <td>
                ${m.status !== 'RESOLVED' ? `<button class="btn btn-sm btn-outline-success" onclick="resolveMsg(${m.id})">Mark Resolved</button>` : '—'}
            </td>
        </tr>
    `).join('');
}

window.toggleUser = async (id, active) => {
    try {
        await window.EduAPI.patch(`/admin/users/${id}/status?active=${active}`);
        window.EduUI.showToast('User status updated.');
        loadAdminOverview();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
};

window.removeUser = async (id) => {
    if (!confirm('Permanently delete this user account?')) return;
    try {
        await window.EduAPI.del(`/admin/users/${id}`);
        window.EduUI.showToast('User deleted.');
        loadAdminOverview();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
};

window.resolveMsg = async (id) => {
    try {
        await window.EduAPI.patch(`/admin/messages/${id}/status?status=RESOLVED`);
        window.EduUI.showToast('Message marked as resolved.');
        loadAdminOverview();
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
};
