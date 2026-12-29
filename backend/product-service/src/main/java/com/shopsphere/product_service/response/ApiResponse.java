package com.shopsphere.product_service.response;

import java.time.LocalDateTime;

public record ApiResponse<T>(
        String status,
        boolean success,
        String message,
        T data,
        LocalDateTime timestamp
) {

    public static <T> ApiResponse<T> success(
            String message, T data) {

        return new ApiResponse<>(
                "SUCCESS",
                true,
                message,
                data,
                LocalDateTime.now()
        );
    }

    public static <T> ApiResponse<T> failure(
            String message, T data) {

        return new ApiResponse<>(
                "FAILED",
                false,
                message,
                data,
                LocalDateTime.now()
        );
    }
}