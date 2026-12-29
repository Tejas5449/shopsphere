
package com.shopsphere.product_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
    Long id,
    String name,
    String description,
    String sku,
    BigDecimal price,
    Integer stockQuantity,
    Boolean active,
    Long categoryId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
