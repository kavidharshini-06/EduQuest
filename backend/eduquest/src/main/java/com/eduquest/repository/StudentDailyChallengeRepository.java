package com.eduquest.repository;

import com.eduquest.entity.StudentDailyChallenge;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudentDailyChallengeRepository extends JpaRepository<StudentDailyChallenge, Long> {
    List<StudentDailyChallenge> findByStudentIdAndChallengeDate(Long studentId, LocalDate date);
    Optional<StudentDailyChallenge> findByStudentIdAndChallengeIdAndChallengeDate(Long studentId, Long challengeId, LocalDate date);
}
