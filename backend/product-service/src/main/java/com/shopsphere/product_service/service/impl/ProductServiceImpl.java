
package com.shopsphere.product_service.service.impl;

import com.shopsphere.product_service.dto.ProductRequest;
import com.shopsphere.product_service.dto.ProductResponse;
import com.shopsphere.product_service.entity.Category;
import com.shopsphere.product_service.entity.Product;
import com.shopsphere.product_service.entity.ProductImage;
import com.shopsphere.product_service.exception.DuplicateProductException;
import com.shopsphere.product_service.exception.ProductNotFoundException;
import com.shopsphere.product_service.repository.CategoryRepository;
import com.shopsphere.product_service.repository.ProductImageRepository;
import com.shopsphere.product_service.repository.ProductRepository;
import com.shopsphere.product_service.service.ProductService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopsphere.product_service.dto.ProductFilterRequest;
import com.shopsphere.product_service.dto.ProductImageRequest;
import com.shopsphere.product_service.dto.ProductImageResponse;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

        private final ProductRepository productRepository;
        private final CategoryRepository categoryRepository;
        private final ProductImageRepository productImageRepository;

        public ProductServiceImpl(
                        ProductRepository productRepository,
                        CategoryRepository categoryRepository,
                        ProductImageRepository productImageRepository) {

                this.productRepository = productRepository;
                this.categoryRepository = categoryRepository;
                this.productImageRepository = productImageRepository;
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

        @Transactional(readOnly = true)
        @Override
        public Page<ProductResponse> searchProducts(
                        String keyword,
                        Pageable pageable) {

                return productRepository
                                .findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(
                                                keyword,
                                                keyword,
                                                pageable)
                                .map(this::mapToResponse);
        }

        @Transactional(readOnly = true)
        @Override
        public Page<ProductResponse> filterProducts(
                        ProductFilterRequest filter,
                        Pageable pageable) {

                Specification<Product> specification = Specification.unrestricted();

                if (filter.categoryId() != null) {
                        specification = specification.and(
                                        (root, query, cb) -> cb.equal(
                                                        root.get("category").get("id"),
                                                        filter.categoryId()));
                }

                if (filter.minPrice() != null) {
                        specification = specification.and(
                                        (root, query, cb) -> cb.greaterThanOrEqualTo(
                                                        root.get("price"),
                                                        filter.minPrice()));
                }

                if (filter.maxPrice() != null) {
                        specification = specification.and(
                                        (root, query, cb) -> cb.lessThanOrEqualTo(
                                                        root.get("price"),
                                                        filter.maxPrice()));
                }

                if (filter.active() != null) {
                        specification = specification.and(
                                        (root, query, cb) -> cb.equal(
                                                        root.get("active"),
                                                        filter.active()));
                }

                if (filter.keyword() != null
                                && !filter.keyword().isBlank()) {

                        specification = specification.and(
                                        (root, query, cb) -> {
                                                String keyword = "%" + filter.keyword().trim().toLowerCase() + "%";

                                                return cb.or(
                                                                cb.like(
                                                                                cb.lower(root.get("name")),
                                                                                keyword),
                                                                cb.like(
                                                                                cb.lower(root.get("sku")),
                                                                                keyword));
                                        });
                }

                return productRepository.findAll(specification, pageable)
                                .map(this::mapToResponse);
        }

        @Override
        @Transactional
        public ProductResponse increaseStock(Long productId, Integer quantity) {

                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ProductNotFoundException(
                                                "Product not found with id: " + productId));

                product.setStockQuantity(
                                Math.addExact(product.getStockQuantity(), quantity));

                return mapToResponse(product);
        }

        @Override
        @Transactional
        public ProductResponse decreaseStock(Long productId, Integer quantity) {

                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ProductNotFoundException(
                                                "Product not found with id: " + productId));

                if (product.getStockQuantity() < quantity) {
                        throw new IllegalArgumentException(
                                        "Insufficient stock. Available quantity: "
                                                        + product.getStockQuantity());
                }

                product.setStockQuantity(
                                product.getStockQuantity() - quantity);

                return mapToResponse(product);
        }

        @Override
        @Transactional(readOnly = true)
        public Integer getStock(Long productId) {

                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ProductNotFoundException(
                                                "Product not found with id: " + productId));

                return product.getStockQuantity();
        }

        @Override
        @Transactional
        public ProductResponse activateProduct(Long productId) {

                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ProductNotFoundException(
                                                "Product not found with id: " + productId));

                product.setActive(true);

                return mapToResponse(product);
        }

        @Override
        @Transactional
        public ProductResponse deactivateProduct(Long productId) {

                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ProductNotFoundException(
                                                "Product not found with id: " + productId));

                product.setActive(false);

                return mapToResponse(product);
        }

        @Override
        @Transactional
        public void softDeleteProduct(Long productId) {

                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ProductNotFoundException(
                                                "Product not found with id: " + productId));

                product.setActive(false);
        }

        @Override
        @Transactional
        public ProductImageResponse addProductImage(
                        Long productId, ProductImageRequest request) {

                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ProductNotFoundException(
                                                "Product not found with id: " + productId));

                ProductImage image = new ProductImage();
                image.setProduct(product);
                image.setImageUrl(request.imageUrl());
                image.setAltText(request.altText());

                boolean makePrimary = Boolean.TRUE.equals(request.primaryImage());

                if (makePrimary) {
                        productImageRepository.findByProduct_IdOrderByIdAsc(productId)
                                        .forEach(existing -> existing.setPrimaryImage(false));
                } else if (!productImageRepository
                                .existsByProduct_IdAndPrimaryImageTrue(productId)) {
                        makePrimary = true;
                }

                image.setPrimaryImage(makePrimary);

                return mapToImageResponse(productImageRepository.save(image));
        }

        @Override
        @Transactional(readOnly = true)
        public List<ProductImageResponse> getProductImages(Long productId) {

                if (!productRepository.existsById(productId)) {
                        throw new ProductNotFoundException(
                                        "Product not found with id: " + productId);
                }

                return productImageRepository
                                .findByProduct_IdOrderByIdAsc(productId)
                                .stream()
                                .map(this::mapToImageResponse)
                                .toList();
        }

        @Override
        @Transactional
        public ProductImageResponse setPrimaryImage(
                        Long productId, Long imageId) {

                productRepository.findById(productId)
                                .orElseThrow(() -> new ProductNotFoundException(
                                                "Product not found with id: " + productId));

                ProductImage selectedImage = productImageRepository
                                .findByIdAndProduct_Id(imageId, productId)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Image not found for this product"));

                productImageRepository.findByProduct_IdOrderByIdAsc(productId)
                                .forEach(image -> image.setPrimaryImage(false));

                selectedImage.setPrimaryImage(true);

                return mapToImageResponse(selectedImage);
        }

        @Override
        @Transactional
        public void deleteProductImage(Long productId, Long imageId) {

                ProductImage image = productImageRepository
                                .findByIdAndProduct_Id(imageId, productId)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Image not found for this product"));

                boolean wasPrimary = Boolean.TRUE.equals(image.getPrimaryImage());

                productImageRepository.delete(image);

                if (wasPrimary) {
                        productImageRepository.findByProduct_IdOrderByIdAsc(productId)
                                        .stream()
                                        .findFirst()
                                        .ifPresent(nextImage -> nextImage.setPrimaryImage(true));
                }
        }

        private ProductImageResponse mapToImageResponse(ProductImage image) {

                return new ProductImageResponse(
                                image.getId(),
                                image.getProduct().getId(),
                                image.getImageUrl(),
                                image.getAltText(),
                                image.getPrimaryImage(),
                                image.getCreatedAt());
        }

}
