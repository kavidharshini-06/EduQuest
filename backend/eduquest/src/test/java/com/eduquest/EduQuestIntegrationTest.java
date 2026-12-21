package com.eduquest;

import com.eduquest.dto.AuthDtos;
import com.eduquest.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class EduQuestIntegrationTest {

    @Autowired
    private AuthService authService;

    @Test
    void demoStudentCanAuthenticate() {
        AuthDtos.LoginRequest req = new AuthDtos.LoginRequest();
        req.email = "student@eduquest.demo";
        req.password = "Student@123";
        AuthDtos.AuthResponse resp = authService.login(req);
        assertNotNull(resp.token);
        assertEquals("STUDENT", resp.user.role);
        assertTrue(resp.user.totalPoints > 0);
    }

    @Test
    void newStudentCanRegisterAndCannotDuplicateEmail() {
        AuthDtos.RegisterRequest req = new AuthDtos.RegisterRequest();
        req.fullName = "Test Rural Student";
        req.email = "newstudent.test@eduquest.demo";
        req.password = "Learn@2026";
        req.confirmPassword = "Learn@2026";
        req.role = "STUDENT";

        AuthDtos.AuthResponse resp = authService.register(req);
        assertNotNull(resp.token);
        assertEquals("STUDENT", resp.user.role);

        assertThrows(RuntimeException.class, () -> authService.register(req));
    }
}
