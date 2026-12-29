package com.shopsphere.product_service.repository;

import com.shopsphere.product_service.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductImageRepository
        extends JpaRepository<ProductImage, Long> {

    List<ProductImage> findByProduct_IdOrderByIdAsc(Long productId);

    Optional<ProductImage> findByIdAndProduct_Id(
            Long imageId, Long productId);

    boolean existsByProduct_IdAndPrimaryImageTrue(Long productId);
}