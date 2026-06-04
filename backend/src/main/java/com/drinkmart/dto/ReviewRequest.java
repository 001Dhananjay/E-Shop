package com.drinkmart.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * DTO for review requests.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ReviewRequest {

    @NotBlank(message = "Username is required")
    @Size(max = 50)
    private String username;

    @NotNull(message = "Rating is required")
    @DecimalMin(value = "0.5", message = "Rating must be at least 0.5")
    @DecimalMax(value = "5.0", message = "Rating cannot exceed 5.0")
    private BigDecimal rating;

    @Size(max = 1000, message = "Comment cannot exceed 1000 characters")
    private String comment;
}
