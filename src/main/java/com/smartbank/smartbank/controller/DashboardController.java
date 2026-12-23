package com.smartbank.smartbank.controller;

import com.smartbank.smartbank.dto.DashboardSummaryResponse;
import com.smartbank.smartbank.dto.MonthlyAnalyticsResponse;
import com.smartbank.smartbank.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary(
            Authentication authentication) {

        DashboardSummaryResponse response =
                dashboardService.getDashboardSummary(
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/monthly-analytics")
    public ResponseEntity<List<MonthlyAnalyticsResponse>> getMonthlyAnalytics(
            Authentication authentication) {

        return ResponseEntity.ok(
                dashboardService.getMonthlyAnalytics(authentication.getName())
        );
    }
}