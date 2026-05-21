package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.dto.request.CreateSubscriptionRequest;
import com.fruitbox.fruit.dto.response.ApiResponse;
import com.fruitbox.fruit.dto.response.PagedResponse;
import com.fruitbox.fruit.dto.response.SubscriptionResponse;
import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.service.PaymentService;
import com.fruitbox.fruit.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/subscriptions")
@Tag(name = "Subscriptions", description = "User subscription management endpoints")
@Slf4j
public class SubscriptionController {

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private PaymentService paymentService;

    /**
     * Helper method to get the logged-in user's email from the JWT Token
     */
    private String getLoggedInUserEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    /**
     * Create a new subscription
     * @param request - Contains fruitBoxId, subscriptionType (DAILY/WEEKLY/MONTHLY), optional startDate
     */
    @PostMapping("/subscribe")
    @Operation(summary = "Create a new subscription", description = "Subscribe to a fruit box with DAILY, WEEKLY, or MONTHLY type")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> subscribe(
            @Valid @RequestBody CreateSubscriptionRequest request) {
        String email = getLoggedInUserEmail();
        log.info("User {} subscribing to box {} with type {}", email, request.getFruitBoxId(), request.getSubscriptionType());

        Subscription subscription = subscriptionService.createSubscription(
                email, 
                request.getFruitBoxId(), 
                request.getSubscriptionType(),
                request.getStartDate()
        );
        
        SubscriptionResponse response = SubscriptionResponse.fromEntity(subscription);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Subscription created successfully", response));
    }

    /**
     * Get customer's subscriptions with pagination
     */
    @GetMapping("/my-subscriptions")
    @Operation(summary = "Get customer subscriptions", description = "Retrieve all subscriptions for the authenticated customer")
    public ResponseEntity<ApiResponse<PagedResponse<SubscriptionResponse>>> getMySubscriptions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        String email = getLoggedInUserEmail();
        
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        Page<Subscription> subscriptions = subscriptionService.getCustomerSubscriptionsPageable(email, pageable);
        PagedResponse<SubscriptionResponse> pagedResponse = PagedResponse.from(
                subscriptions.map(s -> SubscriptionResponse.fromEntity(
                        s, paymentService.getLatestPaymentStatusForSubscription(s))));

        return ResponseEntity.ok(ApiResponse.success("Subscriptions retrieved", pagedResponse));
    }

    /**
     * Cancel a subscription
     */
    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel subscription", description = "Cancel an existing subscription by ID")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> cancelSubscription(@PathVariable Long id) {
        String email = getLoggedInUserEmail();
        log.info("User {} cancelling subscription {}", email, id);
        
        Subscription subscription = subscriptionService.cancelSubscription(id, email);
        SubscriptionResponse response = SubscriptionResponse.fromEntity(subscription);
        
        return ResponseEntity.ok(ApiResponse.success("Subscription cancelled successfully", response));
    }

    /**
     * Get all subscriptions (Admin only) with pagination
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/all")
    @Operation(summary = "Get all subscriptions", description = "Retrieve all subscriptions with pagination (Admin only)")
    public ResponseEntity<ApiResponse<PagedResponse<SubscriptionResponse>>> getAllSubscriptions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        Page<Subscription> subscriptions = subscriptionService.getAllSubscriptionsPageable(pageable);
        PagedResponse<SubscriptionResponse> pagedResponse = PagedResponse.from(
                subscriptions.map(s -> SubscriptionResponse.fromEntity(
                        s, paymentService.getLatestPaymentStatusForSubscription(s))));

        return ResponseEntity.ok(ApiResponse.success("All subscriptions retrieved", pagedResponse));
    }
}