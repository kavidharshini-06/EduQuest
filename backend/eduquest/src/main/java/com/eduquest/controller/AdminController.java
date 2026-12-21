package com.eduquest.controller;

import com.eduquest.dto.AuthDtos;
import com.eduquest.dto.DashboardDtos;
import com.eduquest.service.ContactService;
import com.eduquest.service.DashboardService;
import com.eduquest.service.UserManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final DashboardService dashboardService;
    private final UserManagementService userManagementService;
    private final ContactService contactService;

    public AdminController(DashboardService dashboardService,
                           UserManagementService userManagementService,
                           ContactService contactService) {
        this.dashboardService = dashboardService;
        this.userManagementService = userManagementService;
        this.contactService = contactService;
    }

    @GetMapping("/overview")
    public ResponseEntity<DashboardDtos.AdminOverviewResponse> overview() {
        return ResponseEntity.ok(dashboardService.getAdminOverview());
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<AuthDtos.UserSummary> setStatus(@PathVariable Long id,
                                                          @RequestParam boolean active,
                                                          Authentication auth) {
        return ResponseEntity.ok(userManagementService.setUserActive(id, active, auth.getName()));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id, Authentication auth) {
        userManagementService.deleteUser(id, auth.getName());
        return ResponseEntity.ok(Map.of("message", "User deleted successfully."));
    }

    @GetMapping("/messages")
    public ResponseEntity<List<DashboardDtos.ContactMessageResponse>> messages() {
        return ResponseEntity.ok(contactService.getAllMessages());
    }

    @PatchMapping("/messages/{id}/status")
    public ResponseEntity<Map<String, String>> updateMessageStatus(@PathVariable Long id,
                                                                   @RequestParam String status) {
        contactService.updateStatus(id, status);
        return ResponseEntity.ok(Map.of("message", "Message status updated."));
    }
}
