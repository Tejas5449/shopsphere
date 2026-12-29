
package com.shopsphere.product_service.exception;

import com.shopsphere.product_service.response.ApiResponse;
import com.shopsphere.product_service.response.ApiResponseBuilder;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private final ApiResponseBuilder responseBuilder;

        public GlobalExceptionHandler(
                        ApiResponseBuilder responseBuilder) {
                this.responseBuilder = responseBuilder;
        }

        // Product not found - 404
        @ExceptionHandler(ProductNotFoundException.class)
        public ResponseEntity<ApiResponse<Void>> handleProductNotFound(
                        ProductNotFoundException ex) {

                return responseBuilder.failure(
                                ex.getMessage(),
                                null,
                                HttpStatus.NOT_FOUND);
        }

        // Duplicate product - 409
        @ExceptionHandler(DuplicateProductException.class)
        public ResponseEntity<ApiResponse<Void>> handleDuplicateProduct(
                        DuplicateProductException ex) {

                return responseBuilder.failure(
                                ex.getMessage(),
                                null,
                                HttpStatus.CONFLICT);
        }

        // Validation errors - 400
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationErrors(
                        MethodArgumentNotValidException ex) {

                Map<String, String> errors = new LinkedHashMap<>();

                ex.getBindingResult()
                                .getFieldErrors()
                                .forEach(error -> errors.putIfAbsent(
                                                error.getField(),
                                                error.getDefaultMessage()));

                return responseBuilder.failure(
                                "Validation failed",
                                errors,
                                HttpStatus.BAD_REQUEST);
        }

        // Invalid arguments - 400
        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(
                        IllegalArgumentException ex) {

                return responseBuilder.failure(
                                ex.getMessage(),
                                null,
                                HttpStatus.BAD_REQUEST);
        }

        // Invalid JSON request - 400
        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ApiResponse<Void>> handleInvalidJson(
                        HttpMessageNotReadableException ex) {

                return responseBuilder.failure(
                                "Invalid request body or JSON format",
                                null,
                                HttpStatus.BAD_REQUEST);
        }

        // Unexpected exceptions - 500
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse<Void>> handleGlobalException(
                        Exception ex) {

                return responseBuilder.failure(
                                "An unexpected error occurred",
                                null,
                                HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @ExceptionHandler(CategoryNotFoundException.class)
        public ResponseEntity<ApiResponse<Void>> handleCategoryNotFound(
                        CategoryNotFoundException ex) {

                return responseBuilder.failure(
                                ex.getMessage(),
                                null,
                                HttpStatus.NOT_FOUND);
        }

        @ExceptionHandler(DuplicateCategoryException.class)
        public ResponseEntity<ApiResponse<Void>> handleDuplicateCategory(
                        DuplicateCategoryException ex) {

                return responseBuilder.failure(
                                ex.getMessage(),
                                null,
                                HttpStatus.CONFLICT);
        }
}
