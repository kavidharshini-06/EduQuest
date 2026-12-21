document.addEventListener('DOMContentLoaded', () => {
    const user = window.EduAPI.requireAuth();
    if (!user) return;
    window.EduUI.renderNavbar('rewards');
    window.EduUI.renderFooter();
    loadRewards();
    window.addEventListener('eduquest:lang-changed', loadRewards);
});

async function loadRewards() {
    try {
        const d = await window.EduAPI.get('/rewards');
        document.getElementById('rwPoints').textContent = `${d.totalPoints} XP`;
        document.getElementById('rwLevelTitle').textContent = `Level ${d.currentLevel} (${d.levelProgressPercentage}%)`;
        document.getElementById('rwNextLevel').textContent = `${d.pointsToNextLevel} pts to Level ${d.currentLevel + 1}`;
        document.getElementById('rwLevelBar').style.width = `${d.levelProgressPercentage}%`;
        document.getElementById('rwStreak').textContent = d.streakDays;

        const rGrid = document.getElementById('rewardsGrid');
        rGrid.innerHTML = d.rewards.map(r => `
            <div class="col-sm-6 col-lg-3">
                <div class="badge-card ${r.earned ? 'earned' : 'locked'}">
                    <div class="badge-icon-circle theme-${window.EduUI.esc(r.badgeColor)} mx-auto">
                        <i class="bi ${window.EduUI.esc(r.badgeIcon)}"></i>
                    </div>
                    <h3 class="h6 fw-bold mb-1">${window.EduUI.esc(window.EduI18n.localizedField(r, 'name', 'nameTa'))}</h3>
                    <p class="small text-secondary mb-2">${window.EduUI.esc(window.EduI18n.localizedField(r, 'description', 'descriptionTa'))}</p>
                    <div class="d-flex justify-content-center gap-2 align-items-center">
                        <span class="badge rounded-pill ${r.earned ? 'text-bg-success' : 'text-bg-secondary'}">
                            ${r.earned ? 'Earned ✓' : 'Locked'}
                        </span>
                        <span class="badge rounded-pill theme-purple">+${r.pointsBonus} XP</span>
                    </div>
                    ${r.earned && r.earnedAt ? `<div class="text-secondary mt-2" style="font-size:0.75rem;">${window.EduUI.formatDate(r.earnedAt)}</div>` : ''}
                </div>
            </div>
        `).join('');

        const cGrid = document.getElementById('challengesGrid');
        cGrid.innerHTML = d.dailyChallenges.map(c => `
            <div class="col-md-4">
                <div class="eq-card p-4 h-100 ${c.completed ? 'border-success' : ''}">
                    <div class="d-flex justify-content-between align-items-start mb-2">
                        <span class="badge rounded-pill ${c.completed ? 'text-bg-success' : 'theme-blue'}">${c.completed ? 'Completed' : 'Daily Quest'}</span>
                        <span class="fw-bold text-purple">+${c.rewardPoints} XP</span>
                    </div>
                    <h3 class="h6 fw-bold mb-1">${window.EduUI.esc(window.EduI18n.localizedField(c, 'title', 'titleTa'))}</h3>
                    <p class="small text-secondary mb-0">${window.EduUI.esc(c.description)}</p>
                </div>
            </div>
        `).join('');
    } catch (err) {
        window.EduUI.showToast(err.message, 'error');
    }
}
