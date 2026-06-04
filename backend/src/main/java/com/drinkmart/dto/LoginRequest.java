package com.drinkmart.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * DTO for login requests.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class LoginRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;
}
