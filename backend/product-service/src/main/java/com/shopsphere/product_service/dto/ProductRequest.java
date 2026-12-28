
package com.shopsphere.product_service.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(

    @NotBlank(message = "Product name is required")
    String name,

    String description,

    @NotBlank(message = "SKU is required")
    String sku,

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01",
            message = "Price must be greater than zero")
    BigDecimal price,

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0,
            message = "Stock cannot be negative")
    Integer stockQuantity

) {}
