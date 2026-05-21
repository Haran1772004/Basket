package com.fruitbox.fruit.dto.response;

import com.fruitbox.fruit.entity.Order;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse implements Serializable {

    private static final long serialVersionUID = 1L;
    private Long id;
    private String orderNumber;
    private Long subscriptionId;
    private String fruitBoxName;
    private LocalDate deliveryDate;
    private String deliveryTime;
    private String deliveryAddress;
    private BigDecimal totalPrice;
    private String status;
    private String paymentStatus;
    private LocalDateTime createdAt;

    public static OrderResponse fromEntity(Order order) {
        String boxName = order.getSubscription() != null && order.getSubscription().getFruitBox() != null
                ? order.getSubscription().getFruitBox().getName()
                : null;
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .subscriptionId(order.getSubscription() != null ? order.getSubscription().getId() : null)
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
