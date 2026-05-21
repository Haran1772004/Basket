package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.Order;
import com.fruitbox.fruit.entity.Subscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    boolean existsBySubscriptionAndDeliveryDate(Subscription subscription, LocalDate deliveryDate);

    long countByDeliveryDateAndStatus(LocalDate date, Order.OrderStatus status);

    List<Order> findByDeliveryDate(LocalDate date);

    Page<Order> findByUser_EmailOrderByDeliveryDateDesc(String email, Pageable pageable);

    Page<Order> findAllByOrderByDeliveryDateDesc(Pageable pageable);

    Page<Order> findByDeliveryDateOrderByCreatedAtDesc(LocalDate deliveryDate, Pageable pageable);

    long countByPaymentStatus(Order.PaymentStatus paymentStatus);
}
