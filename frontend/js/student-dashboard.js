let weeklyChartInstance = null;

document.addEventListener('DOMContentLoaded', () => {
    const user = window.EduAPI.requireAuth(['STUDENT', 'ADMIN']);
    if (!user) return;
    window.EduUI.renderNavbar('student-dashboard');
    window.EduUI.renderFooter();
    loadStudentDashboard();
});

async function loadStudentDashboard() {
    const errBox = document.getElementById('sdError');
    try {
        const d = await window.EduAPI.get('/student/dashboard');
        // Refresh cached user summary with latest points & level
        window.EduAPI.saveSession(window.EduAPI.getToken(), d.profile);

        document.getElementById('sdInitials').textContent = d.profile.initials || 'EQ';
        document.getElementById('sdWelcome').textContent = `Welcome back, ${d.profile.fullName}!`;
        document.getElementById('sdProfileMeta').textContent =
            `${d.profile.gradeLevel || 'Student'} • ${d.profile.schoolName || ''} • ${d.profile.villageDistrict || ''}`;

        const resumeBtn = document.getElementById('sdResumeBtn');
        if (d.resumeLessonId) {
            resumeBtn.href = `lessons.html?lessonId=${d.resumeLessonId}`;
            resumeBtn.title = `Continue: ${d.resumeLessonTitle}`;
        } else {
            resumeBtn.href = 'lessons.html';
        }

        document.getElementById('sdSubjects').textContent = d.enrolledSubjects;
        document.getElementById('sdCompleted').textContent = `${d.completedLessons}/${d.totalLessons}`;
        document.getElementById('sdAvgScore').textContent = `${d.averageQuizScore}%`;
        document.getElementById('sdPoints').textContent = d.totalPoints;
        document.getElementById('sdLevel').textContent = `Lv. ${d.currentLevel}`;
        document.getElementById('sdRank').textContent = `#${d.leaderboardRank}`;
        document.getElementById('sdStreakBadge').innerHTML = `<i class="bi bi-fire me-1"></i>${d.streakDays} day streak`;

        document.getElementById('sdLevelLabel').textContent = `Level ${d.currentLevel} Progress (${d.levelProgressPercentage}%)`;
        document.getElementById('sdPointsToNext').textContent = `${d.pointsToNextLevel} pts to Level ${d.currentLevel + 1}`;
        const bar = document.getElementById('sdLevelBar');
        bar.style.width = `${d.levelProgressPercentage}%`;
        bar.setAttribute('aria-valuenow', d.levelProgressPercentage);

        renderWeeklyChart(d.weeklyActivity || []);
        renderChallenges(d.dailyChallenges || []);
        renderBadges(d.earnedRewards || [], d.badgesEarned, d.totalBadges);
        renderSubjectProgress(d.subjectProgress || []);
        renderActivities(d.recentActivities || []);
        renderLessons(d.recommendedLessons || []);
        renderQuizzes(d.upcomingQuizzes || []);
    } catch (err) {
        errBox.textContent = err.message;
        errBox.classList.remove('d-none');
    }
}

function renderWeeklyChart(points) {
    const ctx = document.getElementById('sdWeeklyChart');
    if (!ctx || typeof Chart === 'undefined') return;
    if (weeklyChartInstance) weeklyChartInstance.destroy();
    weeklyChartInstance = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: points.map(p => p.dayLabel),
            datasets: [
                {
                    label: 'Points Earned',
                    data: points.map(p => p.pointsEarned),
                    backgroundColor: 'rgba(124, 58, 237, 0.78)',
                    borderRadius: 8,
                    maxBarThickness: 36
                },
                {
                    label: 'Lessons Completed',
                    data: points.map(p => p.lessonsCompleted * 25),
                    backgroundColor: 'rgba(37, 99, 235, 0.35)',
                    borderRadius: 8,
                    maxBarThickness: 36
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { position: 'bottom' } },
            scales: {
                y: { beginAtZero: true, grid: { color: '#E2E8F0' } },
                x: { grid: { display: false } }
            }
        }
    });
}

function renderChallenges(list) {
    const box = document.getElementById('sdChallengesList');
    if (!list.length) {
        box.innerHTML = '<div class="text-secondary small">No active challenges today.</div>';
        return;
    }
    box.innerHTML = list.map(c => `
        <div class="p-2 px-3 rounded-3 border ${c.completed ? 'bg-success bg-opacity-10 border-success-subtle' : 'bg-light'} d-flex justify-content-between align-items-center gap-2">
            <div>
                <div class="small fw-bold">${c.completed ? '<i class="bi bi-check-circle-fill text-success me-1"></i>' : '<i class="bi bi-circle text-secondary me-1"></i>'}${window.EduUI.esc(window.EduI18n.localizedField(c, 'title', 'titleTa'))}</div>
                <div class="text-secondary" style="font-size:0.76rem;">+${c.rewardPoints} bonus pts</div>
            </div>
            <span class="badge ${c.completed ? 'text-bg-success' : 'text-bg-primary'}">${c.completed ? 'Done' : 'Active'}</span>
        </div>
    `).join('');
}

function renderBadges(badges, count, total) {
    document.getElementById('sdBadgeCount').textContent = `${count}/${total}`;
    const box = document.getElementById('sdBadgesPreview');
    if (!badges.length) {
        box.innerHTML = '<span class="small text-secondary">Complete a lesson or quiz to unlock your first badge!</span>';
        return;
    }
    box.innerHTML = badges.slice(0, 6).map(b => `
        <span class="badge rounded-pill theme-${window.EduUI.esc(b.badgeColor)} px-3 py-2 fw-semibold" title="${window.EduUI.esc(b.description)}">
            <i class="bi ${window.EduUI.esc(b.badgeIcon)} me-1"></i>${window.EduUI.esc(window.EduI18n.localizedField(b, 'name', 'nameTa'))}
        </span>
    `).join('');
}

function renderSubjectProgress(items) {
    const box = document.getElementById('sdSubjectProgress');
    box.innerHTML = items.map(sp => `
        <div>
            <div class="d-flex justify-content-between align-items-center small fw-semibold mb-1">
                <span><i class="bi ${window.EduUI.esc(sp.iconName)} me-2 text-primary"></i>${window.EduUI.esc(window.EduI18n.localizedField(sp, 'subjectName', 'subjectNameTa'))}</span>
                <span class="text-secondary">${sp.completedLessons}/${sp.totalLessons} (${sp.completionPercentage}%)</span>
            </div>
            <div class="progress eq-progress">
                <div class="progress-bar" style="width:${sp.completionPercentage}%;" role="progressbar" aria-valuenow="${sp.completionPercentage}" aria-valuemin="0" aria-valuemax="100"></div>
            </div>
        </div>
    `).join('');
}

function renderActivities(items) {
    const box = document.getElementById('sdRecentActivities');
    if (!items.length) {
        box.innerHTML = '<div class="text-secondary small">No recent learning activity yet. Start a lesson!</div>';
        return;
    }
    box.innerHTML = items.slice(0, 7).map(a => `
        <div class="d-flex align-items-start gap-3 p-2 rounded-3 bg-light">
            <div class="eq-stat-icon theme-${window.EduUI.esc(a.color)}" style="width:38px;height:38px;font-size:1.05rem;">
                <i class="bi ${window.EduUI.esc(a.icon)}"></i>
            </div>
            <div class="flex-grow-1 min-w-0">
                <div class="small fw-semibold text-truncate">${window.EduUI.esc(a.title)}</div>
                <div class="text-secondary" style="font-size:0.76rem;">${window.EduUI.esc(a.subtitle)} • ${window.EduUI.formatRelative(a.timestamp)}</div>
            </div>
            ${a.points ? `<span class="badge rounded-pill theme-purple">+${a.points}</span>` : ''}
        </div>
    `).join('');
}

function renderLessons(lessons) {
    const box = document.getElementById('sdRecommendedLessons');
    if (!lessons.length) {
        box.innerHTML = '<div class="list-group-item text-secondary small">Awesome! You have completed all available lessons.</div>';
        return;
    }
    box.innerHTML = lessons.map(l => `
        <a href="lessons.html?lessonId=${l.id}" class="list-group-item list-group-item-action d-flex justify-content-between align-items-center py-3 px-0 border-0 border-bottom">
            <div class="pe-2">
                <div class="fw-semibold small">${window.EduUI.esc(l.title)}</div>
                <div class="text-secondary" style="font-size:0.78rem;">${window.EduUI.esc(l.subjectName)} • ${l.estimatedMinutes} min • ${window.EduUI.esc(l.difficultyLevel)}</div>
            </div>
            <span class="badge rounded-pill theme-blue">+${l.pointsReward} pts</span>
        </a>
    `).join('');
}

function renderQuizzes(quizzes) {
    const box = document.getElementById('sdUpcomingQuizzes');
    if (!quizzes.length) {
        box.innerHTML = '<div class="list-group-item text-secondary small">No quizzes available yet.</div>';
        return;
    }
    box.innerHTML = quizzes.map(q => `
        <a href="quiz.html?quizId=${q.id}" class="list-group-item list-group-item-action d-flex justify-content-between align-items-center py-3 px-0 border-0 border-bottom">
            <div class="pe-2">
                <div class="fw-semibold small">${window.EduUI.esc(q.title)}</div>
                <div class="text-secondary" style="font-size:0.78rem;">${window.EduUI.esc(q.subjectName)} • ${q.questionCount} questions • Due ${window.EduUI.formatDate(q.dueDate)}</div>
            </div>
            ${q.bestScorePercentage !== null && q.bestScorePercentage !== undefined
                ? `<span class="badge rounded-pill text-bg-success">Best ${q.bestScorePercentage}%</span>`
                : `<span class="badge rounded-pill theme-purple">Start</span>`}
        </a>
    `).join('');
}
