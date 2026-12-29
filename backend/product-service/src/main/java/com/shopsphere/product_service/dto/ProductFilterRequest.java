package com.shopsphere.product_service.dto;

import java.math.BigDecimal;

public record ProductFilterRequest(

        Long categoryId,

        BigDecimal minPrice,

        BigDecimal maxPrice,

        Boolean active,

        String keyword

) {}