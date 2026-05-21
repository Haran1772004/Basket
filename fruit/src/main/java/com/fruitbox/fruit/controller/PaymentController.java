package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.dto.request.UpdatePaymentRequest;
import com.fruitbox.fruit.dto.response.ApiResponse;
import com.fruitbox.fruit.dto.response.PagedResponse;
import com.fruitbox.fruit.dto.response.PaymentResponse;
import com.fruitbox.fruit.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@Tag(name = "Payments", description = "Payment tracking endpoints")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    private String getLoggedInUserEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @GetMapping("/subscriptions/{subscriptionId}")
    @Operation(summary = "Get payments for a subscription")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getBySubscription(
            @PathVariable Long subscriptionId) {
        return ResponseEntity.ok(ApiResponse.success("Payments retrieved",
                paymentService.getPaymentsBySubscription(subscriptionId)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/subscriptions/{subscriptionId}/status")
    @Operation(summary = "Record payment for a subscription (Admin)")
    public ResponseEntity<ApiResponse<PaymentResponse>> updateSubscriptionPayment(
            @PathVariable Long subscriptionId,
            @Valid @RequestBody UpdatePaymentRequest request) {
        PaymentResponse response = paymentService.updateSubscriptionPayment(
                subscriptionId, request, getLoggedInUserEmail());
        return ResponseEntity.ok(ApiResponse.success("Payment updated successfully", response));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/pending")
    @Operation(summary = "List pending payments (Admin)")
    public ResponseEntity<ApiResponse<PagedResponse<PaymentResponse>>> getPendingPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        return ResponseEntity.ok(ApiResponse.success("Pending payments retrieved",
                PagedResponse.from(paymentService.getPaymentsByStatus("PENDING", pageable))));
    }
}
