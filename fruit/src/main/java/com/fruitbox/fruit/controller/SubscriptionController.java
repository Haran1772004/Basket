package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    @Autowired
    private SubscriptionService subscriptionService;

    // Helper method to get the logged-in user's email from the JWT Token
    private String getLoggedInUserEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // Customer: Create a new subscription
    @PostMapping("/subscribe")
    public ResponseEntity<Subscription> subscribe(@RequestBody Map<String, String> request) {
        String email = getLoggedInUserEmail();
        Long boxId = Long.parseLong(request.get("boxId"));
        String type = request.get("type"); // "DAILY", "WEEKLY", "MONTHLY"

        Subscription newSub = subscriptionService.createSubscription(email, boxId, type);
        return ResponseEntity.ok(newSub);
    }

    // Customer: View their own subscriptions
    @GetMapping("/my-subscriptions")
    public ResponseEntity<List<Subscription>> getMySubscriptions() {
        String email = getLoggedInUserEmail();
        return ResponseEntity.ok(subscriptionService.getCustomerSubscriptions(email));
    }

    // Customer: Cancel a subscription
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Subscription> cancelSubscription(@PathVariable Long id) {
        String email = getLoggedInUserEmail();
        return ResponseEntity.ok(subscriptionService.cancelSubscription(id, email));
    }

    // Admin: View ALL subscriptions
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/all")
    public ResponseEntity<List<Subscription>> getAllSubscriptions() {
        return ResponseEntity.ok(subscriptionService.getAllSubscriptionsForAdmin());
    }
}