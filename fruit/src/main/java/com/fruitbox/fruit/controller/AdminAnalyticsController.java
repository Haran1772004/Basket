package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.dto.response.AnalyticsSummaryResponse;
import com.fruitbox.fruit.dto.response.ApiResponse;
import com.fruitbox.fruit.dto.response.ChartDataPoint;
import com.fruitbox.fruit.service.AnalyticsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/analytics")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Analytics", description = "Admin dashboard analytics")
public class AdminAnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<AnalyticsSummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success("Analytics summary retrieved",
                analyticsService.getSummary()));
    }

    @GetMapping("/subscriptions-chart")
    public ResponseEntity<ApiResponse<List<ChartDataPoint>>> getSubscriptionChart() {
        return ResponseEntity.ok(ApiResponse.success("Subscription chart data retrieved",
                analyticsService.getSubscriptionTypeChart()));
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<ChartDataPoint>>> getOrderStats() {
        return ResponseEntity.ok(ApiResponse.success("Order chart data retrieved",
                analyticsService.getOrderStatsChart()));
    }
}
