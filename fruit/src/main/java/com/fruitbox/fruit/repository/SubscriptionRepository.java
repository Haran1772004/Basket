package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.Subscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByUserId(Long userId);
    
    /**
     * Get paginated subscriptions for a user, ordered by creation date (newest first)
     */
    Page<Subscription> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    /**
     * Get paginated subscriptions, ordered by creation date (newest first)
     */
    Page<Subscription> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    // Subscription status queries
    long countByStatus(Subscription.SubscriptionStatus status);
    List<Subscription> findByStatus(Subscription.SubscriptionStatus status);

    boolean existsByUserIdAndFruitBoxIdAndStatus(
            Long userId, Long fruitBoxId, Subscription.SubscriptionStatus status);

    long countBySubscriptionTypeAndStatus(
            Subscription.SubscriptionType subscriptionType,
            Subscription.SubscriptionStatus status);
    
    /**
     * Find active subscriptions that expire on a specific date
     */
    List<Subscription> findByEndDateAndStatus(java.time.LocalDate endDate, Subscription.SubscriptionStatus status);
}
