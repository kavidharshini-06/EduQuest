package com.eduquest.repository;

import com.eduquest.entity.StudentProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface StudentProgressRepository extends JpaRepository<StudentProgress, Long> {
    Optional<StudentProgress> findByStudentIdAndLessonId(Long studentId, Long lessonId);
    List<StudentProgress> findByStudentIdOrderByUpdatedAtDesc(Long studentId);
    List<StudentProgress> findByStudentIdAndSubjectId(Long studentId, Long subjectId);
    List<StudentProgress> findTop10ByOrderByUpdatedAtDesc();
    long countByStudentIdAndStatus(Long studentId, StudentProgress.Status status);
    long countByStudentIdAndSubjectIdAndStatus(Long studentId, Long subjectId, StudentProgress.Status status);
    long countByStatus(StudentProgress.Status status);

    @Query("SELECT COUNT(DISTINCT sp.subject.id) FROM StudentProgress sp WHERE sp.student.id = :studentId AND sp.status = 'COMPLETED'")
    long countDistinctCompletedSubjectsByStudent(@Param("studentId") Long studentId);

    @Query("SELECT sp FROM StudentProgress sp WHERE sp.student.id = :studentId AND sp.completedAt >= :since ORDER BY sp.completedAt ASC")
    List<StudentProgress> findCompletedSince(@Param("studentId") Long studentId, @Param("since") Instant since);
}
