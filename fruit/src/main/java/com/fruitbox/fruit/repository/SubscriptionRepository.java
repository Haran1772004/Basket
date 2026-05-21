package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.Subscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByUserId(Long userId);
    
    /**
     * Get paginated subscriptions for a user with eager loading of User and FruitBox
     */
    @Query("SELECT DISTINCT s FROM Subscription s " +
           "JOIN FETCH s.user " +
           "JOIN FETCH s.fruitBox " +
           "WHERE s.user.id = :userId " +
           "ORDER BY s.createdAt DESC")
    Page<Subscription> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * Get paginated subscriptions with eager loading, ordered by creation date (newest first)
     */
    @Query("SELECT DISTINCT s FROM Subscription s " +
           "JOIN FETCH s.user " +
           "JOIN FETCH s.fruitBox " +
           "ORDER BY s.createdAt DESC")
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
