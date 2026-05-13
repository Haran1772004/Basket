package com.fruitbox.fruit.service;

import com.fruitbox.fruit.entity.FruitBox;
import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.entity.User;
import com.fruitbox.fruit.exception.ResourceNotFoundException;
import com.fruitbox.fruit.repository.FruitBoxRepository;
import com.fruitbox.fruit.repository.SubscriptionRepository;
import com.fruitbox.fruit.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class SubscriptionService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FruitBoxRepository fruitBoxRepository;

    @Transactional
    public Subscription createSubscription(String email, Long boxId, String typeString) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        FruitBox box = fruitBoxRepository.findById(boxId)
                .orElseThrow(() -> new ResourceNotFoundException("Fruit box not found"));

        // FIX: Use getIsActive()
        if (box.getIsActive() != null && !box.getIsActive()) {
            throw new IllegalArgumentException("Cannot subscribe to an inactive fruit box!");
        }

        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setFruitBox(box);
        subscription.setPricePerDelivery(box.getPricePerUnit()); // Map price from box to subscription
        
        Subscription.SubscriptionType type = Subscription.SubscriptionType.valueOf(typeString.toUpperCase());
        // FIX: Use setSubscriptionType()
        subscription.setSubscriptionType(type);
        
        subscription.setStatus(Subscription.SubscriptionStatus.ACTIVE);
        
        LocalDate today = LocalDate.now();
        subscription.setStartDate(today);

        switch (type) {
            case DAILY:
                subscription.setEndDate(today.plusDays(1));
                break;
            case WEEKLY:
                subscription.setEndDate(today.plusWeeks(1));
                break;
            case MONTHLY:
                subscription.setEndDate(today.plusMonths(1));
                break;
            default:
                throw new IllegalArgumentException("Invalid subscription type.");
        }

        return subscriptionRepository.save(subscription);
    }

    public List<Subscription> getCustomerSubscriptions(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return subscriptionRepository.findByUserId(user.getId());
    }

    public List<Subscription> getAllSubscriptionsForAdmin() {
        return subscriptionRepository.findAll();
    }

    public Subscription cancelSubscription(Long subscriptionId, String email) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        if (!sub.getUser().getEmail().equals(email)) {
            throw new SecurityException("You do not have permission to cancel this subscription");
        }

        sub.setStatus(Subscription.SubscriptionStatus.CANCELLED);
        return subscriptionRepository.save(sub);
    }
}