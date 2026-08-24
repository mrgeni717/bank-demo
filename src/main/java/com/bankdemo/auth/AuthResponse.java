package com.bankdemo.auth;

public record AuthResponse(
        String token,
        String tokenType,
        Long customerId,
        String email
) {
    public static AuthResponse of(String token, Long customerId, String email) {
        return new AuthResponse(token, "Bearer", customerId, email);
    }
}
