package com.drinkmart.dto;

import lombok.*;

/**
 * DTO for category responses.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class CategoryResponse {

    private Long id;
    private String categoryName;
    private String description;
    private int productCount;
}
