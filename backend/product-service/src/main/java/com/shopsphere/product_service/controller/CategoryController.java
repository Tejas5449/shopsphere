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

    // Create Category
    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @Valid @RequestBody CategoryRequest request) {

        CategoryResponse response =
                categoryService.createCategory(request);

        return responseBuilder.success("Category created successfully", response,
                HttpStatus.CREATED);
    }

    // Get All Categories
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {

        return responseBuilder.success("Categories retrieved successfully",
                categoryService.getAllCategories(), HttpStatus.OK);
    }

    // Get Category By ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(
            @PathVariable Long id) {

        return responseBuilder.success("Category retrieved successfully",
                categoryService.getCategoryById(id), HttpStatus.OK);
    }

    // Update Category
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {

        return responseBuilder.success("Category updated successfully",
                categoryService.updateCategory(id, request), HttpStatus.OK);
    }

    // Delete Category
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @PathVariable Long id) {

        categoryService.deleteCategory(id);

        return responseBuilder.success("Category deleted successfully", null,
                HttpStatus.OK);
    }
}
