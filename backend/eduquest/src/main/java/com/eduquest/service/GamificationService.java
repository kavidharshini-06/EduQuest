package com.eduquest.service;

import com.eduquest.dto.DashboardDtos;
import com.eduquest.dto.LearningDtos;
import com.eduquest.entity.*;
import com.eduquest.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class GamificationService {

    public static final int POINTS_PER_LEVEL = 150;

    private final StudentRepository studentRepository;
    private final RewardRepository rewardRepository;
    private final StudentRewardRepository studentRewardRepository;
    private final StudentProgressRepository progressRepository;
    private final QuizResultRepository quizResultRepository;
    private final DailyChallengeRepository challengeRepository;
    private final StudentDailyChallengeRepository studentChallengeRepository;

    public GamificationService(StudentRepository studentRepository,
                               RewardRepository rewardRepository,
                               StudentRewardRepository studentRewardRepository,
                               StudentProgressRepository progressRepository,
                               QuizResultRepository quizResultRepository,
                               DailyChallengeRepository challengeRepository,
                               StudentDailyChallengeRepository studentChallengeRepository) {
        this.studentRepository = studentRepository;
        this.rewardRepository = rewardRepository;
        this.studentRewardRepository = studentRewardRepository;
        this.progressRepository = progressRepository;
        this.quizResultRepository = quizResultRepository;
        this.challengeRepository = challengeRepository;
        this.studentChallengeRepository = studentChallengeRepository;
    }

    public int calculateLevel(int totalPoints) {
        return Math.max(1, (totalPoints / POINTS_PER_LEVEL) + 1);
    }

    public int pointsToNextLevel(int totalPoints) {
        int currentLevel = calculateLevel(totalPoints);
        int nextThreshold = currentLevel * POINTS_PER_LEVEL;
        return Math.max(0, nextThreshold - totalPoints);
    }

    public int levelProgressPercentage(int totalPoints) {
        return Math.min(100, Math.round(((totalPoints % POINTS_PER_LEVEL) * 100.0f) / POINTS_PER_LEVEL));
    }

    @Transactional
    public void addPointsAndTouchStreak(Student student, int points) {
        student.setTotalPoints(student.getTotalPoints() + Math.max(0, points));
        student.setCurrentLevel(calculateLevel(student.getTotalPoints()));

        LocalDate today = LocalDate.now();
        if (student.getLastActivityDate() == null) {
            student.setStreakDays(1);
        } else if (student.getLastActivityDate().equals(today.minusDays(1))) {
            student.setStreakDays(student.getStreakDays() + 1);
        } else if (!student.getLastActivityDate().equals(today)) {
            student.setStreakDays(1);
        }
        student.setLastActivityDate(today);
        studentRepository.save(student);
    }

    @Transactional
    public List<LearningDtos.RewardNotification> evaluateAndAwardBadges(Student student) {
        List<Reward> allRewards = rewardRepository.findAll();
        long completedLessons = progressRepository.countByStudentIdAndStatus(student.getId(), StudentProgress.Status.COMPLETED);
        long passedQuizzes = quizResultRepository.countByStudentIdAndPassedTrue(student.getId());
        long distinctSubjects = progressRepository.countDistinctCompletedSubjectsByStudent(student.getId());
        boolean hasPerfectScore = quizResultRepository.existsByStudentIdAndPercentage(student.getId(), BigDecimal.valueOf(100.00).setScale(2))
                || quizResultRepository.findByStudentIdOrderByAttemptedAtDesc(student.getId()).stream()
                   .anyMatch(r -> r.getPercentage().doubleValue() >= 99.99);

        List<LearningDtos.RewardNotification> newlyAwarded = new ArrayList<>();
        int bonusPoints = 0;

        for (Reward reward : allRewards) {
            if (studentRewardRepository.existsByStudentIdAndRewardId(student.getId(), reward.getId())) {
                continue;
            }
            boolean eligible = switch (reward.getCriteriaType()) {
                case "LESSONS_COMPLETED" -> completedLessons >= reward.getCriteriaThreshold();
                case "QUIZZES_PASSED" -> passedQuizzes >= reward.getCriteriaThreshold();
                case "PERFECT_SCORE" -> hasPerfectScore;
                case "POINTS_TOTAL" -> student.getTotalPoints() >= reward.getCriteriaThreshold();
                case "DISTINCT_SUBJECTS" -> distinctSubjects >= reward.getCriteriaThreshold();
                case "STREAK_DAYS" -> student.getStreakDays() >= reward.getCriteriaThreshold();
                default -> false;
            };

            if (eligible) {
                StudentReward sr = new StudentReward(student, reward);
                studentRewardRepository.save(sr);
                bonusPoints += reward.getPointsBonus();

                LearningDtos.RewardNotification n = new LearningDtos.RewardNotification();
                n.id = reward.getId();
                n.code = reward.getCode();
                n.name = reward.getName();
                n.nameTa = reward.getNameTa();
                n.badgeIcon = reward.getBadgeIcon();
                n.badgeColor = reward.getBadgeColor();
                n.pointsBonus = reward.getPointsBonus();
                newlyAwarded.add(n);
            }
        }

        if (bonusPoints > 0) {
            student.setTotalPoints(student.getTotalPoints() + bonusPoints);
            student.setCurrentLevel(calculateLevel(student.getTotalPoints()));
            studentRepository.save(student);
        }
        return newlyAwarded;
    }

    @Transactional
    public void checkDailyChallengeProgress(Student student, String challengeType) {
        LocalDate today = LocalDate.now();
        List<DailyChallenge> challenges = challengeRepository.findByActiveTrueOrderByIdAsc();
        for (DailyChallenge dc : challenges) {
            if (!dc.getChallengeType().equalsIgnoreCase(challengeType)) continue;
            StudentDailyChallenge sdc = studentChallengeRepository
                    .findByStudentIdAndChallengeIdAndChallengeDate(student.getId(), dc.getId(), today)
                    .orElseGet(() -> new StudentDailyChallenge(student, dc, today));
            if (!sdc.isCompleted()) {
                sdc.setCompleted(true);
                sdc.setCompletedAt(Instant.now());
                studentChallengeRepository.save(sdc);
                addPointsAndTouchStreak(student, dc.getRewardPoints());
            }
        }
    }

    public List<DashboardDtos.RewardItem> getAllRewardsForStudent(Long studentId) {
        List<Reward> all = rewardRepository.findAll();
        Map<Long, Instant> earnedMap = new HashMap<>();
        for (StudentReward sr : studentRewardRepository.findByStudentIdOrderByEarnedAtDesc(studentId)) {
            earnedMap.put(sr.getReward().getId(), sr.getEarnedAt());
        }
        return all.stream().map(r -> {
            DashboardDtos.RewardItem item = new DashboardDtos.RewardItem();
            item.id = r.getId();
            item.code = r.getCode();
            item.name = r.getName();
            item.nameTa = r.getNameTa();
            item.description = r.getDescription();
            item.descriptionTa = r.getDescriptionTa();
            item.badgeIcon = r.getBadgeIcon();
            item.badgeColor = r.getBadgeColor();
            item.pointsBonus = r.getPointsBonus();
            item.criteriaType = r.getCriteriaType();
            item.criteriaThreshold = r.getCriteriaThreshold();
            item.earned = earnedMap.containsKey(r.getId());
            item.earnedAt = earnedMap.get(r.getId());
            return item;
        }).toList();
    }

    public List<DashboardDtos.DailyChallengeItem> getDailyChallengesForStudent(Long studentId) {
        LocalDate today = LocalDate.now();
        Map<Long, StudentDailyChallenge> completedMap = new HashMap<>();
        for (StudentDailyChallenge sdc : studentChallengeRepository.findByStudentIdAndChallengeDate(studentId, today)) {
            completedMap.put(sdc.getChallenge().getId(), sdc);
        }
        return challengeRepository.findByActiveTrueOrderByIdAsc().stream().map(dc -> {
            DashboardDtos.DailyChallengeItem item = new DashboardDtos.DailyChallengeItem();
            item.id = dc.getId();
            item.title = dc.getTitle();
            item.titleTa = dc.getTitleTa();
            item.description = dc.getDescription();
            item.challengeType = dc.getChallengeType();
            item.targetCount = dc.getTargetCount();
            item.rewardPoints = dc.getRewardPoints();
            StudentDailyChallenge sdc = completedMap.get(dc.getId());
            item.completed = sdc != null && sdc.isCompleted();
            item.completedAt = sdc != null ? sdc.getCompletedAt() : null;
            return item;
        }).toList();
    }

    public List<DashboardDtos.LeaderboardEntry> getLeaderboard(Long currentStudentId) {
        List<Student> ranked = studentRepository.findAllByOrderByTotalPointsDescIdAsc();
        List<DashboardDtos.LeaderboardEntry> list = new ArrayList<>();
        int rank = 1;
        for (Student s : ranked) {
            DashboardDtos.LeaderboardEntry entry = new DashboardDtos.LeaderboardEntry();
            entry.rank = rank++;
            entry.studentId = s.getId();
            entry.studentName = s.getUser().getFullName();
            entry.initials = AuthService.makeInitials(s.getUser().getFullName());
            entry.villageDistrict = s.getVillageDistrict();
            entry.gradeLevel = s.getGradeLevel();
            entry.totalPoints = s.getTotalPoints();
            entry.currentLevel = s.getCurrentLevel();
            entry.badgesCount = studentRewardRepository.countByStudentId(s.getId());
            entry.completedLessons = progressRepository.countByStudentIdAndStatus(s.getId(), StudentProgress.Status.COMPLETED);
            entry.currentUser = currentStudentId != null && currentStudentId.equals(s.getId());
            list.add(entry);
        }
        return list;
    }

    public int getStudentRank(Long studentId) {
        List<Student> ranked = studentRepository.findAllByOrderByTotalPointsDescIdAsc();
        for (int i = 0; i < ranked.size(); i++) {
            if (ranked.get(i).getId().equals(studentId)) return i + 1;
        }
        return ranked.size();
    }
}
