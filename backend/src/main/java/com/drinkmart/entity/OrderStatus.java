package com.drinkmart.entity;

/**
 * Enum representing the lifecycle status of an order.
 */
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PROCESSING,
    COMPLETED,
    CANCELLED,
    RETURNED
}
