package com.eduquest.service;

import com.eduquest.config.JwtService;
import com.eduquest.dto.AuthDtos;
import com.eduquest.entity.*;
import com.eduquest.exception.BadRequestException;
import com.eduquest.exception.DuplicateResourceException;
import com.eduquest.exception.ResourceNotFoundException;
import com.eduquest.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       StudentRepository studentRepository,
                       TeacherRepository teacherRepository,
                       SubjectRepository subjectRepository,
                       EnrollmentRepository enrollmentRepository,
                       PasswordResetTokenRepository resetTokenRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.subjectRepository = subjectRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest req) {
        if (!req.password.equals(req.confirmPassword)) {
            throw new BadRequestException("Password and confirm password do not match.");
        }
        String email = req.email.trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An account with this email address already exists.");
        }

        Role role = Role.valueOf(req.role.toUpperCase());
        User user = new User(
                req.fullName.trim(),
                email,
                passwordEncoder.encode(req.password),
                req.phone != null && !req.phone.isBlank() ? req.phone.trim() : null,
                role
        );
        user.setPreferredLanguage(req.preferredLanguage != null && req.preferredLanguage.equalsIgnoreCase("ta") ? "ta" : "en");
        user = userRepository.save(user);

        if (role == Role.STUDENT) {
            Student student = new Student(
                    user,
                    defaultIfBlank(req.gradeLevel, "Grade 8"),
                    defaultIfBlank(req.schoolName, "Government Higher Secondary School"),
                    defaultIfBlank(req.villageDistrict, "Rural District")
            );
            student = studentRepository.save(student);
            // Automatically enroll new students in all active subjects so they can start learning immediately
            List<Subject> subjects = subjectRepository.findByActiveTrueOrderByNameAsc();
            for (Subject s : subjects) {
                if (!enrollmentRepository.existsByStudentIdAndSubjectId(student.getId(), s.getId())) {
                    enrollmentRepository.save(new Enrollment(student, s));
                }
            }
        } else if (role == Role.TEACHER) {
            Teacher teacher = new Teacher(
                    user,
                    defaultIfBlank(req.department, "General Education"),
                    defaultIfBlank(req.qualification, "B.Ed"),
                    "Educator at EduQuest Rural Learning Program.",
                    1
            );
            teacherRepository.save(teacher);
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        return new AuthDtos.AuthResponse(token, buildUserSummary(user));
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req) {
        String email = req.email.trim().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, req.password));
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found."));
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        return new AuthDtos.AuthResponse(token, buildUserSummary(user));
    }

    public AuthDtos.UserSummary getCurrentUserSummary(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return buildUserSummary(user);
    }

    @Transactional
    public AuthDtos.UserSummary updateProfile(String email, AuthDtos.UpdateProfileRequest req) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setFullName(req.fullName.trim());
        user.setPhone(req.phone != null && !req.phone.isBlank() ? req.phone.trim() : null);
        if (req.preferredLanguage != null) {
            user.setPreferredLanguage(req.preferredLanguage.equalsIgnoreCase("ta") ? "ta" : "en");
        }
        userRepository.save(user);

        if (user.getRole() == Role.STUDENT) {
            studentRepository.findByUserId(user.getId()).ifPresent(s -> {
                if (req.gradeLevel != null && !req.gradeLevel.isBlank()) s.setGradeLevel(req.gradeLevel.trim());
                if (req.schoolName != null && !req.schoolName.isBlank()) s.setSchoolName(req.schoolName.trim());
                if (req.villageDistrict != null && !req.villageDistrict.isBlank()) s.setVillageDistrict(req.villageDistrict.trim());
                studentRepository.save(s);
            });
        } else if (user.getRole() == Role.TEACHER) {
            teacherRepository.findByUserId(user.getId()).ifPresent(t -> {
                if (req.department != null && !req.department.isBlank()) t.setDepartment(req.department.trim());
                if (req.qualification != null && !req.qualification.isBlank()) t.setQualification(req.qualification.trim());
                if (req.bio != null) t.setBio(req.bio.trim());
                teacherRepository.save(t);
            });
        }
        return buildUserSummary(user);
    }

    @Transactional
    public void requestPasswordReset(AuthDtos.ForgotPasswordRequest req) {
        userRepository.findByEmailIgnoreCase(req.email.trim()).ifPresent(user -> {
            String token = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
            PasswordResetToken prt = new PasswordResetToken(user, token, Instant.now().plus(30, ChronoUnit.MINUTES));
            resetTokenRepository.save(prt);
            // Local academic demo: token logged on server instead of external SMTP
            log.info("Password reset token generated for {}: {} (valid 30 minutes)", user.getEmail(), token);
        });
    }

    @Transactional
    public void resetPassword(AuthDtos.ResetPasswordRequest req) {
        if (!req.newPassword.equals(req.confirmPassword)) {
            throw new BadRequestException("New password and confirm password do not match.");
        }
        PasswordResetToken prt = resetTokenRepository.findByToken(req.token.trim().toUpperCase())
                .orElseThrow(() -> new BadRequestException("Invalid or expired password reset token."));
        if (prt.isUsed() || prt.getExpiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("This reset token has expired or has already been used.");
        }
        User user = prt.getUser();
        user.setPasswordHash(passwordEncoder.encode(req.newPassword));
        userRepository.save(user);
        prt.setUsed(true);
        resetTokenRepository.save(prt);
    }

    public AuthDtos.UserSummary buildUserSummary(User user) {
        AuthDtos.UserSummary dto = new AuthDtos.UserSummary();
        dto.id = user.getId();
        dto.fullName = user.getFullName();
        dto.email = user.getEmail();
        dto.phone = user.getPhone();
        dto.role = user.getRole().name();
        dto.preferredLanguage = user.getPreferredLanguage();
        dto.initials = makeInitials(user.getFullName());
        dto.active = user.isActive();

        if (user.getRole() == Role.STUDENT) {
            studentRepository.findByUserId(user.getId()).ifPresent(s -> {
                dto.profileId = s.getId();
                dto.totalPoints = s.getTotalPoints();
                dto.currentLevel = s.getCurrentLevel();
                dto.gradeLevel = s.getGradeLevel();
                dto.schoolName = s.getSchoolName();
                dto.villageDistrict = s.getVillageDistrict();
            });
        } else if (user.getRole() == Role.TEACHER) {
            teacherRepository.findByUserId(user.getId()).ifPresent(t -> {
                dto.profileId = t.getId();
                dto.department = t.getDepartment();
                dto.qualification = t.getQualification();
            });
        }
        return dto;
    }

    public static String makeInitials(String name) {
        if (name == null || name.isBlank()) return "EQ";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    private String defaultIfBlank(String value, String fallback) {
        return (value != null && !value.isBlank()) ? value.trim() : fallback;
    }
}
