package com.eduquest.controller;

import com.eduquest.dto.DashboardDtos;
import com.eduquest.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final DashboardService dashboardService;

    public PublicController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardDtos.PublicStatsResponse> getStats() {
        return ResponseEntity.ok(dashboardService.getPublicStats());
    }
}
