package com.eduquest.service;

import com.eduquest.dto.DashboardDtos;
import com.eduquest.entity.*;
import com.eduquest.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final AuthService authService;
    private final GamificationService gamificationService;
    private final LessonService lessonService;
    private final QuizService quizService;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final LessonRepository lessonRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentProgressRepository progressRepository;
    private final QuizResultRepository quizResultRepository;
    private final RewardRepository rewardRepository;
    private final StudentRewardRepository studentRewardRepository;
    private final ContactMessageRepository contactRepository;

    public DashboardService(AuthService authService,
                            GamificationService gamificationService,
                            LessonService lessonService,
                            QuizService quizService,
                            StudentRepository studentRepository,
                            TeacherRepository teacherRepository,
                            UserRepository userRepository,
                            SubjectRepository subjectRepository,
                            LessonRepository lessonRepository,
                            QuizRepository quizRepository,
                            QuestionRepository questionRepository,
                            EnrollmentRepository enrollmentRepository,
                            StudentProgressRepository progressRepository,
                            QuizResultRepository quizResultRepository,
                            RewardRepository rewardRepository,
                            StudentRewardRepository studentRewardRepository,
                            ContactMessageRepository contactRepository) {
        this.authService = authService;
        this.gamificationService = gamificationService;
        this.lessonService = lessonService;
        this.quizService = quizService;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.subjectRepository = subjectRepository;
        this.lessonRepository = lessonRepository;
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.progressRepository = progressRepository;
        this.quizResultRepository = quizResultRepository;
        this.rewardRepository = rewardRepository;
        this.studentRewardRepository = studentRewardRepository;
        this.contactRepository = contactRepository;
    }

    public DashboardDtos.PublicStatsResponse getPublicStats() {
        DashboardDtos.PublicStatsResponse s = new DashboardDtos.PublicStatsResponse();
        s.totalStudents = studentRepository.count();
        s.totalTeachers = teacherRepository.count();
        s.totalSubjects = subjectRepository.findByActiveTrueOrderByNameAsc().size();
        s.totalLessons = lessonRepository.countByActiveTrue();
        s.totalQuizzes = quizRepository.countByActiveTrue();
        s.totalQuestions = questionRepository.count();
        s.totalQuizAttempts = quizResultRepository.count();
        Double avg = quizResultRepository.findOverallAveragePercentage();
        s.averageQuizScore = avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
        s.totalCompletedLessons = progressRepository.countByStatus(StudentProgress.Status.COMPLETED);
        s.sampleDataIncluded = true;
        return s;
    }

    public DashboardDtos.StudentDashboardResponse getStudentDashboard(Student detachedStudent) {
        Student student = studentRepository.findById(detachedStudent.getId())
                .orElse(detachedStudent);
        DashboardDtos.StudentDashboardResponse dto = new DashboardDtos.StudentDashboardResponse();
        dto.profile = authService.buildUserSummary(student.getUser());
        dto.enrolledSubjects = enrollmentRepository.countByStudentId(student.getId());
        dto.completedLessons = progressRepository.countByStudentIdAndStatus(student.getId(), StudentProgress.Status.COMPLETED);
        dto.totalLessons = lessonRepository.countByActiveTrue();
        dto.quizzesAttempted = quizResultRepository.countByStudentId(student.getId());
        Double avg = quizResultRepository.findAveragePercentageByStudentId(student.getId());
        dto.averageQuizScore = avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
        dto.totalPoints = student.getTotalPoints();
        dto.currentLevel = student.getCurrentLevel();
        dto.pointsToNextLevel = gamificationService.pointsToNextLevel(student.getTotalPoints());
        dto.levelProgressPercentage = gamificationService.levelProgressPercentage(student.getTotalPoints());
        dto.streakDays = student.getStreakDays();
        dto.leaderboardRank = gamificationService.getStudentRank(student.getId());
        dto.totalStudents = studentRepository.count();
        dto.badgesEarned = studentRewardRepository.countByStudentId(student.getId());
        dto.totalBadges = rewardRepository.count();

        if (student.getLastLesson() != null) {
            dto.resumeLessonId = student.getLastLesson().getId();
            dto.resumeLessonTitle = student.getLastLesson().getTitle();
            dto.resumeSubjectId = student.getLastLesson().getSubject().getId();
            dto.resumeSubjectName = student.getLastLesson().getSubject().getName();
        } else {
            List<Lesson> allLessons = lessonRepository.findByActiveTrueOrderBySubjectIdAscOrderIndexAsc();
            if (!allLessons.isEmpty()) {
                Lesson first = allLessons.get(0);
                dto.resumeLessonId = first.getId();
                dto.resumeLessonTitle = first.getTitle();
                dto.resumeSubjectId = first.getSubject().getId();
                dto.resumeSubjectName = first.getSubject().getName();
            }
        }

        dto.earnedRewards = gamificationService.getAllRewardsForStudent(student.getId()).stream()
                .filter(r -> r.earned).toList();
        dto.dailyChallenges = gamificationService.getDailyChallengesForStudent(student.getId());
        dto.subjectProgress = buildSubjectProgress(student.getId());
        dto.weeklyActivity = buildWeeklyActivity(student.getId());
        dto.recentActivities = buildStudentActivities(student.getId());
        dto.recommendedLessons = lessonService.getLessons(null, null, null, student.getId()).stream()
                .filter(l -> !"COMPLETED".equals(l.completionStatus))
                .limit(6).toList();
        dto.upcomingQuizzes = quizService.getQuizzes(null, null, student.getId()).stream()
                .limit(6).toList();
        return dto;
    }

    public List<DashboardDtos.SubjectProgressItem> buildSubjectProgress(Long studentId) {
        List<Subject> subjects = subjectRepository.findByActiveTrueOrderByNameAsc();
        List<QuizResult> studentResults = quizResultRepository.findByStudentIdOrderByAttemptedAtDesc(studentId);
        List<DashboardDtos.SubjectProgressItem> items = new ArrayList<>();

        for (Subject s : subjects) {
            DashboardDtos.SubjectProgressItem item = new DashboardDtos.SubjectProgressItem();
            item.subjectId = s.getId();
            item.subjectName = s.getName();
            item.subjectNameTa = s.getNameTa();
            item.colorTheme = s.getColorTheme();
            item.iconName = s.getIconName();
            item.totalLessons = lessonRepository.countBySubjectIdAndActiveTrue(s.getId());
            item.completedLessons = progressRepository.countByStudentIdAndSubjectIdAndStatus(
                    studentId, s.getId(), StudentProgress.Status.COMPLETED);
            item.completionPercentage = item.totalLessons > 0
                    ? (int) Math.round((item.completedLessons * 100.0) / item.totalLessons)
                    : 0;
            List<QuizResult> subResults = studentResults.stream()
                    .filter(r -> r.getQuiz().getSubject().getId().equals(s.getId())).toList();
            item.quizAttempts = subResults.size();
            item.averageQuizScore = subResults.isEmpty() ? null :
                    Math.round(subResults.stream().mapToDouble(r -> r.getPercentage().doubleValue()).average().orElse(0.0) * 10.0) / 10.0;
            items.add(item);
        }
        return items;
    }

    public List<DashboardDtos.WeeklyActivityPoint> buildWeeklyActivity(Long studentId) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(6);
        ZoneId zone = ZoneId.systemDefault();
        Instant since = start.atStartOfDay(zone).toInstant();

        List<StudentProgress> completed = progressRepository.findCompletedSince(studentId, since);
        List<QuizResult> quizzes = quizResultRepository.findRecentByStudentSince(studentId, since);

        List<DashboardDtos.WeeklyActivityPoint> points = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = start.plusDays(i);
            DashboardDtos.WeeklyActivityPoint p = new DashboardDtos.WeeklyActivityPoint();
            p.date = day.toString();
            p.dayLabel = day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

            int lessonsCount = 0;
            int pts = 0;
            for (StudentProgress sp : completed) {
                if (sp.getCompletedAt() != null && sp.getCompletedAt().atZone(zone).toLocalDate().equals(day)) {
                    lessonsCount++;
                    pts += sp.getPointsEarned();
                }
            }
            int quizCount = 0;
            for (QuizResult qr : quizzes) {
                if (qr.getAttemptedAt().atZone(zone).toLocalDate().equals(day)) {
                    quizCount++;
                    pts += qr.getPointsEarned();
                }
            }
            p.lessonsCompleted = lessonsCount;
            p.quizzesAttempted = quizCount;
            p.pointsEarned = pts;
            points.add(p);
        }
        return points;
    }

    public List<DashboardDtos.ActivityItem> buildStudentActivities(Long studentId) {
        List<DashboardDtos.ActivityItem> items = new ArrayList<>();

        for (StudentProgress sp : progressRepository.findByStudentIdOrderByUpdatedAtDesc(studentId).stream().limit(6).toList()) {
            DashboardDtos.ActivityItem a = new DashboardDtos.ActivityItem();
            a.type = "LESSON";
            a.title = sp.getStatus() == StudentProgress.Status.COMPLETED
                    ? "Completed: " + sp.getLesson().getTitle()
                    : "Opened: " + sp.getLesson().getTitle();
            a.subtitle = sp.getSubject().getName();
            a.points = sp.getPointsEarned();
            a.timestamp = sp.getCompletedAt() != null ? sp.getCompletedAt() : sp.getUpdatedAt();
            a.icon = sp.getStatus() == StudentProgress.Status.COMPLETED ? "bi-check-circle-fill" : "bi-book-half";
            a.color = sp.getStatus() == StudentProgress.Status.COMPLETED ? "success" : "primary";
            items.add(a);
        }

        for (QuizResult qr : quizResultRepository.findByStudentIdOrderByAttemptedAtDesc(studentId).stream().limit(6).toList()) {
            DashboardDtos.ActivityItem a = new DashboardDtos.ActivityItem();
            a.type = "QUIZ";
            a.title = "Quiz: " + qr.getQuiz().getTitle() + " (" + Math.round(qr.getPercentage().doubleValue()) + "%)";
            a.subtitle = qr.getQuiz().getSubject().getName();
            a.points = qr.getPointsEarned();
            a.timestamp = qr.getAttemptedAt();
            a.icon = qr.isPassed() ? "bi-trophy-fill" : "bi-clipboard-check";
            a.color = qr.isPassed() ? "purple" : "warning";
            items.add(a);
        }

        for (StudentReward sr : studentRewardRepository.findByStudentIdOrderByEarnedAtDesc(studentId).stream().limit(4).toList()) {
            DashboardDtos.ActivityItem a = new DashboardDtos.ActivityItem();
            a.type = "BADGE";
            a.title = "Badge Earned: " + sr.getReward().getName();
            a.subtitle = sr.getReward().getDescription();
            a.points = sr.getReward().getPointsBonus();
            a.timestamp = sr.getEarnedAt();
            a.icon = sr.getReward().getBadgeIcon();
            a.color = sr.getReward().getBadgeColor();
            items.add(a);
        }

        items.sort((a, b) -> b.timestamp.compareTo(a.timestamp));
        return items.stream().limit(10).toList();
    }

    public DashboardDtos.TeacherDashboardResponse getTeacherDashboard(User user) {
        DashboardDtos.TeacherDashboardResponse dto = new DashboardDtos.TeacherDashboardResponse();
        dto.profile = authService.buildUserSummary(user);
        dto.totalStudents = studentRepository.count();
        dto.totalSubjects = subjectRepository.findByActiveTrueOrderByNameAsc().size();
        dto.totalLessons = lessonRepository.countByActiveTrue();
        dto.totalQuizzes = quizRepository.countByActiveTrue();
        Double avg = quizResultRepository.findOverallAveragePercentage();
        dto.averageStudentScore = avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
        dto.totalLessonsCompleted = progressRepository.countByStatus(StudentProgress.Status.COMPLETED);
        dto.studentReports = buildStudentReports(null);
        dto.subjectPerformance = buildSubjectPerformance();
        dto.recentStudentActivities = buildRecentGlobalActivities();
        return dto;
    }

    public List<DashboardDtos.StudentReportRow> buildStudentReports(String query) {
        List<Student> students = (query != null && !query.isBlank())
                ? studentRepository.searchStudents(query.trim())
                : studentRepository.findAllByOrderByTotalPointsDescIdAsc();
        return students.stream().map(s -> {
            DashboardDtos.StudentReportRow row = new DashboardDtos.StudentReportRow();
            row.studentId = s.getId();
            row.userId = s.getUser().getId();
            row.fullName = s.getUser().getFullName();
            row.email = s.getUser().getEmail();
            row.phone = s.getUser().getPhone();
            row.gradeLevel = s.getGradeLevel();
            row.schoolName = s.getSchoolName();
            row.villageDistrict = s.getVillageDistrict();
            row.totalPoints = s.getTotalPoints();
            row.currentLevel = s.getCurrentLevel();
            row.completedLessons = progressRepository.countByStudentIdAndStatus(s.getId(), StudentProgress.Status.COMPLETED);
            row.quizzesAttempted = quizResultRepository.countByStudentId(s.getId());
            Double avg = quizResultRepository.findAveragePercentageByStudentId(s.getId());
            row.averageScore = avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
            row.badgesEarned = studentRewardRepository.countByStudentId(s.getId());
            row.active = s.getUser().isActive();
            row.createdAt = s.getUser().getCreatedAt();
            return row;
        }).toList();
    }

    private List<DashboardDtos.SubjectPerformanceRow> buildSubjectPerformance() {
        List<QuizResult> allResults = quizResultRepository.findAll();
        return subjectRepository.findByActiveTrueOrderByNameAsc().stream().map(s -> {
            DashboardDtos.SubjectPerformanceRow row = new DashboardDtos.SubjectPerformanceRow();
            row.subjectId = s.getId();
            row.subjectName = s.getName();
            row.lessonCount = lessonRepository.countBySubjectIdAndActiveTrue(s.getId());
            row.quizCount = quizRepository.countBySubjectIdAndActiveTrue(s.getId());
            row.enrolledStudents = enrollmentRepository.countBySubjectId(s.getId());
            double avg = allResults.stream()
                    .filter(r -> r.getQuiz().getSubject().getId().equals(s.getId()))
                    .mapToDouble(r -> r.getPercentage().doubleValue())
                    .average().orElse(0.0);
            row.averageQuizScore = Math.round(avg * 10.0) / 10.0;
            return row;
        }).toList();
    }

    private List<DashboardDtos.ActivityItem> buildRecentGlobalActivities() {
        List<DashboardDtos.ActivityItem> items = new ArrayList<>();
        for (QuizResult qr : quizResultRepository.findTop10ByOrderByAttemptedAtDesc()) {
            DashboardDtos.ActivityItem a = new DashboardDtos.ActivityItem();
            a.type = "QUIZ";
            a.title = qr.getStudent().getUser().getFullName() + " scored " + Math.round(qr.getPercentage().doubleValue()) + "% in " + qr.getQuiz().getTitle();
            a.subtitle = qr.getQuiz().getSubject().getName();
            a.points = qr.getPointsEarned();
            a.timestamp = qr.getAttemptedAt();
            a.icon = qr.isPassed() ? "bi-trophy-fill" : "bi-clipboard-data";
            a.color = qr.isPassed() ? "purple" : "warning";
            items.add(a);
        }
        for (StudentProgress sp : progressRepository.findTop10ByOrderByUpdatedAtDesc()) {
            DashboardDtos.ActivityItem a = new DashboardDtos.ActivityItem();
            a.type = "LESSON";
            a.title = sp.getStudent().getUser().getFullName() + " completed " + sp.getLesson().getTitle();
            a.subtitle = sp.getSubject().getName();
            a.points = sp.getPointsEarned();
            a.timestamp = sp.getCompletedAt() != null ? sp.getCompletedAt() : sp.getUpdatedAt();
            a.icon = "bi-check-circle-fill";
            a.color = "success";
            items.add(a);
        }
        items.sort((a, b) -> b.timestamp.compareTo(a.timestamp));
        return items.stream().limit(12).toList();
    }

    public DashboardDtos.AdminOverviewResponse getAdminOverview() {
        DashboardDtos.AdminOverviewResponse dto = new DashboardDtos.AdminOverviewResponse();
        dto.totalUsers = userRepository.count();
        dto.totalStudents = userRepository.countByRole(Role.STUDENT);
        dto.totalTeachers = userRepository.countByRole(Role.TEACHER);
        dto.totalAdmins = userRepository.countByRole(Role.ADMIN);
        dto.totalSubjects = subjectRepository.findByActiveTrueOrderByNameAsc().size();
        dto.totalLessons = lessonRepository.countByActiveTrue();
        dto.totalQuizzes = quizRepository.countByActiveTrue();
        dto.totalContactMessages = contactRepository.count();
        dto.students = buildStudentReports(null);
        dto.users = userRepository.findAll().stream().map(authService::buildUserSummary).toList();
        dto.messages = contactRepository.findAllByOrderByCreatedAtDesc().stream().map(m -> {
            DashboardDtos.ContactMessageResponse r = new DashboardDtos.ContactMessageResponse();
            r.id = m.getId();
            r.name = m.getName();
            r.email = m.getEmail();
            r.subject = m.getSubject();
            r.message = m.getMessage();
            r.status = m.getStatus();
            r.createdAt = m.getCreatedAt();
            return r;
        }).toList();
        return dto;
    }
}
