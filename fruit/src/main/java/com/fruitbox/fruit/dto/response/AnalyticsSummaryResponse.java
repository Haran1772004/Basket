package com.fruitbox.fruit.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsSummaryResponse {
    private long totalCustomers;
    private long activeSubscriptions;
    private long totalFruitBoxes;
    private long pendingPayments;
    private long pendingOrdersToday;
}
