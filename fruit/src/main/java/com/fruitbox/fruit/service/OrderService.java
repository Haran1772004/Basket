package com.fruitbox.fruit.service;

import com.fruitbox.fruit.entity.Order;
import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.repository.OrderRepository;
import com.fruitbox.fruit.repository.SubscriptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Transactional
    public void generateOrdersForTomorrow() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        log.info("Starting automated order generation for delivery date: {}", tomorrow);

        List<Subscription> activeSubscriptions = subscriptionRepository.findByStatus(Subscription.SubscriptionStatus.ACTIVE);
        int createdCount = 0;

        for (Subscription sub : activeSubscriptions) {
            if (tomorrow.isAfter(sub.getEndDate())) {
                log.info("Subscription {} has expired. Marking as EXPIRED.", sub.getId());
                sub.setStatus(Subscription.SubscriptionStatus.EXPIRED);
                subscriptionRepository.save(sub);
                continue;
            }

            if (!orderRepository.existsBySubscriptionAndDeliveryDate(sub, tomorrow)) {
                Order newOrder = new Order();
                newOrder.setSubscription(sub);
                newOrder.setDeliveryDate(tomorrow);
                newOrder.setUser(sub.getUser()); // Important: Link the user!
                
                // You will need a way to generate unique order numbers here. e.g., "ORD-" + System.currentTimeMillis()
                newOrder.setOrderNumber("ORD-" + System.currentTimeMillis()); 
                newOrder.setDeliveryAddress("Customer Default Address"); // Placeholder
                newOrder.setTotalPrice(sub.getPricePerDelivery()); 
                
                // FIX: Use PLACED and setStatus
                newOrder.setStatus(Order.OrderStatus.PLACED); 
                newOrder.setPaymentStatus(Order.PaymentStatus.PENDING);
                
                orderRepository.save(newOrder);
                createdCount++;
            }
        }
        
        log.info("Finished order generation. Successfully created {} orders for tomorrow.", createdCount);
    }
}