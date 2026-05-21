package com.fruitbox.fruit.scheduler;

import com.fruitbox.fruit.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler for automatic order generation.
 * 
 * SAFETY CONSIDERATIONS:
 * - Uses @Scheduled with cron: executes only once per instance
 * - Idempotency: OrderService should check for duplicate orders for the same date
 * - Error handling: Catches all exceptions to prevent scheduler thread death
 * - Logging: Logs success and failures for monitoring
 */
@Component
@Slf4j
public class OrderGenerationScheduler {

    @Autowired
    private OrderService orderService;

    /**
     * Generate orders for tomorrow.
     * Cron: "0 0 23 * * ?" means Every day at 23:00 (11:00 PM)
     * 
     * IDEMPOTENCY: This method is safe to call multiple times.
     * OrderService.generateOrdersForTomorrow() checks for existing orders and won't create duplicates.
     */
    @Scheduled(cron = "0 0 23 * * ?")
    public void scheduleNextDayOrders() {
        log.info("=== ORDER GENERATION SCHEDULER STARTED ===");
        long startTime = System.currentTimeMillis();
        
        try {
            int ordersCreated = orderService.generateOrdersForTomorrow();
            long duration = System.currentTimeMillis() - startTime;
            
            log.info("✓ ORDER GENERATION COMPLETED SUCCESSFULLY");
            log.info("  - Orders created: {}", ordersCreated);
            log.info("  - Duration: {}ms", duration);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("✗ ORDER GENERATION FAILED - Duration: {}ms", duration, e);
            // Do NOT re-throw to prevent scheduler thread death
            // In production, send alert to monitoring system
        }
    }
}