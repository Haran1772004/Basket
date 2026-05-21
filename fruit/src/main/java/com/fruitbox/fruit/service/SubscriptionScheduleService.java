package com.fruitbox.fruit.service;

import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.entity.SubscriptionSchedule;
import com.fruitbox.fruit.entity.User;
import com.fruitbox.fruit.repository.SubscriptionScheduleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class SubscriptionScheduleService {

    @Autowired
    private SubscriptionScheduleRepository scheduleRepository;

    @Transactional
    public void createSchedulesForSubscription(Subscription subscription) {
        LocalDate start = subscription.getStartDate();
        LocalDate end = subscription.getEndDate();
        User user = subscription.getUser();
        String deliveryTime = user.getPreferredDeliveryTime() != null
                ? user.getPreferredDeliveryTime()
                : "08:00-10:00";

        List<LocalDate> dates = new ArrayList<>();
        switch (subscription.getSubscriptionType()) {
            case DAILY -> {
                LocalDate current = start;
                while (!current.isAfter(end)) {
                    dates.add(current);
                    current = current.plusDays(1);
                }
            }
            case WEEKLY, MONTHLY -> dates.add(start);
        }

        for (LocalDate date : dates) {
            if (!scheduleRepository.existsBySubscriptionAndScheduledDate(subscription, date)) {
                SubscriptionSchedule schedule = SubscriptionSchedule.builder()
                        .subscription(subscription)
                        .scheduledDate(date)
                        .deliveryTime(deliveryTime)
                        .status(SubscriptionSchedule.ScheduleStatus.PENDING)
                        .build();
                scheduleRepository.save(schedule);
            }
        }
        log.debug("Created {} delivery schedules for subscription {}", dates.size(), subscription.getId());
    }
}
