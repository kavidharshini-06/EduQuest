package com.eduquest.repository;

import com.eduquest.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByUserEmailIgnoreCase(String email);
    List<Student> findAllByOrderByTotalPointsDescIdAsc();

    @Query("SELECT s FROM Student s JOIN s.user u WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(s.villageDistrict) LIKE LOWER(CONCAT('%', :q, '%')) ORDER BY s.totalPoints DESC")
    List<Student> searchStudents(@Param("q") String query);
}
