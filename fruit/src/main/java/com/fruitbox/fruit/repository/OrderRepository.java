package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.Order;
import com.fruitbox.fruit.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // For idempotency (Step 7)
    boolean existsBySubscriptionAndDeliveryDate(Subscription subscription, LocalDate deliveryDate);
    
    // For Dashboard Stats
    long countByDeliveryDateAndStatus(LocalDate date, Order.OrderStatus status);
    List<Order> findByDeliveryDate(LocalDate date);
}