
package com.shopsphere.product_service.controller;

import com.shopsphere.product_service.dto.CategoryRequest;
import com.shopsphere.product_service.dto.CategoryResponse;
import com.shopsphere.product_service.response.ApiResponse;
import com.shopsphere.product_service.response.ApiResponseBuilder;
import com.shopsphere.product_service.service.CategoryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final ApiResponseBuilder responseBuilder;

    public CategoryController(
            CategoryService categoryService,
            ApiResponseBuilder responseBuilder) {

        this.categoryService = categoryService;
        this.responseBuilder = responseBuilder;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @Valid @RequestBody CategoryRequest request) {

        CategoryResponse category =
                categoryService.createCategory(request);

        return responseBuilder.success(
                "Category created successfully",
                category,
                HttpStatus.CREATED
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {

        List<CategoryResponse> categories =
                categoryService.getAllCategories();

        return responseBuilder.success(
                "Categories fetched successfully",
                categories,
                HttpStatus.OK
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(
            @PathVariable Long id) {

        CategoryResponse category =
                categoryService.getCategoryById(id);

        return responseBuilder.success(
                "Category fetched successfully",
                category,
                HttpStatus.OK
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {

        CategoryResponse category =
                categoryService.updateCategory(id, request);

        return responseBuilder.success(
                "Category updated successfully",
                category,
                HttpStatus.OK
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @PathVariable Long id) {

        categoryService.deleteCategory(id);

        return responseBuilder.success(
                "Category deleted successfully",
                null,
                HttpStatus.OK
        );
    }
}
