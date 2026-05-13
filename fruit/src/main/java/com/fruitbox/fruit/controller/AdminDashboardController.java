package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.dto.response.DashboardStatsDto;
import com.fruitbox.fruit.entity.Order;
import com.fruitbox.fruit.entity.User;
import com.fruitbox.fruit.service.AdminDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')") // Secures EVERY endpoint in this file
public class AdminDashboardController {

    @Autowired
    private AdminDashboardService adminDashboardService;

    // Get top-level metrics
    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> getStats() {
        return ResponseEntity.ok(adminDashboardService.getDashboardStats());
    }

    // View all customers
    @GetMapping("/customers")
    public ResponseEntity<List<User>> getCustomers() {
        return ResponseEntity.ok(adminDashboardService.getAllCustomers());
    }

    // View orders for today
    @GetMapping("/orders/today")
    public ResponseEntity<List<Order>> getTodaysOrders() {
        return ResponseEntity.ok(adminDashboardService.getTodaysOrders());
    }

    // Admin updates payment status manually (e.g., driver collected cash)
    @PutMapping("/orders/{orderId}/pay")
    public ResponseEntity<Order> markOrderAsPaid(@PathVariable Long orderId) {
        return ResponseEntity.ok(adminDashboardService.markOrderAsPaid(orderId));
    }
}