package com.shopsphere.product_service.response;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class ApiResponseBuilder {

    public <T> ResponseEntity<ApiResponse<T>> success(
            String message,
            T data,
            HttpStatus httpStatus) {

        return ResponseEntity
                .status(httpStatus)
                .body(ApiResponse.success(message, data));
    }

    public <T> ResponseEntity<ApiResponse<T>> failure(
            String message,
            T data,
            HttpStatus httpStatus) {

        return ResponseEntity
                .status(httpStatus)
                .body(ApiResponse.failure(message, data));
    }
}