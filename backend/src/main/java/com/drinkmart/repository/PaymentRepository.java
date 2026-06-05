package com.drinkmart.repository;

import com.drinkmart.entity.Payment;
import com.drinkmart.entity.PaymentMethod;
import com.drinkmart.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    long countByPaymentStatus(PaymentStatus status);

    // ---- Sum by payment method in date range ----
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.paymentMethod = :method AND p.paymentStatus = 'COMPLETED' " +
           "AND p.paidAt BETWEEN :start AND :end")
    BigDecimal sumByMethodAndDateBetween(@Param("method") PaymentMethod method,
                                         @Param("start") LocalDateTime start,
                                         @Param("end") LocalDateTime end);

    // ---- Total online payments (UPI + CARD + NET_BANKING) ----
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.paymentMethod IN ('UPI', 'CARD', 'NET_BANKING') " +
           "AND p.paymentStatus = 'COMPLETED' " +
           "AND p.paidAt BETWEEN :start AND :end")
    BigDecimal sumOnlinePaymentsBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // ---- Total cash payments ----
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.paymentMethod = 'CASH' AND p.paymentStatus = 'COMPLETED' " +
           "AND p.paidAt BETWEEN :start AND :end")
    BigDecimal sumCashPaymentsBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // ---- Total all completed payments ----
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.paymentStatus = 'COMPLETED' AND p.paidAt BETWEEN :start AND :end")
    BigDecimal sumAllCompletedBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // ---- Payment method distribution for pie chart ----
    @Query("SELECT p.paymentMethod, COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.paymentStatus = 'COMPLETED' AND p.paidAt BETWEEN :start AND :end " +
           "GROUP BY p.paymentMethod")
    List<Object[]> findPaymentMethodDistribution(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // ---- Pending payments count ----
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentStatus = 'PENDING' " +
           "AND p.createdAt BETWEEN :start AND :end")
    long countPendingBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
