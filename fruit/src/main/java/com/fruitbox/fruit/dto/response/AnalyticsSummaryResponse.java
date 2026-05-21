package com.fruitbox.fruit.dto.response;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsSummaryResponse implements Serializable {

    private static final long serialVersionUID = 1L;
    private long totalCustomers;
    private long activeSubscriptions;
    private long totalFruitBoxes;
    private long pendingPayments;
    private long pendingOrdersToday;
}
