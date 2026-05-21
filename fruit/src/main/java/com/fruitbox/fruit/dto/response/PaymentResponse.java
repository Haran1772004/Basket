package com.fruitbox.fruit.dto.response;

import com.fruitbox.fruit.entity.Payment;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse implements Serializable {

    private static final long serialVersionUID = 1L;
    private Long id;
    private Long subscriptionId;
    private Long orderId;
    private BigDecimal amount;
    private String paymentMethod;
    private String paymentStatus;
    private String transactionId;
    private String notes;
    private LocalDateTime collectionDate;
    private LocalDateTime createdAt;

    public static PaymentResponse fromEntity(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .subscriptionId(payment.getSubscription() != null ? payment.getSubscription().getId() : null)
                .orderId(payment.getOrder() != null ? payment.getOrder().getId() : null)
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod().name())
                .paymentStatus(mapStatusForApi(payment.getPaymentStatus()))
                .transactionId(payment.getTransactionId())
                .notes(payment.getNotes())
                .collectionDate(payment.getCollectionDate())
                .createdAt(payment.getCreatedAt())
                .build();
    }

    /** Maps COMPLETED to PAID for frontend compatibility */
    public static String mapStatusForApi(Payment.PaymentStatus status) {
        if (status == Payment.PaymentStatus.COMPLETED) {
            return "PAID";
        }
        return status.name();
    }
}
