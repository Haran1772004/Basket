package com.fruitbox.fruit.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePaymentRequest {

    @NotBlank(message = "Payment status is required")
    @Pattern(regexp = "^(PENDING|PAID|COMPLETED|FAILED|REFUNDED)$", message = "Invalid payment status")
    private String paymentStatus;

    @Pattern(regexp = "^(CASH|CARD|UPI|BANK_TRANSFER|CHEQUE)$", message = "Invalid payment method")
    private String paymentMethod;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal amount;

    private String notes;
}
