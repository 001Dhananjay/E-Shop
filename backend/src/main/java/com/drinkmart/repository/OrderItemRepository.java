package com.drinkmart.repository;

import com.drinkmart.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Modifying
    @Query("UPDATE OrderItem oi SET oi.product = null WHERE oi.product.id = :productId")
    void setProductToNull(@Param("productId") Long productId);

    // ---- Item-wise sales: aggregated per product within date range ----
    @Query("SELECT COALESCE(p.id, -1), oi.productName, COALESCE(c.categoryName, 'Deleted Category'), " +
           "SUM(oi.quantity), AVG(oi.unitPrice), SUM(oi.totalPrice), AVG(oi.costPrice), " +
           "SUM(oi.totalPrice) - SUM(oi.costPrice * oi.quantity) " +
           "FROM OrderItem oi LEFT JOIN oi.product p LEFT JOIN p.category c " +
           "WHERE oi.order.orderDate BETWEEN :start AND :end " +
           "AND oi.order.status = 'COMPLETED' " +
           "GROUP BY p.id, oi.productName, c.categoryName " +
           "ORDER BY SUM(oi.quantity) DESC")
    List<Object[]> findItemWiseSales(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // ---- Top selling products by quantity ----
    @Query("SELECT COALESCE(p.id, -1), oi.productName, COALESCE(p.imageUrl, ''), " +
           "SUM(oi.quantity), SUM(oi.totalPrice) " +
           "FROM OrderItem oi LEFT JOIN oi.product p " +
           "WHERE oi.order.orderDate BETWEEN :start AND :end " +
           "AND oi.order.status = 'COMPLETED' " +
           "GROUP BY p.id, oi.productName, p.imageUrl " +
           "ORDER BY SUM(oi.quantity) DESC")
    List<Object[]> findTopSellingProducts(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // ---- Top revenue products ----
    @Query("SELECT COALESCE(p.id, -1), oi.productName, COALESCE(p.imageUrl, ''), " +
           "SUM(oi.quantity), SUM(oi.totalPrice) " +
           "FROM OrderItem oi LEFT JOIN oi.product p " +
           "WHERE oi.order.orderDate BETWEEN :start AND :end " +
           "AND oi.order.status = 'COMPLETED' " +
           "GROUP BY p.id, oi.productName, p.imageUrl " +
           "ORDER BY SUM(oi.totalPrice) DESC")
    List<Object[]> findTopRevenueProducts(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // ---- Category-wise sales ----
    @Query("SELECT COALESCE(c.categoryName, 'Deleted Category'), SUM(oi.quantity), SUM(oi.totalPrice) " +
           "FROM OrderItem oi LEFT JOIN oi.product p LEFT JOIN p.category c " +
           "WHERE oi.order.orderDate BETWEEN :start AND :end " +
           "AND oi.order.status = 'COMPLETED' " +
           "GROUP BY c.categoryName " +
           "ORDER BY SUM(oi.totalPrice) DESC")
    List<Object[]> findCategorySales(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
