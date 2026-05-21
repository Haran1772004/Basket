package com.fruitbox.fruit.service;

import com.fruitbox.fruit.entity.FruitBox;
import com.fruitbox.fruit.entity.Order;
import com.fruitbox.fruit.entity.OrderItem;
import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.entity.SubscriptionSchedule;
import com.fruitbox.fruit.entity.User;
import com.fruitbox.fruit.dto.response.OrderResponse;
import com.fruitbox.fruit.repository.OrderRepository;
import com.fruitbox.fruit.repository.SubscriptionRepository;
import com.fruitbox.fruit.repository.SubscriptionScheduleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class OrderService {

    private static final String DEFAULT_DELIVERY_TIME = "08:00-10:00";
    private static final String DEFAULT_ADDRESS = "Address not provided";

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private SubscriptionScheduleRepository scheduleRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Transactional
    public int generateOrdersForTomorrow() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        log.debug("Starting automated order generation for delivery date: {}", tomorrow);

        List<SubscriptionSchedule> schedules = scheduleRepository.findByScheduledDateAndStatus(
                tomorrow, SubscriptionSchedule.ScheduleStatus.PENDING);

        int createdCount = 0;

        for (SubscriptionSchedule schedule : schedules) {
            try {
                Subscription sub = schedule.getSubscription();

                if (sub.getStatus() != Subscription.SubscriptionStatus.ACTIVE) {
                    continue;
                }

                if (sub.getEndDate() != null && tomorrow.isAfter(sub.getEndDate())) {
                    sub.setStatus(Subscription.SubscriptionStatus.EXPIRED);
                    subscriptionRepository.save(sub);
                    schedule.setStatus(SubscriptionSchedule.ScheduleStatus.CANCELLED);
                    scheduleRepository.save(schedule);
                    continue;
                }

                if (orderRepository.existsBySubscriptionAndDeliveryDate(sub, tomorrow)) {
                    schedule.setStatus(SubscriptionSchedule.ScheduleStatus.ORDERED);
                    scheduleRepository.save(schedule);
                    continue;
                }

                Order order = createOrderFromSchedule(sub, schedule, tomorrow);
                orderRepository.save(order);
                schedule.setStatus(SubscriptionSchedule.ScheduleStatus.ORDERED);
                scheduleRepository.save(schedule);
                createdCount++;
                log.debug("Created order {} for subscription {}", order.getOrderNumber(), sub.getId());

            } catch (Exception e) {
                log.error("Error processing schedule {} for order generation", schedule.getId(), e);
            }
        }

        log.info("Order generation completed: {} orders created for {}", createdCount, tomorrow);
        return createdCount;
    }

    private Order createOrderFromSchedule(Subscription sub, SubscriptionSchedule schedule, LocalDate deliveryDate) {
        User user = sub.getUser();
        FruitBox box = sub.getFruitBox();
        String address = resolveDeliveryAddress(user);
        String deliveryTime = schedule.getDeliveryTime() != null
                ? schedule.getDeliveryTime()
                : (user.getPreferredDeliveryTime() != null ? user.getPreferredDeliveryTime() : DEFAULT_DELIVERY_TIME);

        Order order = Order.builder()
                .subscription(sub)
                .user(user)
                .deliveryDate(deliveryDate)
                .deliveryTime(deliveryTime)
                .deliveryAddress(address)
                .totalPrice(sub.getPricePerDelivery())
                .orderNumber("ORD-" + deliveryDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                        + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .status(Order.OrderStatus.PLACED)
                .paymentStatus(Order.PaymentStatus.PENDING)
                .build();

        OrderItem item = OrderItem.builder()
                .order(order)
                .fruitBox(box)
                .quantity(1)
                .unitPrice(sub.getPricePerDelivery())
                .subtotal(sub.getPricePerDelivery())
                .build();

        order.setOrderItems(new HashSet<>(List.of(item)));
        return order;
    }

    private String resolveDeliveryAddress(User user) {
        if (user.getDeliveryAddress() != null && !user.getDeliveryAddress().isBlank()) {
            return user.getDeliveryAddress();
        }
        return DEFAULT_ADDRESS;
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrdersByUserEmail(String email, Pageable pageable) {
        return orderRepository.findByUser_EmailOrderByDeliveryDateDesc(email, pageable)
                .map(this::toOrderResponse);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAllByOrderByDeliveryDateDesc(pageable)
                .map(this::toOrderResponse);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrdersByDeliveryDate(LocalDate date, Pageable pageable) {
        return orderRepository.findByDeliveryDateOrderByCreatedAtDesc(date, pageable)
                .map(this::toOrderResponse);
    }

    private OrderResponse toOrderResponse(Order order) {
        String boxName = null;
        Long subscriptionId = null;
        if (order.getSubscription() != null) {
            subscriptionId = order.getSubscription().getId();
            if (order.getSubscription().getFruitBox() != null) {
                boxName = order.getSubscription().getFruitBox().getName();
            }
        }
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .subscriptionId(subscriptionId)
                .fruitBoxName(boxName)
                .deliveryDate(order.getDeliveryDate())
                .deliveryTime(order.getDeliveryTime())
                .deliveryAddress(order.getDeliveryAddress())
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus().name())
                .paymentStatus(order.getPaymentStatus().name())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
