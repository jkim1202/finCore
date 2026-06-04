package com.project.fincore.domain.loan.applicationform.application.usecase;

import lombok.AllArgsConstructor;
import com.project.fincore.domain.loan.applicationform.domain.service.LoanApplicationReader;
import com.project.fincore.domain.loan.applicationform.presentation.dto.LoanApplicationSearchResponseDto;
import com.project.fincore.domain.loan.applicationform.domain.entity.LoanApplication;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.service.UserReader;
import com.project.fincore.domain.user.domain.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class LoanApplicationSearchUseCase { // SearchLoanApplicationUseCase
    private final LoanApplicationReader loanApplicationReader;
    private final UserReader userReader;

    @Transactional(readOnly = true)
    // 인식한 문제점 : global/security 의존 중.
    public LoanApplicationSearchResponseDto searchLoanApplication(
            Long applicationId,
            FinCoreUserDetails finCoreUserDetails
    ){
        User user = userReader.getActiveUser(finCoreUserDetails);
        LoanApplication loanApplication = loanApplicationReader.getReadableBy(applicationId, user);
        return LoanApplicationSearchResponseDto.from(loanApplication);
    }
}
