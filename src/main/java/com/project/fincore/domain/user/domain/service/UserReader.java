package com.project.fincore.domain.user.domain.service;

import lombok.RequiredArgsConstructor;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.global.security.FinCoreUserDetails;
import com.project.fincore.domain.user.domain.entity.User;
import com.project.fincore.domain.user.domain.entity.UserRole;
import com.project.fincore.domain.user.domain.entity.UserStatus;
import com.project.fincore.domain.user.domain.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserReader {

    private final UserRepository userRepository;

    public User getActiveUser(FinCoreUserDetails userDetails) {
        User user = getById(userDetails.getId());
        validateActive(user);
        return user;
    }

    public User getActiveAdmin(FinCoreUserDetails userDetails) {
        User user = getActiveUser(userDetails);

        if (!user.getRoles().contains(UserRole.ADMIN)) {
            throw new BusinessException(ErrorCode.AUTH_ACCESS_DENIED);
        }

        return user;
    }

    private User getById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private void validateActive(User user) {
        if (UserStatus.INACTIVE.equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.AUTH_USER_STATUS_NOT_ACTIVE);
        }
    }
}
