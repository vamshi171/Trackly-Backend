package com.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private String token;
    private String message;

    // ✅ NEW: Include user details in response
    private Long userId;
    private String username;
    private String email;
    private String role;
    private String name;
}
