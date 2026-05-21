package com.fruitbox.fruit.dto.response;

import com.fruitbox.fruit.entity.Subscription;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO for Subscription - prevents infinite recursion from bidirectional relationships
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private String userName;
    private String customerName;
    private String customerEmail;
    private Long fruitBoxId;
    private String fruitBoxName;
    private String subscriptionType;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal pricePerDelivery;
    private BigDecimal price;
    private String paymentStatus;
    private String status;
    private Boolean autoRenew;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Convert entity to DTO
     */
    public static SubscriptionResponse fromEntity(Subscription subscription) {
        return fromEntity(subscription, "PENDING");
    }

    public static SubscriptionResponse fromEntity(Subscription subscription, String paymentStatus) {
        String first = subscription.getUser().getFirstName() != null ? subscription.getUser().getFirstName() : "";
        String last = subscription.getUser().getLastName() != null ? subscription.getUser().getLastName() : "";
        String fullName = (first + " " + last).trim();
        if (fullName.isEmpty()) {
            fullName = subscription.getUser().getUsername();
        }
        return SubscriptionResponse.builder()
                .id(subscription.getId())
                .userId(subscription.getUser().getId())
                .userName(fullName)
                .customerName(fullName)
                .customerEmail(subscription.getUser().getEmail())
                .fruitBoxId(subscription.getFruitBox().getId())
                .fruitBoxName(subscription.getFruitBox().getName())
                .subscriptionType(subscription.getSubscriptionType().toString())
                .startDate(subscription.getStartDate())
                .endDate(subscription.getEndDate())
                .pricePerDelivery(subscription.getPricePerDelivery())
                .price(subscription.getPricePerDelivery())
                .paymentStatus(paymentStatus)
                .status(subscription.getStatus().toString())
                .autoRenew(subscription.getAutoRenew())
                .createdAt(subscription.getCreatedAt())
                .updatedAt(subscription.getUpdatedAt())
                .build();
    }
}
