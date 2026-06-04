package com.project.fincore.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    COMMON_INVALID_INPUT(HttpStatus.BAD_REQUEST, "COMMON_001", "유효하지 않은 입력입니다."),
    COMMON_INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON_002", "서버 오류가 발생했습니다."),
    COMMON_DUPLICATE_REQUEST(HttpStatus.CONFLICT, "COMMON_003", "이미 처리 중이거나 처리된 요청입니다."),

    AUTH_LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "AUTH_001", "로그인 정보가 일치하지 않습니다."),
    AUTH_INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH_002", "유효하지 않은 토큰입니다."),
    AUTH_EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH_003", "만료된 토큰입니다."),
    AUTH_UNSUPPORTED_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH_004", "지원하지 않는 토큰 타입/구조입니다."),
    AUTH_USER_STATUS_NOT_ACTIVE(HttpStatus.FORBIDDEN, "AUTH_005", "비활성화/삭제된 계정입니다."),
    AUTH_ACCESS_DENIED(HttpStatus.FORBIDDEN, "AUTH_006", "접근 권한이 없습니다."),

    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "USER_001", "사용자를 찾을 수 없습니다."),
    USER_EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "USER_002", "이미 사용 중인 이메일입니다."),

    ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "ACCOUNT_001", "해당 계좌를 찾을 수 없습니다."),
    ACCOUNT_NOT_BELONG_TO_USER(HttpStatus.FORBIDDEN, "ACCOUNT_002", "해당 계좌를 조회할 권한이 없습니다."),
    ACCOUNT_STATUS_NOT_ACTIVE(HttpStatus.FORBIDDEN, "ACCOUNT_003", "해당 계좌는 현재 사용할 수 없습니다."),
    ACCOUNT_BALANCE_NOT_ENOUGH(HttpStatus.BAD_REQUEST, "ACCOUNT_004", "계좌 잔액이 부족합니다."),

    LOAN_PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "LOAN_PRODUCT_001", "대출 상품을 찾을 수 없습니다."),
    LOAN_PRODUCT_NOT_ACTIVE(HttpStatus.FORBIDDEN, "LOAN_PRODUCT_002", "해당 상품은 현재 비활성 상태입니다."),
    LOAN_PRODUCT_INVALID_LOAN_AMOUNT(HttpStatus.BAD_REQUEST, "LOAN_PRODUCT_003", "신청 금액이 유효하지 않습니다."),
    LOAN_PRODUCT_INVALID_LOAN_TERM_MONTHS(HttpStatus.BAD_REQUEST, "LOAN_PRODUCT_004", "신청 상환 기간이 유효하지 않습니다."),
    LOAN_PRODUCT_INVALID_INTEREST_RATE(HttpStatus.BAD_REQUEST, "LOAN_PRODUCT_005", "대출 금리가 유호하지 않습니다."),

    LOAN_APPLICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "LOAN_APPLICATION_001", "해당 대출 신청을 찾을 수 없습니다."),
    LOAN_APPLICATION_ACCESS_DENIED(HttpStatus.FORBIDDEN, "LOAN_APPLICATION_002", "해당 대출 신청을 조회할 권한이 없습니다."),
    LOAN_APPLICATION_INVALID_STATUS(HttpStatus.BAD_REQUEST, "LOAN_APPLICATION_003", "대출 신청 상태가 유효하지 않습니다."),
    LOAN_APPLICATION_INVALID_ANNUAL_INCOME(HttpStatus.BAD_REQUEST, "LOAN_APPLICATION_004", "대출 신청의 연소득 입력이 유효하지 않습니다."),

    LOAN_REVIEW_INVALID_APPROVED_AMOUNT(HttpStatus.BAD_REQUEST, "LOAN_REVIEW_001", "심사 승인 금액이 유효하지 않습니다."),
    LOAN_REVIEW_ALREADY_EXISTS(HttpStatus.CONFLICT, "LOAN_REVIEW_002", "이미 심사된 대출 신청입니다."),
    LOAN_REVIEW_NOT_FOUND(HttpStatus.NOT_FOUND, "LOAN_REVIEW_003", "대출 심사 결과를 찾을 수 없습니다."),
    LOAN_REVIEW_NOT_APPROVED(HttpStatus.BAD_REQUEST, "LOAN_REVIEW_004", "승인된 대출 심사 결과가 아닙니다."),

    LOAN_ALREADY_EXISTS(HttpStatus.CONFLICT, "LOAN_001", "이미 실행된 대출 신청입니다."),
    LOAN_INVALID_STATUS(HttpStatus.BAD_REQUEST, "LOAN_002", "대출 상태가 유효하지 않습니다."),
    LOAN_INVALID_DISBURSEMENT_AMOUNT(HttpStatus.BAD_REQUEST, "LOAN_003", "대출 실행 금액이 유효하지 않습니다."),
    LOAN_NOT_FOUND(HttpStatus.NOT_FOUND, "LOAN_004", "대출을 찾을 수 없습니다."),
    LOAN_ACCESS_DENIED(HttpStatus.FORBIDDEN, "LOAN_005", "해당 대출을 처리할 권한이 없습니다."),

    REPAYMENT_SCHEDULE_NOT_FOUND(HttpStatus.NOT_FOUND, "REPAYMENT_001", "상환 스케줄을 찾을 수 없습니다."),
    REPAYMENT_SCHEDULE_INVALID_STATUS(HttpStatus.BAD_REQUEST, "REPAYMENT_002", "상환할 수 없는 스케줄 상태입니다."),
    REPAYMENT_INVALID_AMOUNT(HttpStatus.BAD_REQUEST, "REPAYMENT_003", "상환 금액이 유효하지 않습니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;
}
