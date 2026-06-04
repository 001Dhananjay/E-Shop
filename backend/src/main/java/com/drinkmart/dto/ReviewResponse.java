package com.drinkmart.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for review responses.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ReviewResponse {

    private Long id;
    private Long productId;
    private String username;
    private BigDecimal rating;
    private String comment;
    private LocalDateTime createdAt;
}
