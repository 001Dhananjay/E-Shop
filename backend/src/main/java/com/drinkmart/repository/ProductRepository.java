package com.drinkmart.repository;

import com.drinkmart.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // ---- Category filter ----
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    // ---- Search by name or brand (case-insensitive) ----
    @Query("SELECT p FROM Product p WHERE LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Product> searchProducts(@Param("keyword") String keyword, Pageable pageable);

    // ---- Products with active discount ----
    @Query("SELECT p FROM Product p WHERE p.discountPercentage > 0 ORDER BY p.discountPercentage DESC")
    List<Product> findProductsWithDiscount();

    // ---- Low stock products ----
    @Query("SELECT p FROM Product p WHERE p.stock <= :threshold")
    List<Product> findLowStockProducts(@Param("threshold") int threshold);

    // ---- Out of stock ----
    List<Product> findByStock(int stock);

    // ---- Recently updated ----
    List<Product> findTop10ByOrderByUpdatedAtDesc();

    // ---- Count by category ----
    long countByCategoryId(Long categoryId);

    // ---- Find by brand ----
    Page<Product> findByBrandIgnoreCase(String brand, Pageable pageable);

    // ---- Sum stock by category ----
    @Query("SELECT COALESCE(SUM(p.stock), 0) FROM Product p WHERE p.category.id = :categoryId")
    long sumStockByCategoryId(@Param("categoryId") Long categoryId);

    // ---- Top rated ----
    List<Product> findTop10ByOrderByRatingDesc();

    // ---- Filter by category and search ----
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND " +
           "(LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Product> findByCategoryIdAndKeyword(@Param("categoryId") Long categoryId,
                                             @Param("keyword") String keyword,
                                             Pageable pageable);
}
