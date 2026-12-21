package com.eduquest;

import com.eduquest.service.GamificationService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GamificationCalculationTest {

    private final GamificationService service = new GamificationService(null, null, null, null, null, null, null);

    @Test
    void calculatesLevelsCorrectly() {
        assertEquals(1, service.calculateLevel(0));
        assertEquals(1, service.calculateLevel(149));
        assertEquals(2, service.calculateLevel(150));
        assertEquals(4, service.calculateLevel(450));
    }

    @Test
    void calculatesPointsToNextLevelAndProgress() {
        assertEquals(150, service.pointsToNextLevel(0));
        assertEquals(50, service.pointsToNextLevel(100));
        assertEquals(67, service.levelProgressPercentage(100));
        assertEquals(0, service.levelProgressPercentage(150));
    }
}
