package com.fruitbox.fruit.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Request DTO for creating a subscription
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateSubscriptionRequest {

    @NotNull(message = "Fruit box ID is required")
    @Positive(message = "Fruit box ID must be positive")
    private Long fruitBoxId;

    @NotBlank(message = "Subscription type is required")
    @Pattern(regexp = "^(DAILY|WEEKLY|MONTHLY)$", message = "Subscription type must be DAILY, WEEKLY, or MONTHLY")
    private String subscriptionType;

    @FutureOrPresent(message = "Start date cannot be in the past")
    private java.time.LocalDate startDate; // Optional: if not provided, defaults to tomorrow
}
