package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.Order;
import com.fruitbox.fruit.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderNumber(String orderNumber);
    Page<Order> findByUser(User user, Pageable pageable);
    List<Order> findByDeliveryDate(LocalDate deliveryDate);
    List<Order> findByStatus(Order.OrderStatus status);
    List<Order> findByPaymentStatus(Order.PaymentStatus status);
    long countByStatus(Order.OrderStatus status);
}
