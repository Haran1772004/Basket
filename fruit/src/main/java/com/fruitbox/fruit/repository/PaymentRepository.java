package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.Payment;
import com.fruitbox.fruit.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findBySubscription(Subscription subscription);
    List<Payment> findByPaymentStatus(Payment.PaymentStatus status);
    List<Payment> findByTransactionId(String transactionId);
}
