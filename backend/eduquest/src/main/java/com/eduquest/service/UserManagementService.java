package com.eduquest.service;

import com.eduquest.dto.AuthDtos;
import com.eduquest.entity.Role;
import com.eduquest.entity.User;
import com.eduquest.exception.BadRequestException;
import com.eduquest.exception.ResourceNotFoundException;
import com.eduquest.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserManagementService {

    private final UserRepository userRepository;
    private final AuthService authService;

    public UserManagementService(UserRepository userRepository, AuthService authService) {
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @Transactional
    public AuthDtos.UserSummary setUserActive(Long userId, boolean active, String actingEmail) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (target.getEmail().equalsIgnoreCase(actingEmail) && !active) {
            throw new BadRequestException("You cannot deactivate your own admin account.");
        }
        target.setActive(active);
        return authService.buildUserSummary(userRepository.save(target));
    }

    @Transactional
    public AuthDtos.UserSummary deleteUser(Long userId, String actingEmail) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (target.getEmail().equalsIgnoreCase(actingEmail)) {
            throw new BadRequestException("You cannot delete your own admin account.");
        }
        if (target.getRole() == Role.ADMIN) {
            throw new BadRequestException("Administrator accounts cannot be deleted here.");
        }
        AuthDtos.UserSummary snapshot = authService.buildUserSummary(target);
        userRepository.delete(target);
        return snapshot;
    }
}
