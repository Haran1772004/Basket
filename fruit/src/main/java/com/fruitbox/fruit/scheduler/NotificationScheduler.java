package com.fruitbox.fruit.scheduler;

import com.fruitbox.fruit.entity.Notification;
import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.repository.SubscriptionRepository;
import com.fruitbox.fruit.service.NotificationService;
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

    @Autowired
    private NotificationService notificationService;

    @Scheduled(cron = "0 0 10 * * ?")
    public void sendExpiryReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        log.info("Starting expiry notification job for subscriptions ending on: {}", tomorrow);

        List<Subscription> expiringSubs = subscriptionRepository.findByEndDateAndStatus(
                tomorrow,
                Subscription.SubscriptionStatus.ACTIVE
        );

        int sent = 0;
        for (Subscription sub : expiringSubs) {
            try {
                String customerName = sub.getUser().getFirstName() != null
                        ? sub.getUser().getFirstName()
                        : sub.getUser().getUsername();
                String phone = sub.getUser().getPhone();
                String boxName = sub.getFruitBox().getName();

                String message = String.format(
                        "Hi %s! Your %s subscription for '%s' expires tomorrow. Please log in to renew.",
                        customerName, sub.getSubscriptionType().name(), boxName
                );

                notificationService.createNotification(
                        sub.getUser(),
                        sub,
                        Notification.NotificationType.SUBSCRIPTION_EXPIRY,
                        "Subscription expiring tomorrow",
                        message
                );

                smsService.sendSms(phone, message);
                sent++;
            } catch (Exception e) {
                log.error("Failed expiry notification for subscription {}", sub.getId(), e);
            }
        }

        log.info("Finished expiry notification job. Processed {} subscriptions, sent {} SMS.", expiringSubs.size(), sent);
    }
}
