package com.eduquest.repository;

import com.eduquest.entity.StudentReward;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentRewardRepository extends JpaRepository<StudentReward, Long> {
    List<StudentReward> findByStudentIdOrderByEarnedAtDesc(Long studentId);
    boolean existsByStudentIdAndRewardId(Long studentId, Long rewardId);
    long countByStudentId(Long studentId);
}
