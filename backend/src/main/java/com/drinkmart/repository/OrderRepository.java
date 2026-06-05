package com.drinkmart.repository;

import com.drinkmart.entity.Order;
import com.drinkmart.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findByOrderDateBetween(LocalDateTime start, LocalDateTime end);

    List<Order> findByStatus(OrderStatus status);

    long countByStatus(OrderStatus status);

    List<Order> findByOrderDateBetweenAndStatus(LocalDateTime start, LocalDateTime end, OrderStatus status);

    long countByOrderDateBetweenAndStatus(LocalDateTime start, LocalDateTime end, OrderStatus status);

    long countByOrderDateBetween(LocalDateTime start, LocalDateTime end);

    // ---- Aggregate: total final amount in date range ----
    @Query("SELECT COALESCE(SUM(o.finalAmount), 0) FROM Order o WHERE o.orderDate BETWEEN :start AND :end AND o.status = 'COMPLETED'")
    BigDecimal sumCompletedSalesBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // ---- Daily sales totals for chart ----
    @Query("SELECT CAST(o.orderDate AS date), COALESCE(SUM(o.finalAmount), 0) " +
           "FROM Order o WHERE o.orderDate BETWEEN :start AND :end AND o.status = 'COMPLETED' " +
           "GROUP BY CAST(o.orderDate AS date) ORDER BY CAST(o.orderDate AS date)")
    List<Object[]> findDailySalesTotals(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // ---- Order count by status in date range ----
    @Query("SELECT o.status, COUNT(o) FROM Order o WHERE o.orderDate BETWEEN :start AND :end GROUP BY o.status")
    List<Object[]> countByStatusBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
