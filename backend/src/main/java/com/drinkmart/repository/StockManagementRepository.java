package com.drinkmart.repository;

import com.drinkmart.entity.StockManagement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockManagementRepository extends JpaRepository<StockManagement, Long> {

    Optional<StockManagement> findByProductId(Long productId);

    @Query("SELECT sm FROM StockManagement sm WHERE sm.availableStock <= sm.lowStockThreshold")
    List<StockManagement> findLowStockItems();

    @Query("SELECT sm FROM StockManagement sm WHERE sm.availableStock = 0")
    List<StockManagement> findOutOfStockItems();

    @Query("SELECT COUNT(sm) FROM StockManagement sm WHERE sm.availableStock <= sm.lowStockThreshold")
    long countLowStockItems();

    @Query("SELECT COUNT(sm) FROM StockManagement sm WHERE sm.availableStock = 0")
    long countOutOfStockItems();
}
