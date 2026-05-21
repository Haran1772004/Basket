package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.dto.response.ApiResponse;
import com.fruitbox.fruit.dto.response.OrderResponse;
import com.fruitbox.fruit.dto.response.PagedResponse;
import com.fruitbox.fruit.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "Order management endpoints")
public class OrderController {

    @Autowired
    private OrderService orderService;

    private String getLoggedInUserEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @GetMapping("/my-orders")
    @Operation(summary = "Get customer orders", description = "Paginated orders for the authenticated customer")
    public ResponseEntity<ApiResponse<PagedResponse<OrderResponse>>> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        return ResponseEntity.ok(ApiResponse.success("Orders retrieved",
                PagedResponse.from(orderService.getOrdersByUserEmail(getLoggedInUserEmail(), pageable))));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/all")
    @Operation(summary = "Get all orders", description = "Paginated orders for admin")
    public ResponseEntity<ApiResponse<PagedResponse<OrderResponse>>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        return ResponseEntity.ok(ApiResponse.success("All orders retrieved",
                PagedResponse.from(orderService.getAllOrders(pageable))));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/by-date")
    @Operation(summary = "Get orders by delivery date", description = "Paginated orders for a specific delivery date")
    public ResponseEntity<ApiResponse<PagedResponse<OrderResponse>>> getOrdersByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        return ResponseEntity.ok(ApiResponse.success("Orders retrieved",
                PagedResponse.from(orderService.getOrdersByDeliveryDate(date, pageable))));
    }
}
