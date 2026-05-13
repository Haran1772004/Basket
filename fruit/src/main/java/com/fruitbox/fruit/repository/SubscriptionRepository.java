package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Page<Subscription> findByUser(User user, Pageable pageable);
    List<Subscription> findByUserAndStatus(User user, Subscription.SubscriptionStatus status);
    List<Subscription> findByStatusAndEndDateBefore(Subscription.SubscriptionStatus status, LocalDate date);
    List<Subscription> findByStatus(Subscription.SubscriptionStatus status);
}
