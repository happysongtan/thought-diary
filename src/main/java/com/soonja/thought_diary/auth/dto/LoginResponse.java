package com.soonja.thought_diary.auth.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        String refreshToken,
        long refreshExpiresIn
) {
    public static LoginResponse bearer(String accessToken, long expiresIn, String refreshToken, long refreshExpiresIn) {
        return new LoginResponse(accessToken, "Bearer", expiresIn, refreshToken, refreshExpiresIn);
    }
}
