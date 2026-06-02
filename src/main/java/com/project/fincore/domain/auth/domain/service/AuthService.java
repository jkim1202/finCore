package com.project.fincore.domain.auth.domain.service;

import com.project.fincore.domain.auth.presentation.dto.*;
import lombok.AllArgsConstructor;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import com.project.fincore.global.security.JwtTokenProvider;
import com.project.fincore.domain.user.domain.entity.User;
import com.project.fincore.domain.user.domain.entity.UserRole;
import com.project.fincore.domain.user.domain.entity.UserStatus;
import com.project.fincore.domain.user.domain.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;

@Service
@AllArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    @Transactional
    public RegisterResponseDto register(RegisterRequestDto authRequestDto) {
        // 이메일 중복 확인
        if (userRepository.findByEmail(authRequestDto.email()).isPresent()) {
            throw new BusinessException(ErrorCode.USER_EMAIL_ALREADY_EXISTS);
        }

        HashSet<UserRole> roles = new HashSet<>();
        roles.add(UserRole.CUSTOMER);

        String encodedPassword = passwordEncoder.encode(authRequestDto.password());
        User user = User.builder()
                .email(authRequestDto.email())
                .passwordHash(encodedPassword)
                .name(authRequestDto.name())
                .phone(authRequestDto.phone())
                .birthDate(authRequestDto.birthDate())
                .status(UserStatus.ACTIVE)
                .roles(roles)
                .build();
        userRepository.save(user);

        return new RegisterResponseDto(user.getEmail(), user.getStatus());
    }

    @Transactional
    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequestDto.email(), loginRequestDto.password()));
        }catch (AuthenticationException e) {
            throw new BusinessException(ErrorCode.AUTH_LOGIN_FAILED);
        }
        UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequestDto.email());
        if (!userDetails.isEnabled()) {
            throw new BusinessException(ErrorCode.AUTH_USER_STATUS_NOT_ACTIVE);
        }
        String accessToken = jwtTokenProvider.generateAccessToken(userDetails);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);

        return new LoginResponseDto(accessToken, refreshToken);
    }

    @Transactional
    public RefreshResponseDto refreshToken(RefreshRequestDto refreshRequestDto) {
        String refreshToken = refreshRequestDto.refreshToken();
        String email = jwtTokenProvider.getEmailFromRefreshToken(refreshToken);
        UserDetails userDetails = userDetailsService.loadUserByUsername(email);

        if (!jwtTokenProvider.validateRefreshToken(refreshToken, userDetails)) {
            throw new BusinessException(ErrorCode.AUTH_INVALID_TOKEN);
        }

        String newAccessToken = jwtTokenProvider.generateAccessToken(userDetails);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
        return new RefreshResponseDto(newAccessToken, newRefreshToken);
    }
}
