package uz.educenter.auth.auth.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn
) {
    public static final String BEARER = "Bearer";
}
