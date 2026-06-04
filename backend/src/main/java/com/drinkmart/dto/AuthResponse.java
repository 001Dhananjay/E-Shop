package com.drinkmart.dto;

import lombok.*;

import java.util.List;

/**
 * DTO for JWT authentication responses.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class AuthResponse {

    private String token;
    private String type = "Bearer";
    private String username;
    private String email;
    private List<String> roles;
}
