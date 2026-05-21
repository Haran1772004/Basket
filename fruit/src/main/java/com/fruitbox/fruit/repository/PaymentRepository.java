package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.Payment;
import com.fruitbox.fruit.entity.Subscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findBySubscription(Subscription subscription);

    Optional<Payment> findTopBySubscriptionOrderByCreatedAtDesc(Subscription subscription);

    List<Payment> findByPaymentStatus(Payment.PaymentStatus status);

    Page<Payment> findByPaymentStatusOrderByCreatedAtDesc(Payment.PaymentStatus status, Pageable pageable);

    List<Payment> findByTransactionId(String transactionId);
}
