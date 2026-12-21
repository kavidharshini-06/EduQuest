document.addEventListener('DOMContentLoaded', () => {
    window.EduUI.renderNavbar('contact');
    window.EduUI.renderFooter();

    const user = window.EduAPI.getUser();
    if (user) {
        document.getElementById('cName').value = user.fullName || '';
        document.getElementById('cEmail').value = user.email || '';
    }

    document.getElementById('contactForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const alertBox = document.getElementById('contactAlert');
        alertBox.classList.add('d-none');
        const btn = document.getElementById('cSubmitBtn');
        btn.disabled = true;

        try {
            const resp = await window.EduAPI.post('/contact', {
                name: document.getElementById('cName').value.trim(),
                email: document.getElementById('cEmail').value.trim(),
                subject: document.getElementById('cSubject').value.trim(),
                message: document.getElementById('cMessage').value.trim()
            });
            alertBox.className = 'alert alert-success';
            alertBox.innerHTML = `<i class="bi bi-check-circle-fill me-2"></i>${window.EduUI.esc(resp.message)}`;
            document.getElementById('contactForm').reset();
        } catch (err) {
            alertBox.className = 'alert alert-danger';
            alertBox.textContent = err.message;
        } finally {
            btn.disabled = false;
        }
    });
});
