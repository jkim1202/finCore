package com.project.fincore.domain.loan.repayment.presentation.controller;

import com.project.fincore.global.exception.GlobalExceptionHandler;
import com.project.fincore.domain.loan.execution.domain.entity.LoanStatus;
import com.project.fincore.domain.loan.repayment.presentation.controller.RepaymentController;
import com.project.fincore.domain.loan.repayment.presentation.dto.LoanRepaymentResponseDto;
import com.project.fincore.domain.loan.repayment.presentation.dto.RepaymentScheduleResponseDto;
import com.project.fincore.domain.loan.repayment.domain.entity.RepaymentScheduleStatus;
import com.project.fincore.domain.loan.repayment.application.usecase.LoanRepaymentScheduleQueryUseCase;
import com.project.fincore.domain.loan.repayment.application.usecase.LoanRepaymentUseCase;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.entity.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RepaymentControllerTest {

    private MockMvc mockMvc;

    @Mock
    private LoanRepaymentUseCase loanRepaymentUseCase;

    @Mock
    private LoanRepaymentScheduleQueryUseCase loanRepaymentScheduleQueryUseCase;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new RepaymentController(loanRepaymentUseCase, loanRepaymentScheduleQueryUseCase))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setCustomArgumentResolvers(authenticationPrincipalResolver())
                .build();
    }

    @DisplayName("상환 스케줄 목록 조회가 성공하면 회차별 스케줄을 200으로 반환한다")
    @Test
    void getRepaymentSchedulesReturnsSchedules() throws Exception {
        when(loanRepaymentScheduleQueryUseCase.getRepaymentSchedules(
                eq(1L),
                nullable(FinCoreUserDetails.class)
        ))
                .thenReturn(List.of(
                        new RepaymentScheduleResponseDto(
                                100L,
                                1,
                                java.time.LocalDate.of(2026, 6, 22),
                                new BigDecimal("100000.00"),
                                new BigDecimal("5000.00"),
                                BigDecimal.ZERO,
                                new BigDecimal("105000.00"),
                                BigDecimal.ZERO,
                                new BigDecimal("105000.00"),
                                RepaymentScheduleStatus.PENDING,
                                null
                        ),
                        new RepaymentScheduleResponseDto(
                                101L,
                                2,
                                java.time.LocalDate.of(2026, 7, 22),
                                new BigDecimal("100000.00"),
                                new BigDecimal("4500.00"),
                                BigDecimal.ZERO,
                                new BigDecimal("104500.00"),
                                BigDecimal.ZERO,
                                new BigDecimal("104500.00"),
                                RepaymentScheduleStatus.PENDING,
                                null
                        )
                ));

        mockMvc.perform(get("/api/v1/loans/1/repayment-schedules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].scheduleId").value(100))
                .andExpect(jsonPath("$[0].installmentNo").value(1))
                .andExpect(jsonPath("$[0].dueDate").value("2026-06-22"))
                .andExpect(jsonPath("$[0].principalDue").value(100000))
                .andExpect(jsonPath("$[0].interestDue").value(5000))
                .andExpect(jsonPath("$[0].totalDue").value(105000))
                .andExpect(jsonPath("$[0].remainingAmount").value(105000))
                .andExpect(jsonPath("$[0].status").value("PENDING"))
                .andExpect(jsonPath("$[1].scheduleId").value(101))
                .andExpect(jsonPath("$[1].installmentNo").value(2));

        verify(loanRepaymentScheduleQueryUseCase).getRepaymentSchedules(
                eq(1L),
                nullable(FinCoreUserDetails.class)
        );
    }

    @DisplayName("대출 상환 요청이 성공하면 상환 결과를 200으로 반환한다")
    @Test
    void repayReturnsRepaymentResult() throws Exception {
        when(loanRepaymentUseCase.repay(
                eq(1L),
                nullable(FinCoreUserDetails.class),
                any(),
                eq("key-1")
        ))
                .thenReturn(new LoanRepaymentResponseDto(
                        1L,
                        100L,
                        1000L,
                        new BigDecimal("105000.00"),
                        new BigDecimal("100000.00"),
                        new BigDecimal("5000.00"),
                        BigDecimal.ZERO,
                        new BigDecimal("900000.00"),
                        LoanStatus.ACTIVE,
                        RepaymentScheduleStatus.PAID,
                        LocalDateTime.of(2026, 5, 22, 10, 0)
                ));

        mockMvc.perform(post("/api/v1/loans/1/repayments")
                        .header("Idempotency-Key", "key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountId": 10,
                                  "scheduleId": 100,
                                  "paymentAmount": 105000
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loanId").value(1))
                .andExpect(jsonPath("$.scheduleId").value(100))
                .andExpect(jsonPath("$.repaymentId").value(1000))
                .andExpect(jsonPath("$.paymentAmount").value(105000))
                .andExpect(jsonPath("$.principalPaid").value(100000))
                .andExpect(jsonPath("$.interestPaid").value(5000))
                .andExpect(jsonPath("$.remainingPrincipal").value(900000))
                .andExpect(jsonPath("$.loanStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.scheduleStatus").value("PAID"));

        verify(loanRepaymentUseCase).repay(
                eq(1L),
                nullable(FinCoreUserDetails.class),
                any(),
                eq("key-1")
        );
    }

    @DisplayName("상환 요청 필수값이 누락되면 400 공통 입력 오류를 반환한다")
    @Test
    void repayRejectsMissingRequiredValue() throws Exception {
        mockMvc.perform(post("/api/v1/loans/1/repayments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountId": 10,
                                  "paymentAmount": 105000
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON_001"));

        verifyNoInteractions(loanRepaymentUseCase);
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
                        1L,
                        "user@example.com",
                        "encoded-password",
                        UserStatus.ACTIVE,
                        List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
                );
            }
        };
    }
}
