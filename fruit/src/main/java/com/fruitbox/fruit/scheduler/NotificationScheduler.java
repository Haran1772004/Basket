package com.fruitbox.fruit.scheduler;

import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.repository.SubscriptionRepository;
import com.fruitbox.fruit.service.SmsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private SmsService smsService;

    /**
     * Runs every day at 10:00 AM
     * Cron format: Seconds Minutes Hours DayOfMonth Month DayOfWeek
     */
    @Scheduled(cron = "0 0 10 * * ?")
    public void sendExpiryReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        log.info("Starting Daily Notification Job for subscriptions expiring on: {}", tomorrow);

        // Fetch subscriptions expiring tomorrow
        List<Subscription> expiringSubs = subscriptionRepository.findByEndDateAndStatus(
                tomorrow, 
                Subscription.SubscriptionStatus.ACTIVE
        );

        for (Subscription sub : expiringSubs) {
            String customerName = sub.getUser().getFirstName();
            String phone = sub.getUser().getPhone();
            String boxName = sub.getFruitBox().getName();

            String message = String.format(
                    "Hi %s! Your %s subscription for '%s' expires tomorrow. Please log in to renew to avoid delivery interruption.",
                    customerName, sub.getSubscriptionType().name(), boxName
            );

            // Send the text message!
            smsService.sendSms(phone, message);
        }
        
        log.info("Finished Notification Job. Sent {} expiry reminder SMS messages.", expiringSubs.size());
    }
}