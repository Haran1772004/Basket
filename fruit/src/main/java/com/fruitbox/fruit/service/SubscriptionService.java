package com.fruitbox.fruit.service;

import com.fruitbox.fruit.entity.FruitBox;
import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.entity.User;
import com.fruitbox.fruit.exception.BadRequestException;
import com.fruitbox.fruit.exception.ResourceNotFoundException;
import com.fruitbox.fruit.repository.FruitBoxRepository;
import com.fruitbox.fruit.repository.SubscriptionRepository;
import com.fruitbox.fruit.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Service for managing user subscriptions to fruit boxes.
 * 
 * BUSINESS LOGIC:
 * - Users can subscribe to fruit boxes
 * - Subscriptions have 3 types: DAILY, WEEKLY, MONTHLY
 * - Auto-calculated end dates based on subscription type
 * - Only active fruit boxes can be subscribed to
 * - Users can cancel their subscriptions
 */
@Service
@Slf4j
public class SubscriptionService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FruitBoxRepository fruitBoxRepository;

    @Autowired
    private SubscriptionScheduleService subscriptionScheduleService;

    /**
     * Create a new subscription for a user.
     * 
     * @param email User email
     * @param boxId Fruit box ID
     * @param typeString Subscription type (DAILY, WEEKLY, MONTHLY)
     * @param startDate Optional custom start date (defaults to tomorrow)
     * @return Created subscription
     * @throws ResourceNotFoundException if user or box not found
     * @throws BadRequestException if box is inactive or invalid subscription type
     */
    @Transactional
    public Subscription createSubscription(String email, Long boxId, String typeString, LocalDate startDate) {
        log.info("Creating subscription for user {} to box {} with type {}", email, boxId, typeString);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        
        FruitBox box = fruitBoxRepository.findById(boxId)
                .orElseThrow(() -> new ResourceNotFoundException("Fruit box not found with ID: " + boxId));

        // Validate that box is active
        if (box.getIsActive() == null || !box.getIsActive()) {
            throw new BadRequestException("Cannot subscribe to an inactive fruit box");
        }

        // Parse and validate subscription type
        Subscription.SubscriptionType type;
        try {
            type = Subscription.SubscriptionType.valueOf(typeString.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid subscription type. Must be DAILY, WEEKLY, or MONTHLY");
        }

        if (subscriptionRepository.existsByUserIdAndFruitBoxIdAndStatus(
                user.getId(), boxId, Subscription.SubscriptionStatus.ACTIVE)) {
            throw new BadRequestException("You already have an active subscription for this fruit box");
        }

        LocalDate effectiveStartDate = startDate != null ? startDate : LocalDate.now().plusDays(1);
        if (effectiveStartDate.isBefore(LocalDate.now())) {
            throw new BadRequestException("Subscription start date cannot be in the past");
        }

        // Calculate end date based on subscription type
        LocalDate endDate = calculateEndDate(effectiveStartDate, type);

        // Create subscription
        Subscription subscription = Subscription.builder()
                .user(user)
                .fruitBox(box)
                .subscriptionType(type)
                .startDate(effectiveStartDate)
                .endDate(endDate)
                .pricePerDelivery(box.getPricePerUnit())
                .status(Subscription.SubscriptionStatus.ACTIVE)
                .autoRenew(false)
                .build();

        Subscription saved = subscriptionRepository.save(subscription);
        subscriptionScheduleService.createSchedulesForSubscription(saved);
        log.info("Subscription created successfully with ID: {}", saved.getId());

        return saved;
    }

    /**
     * Calculate end date based on subscription type
     */
    private LocalDate calculateEndDate(LocalDate startDate, Subscription.SubscriptionType type) {
        return switch (type) {
            case DAILY -> startDate.plusDays(1);
            case WEEKLY -> startDate.plusWeeks(1);
            case MONTHLY -> startDate.plusMonths(1);
        };
    }

    /**
     * Get customer subscriptions with pagination
     */
    public Page<Subscription> getCustomerSubscriptionsPageable(String email, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        
        log.debug("Fetching subscriptions for user {}", user.getId());
        return subscriptionRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);
    }

    /**
     * Get customer subscriptions (for backward compatibility)
     */
    public java.util.List<Subscription> getCustomerSubscriptions(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return subscriptionRepository.findByUserId(user.getId());
    }

    /**
     * Get all subscriptions with pagination (Admin only)
     */
    public Page<Subscription> getAllSubscriptionsPageable(Pageable pageable) {
        log.debug("Fetching all subscriptions with pagination");
        return subscriptionRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    /**
     * Get all subscriptions (for backward compatibility)
     */
    public java.util.List<Subscription> getAllSubscriptionsForAdmin() {
        return subscriptionRepository.findAll();
    }

    /**
     * Cancel a subscription.
     * 
     * @param subscriptionId Subscription to cancel
     * @param email User email (for authorization)
     * @return Cancelled subscription
     * @throws ResourceNotFoundException if subscription not found
     * @throws AccessDeniedException if user doesn't own the subscription
     */
    @Transactional
    public Subscription cancelSubscription(Long subscriptionId, String email) {
        log.info("Attempting to cancel subscription {} for user {}", subscriptionId, email);
        
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with ID: " + subscriptionId));

        // Verify authorization: user can only cancel their own subscriptions
        if (!subscription.getUser().getEmail().equals(email)) {
            throw new AccessDeniedException("You do not have permission to cancel this subscription");
        }

        // Verify subscription is not already cancelled
        if (subscription.getStatus() == Subscription.SubscriptionStatus.CANCELLED) {
            throw new BadRequestException("Subscription is already cancelled");
        }

        subscription.setStatus(Subscription.SubscriptionStatus.CANCELLED);
        Subscription cancelled = subscriptionRepository.save(subscription);
        
        log.info("Subscription {} cancelled successfully", subscriptionId);
        return cancelled;
    }
}