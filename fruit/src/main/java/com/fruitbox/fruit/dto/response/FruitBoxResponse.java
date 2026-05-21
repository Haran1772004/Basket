package com.fruitbox.fruit.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO for Fruit Box
 * Used in API responses for better control over what data is exposed
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FruitBoxResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String description;
    private String contents;
    private BigDecimal pricePerUnit;
    private Integer quantityInStock;
    private Boolean isActive;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FruitBoxResponse fromEntity(com.fruitbox.fruit.entity.FruitBox fruitBox) {
        return FruitBoxResponse.builder()
                .id(fruitBox.getId())
                .name(fruitBox.getName())
                .description(fruitBox.getDescription())
                .contents(fruitBox.getContents())
                .pricePerUnit(fruitBox.getPricePerUnit())
                .quantityInStock(fruitBox.getQuantityInStock())
                .isActive(fruitBox.getIsActive())
                .createdBy(fruitBox.getCreatedBy())
                .createdAt(fruitBox.getCreatedAt())
                .updatedAt(fruitBox.getUpdatedAt())
                .build();
    }
}
