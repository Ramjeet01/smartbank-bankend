package com.smartbank.smartbank.controller;

import com.smartbank.smartbank.dto.AdminDashboardResponse;
import com.smartbank.smartbank.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @GetMapping("/stats")
    public AdminDashboardResponse getDashboardStats() {

        return adminDashboardService.getDashboardStats();
    }
}