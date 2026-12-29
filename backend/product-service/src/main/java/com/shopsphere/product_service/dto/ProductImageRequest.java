package com.shopsphere.product_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductImageRequest(

        @NotBlank(message = "Image URL is required")
        @Size(max = 1000, message = "Image URL cannot exceed 1000 characters")
        String imageUrl,

        @Size(max = 200, message = "Alt text cannot exceed 200 characters")
        String altText,

        Boolean primaryImage

) {}