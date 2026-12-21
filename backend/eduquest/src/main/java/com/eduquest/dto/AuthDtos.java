package com.eduquest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AuthDtos {

    public static class RegisterRequest {
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
        public String fullName;

        @NotBlank(message = "Email address is required")
        @Email(message = "Please enter a valid email address")
        public String email;

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must be at least 8 characters")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).*$",
                 message = "Password must contain uppercase, lowercase, and a number")
        public String password;

        @NotBlank(message = "Confirm password is required")
        public String confirmPassword;

        @Size(max = 25, message = "Phone number is too long")
        public String phone;

        @NotBlank(message = "User role is required")
        @Pattern(regexp = "^(STUDENT|TEACHER)$", message = "Role must be STUDENT or TEACHER")
        public String role;

        public String gradeLevel;
        public String schoolName;
        public String villageDistrict;
        public String department;
        public String qualification;
        public String preferredLanguage;
    }

    public static class LoginRequest {
        @NotBlank(message = "Email address is required")
        @Email(message = "Please enter a valid email address")
        public String email;

        @NotBlank(message = "Password is required")
        public String password;
    }

    public static class AuthResponse {
        public String token;
        public UserSummary user;

        public AuthResponse(String token, UserSummary user) {
            this.token = token;
            this.user = user;
        }
    }

    public static class UserSummary {
        public Long id;
        public Long profileId;
        public String fullName;
        public String email;
        public String phone;
        public String role;
        public String preferredLanguage;
        public String initials;
        public Integer totalPoints;
        public Integer currentLevel;
        public String gradeLevel;
        public String schoolName;
        public String villageDistrict;
        public String department;
        public String qualification;
        public boolean active;
    }

    public static class ForgotPasswordRequest {
        @NotBlank(message = "Email address is required")
        @Email(message = "Please enter a valid email address")
        public String email;
    }

    public static class ResetPasswordRequest {
        @NotBlank(message = "Reset token is required")
        public String token;

        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 100, message = "Password must be at least 8 characters")
        public String newPassword;

        @NotBlank(message = "Confirm password is required")
        public String confirmPassword;
    }

    public static class UpdateProfileRequest {
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 120)
        public String fullName;
        public String phone;
        public String preferredLanguage;
        public String gradeLevel;
        public String schoolName;
        public String villageDistrict;
        public String department;
        public String qualification;
        public String bio;
    }
}
