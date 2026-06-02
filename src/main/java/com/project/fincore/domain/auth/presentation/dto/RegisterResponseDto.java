package com.project.fincore.domain.auth.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import com.project.fincore.domain.user.domain.entity.UserStatus;

public record RegisterResponseDto(
        @Email @NotBlank String email,
        UserStatus userStatus
) {
}
