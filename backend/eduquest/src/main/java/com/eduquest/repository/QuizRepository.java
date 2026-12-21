package com.eduquest.repository;

import com.eduquest.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findByActiveTrueOrderBySubjectIdAscIdAsc();
    List<Quiz> findBySubjectIdAndActiveTrueOrderByIdAsc(Long subjectId);
    long countByActiveTrue();
    long countBySubjectIdAndActiveTrue(Long subjectId);

    @Query("SELECT q FROM Quiz q WHERE q.active = true AND (" +
           ":subjectId IS NULL OR q.subject.id = :subjectId) AND (" +
           ":query IS NULL OR :query = '' OR LOWER(q.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(q.description) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "ORDER BY q.subject.id ASC, q.id ASC")
    List<Quiz> searchQuizzes(@Param("subjectId") Long subjectId, @Param("query") String query);
}
