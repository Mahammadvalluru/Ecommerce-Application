package com.ecommerce.app.repository;

import com.ecommerce.app.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    Optional<Product> findBySlugAndDeletedFalse(String slug);
    Optional<Product> findByIdAndDeletedFalse(Long id);
    Page<Product> findByDeletedFalseAndActiveTrue(Pageable pageable);
    Page<Product> findByCategoryIdAndDeletedFalseAndActiveTrue(Long categoryId, Pageable pageable);
    Page<Product> findBySellerIdAndDeletedFalse(Long sellerId, Pageable pageable);

    @Query(value = "SELECT * FROM products WHERE is_deleted = false AND is_active = true AND MATCH(name, description) AGAINST(:query IN BOOLEAN MODE)", nativeQuery = true)
    Page<Product> fullTextSearch(String query, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.deleted = false AND p.active = true AND p.stockQuantity <= :threshold")
    List<Product> findLowStockProducts(int threshold);

    @Query("SELECT p FROM Product p WHERE p.deleted = false AND p.active = true ORDER BY p.totalSold DESC")
    List<Product> findTopSelling(Pageable pageable);

    @Modifying
    @Query("UPDATE Product p SET p.stockQuantity = p.stockQuantity - :qty WHERE p.id = :id AND p.stockQuantity >= :qty")
    int decrementStock(Long id, int qty);

    @Modifying
    @Query("UPDATE Product p SET p.stockQuantity = p.stockQuantity + :qty WHERE p.id = :id")
    void incrementStock(Long id, int qty);

    boolean existsBySlug(String slug);
}
