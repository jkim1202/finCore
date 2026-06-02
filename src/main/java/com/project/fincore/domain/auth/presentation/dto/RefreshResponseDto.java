package com.project.fincore.domain.auth.presentation.dto;

public record RefreshResponseDto(
        String accessToken,
        String refreshToken
) {
}
