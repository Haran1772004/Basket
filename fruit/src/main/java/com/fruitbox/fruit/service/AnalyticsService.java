package com.fruitbox.fruit.service;

import com.fruitbox.fruit.dto.response.AnalyticsSummaryResponse;
import com.fruitbox.fruit.dto.response.ChartDataPoint;
import com.fruitbox.fruit.entity.Order;
import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.entity.User;
import com.fruitbox.fruit.repository.FruitBoxRepository;
import com.fruitbox.fruit.repository.OrderRepository;
import com.fruitbox.fruit.repository.SubscriptionRepository;
import com.fruitbox.fruit.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class AnalyticsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private FruitBoxRepository fruitBoxRepository;

    @Autowired
    private OrderRepository orderRepository;

    public AnalyticsSummaryResponse getSummary() {
        return AnalyticsSummaryResponse.builder()
                .totalCustomers(userRepository.countByRole(User.UserRole.CUSTOMER))
                .activeSubscriptions(subscriptionRepository.countByStatus(Subscription.SubscriptionStatus.ACTIVE))
                .totalFruitBoxes(fruitBoxRepository.count())
                .pendingPayments(orderRepository.countByPaymentStatus(Order.PaymentStatus.PENDING))
                .pendingOrdersToday(orderRepository.countByDeliveryDateAndStatus(
                        LocalDate.now(), Order.OrderStatus.PLACED))
                .build();
    }

    public List<ChartDataPoint> getSubscriptionTypeChart() {
        long daily = subscriptionRepository.countBySubscriptionTypeAndStatus(
                Subscription.SubscriptionType.DAILY, Subscription.SubscriptionStatus.ACTIVE);
        long weekly = subscriptionRepository.countBySubscriptionTypeAndStatus(
                Subscription.SubscriptionType.WEEKLY, Subscription.SubscriptionStatus.ACTIVE);
        long monthly = subscriptionRepository.countBySubscriptionTypeAndStatus(
                Subscription.SubscriptionType.MONTHLY, Subscription.SubscriptionStatus.ACTIVE);

        List<ChartDataPoint> points = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            String label = day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            points.add(ChartDataPoint.builder()
                    .name(label)
                    .daily(daily / 7)
                    .weekly(weekly / 7)
                    .monthly(monthly / 7)
                    .build());
        }
        return points;
    }

    public List<ChartDataPoint> getOrderStatsChart() {
        List<ChartDataPoint> points = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            long count = orderRepository.countByDeliveryDateAndStatus(day, Order.OrderStatus.PLACED)
                    + orderRepository.countByDeliveryDateAndStatus(day, Order.OrderStatus.DELIVERED)
                    + orderRepository.countByDeliveryDateAndStatus(day, Order.OrderStatus.CONFIRMED);
            String label = day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            points.add(ChartDataPoint.builder()
                    .name(label)
                    .orders(count)
                    .build());
        }
        return points;
    }
}
