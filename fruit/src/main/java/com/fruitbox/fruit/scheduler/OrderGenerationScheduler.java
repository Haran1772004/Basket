package com.fruitbox.fruit.scheduler;

import com.fruitbox.fruit.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderGenerationScheduler {

    @Autowired
    private OrderService orderService;

    /**
     * Cron Expression format: Seconds Minutes Hours DayOfMonth Month DayOfWeek
     * "0 0 23 * * ?" means: Every day at 23:00 (11:00 PM) exactly.
     */
    @Scheduled(cron = "0 0 23 * * ?")
    public void scheduleNextDayOrders() {
        orderService.generateOrdersForTomorrow();
    }
}