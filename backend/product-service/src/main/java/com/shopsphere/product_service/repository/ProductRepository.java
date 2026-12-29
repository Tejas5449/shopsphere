
package com.shopsphere.product_service.repository;

import com.shopsphere.product_service.entity.Product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository
                extends JpaRepository<Product, Long>,JpaSpecificationExecutor<Product> {

        Optional<Product> findBySku(String sku);

        boolean existsBySku(String sku);

        boolean existsBySkuAndIdNot(String sku, Long id);

        @Query("""
                        SELECT p
                        FROM Product p
                        JOIN FETCH p.category
                        """)
        List<Product> findAllWithCategory();

        Page<Product> findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(
                        String name,
                        String sku,
                        Pageable pageable);

        Page<Product> findByCategory_Id(
                        Long categoryId,
                        Pageable pageable);

        Page<Product> findByPriceBetween(
                        BigDecimal minPrice,
                        BigDecimal maxPrice,
                        Pageable pageable);

        Page<Product> findByActive(
                        Boolean active,
                        Pageable pageable);
}
