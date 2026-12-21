package com.eduquest.repository;

import com.eduquest.entity.QuizResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;

public interface QuizResultRepository extends JpaRepository<QuizResult, Long> {
    List<QuizResult> findByStudentIdOrderByAttemptedAtDesc(Long studentId);
    List<QuizResult> findTop10ByOrderByAttemptedAtDesc();
    List<QuizResult> findByQuizIdOrderByAttemptedAtDesc(Long quizId);
    long countByStudentId(Long studentId);
    long countByStudentIdAndPassedTrue(Long studentId);
    boolean existsByStudentIdAndPercentage(Long studentId, java.math.BigDecimal percentage);

    @Query("SELECT AVG(qr.percentage) FROM QuizResult qr WHERE qr.student.id = :studentId")
    Double findAveragePercentageByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT AVG(qr.percentage) FROM QuizResult qr")
    Double findOverallAveragePercentage();

    @Query("SELECT qr FROM QuizResult qr WHERE qr.student.id = :studentId AND qr.attemptedAt >= :since ORDER BY qr.attemptedAt ASC")
    List<QuizResult> findRecentByStudentSince(@Param("studentId") Long studentId, @Param("since") Instant since);

    long countByStudentIdAndQuizId(Long studentId, Long quizId);
}
