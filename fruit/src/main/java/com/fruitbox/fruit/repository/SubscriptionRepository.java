package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByUserId(Long userId);
    
    // ENUM updates here
    long countByStatus(Subscription.SubscriptionStatus status);
    List<Subscription> findByStatus(Subscription.SubscriptionStatus status);
    // Find active subscriptions that expire on a specific date
    List<Subscription> findByEndDateAndStatus(java.time.LocalDate endDate, Subscription.SubscriptionStatus status);
}
