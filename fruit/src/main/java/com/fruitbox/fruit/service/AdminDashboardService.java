package com.fruitbox.fruit.service;

import com.fruitbox.fruit.dto.response.DashboardStatsDto;
import com.fruitbox.fruit.entity.Order;
import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.entity.User;
import com.fruitbox.fruit.exception.ResourceNotFoundException;
import com.fruitbox.fruit.repository.OrderRepository;
import com.fruitbox.fruit.repository.SubscriptionRepository;
import com.fruitbox.fruit.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AdminDashboardService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private OrderRepository orderRepository;

    public DashboardStatsDto getDashboardStats() {
        return DashboardStatsDto.builder()
                .totalCustomers(userRepository.countByRole(User.UserRole.CUSTOMER))
                .activeSubscriptions(subscriptionRepository.countByStatus(Subscription.SubscriptionStatus.ACTIVE))
                // FIX: Use PLACED instead of PENDING
                .pendingOrdersToday(orderRepository.countByDeliveryDateAndStatus(LocalDate.now(), Order.OrderStatus.PLACED))
                .build();
    }

    public List<User> getAllCustomers() {
        return userRepository.findByRole(User.UserRole.CUSTOMER);
    }

    public List<Order> getTodaysOrders() {
        return orderRepository.findByDeliveryDate(LocalDate.now());
    }

    public Order markOrderAsPaid(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        
        order.setPaymentStatus(Order.PaymentStatus.PAID);
        // FIX: Use setStatus instead of setOrderStatus
        order.setStatus(Order.OrderStatus.DELIVERED); 
        
        return orderRepository.save(order);
    }
}