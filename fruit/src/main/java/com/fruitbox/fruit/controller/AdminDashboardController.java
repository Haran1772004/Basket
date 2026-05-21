package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.dto.response.AnalyticsSummaryResponse;
import com.fruitbox.fruit.dto.response.ApiResponse;
import com.fruitbox.fruit.dto.response.OrderResponse;
import com.fruitbox.fruit.dto.response.UserSummaryResponse;
import com.fruitbox.fruit.entity.Order;
import com.fruitbox.fruit.entity.User;
import com.fruitbox.fruit.exception.ResourceNotFoundException;
import com.fruitbox.fruit.repository.OrderRepository;
import com.fruitbox.fruit.repository.UserRepository;
import com.fruitbox.fruit.service.AnalyticsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Dashboard", description = "Admin dashboard operations")
public class AdminDashboardController {

    @Autowired
    private AnalyticsService analyticsService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<AnalyticsSummaryResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard stats retrieved",
                analyticsService.getSummary()));
    }

    @GetMapping("/customers")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<UserSummaryResponse>>> getCustomers() {
        List<UserSummaryResponse> customers = userRepository.findByRole(User.UserRole.CUSTOMER)
                .stream()
                .map(UserSummaryResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Customers retrieved", customers));
    }

    @GetMapping("/orders/today")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getTodaysOrders() {
        List<OrderResponse> orders = orderRepository.findByDeliveryDate(LocalDate.now())
                .stream()
                .map(this::toOrderResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Today's orders retrieved", orders));
    }

    @PutMapping("/orders/{orderId}/pay")
    @Transactional
    public ResponseEntity<ApiResponse<OrderResponse>> markOrderAsPaid(@PathVariable Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        order.setPaymentStatus(Order.PaymentStatus.PAID);
        order.setStatus(Order.OrderStatus.DELIVERED);
        Order saved = orderRepository.save(order);
        return ResponseEntity.ok(ApiResponse.success("Order marked as paid", toOrderResponse(saved)));
    }

    private OrderResponse toOrderResponse(Order order) {
        String boxName = null;
        Long subscriptionId = null;
        if (order.getSubscription() != null) {
            subscriptionId = order.getSubscription().getId();
            if (order.getSubscription().getFruitBox() != null) {
                boxName = order.getSubscription().getFruitBox().getName();
            }
        }
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .subscriptionId(subscriptionId)
                .fruitBoxName(boxName)
                .deliveryDate(order.getDeliveryDate())
                .deliveryTime(order.getDeliveryTime())
                .deliveryAddress(order.getDeliveryAddress())
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus().name())
                .paymentStatus(order.getPaymentStatus().name())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
