package com.drinkmart.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * StockManagement entity — tracks available stock and low-stock thresholds
 * for each product, enabling admin alerts.
 */
@Entity
@Table(name = "stock_management")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class StockManagement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @Column(name = "available_stock", nullable = false)
    @Builder.Default
    private Integer availableStock = 0;

    @Column(name = "low_stock_threshold", nullable = false)
    @Builder.Default
    private Integer lowStockThreshold = 10;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Returns true when available stock is at or below the threshold. */
    public boolean isLowStock() {
        return availableStock <= lowStockThreshold;
    }
}
