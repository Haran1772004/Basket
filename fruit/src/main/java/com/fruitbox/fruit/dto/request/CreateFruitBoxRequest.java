package com.fruitbox.fruit.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Request DTO for creating a fruit box
 * Only accessible to ADMIN users
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateFruitBoxRequest {

    @NotBlank(message = "Box name is required")
    @Size(min = 3, max = 255, message = "Box name must be between 3 and 255 characters")
    private String name;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
    private String description;

    @NotBlank(message = "Contents are required")
    @Size(min = 5, max = 500, message = "Contents must be between 5 and 500 characters")
    private String contents;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @DecimalMax(value = "10000.00", message = "Price cannot exceed ₹10000")
    private BigDecimal pricePerUnit;

    @NotNull(message = "Quantity in stock is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantityInStock;
}
