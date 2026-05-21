package com.fruitbox.fruit.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChartDataPoint {
    private String name;
    private long daily;
    private long weekly;
    private long monthly;
    private long orders;
}
