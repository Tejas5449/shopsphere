
package com.shopsphere.product_service.service;

import com.shopsphere.product_service.dto.ProductFilterRequest;
import com.shopsphere.product_service.dto.ProductImageRequest;
import com.shopsphere.product_service.dto.ProductImageResponse;
import com.shopsphere.product_service.dto.ProductRequest;
import com.shopsphere.product_service.dto.ProductResponse;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    List<ProductResponse> getAllProducts();

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);

    Page<ProductResponse> getProducts(Pageable pageable);

    Page<ProductResponse> searchProducts(
            String keyword,
            Pageable pageable);

    Page<ProductResponse> filterProducts(
            ProductFilterRequest filter,
            Pageable pageable);

    ProductResponse increaseStock(Long productId, Integer quantity);

    ProductResponse decreaseStock(Long productId, Integer quantity);

    Integer getStock(Long productId);

    ProductResponse activateProduct(Long productId);

    ProductResponse deactivateProduct(Long productId);

    void softDeleteProduct(Long productId);

    ProductImageResponse addProductImage(
            Long productId, ProductImageRequest request);

    List<ProductImageResponse> getProductImages(Long productId);

    ProductImageResponse setPrimaryImage(Long productId, Long imageId);

    void deleteProductImage(Long productId, Long imageId);

}
