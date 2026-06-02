package com.project.fincore.domain.loan.execution.presentation.controller;

import com.project.fincore.global.exception.GlobalExceptionHandler;
import com.project.fincore.domain.loan.execution.presentation.dto.LoanDisbursementResponseDto;
import com.project.fincore.domain.loan.execution.application.usecase.LoanDisbursementUseCase;
import com.project.fincore.domain.loan.execution.domain.entity.LoanStatus;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.loan.execution.presentation.controller.LoanController;
import com.project.fincore.domain.user.domain.entity.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class LoanControllerTest {

    private MockMvc mockMvc;

    @Mock
    private LoanDisbursementUseCase loanDisbursementUseCase;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new LoanController(loanDisbursementUseCase))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(authenticationPrincipalResolver())
                .build();
    }

    @DisplayName("대출 실행 요청이 성공하면 실행 결과를 200으로 반환한다")
    @Test
    void disburseReturnsLoanDisbursementResult() throws Exception {
        when(loanDisbursementUseCase.disburse(
                eq(1L),
                nullable(FinCoreUserDetails.class),
                eq("key-1")
        ))
                .thenReturn(new LoanDisbursementResponseDto(
                        100L,
                        1L,
                        new BigDecimal("20000000.00"),
                        "110-000-000001",
                        LoanStatus.ACTIVE,
                        24,
                        LocalDateTime.of(2026, 5, 17, 10, 0),
                        LocalDate.of(2028, 5, 17)
                ));

        mockMvc.perform(post("/api/v1/loan-applications/1/disbursement")
                        .header("Idempotency-Key", "key-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loanId").value(100))
                .andExpect(jsonPath("$.applicationId").value(1))
                .andExpect(jsonPath("$.disbursedAmount").value(20000000))
                .andExpect(jsonPath("$.disbursementAccountNumber").value("110-000-000001"))
                .andExpect(jsonPath("$.loanStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.scheduleCount").value(24));

        verify(loanDisbursementUseCase).disburse(
                eq(1L),
                nullable(FinCoreUserDetails.class),
                eq("key-1")
        );
    }

    private HandlerMethodArgumentResolver authenticationPrincipalResolver() {
        return new HandlerMethodArgumentResolver() {
            @Override
            public boolean supportsParameter(MethodParameter parameter) {
                return parameter.hasParameterAnnotation(AuthenticationPrincipal.class);
            }

            @Override
            public Object resolveArgument(
                    MethodParameter parameter,
                    ModelAndViewContainer mavContainer,
                    NativeWebRequest webRequest,
                    WebDataBinderFactory binderFactory
            ) {
                return new FinCoreUserDetails(
                        99L,
                        "admin@example.com",
                        "encoded-password",
                        UserStatus.ACTIVE,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                );
            }
        };
    }
}
