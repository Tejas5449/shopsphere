
package com.shopsphere.product_service.service.impl;

import com.shopsphere.product_service.dto.ProductRequest;
import com.shopsphere.product_service.dto.ProductResponse;
import com.shopsphere.product_service.entity.Category;
import com.shopsphere.product_service.entity.Product;
import com.shopsphere.product_service.exception.DuplicateProductException;
import com.shopsphere.product_service.exception.ProductNotFoundException;
import com.shopsphere.product_service.repository.CategoryRepository;
import com.shopsphere.product_service.repository.ProductRepository;
import com.shopsphere.product_service.service.ProductService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductServiceImpl(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ProductResponse createProduct(ProductRequest request) {

        // 1. Check duplicate SKU
        if (productRepository.existsBySku(request.sku())) {
            throw new DuplicateProductException(
                    "Product already exists with SKU: " + request.sku());
        }

        // 2. Find category
        Category category = categoryRepository.findById(
                request.categoryId()).orElseThrow(
                        () -> new IllegalArgumentException(
                                "Category not found with id: " + request.categoryId()));

        // 3. Create product
        Product product = new Product();

        product.setName(request.name());
        product.setDescription(request.description());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setActive(true);

        // 4. Associate category
        product.setCategory(category);

        // 5. Save product
        Product savedProduct = productRepository.save(product);

        // 6. Convert to response
        return mapToResponse(savedProduct);
    }

    @Transactional(readOnly = true)
    @Override
    public List<ProductResponse> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public ProductResponse getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found with ID: " + id));

        return mapToResponse(product);
    }

    @Transactional
    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with ID: " + id));

        if (productRepository.existsBySkuAndIdNot(request.sku(), id)) {
            throw new DuplicateProductException(
                    "SKU already belongs to another product: " + request.sku());
        }
        Category category = categoryRepository.findById(
                request.categoryId()).orElseThrow(
                        () -> new IllegalArgumentException(
                                "Category not found with id: " + request.categoryId()));

        product.setCategory(category);

        product.setName(request.name());
        product.setDescription(request.description());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());

        Product updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    @Transactional
    @Override
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with ID: " + id));

        productRepository.delete(product);
    }

    private ProductResponse mapToResponse(Product product) {
        Long categoryId = product.getCategory() == null
                ? null
                : product.getCategory().getId();

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getActive(),
                categoryId,
                product.getCreatedAt(),
                product.getUpdatedAt());
    }
    @Transactional(readOnly = true)
    @Override
    public Page<ProductResponse> getProducts(Pageable pageable) {

        return productRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

}
