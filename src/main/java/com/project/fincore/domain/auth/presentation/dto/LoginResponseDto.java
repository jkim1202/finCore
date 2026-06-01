package com.project.fincore.domain.auth.presentation.dto;

public record LoginResponseDto(
        String accessToken,
        String refreshToken
) {
}
