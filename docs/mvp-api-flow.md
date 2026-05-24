# MVP API Flow

이 문서는 현재 구현된 API 기준의 MVP 시연 순서를 정리한다.
직접 실행 가능한 HTTP 요청 파일은 `docs/http/fincore-mvp-flow.http`에 둔다.

## Preconditions

- MySQL과 Redis가 실행되어 있어야 한다.
- 인증이 필요한 API는 `Authorization: Bearer {accessToken}` 헤더를 사용한다.
- 대출 심사, 대출 실행, 수동 연체 점검은 관리자 권한 사용자를 기준으로 한다.
- 대출 실행과 상환은 `Idempotency-Key` 헤더를 사용해 중복 요청을 방지한다.

```bash
docker compose up -d
./gradlew bootRun
```

## 1. Customer Register

```http
POST /api/v1/auth/register
Content-Type: application/json
```

```json
{
  "email": "customer@example.com",
  "password": "password1234",
  "phone": "010-1111-2222",
  "name": "Customer",
  "birthDate": "1995-01-01"
}
```

## 2. Customer Login

```http
POST /api/v1/auth/login
Content-Type: application/json
```

```json
{
  "email": "customer@example.com",
  "password": "password1234"
}
```

응답의 `accessToken`을 이후 고객 API의 bearer token으로 사용한다.

## 3. Account Create

```http
POST /api/v1/accounts
Authorization: Bearer {customerAccessToken}
```

응답의 `accountId`, `accountNumber`를 이후 입금과 대출 신청에 사용한다.

## 4. Account Deposit

```http
POST /api/v1/accounts/{accountId}/deposit
Authorization: Bearer {customerAccessToken}
Content-Type: application/json
```

```json
{
  "amount": 1000000
}
```

## 5. Loan Product Search

```http
GET /api/v1/loan-products?page=0&size=10
Authorization: Bearer {customerAccessToken}
```

응답의 `loanProductId`를 대출 신청에 사용한다.

## 6. Loan Application Create

```http
POST /api/v1/loan-applications
Authorization: Bearer {customerAccessToken}
Content-Type: application/json
```

```json
{
  "loanProductId": 1,
  "disbursementAccount": "110-000-000001",
  "requestedAmount": 5000000,
  "requestedTermMonths": 12,
  "annualIncome": 50000000,
  "existingDebtAmount": 10000000
}
```

응답의 `applicationId`를 심사와 실행에 사용한다.

## 7. Admin Login

```http
POST /api/v1/auth/login
Content-Type: application/json
```

```json
{
  "email": "admin@example.com",
  "password": "password1234"
}
```

응답의 `accessToken`을 이후 관리자 API의 bearer token으로 사용한다.

## 8. Loan Application Review

```http
POST /api/v1/loan-applications/{applicationId}/review
Authorization: Bearer {adminAccessToken}
```

심사 결과가 `APPROVED`이면 대출 실행으로 진행한다. `REJECTED`이면 이후 실행은 불가능하다.

## 9. Loan Disbursement

```http
POST /api/v1/loan-applications/{applicationId}/disbursement
Authorization: Bearer {adminAccessToken}
Idempotency-Key: disbursement-{applicationId}-001
```

대출 실행은 다음 처리를 하나의 흐름으로 수행한다.

- 승인된 신청 검증
- 대출 생성
- 실행 계좌 입금
- 계좌 거래 이력 저장
- 상환 스케줄 생성

응답의 `loanId`를 상환 스케줄 조회와 상환에 사용한다.

## 10. Repayment Schedule Search

```http
GET /api/v1/loans/{loanId}/repayment-schedules
Authorization: Bearer {customerAccessToken}
```

응답 예시:

```json
[
  {
    "scheduleId": 1,
    "installmentNo": 1,
    "dueDate": "2026-06-22",
    "principalDue": 416666.67,
    "interestDue": 21666.67,
    "lateInterestDue": 0,
    "totalDue": 438333.34,
    "paidTotal": 0,
    "remainingAmount": 438333.34,
    "status": "PENDING",
    "paidAt": null
  }
]
```

응답의 `scheduleId`를 회차 상환 요청에 사용한다.

## 11. Repayment

```http
POST /api/v1/loans/{loanId}/repayments
Authorization: Bearer {customerAccessToken}
Idempotency-Key: repayment-{loanId}-{scheduleId}-001
Content-Type: application/json
```

```json
{
  "accountId": 1,
  "scheduleId": 1,
  "paymentAmount": 430000
}
```

## 12. Manual Overdue Check

```http
POST /api/v1/internal/loans/overdue-check
Authorization: Bearer {adminAccessToken}
```

응답 예시:

```json
{
  "overdueConvertedCount": 3
}
```

수동 연체 점검은 스케줄러와 같은 `OverdueCheckUseCase`를 사용한다.

## 13. Account And Transaction Check

```http
GET /api/v1/accounts/{accountId}
Authorization: Bearer {customerAccessToken}
```

```http
GET /api/v1/accounts/{accountId}/transactions
Authorization: Bearer {customerAccessToken}
```

대출 실행 입금, 상환 출금, 일반 입출금 이력이 계좌 거래내역에 반영되는지 확인한다.

## Current Gap

- 전체 MVP 흐름을 하나로 검증하는 통합 테스트가 아직 부족하다.
- 동일 계좌 출금, 동일 회차 상환, 동일 대출 실행에 대한 동시성 테스트가 추가로 필요하다.
