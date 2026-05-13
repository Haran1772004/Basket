package com.fruitbox.fruit.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardStatsDto {
    private long totalCustomers;
    private long activeSubscriptions;
    private long pendingOrdersToday;
    private long totalRevenue; // Optional: If you want to track payments
}