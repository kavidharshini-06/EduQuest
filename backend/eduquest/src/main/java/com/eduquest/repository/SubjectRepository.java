package com.eduquest.repository;

import com.eduquest.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    Optional<Subject> findByCodeIgnoreCase(String code);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByCodeIgnoreCase(String code);
    List<Subject> findByActiveTrueOrderByNameAsc();

    @Query("SELECT s FROM Subject s WHERE s.active = true AND (" +
           "LOWER(s.name) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(s.description) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(s.code) LIKE LOWER(CONCAT('%', :q, '%'))) ORDER BY s.name ASC")
    List<Subject> searchSubjects(@Param("q") String query);
}
