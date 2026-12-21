document.addEventListener('DOMContentLoaded', () => {
    const isLogin = Boolean(document.getElementById('loginForm'));
    window.EduUI.renderNavbar(isLogin ? 'login' : 'register');
    window.EduUI.renderFooter();

    // Redirect already-logged-in users to their dashboard
    if (window.EduAPI.isAuthenticated()) {
        const user = window.EduAPI.getUser();
        window.location.href = window.EduAPI.dashboardPathForRole(user.role);
        return;
    }

    if (isLogin) initLogin();
    else initRegister();
});

function initLogin() {
    const form = document.getElementById('loginForm');
    const alertBox = document.getElementById('authAlert');
    const toggleBtn = document.getElementById('toggleLoginPw');
    const pwInput = document.getElementById('loginPassword');

    toggleBtn?.addEventListener('click', () => {
        const isPw = pwInput.type === 'password';
        pwInput.type = isPw ? 'text' : 'password';
        toggleBtn.innerHTML = `<i class="bi bi-eye${isPw ? '-slash' : ''}"></i>`;
    });

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        alertBox.classList.add('d-none');
        const email = document.getElementById('loginEmail').value.trim();
        const password = pwInput.value;

        if (!email || !password) {
            alertBox.textContent = 'Please enter both your email address and password.';
            alertBox.classList.remove('d-none');
            return;
        }

        const btn = document.getElementById('loginSubmitBtn');
        btn.disabled = true;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Signing in...';
        try {
            const resp = await window.EduAPI.post('/auth/login', { email, password });
            window.EduAPI.saveSession(resp.token, resp.user);
            if (resp.user.preferredLanguage) {
                window.EduI18n.setLang(resp.user.preferredLanguage);
            }
            const redirect = new URLSearchParams(window.location.search).get('redirect');
            window.location.href = redirect || window.EduAPI.dashboardPathForRole(resp.user.role);
        } catch (err) {
            alertBox.textContent = err.message;
            alertBox.classList.remove('d-none');
            btn.disabled = false;
            btn.innerHTML = '<i class="bi bi-box-arrow-in-right me-2"></i>Login';
        }
    });

    // Forgot & Reset Password modals
    document.getElementById('forgotForm')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        const fb = document.getElementById('forgotFeedback');
        try {
            const resp = await window.EduAPI.post('/auth/forgot-password', {
                email: document.getElementById('forgotEmail').value.trim()
            });
            fb.className = 'alert alert-success small';
            fb.textContent = resp.message + ' (For local setup, check the Spring Boot console log for the reset code.)';
        } catch (err) {
            fb.className = 'alert alert-danger small';
            fb.textContent = err.message;
        }
    });

    document.getElementById('resetForm')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        const fb = document.getElementById('forgotFeedback');
        try {
            const resp = await window.EduAPI.post('/auth/reset-password', {
                token: document.getElementById('resetToken').value.trim(),
                newPassword: document.getElementById('resetNewPw').value,
                confirmPassword: document.getElementById('resetConfirmPw').value
            });
            fb.className = 'alert alert-success small';
            fb.textContent = resp.message;
        } catch (err) {
            fb.className = 'alert alert-danger small';
            fb.textContent = err.message;
        }
    });
}

function initRegister() {
    const form = document.getElementById('registerForm');
    const alertBox = document.getElementById('regAlert');

    const updateRoleFields = () => {
        const isTeacher = document.getElementById('roleTeacher').checked;
        document.getElementById('studentGradeCol').classList.toggle('d-none', isTeacher);
        document.getElementById('studentDistrictCol').classList.toggle('d-none', isTeacher);
        document.getElementById('teacherDeptCol').classList.toggle('d-none', !isTeacher);
        document.getElementById('teacherQualCol').classList.toggle('d-none', !isTeacher);
    };
    document.querySelectorAll('input[name="role"]').forEach(r => r.addEventListener('change', updateRoleFields));

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        alertBox.classList.add('d-none');

        const password = document.getElementById('regPassword').value;
        const confirmPassword = document.getElementById('regConfirm').value;
        if (password !== confirmPassword) {
            alertBox.textContent = 'Password and confirm password do not match.';
            alertBox.classList.remove('d-none');
            return;
        }

        const role = document.querySelector('input[name="role"]:checked').value;
        const payload = {
            fullName: document.getElementById('regName').value.trim(),
            email: document.getElementById('regEmail').value.trim(),
            phone: document.getElementById('regPhone').value.trim(),
            role,
            preferredLanguage: document.getElementById('regLang').value,
            password,
            confirmPassword,
            gradeLevel: document.getElementById('regGrade').value,
            villageDistrict: document.getElementById('regDistrict').value.trim(),
            department: document.getElementById('regDept').value.trim(),
            qualification: document.getElementById('regQual').value.trim()
        };

        const btn = document.getElementById('regSubmitBtn');
        btn.disabled = true;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Creating account...';
        try {
            const resp = await window.EduAPI.post('/auth/register', payload);
            window.EduAPI.saveSession(resp.token, resp.user);
            window.EduI18n.setLang(resp.user.preferredLanguage || 'en');
            window.location.href = window.EduAPI.dashboardPathForRole(resp.user.role);
        } catch (err) {
            let msg = err.message;
            if (err.details && typeof err.details === 'object') {
                msg += ' ' + Object.values(err.details).join(' ');
            }
            alertBox.textContent = msg;
            alertBox.classList.remove('d-none');
            btn.disabled = false;
            btn.innerHTML = '<i class="bi bi-person-plus-fill me-2"></i>Create Account';
        }
    });
}
