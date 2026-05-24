package org.example.fincore.loan.overdue.controller;

import lombok.RequiredArgsConstructor;
import org.example.fincore.loan.overdue.dto.OverdueCheckResponseDto;
import org.example.fincore.loan.overdue.usecase.OverdueCheckUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/internal/loans")
@RequiredArgsConstructor
public class OverdueCheckController {
    private final OverdueCheckUseCase overdueCheckUseCase;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/overdue-check")
    public ResponseEntity<OverdueCheckResponseDto> checkOverdue() {
        int overdueConvertedCount = overdueCheckUseCase.checkOverdue(LocalDate.now());

        return ResponseEntity.ok(new OverdueCheckResponseDto(overdueConvertedCount));
    }
}
