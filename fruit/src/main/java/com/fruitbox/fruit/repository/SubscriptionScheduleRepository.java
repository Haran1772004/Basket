package com.fruitbox.fruit.repository;

import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.entity.SubscriptionSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SubscriptionScheduleRepository extends JpaRepository<SubscriptionSchedule, Long> {
    List<SubscriptionSchedule> findBySubscription(Subscription subscription);
    List<SubscriptionSchedule> findByScheduledDate(LocalDate scheduledDate);
    List<SubscriptionSchedule> findByScheduledDateAndStatus(LocalDate scheduledDate, SubscriptionSchedule.ScheduleStatus status);
    boolean existsBySubscriptionAndScheduledDate(Subscription subscription, LocalDate scheduledDate);
}
