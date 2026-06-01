package com.project.fincore.domain.loan.overdue.infra.scheduler;

import com.project.fincore.domain.loan.overdue.infra.scheduler.OverdueCheckScheduler;
import com.project.fincore.domain.loan.overdue.application.usecase.OverdueCheckUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OverdueCheckSchedulerTest {

    @DisplayName("스케줄러는 현재 날짜 기준으로 연체 확인 UseCase를 호출한다")
    @Test
    void checkOverdueSchedulesCallsUseCase() {
        OverdueCheckUseCase overdueCheckUseCase = mock(OverdueCheckUseCase.class);
        when(overdueCheckUseCase.checkOverdue(any())).thenReturn(3);
        OverdueCheckScheduler scheduler = new OverdueCheckScheduler(overdueCheckUseCase);

        scheduler.checkOverdueSchedules();

        verify(overdueCheckUseCase).checkOverdue(any());
    }
}
