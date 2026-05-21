package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.dto.response.ApiResponse;
import com.fruitbox.fruit.dto.response.NotificationResponse;
import com.fruitbox.fruit.dto.response.PagedResponse;
import com.fruitbox.fruit.entity.Notification;
import com.fruitbox.fruit.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "Notifications", description = "User notification endpoints")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    private String getLoggedInUserEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @GetMapping
    @Operation(summary = "Get notifications", description = "Paginated notifications for the authenticated user")
    public ResponseEntity<ApiResponse<PagedResponse<NotificationResponse>>> getMyNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        Page<Notification> notifications = notificationService.getNotificationsForUser(
                getLoggedInUserEmail(), pageable);
        return ResponseEntity.ok(ApiResponse.success("Notifications retrieved",
                PagedResponse.from(notifications.map(NotificationResponse::fromEntity))));
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "Mark notification as read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(@PathVariable Long id) {
        Notification notification = notificationService.markAsRead(id, getLoggedInUserEmail());
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read",
                NotificationResponse.fromEntity(notification)));
    }
}
