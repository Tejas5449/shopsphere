package com.shopsphere.product_service.dto;

import java.time.LocalDateTime;

public record ProductImageResponse(
        Long id,
        Long productId,
        String imageUrl,
        String altText,
        Boolean primaryImage,
        LocalDateTime createdAt
) {}