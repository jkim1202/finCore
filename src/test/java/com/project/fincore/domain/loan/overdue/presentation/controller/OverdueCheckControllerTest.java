package com.project.fincore.domain.loan.overdue.presentation.controller;

import com.project.fincore.global.exception.GlobalExceptionHandler;
import com.project.fincore.domain.loan.overdue.application.usecase.OverdueCheckUseCase;
import com.project.fincore.domain.loan.overdue.presentation.controller.OverdueCheckController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OverdueCheckControllerTest {

    private MockMvc mockMvc;

    @Mock
    private OverdueCheckUseCase overdueCheckUseCase;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new OverdueCheckController(overdueCheckUseCase))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @DisplayName("수동 연체 점검 요청이 성공하면 연체 전환 건수를 200으로 반환한다")
    @Test
    void checkOverdueReturnsConvertedCount() throws Exception {
        when(overdueCheckUseCase.checkOverdue(any(LocalDate.class))).thenReturn(3);

        mockMvc.perform(post("/api/v1/internal/loans/overdue-check"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overdueConvertedCount").value(3));

        verify(overdueCheckUseCase).checkOverdue(any(LocalDate.class));
    }
}
