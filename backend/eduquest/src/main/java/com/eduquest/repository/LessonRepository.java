package com.eduquest.repository;

import com.eduquest.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByActiveTrueOrderBySubjectIdAscOrderIndexAsc();
    List<Lesson> findBySubjectIdAndActiveTrueOrderByOrderIndexAsc(Long subjectId);
    long countBySubjectIdAndActiveTrue(Long subjectId);
    long countByActiveTrue();

    @Query("SELECT l FROM Lesson l WHERE l.active = true AND (" +
           ":subjectId IS NULL OR l.subject.id = :subjectId) AND (" +
           ":difficulty IS NULL OR :difficulty = '' OR LOWER(l.difficultyLevel) = LOWER(:difficulty)) AND (" +
           ":q IS NULL OR :q = '' OR LOWER(l.title) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(l.description) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(l.category) LIKE LOWER(CONCAT('%', :q, '%'))) " +
           "ORDER BY l.subject.id ASC, l.orderIndex ASC")
    List<Lesson> searchLessons(@Param("subjectId") Long subjectId,
                               @Param("difficulty") String difficulty,
                               @Param("q") String query);
}
