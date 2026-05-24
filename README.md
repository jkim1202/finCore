# finCore

Spring Boot 기반 금융 코어 백엔드 프로젝트다.

## Stack

- Java 17
- Spring Boot
- Spring Data JPA
- Spring Security
- MySQL
- Redis
- Flyway
- Docker Compose
- JUnit 5 / Mockito / Testcontainers
- springdoc-openapi / Swagger UI

## Current Scope

- 사용자 도메인
  - `User`, `UserRole`, `UserStatus`
  - 다중 권한 구조
  - 비밀번호 해시 기반 인증 준비
- 인증 도메인
  - 회원가입
  - 로그인
  - refresh token 기반 토큰 재발급
  - JWT 기반 인증 필터와 Security 설정
- 계좌 도메인
  - 계좌 생성
  - 계좌 상세 조회
  - 입금
  - 출금
  - 계좌 거래내역 목록 조회
  - 거래 단건 조회
  - 계좌번호 sequence 기반 생성
- 공통 처리
  - `BusinessException`
  - `ErrorCode`
  - `GlobalExceptionHandler`
- 대출 도메인
  - 대출 상품 조회
  - 대출 신청
  - 관리자 대출 심사
  - 대출 실행
  - 상환 스케줄 생성
  - 회차별 상환
  - 연체 판정 및 연체 이자 반영
  - 매일 01:00 KST 연체 점검 스케줄러
  - 관리자 수동 연체 점검 API
- Redis 기반 중복 요청 방지
  - 대출 실행
  - 회차별 상환

## Database And Migration

- 기본 DB 드라이버는 MySQL이다.
- Flyway는 `classpath:db/migration` 경로를 사용한다.
- 현재 포함된 마이그레이션:
  - `V1__init_schema.sql`: 사용자, 계좌, 계좌 거래, 대출, 상환 관련 초기 코어 스키마와 기본 대출 상품 seed
  - `V2__create_account_number_sequence_table.sql`: 계좌번호 생성을 위한 sequence 테이블

## API Scope

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/accounts`
- `GET /api/v1/accounts/{accountId}`
- `POST /api/v1/accounts/{accountId}/deposit`
- `POST /api/v1/accounts/{accountId}/withdraw`
- `GET /api/v1/accounts/{accountId}/transactions`
- `GET /api/v1/accounts/transactions/{transactionId}`
- `GET /api/v1/loan-products`
- `POST /api/v1/loan-applications`
- `GET /api/v1/loan-applications/{applicationId}`
- `POST /api/v1/loan-applications/{applicationId}/review`
- `POST /api/v1/loan-applications/{applicationId}/disbursement`
- `GET /api/v1/loans/{loanId}/repayment-schedules`
- `POST /api/v1/loans/{loanId}/repayments`
- `POST /api/v1/internal/loans/overdue-check`

## MVP API Flow

MVP 시연 및 Postman 검증 순서는 [docs/mvp-api-flow.md](docs/mvp-api-flow.md)에 정리한다.
IntelliJ HTTP Client 또는 VS Code REST Client로 직접 실행할 수 있는 요청 파일은 [docs/http/fincore-mvp-flow.http](docs/http/fincore-mvp-flow.http)에 둔다.
Postman 시연용 collection과 environment는 `postman/` 디렉터리에 둔다.

Postman import 대상:

- `postman/fincore-mvp.postman_collection.json`
- `postman/fincore-local.postman_environment.json`

## API Docs

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- OpenAPI YAML: `http://localhost:8080/v3/api-docs.yaml`

Swagger UI에서 인증이 필요한 API를 호출할 때는 우측 상단 `Authorize`에 로그인 응답의 JWT access token을 입력한다.

## Demo Account

- Admin email: `admin@example.com`
- Admin password: `password1234`
- Admin 계정은 Flyway `V3__seed_demo_admin.sql`에서 생성한다.

## Testing

- 인증 controller/service 테스트
- 계좌 controller/service/usecase 테스트
- 사용자 조회 service 테스트
- 대출 신청/심사/실행/usecase 테스트
- 상환/연체 계산 및 스케줄러 테스트
- 테스트 케이스에는 `@DisplayName`으로 시나리오 설명을 기록한다.

## Next

- MVP 통합 테스트 보강
- Postman 컬렉션 정리
- 동시성/중복 요청 테스트 보강
