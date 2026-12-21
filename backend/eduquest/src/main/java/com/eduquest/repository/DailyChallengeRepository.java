package com.eduquest.repository;

import com.eduquest.entity.DailyChallenge;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DailyChallengeRepository extends JpaRepository<DailyChallenge, Long> {
    List<DailyChallenge> findByActiveTrueOrderByIdAsc();
}
