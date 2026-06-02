package com.project.fincore.domain.loan.overdue.infra.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.project.fincore.domain.loan.overdue.application.usecase.OverdueCheckUseCase;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

@Slf4j
@Component
@RequiredArgsConstructor
public class OverdueCheckScheduler {
    private final static ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Seoul");
    private final OverdueCheckUseCase overdueCheckUseCase;

    @Scheduled(cron = "0 0 1 * * *", zone = "Asia/Seoul")
    public void checkOverdueSchedules() {
        int updatedCount = overdueCheckUseCase.checkOverdue(LocalDate.now(BUSINESS_ZONE));
        log.info("Overdue check completed. updatedCount={}", updatedCount);
    }
}
