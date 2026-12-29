
package com.shopsphere.product_service.controller;

import com.shopsphere.product_service.dto.ProductFilterRequest;
import com.shopsphere.product_service.dto.ProductImageRequest;
import com.shopsphere.product_service.dto.ProductImageResponse;
import com.shopsphere.product_service.dto.ProductRequest;
import com.shopsphere.product_service.dto.ProductResponse;
import com.shopsphere.product_service.dto.StockUpdateRequest;
import com.shopsphere.product_service.response.ApiResponse;
import com.shopsphere.product_service.response.ApiResponseBuilder;
import com.shopsphere.product_service.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

        private final ProductService productService;
        private final ApiResponseBuilder responseBuilder;

        private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "price", "createdAt");

        public ProductController(
                        ProductService productService,
                        ApiResponseBuilder responseBuilder) {

                this.productService = productService;
                this.responseBuilder = responseBuilder;
        }

        @PostMapping
        public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
                        @Valid @RequestBody ProductRequest request) {

                ProductResponse response = productService.createProduct(request);

                return responseBuilder.success(
                                "Product created successfully",
                                response,
                                HttpStatus.CREATED);
        }

        @GetMapping
        public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts() {

                List<ProductResponse> products = productService.getAllProducts();

                return responseBuilder.success(
                                "Products fetched successfully",
                                products,
                                HttpStatus.OK);
        }

        @GetMapping("/{id}")
        public ResponseEntity<ApiResponse<ProductResponse>> getProductById(
                        @PathVariable Long id) {

                ProductResponse product = productService.getProductById(id);

                return responseBuilder.success(
                                "Product fetched successfully",
                                product,
                                HttpStatus.OK);
        }

        @PutMapping("/{id}")
        public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
                        @PathVariable Long id,
                        @Valid @RequestBody ProductRequest request) {

                ProductResponse product = productService.updateProduct(id, request);

                return responseBuilder.success(
                                "Product updated successfully",
                                product,
                                HttpStatus.OK);
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<ApiResponse<Void>> deleteProduct(
                        @PathVariable Long id) {

                productService.deleteProduct(id);

                return responseBuilder.success(
                                "Product deleted successfully",
                                null,
                                HttpStatus.OK);
        }

        @GetMapping("/page")
        public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProducts(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size,
                        @RequestParam(defaultValue = "id") String sortBy,
                        @RequestParam(defaultValue = "asc") String direction) {

                if (page < 0 || size < 1 || size > 100) {
                        throw new IllegalArgumentException(
                                        "Page must be non-negative and size must be between 1 and 100");
                }

                if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
                        throw new IllegalArgumentException(
                                        "Invalid sort field: " + sortBy);
                }

                if (!direction.equalsIgnoreCase("asc")
                                && !direction.equalsIgnoreCase("desc")) {
                        throw new IllegalArgumentException(
                                        "Direction must be either asc or desc");
                }

                Sort sort = direction.equalsIgnoreCase("desc")
                                ? Sort.by(sortBy).descending()
                                : Sort.by(sortBy).ascending();

                Pageable pageable = PageRequest.of(page, size, sort);

                Page<ProductResponse> products = productService.getProducts(pageable);

                return responseBuilder.success(
                                "Products fetched successfully",
                                products,
                                HttpStatus.OK);
        }

        @GetMapping("/search")
        public ResponseEntity<ApiResponse<Page<ProductResponse>>> searchProducts(

                        @RequestParam String keyword,

                        @RequestParam(defaultValue = "0") int page,

                        @RequestParam(defaultValue = "10") int size) {

                if (keyword.isBlank()) {
                        throw new IllegalArgumentException(
                                        "Search keyword cannot be empty");
                }

                if (page < 0 || size < 1 || size > 100) {
                        throw new IllegalArgumentException(
                                        "Invalid pagination parameters");
                }

                Pageable pageable = PageRequest.of(page, size);

                Page<ProductResponse> products = productService.searchProducts(keyword, pageable);

                return responseBuilder.success(
                                "Product search completed successfully",
                                products,
                                HttpStatus.OK);
        }

        @GetMapping("/filter")
        public ResponseEntity<ApiResponse<Page<ProductResponse>>> filterProducts(

                        @RequestParam(required = false) Long categoryId,

                        @RequestParam(required = false) BigDecimal minPrice,

                        @RequestParam(required = false) BigDecimal maxPrice,

                        @RequestParam(required = false) Boolean active,

                        @RequestParam(required = false) String keyword,

                        @RequestParam(defaultValue = "0") int page,

                        @RequestParam(defaultValue = "10") int size,

                        @RequestParam(defaultValue = "id") String sortBy,

                        @RequestParam(defaultValue = "asc") String direction) {

                if (page < 0 || size < 1 || size > 100) {
                        throw new IllegalArgumentException(
                                        "Invalid pagination parameters");
                }

                if (minPrice != null && minPrice.signum() < 0) {
                        throw new IllegalArgumentException(
                                        "Minimum price cannot be negative");
                }

                if (maxPrice != null && maxPrice.signum() < 0) {
                        throw new IllegalArgumentException(
                                        "Maximum price cannot be negative");
                }

                if (minPrice != null && maxPrice != null
                                && minPrice.compareTo(maxPrice) > 0) {
                        throw new IllegalArgumentException(
                                        "Minimum price cannot exceed maximum price");
                }

                if (categoryId != null && categoryId <= 0) {
                        throw new IllegalArgumentException(
                                        "Category ID must be positive");
                }

                if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
                        throw new IllegalArgumentException(
                                        "Invalid sort field: " + sortBy);
                }

                if (!direction.equalsIgnoreCase("asc")
                                && !direction.equalsIgnoreCase("desc")) {
                        throw new IllegalArgumentException(
                                        "Direction must be asc or desc");
                }

                Sort sort = direction.equalsIgnoreCase("desc")
                                ? Sort.by(sortBy).descending()
                                : Sort.by(sortBy).ascending();

                Pageable pageable = PageRequest.of(page, size, sort);

                ProductFilterRequest filter = new ProductFilterRequest(
                                categoryId,
                                minPrice,
                                maxPrice,
                                active,
                                keyword);

                Page<ProductResponse> products = productService.filterProducts(filter, pageable);

                return responseBuilder.success(
                                "Products filtered successfully",
                                products,
                                HttpStatus.OK);
        }

        @PatchMapping("/{id}/stock/increase")
        public ResponseEntity<ApiResponse<ProductResponse>> increaseStock(
                        @PathVariable Long id,
                        @Valid @RequestBody StockUpdateRequest request) {

                ProductResponse response = productService.increaseStock(
                                id, request.quantity());

                return responseBuilder.success(
                                "Product stock increased successfully",
                                response,
                                HttpStatus.OK);
        }

        @PatchMapping("/{id}/stock/decrease")
        public ResponseEntity<ApiResponse<ProductResponse>> decreaseStock(
                        @PathVariable Long id,
                        @Valid @RequestBody StockUpdateRequest request) {

                ProductResponse response = productService.decreaseStock(
                                id, request.quantity());

                return responseBuilder.success(
                                "Product stock decreased successfully",
                                response,
                                HttpStatus.OK);
        }

        @GetMapping("/{id}/stock")
        public ResponseEntity<ApiResponse<Integer>> getStock(
                        @PathVariable Long id) {

                Integer stock = productService.getStock(id);

                return responseBuilder.success(
                                "Product stock fetched successfully",
                                stock,
                                HttpStatus.OK);
        }

        @PatchMapping("/{id}/activate")
        public ResponseEntity<ApiResponse<ProductResponse>> activateProduct(
                        @PathVariable Long id) {

                ProductResponse response = productService.activateProduct(id);

                return responseBuilder.success(
                                "Product activated successfully",
                                response,
                                HttpStatus.OK);
        }

        @PatchMapping("/{id}/deactivate")
        public ResponseEntity<ApiResponse<ProductResponse>> deactivateProduct(
                        @PathVariable Long id) {

                ProductResponse response = productService.deactivateProduct(id);

                return responseBuilder.success(
                                "Product deactivated successfully",
                                response,
                                HttpStatus.OK);
        }

        @DeleteMapping("/{id}/soft-delete")
        public ResponseEntity<ApiResponse<Void>> softDeleteProduct(
                        @PathVariable Long id) {

                productService.softDeleteProduct(id);

                return responseBuilder.success(
                                "Product deleted successfully",
                                null,
                                HttpStatus.OK);
        }

        @PostMapping("/{id}/images")
        public ResponseEntity<ApiResponse<ProductImageResponse>> addProductImage(
                        @PathVariable Long id,
                        @Valid @RequestBody ProductImageRequest request) {

                ProductImageResponse response = productService.addProductImage(id, request);

                return responseBuilder.success(
                                "Product image added successfully",
                                response,
                                HttpStatus.CREATED);
        }

        @GetMapping("/{id}/images")
        public ResponseEntity<ApiResponse<List<ProductImageResponse>>> getProductImages(
                        @PathVariable Long id) {

                List<ProductImageResponse> response = productService.getProductImages(id);

                return responseBuilder.success(
                                "Product images fetched successfully",
                                response,
                                HttpStatus.OK);
        }

        @PatchMapping("/{id}/images/{imageId}/primary")
        public ResponseEntity<ApiResponse<ProductImageResponse>> setPrimaryImage(
                        @PathVariable Long id,
                        @PathVariable Long imageId) {

                ProductImageResponse response = productService.setPrimaryImage(id, imageId);

                return responseBuilder.success(
                                "Primary product image updated successfully",
                                response,
                                HttpStatus.OK);
        }

        @DeleteMapping("/{id}/images/{imageId}")
        public ResponseEntity<ApiResponse<Void>> deleteProductImage(
                        @PathVariable Long id,
                        @PathVariable Long imageId) {

                productService.deleteProductImage(id, imageId);

                return responseBuilder.success(
                                "Product image deleted successfully",
                                null,
                                HttpStatus.OK);
        }

}
