# Future Improvements

## Account Balance Concurrency Improvement

### Problem

현재 대출 실행/상환/출금 흐름은 계좌 row를 `FOR UPDATE`로 조회한 뒤 애플리케이션 내부에서 `Account.deposit()` 또는 `Account.withdraw()`를 호출한다.

이 방식은 정합성은 안전하지만, 트랜잭션 안에서 다른 도메인 처리까지 함께 수행할 경우 계좌 row lock 보유 시간이 길어질 수 있다. 특히 출금, 상환, 대출 실행처럼 계좌 잔액을 변경하는 API가 많아지면 같은 계좌에 대한 동시 요청에서 병목이 될 수 있다.

### Current Safety

- `AccountRepository.findByIdForUpdate()`로 계좌 row lock을 잡는다.
- JPA entity 상태 변경과 transaction commit으로 잔액을 반영한다.
- 같은 트랜잭션 안에서 실패하면 DB rollback으로 잔액 변경도 함께 취소된다.

### Future Improvement

계좌 잔액 변경을 별도 component로 분리하고, DB 조건부 update를 사용해 lock 보유 시간을 줄인다.

예상 컴포넌트:

```text
AccountBalanceUpdater
```

출금 예시:

```sql
UPDATE accounts
SET balance = balance - :amount
WHERE id = :accountId
  AND account_status = 'ACTIVE'
  AND balance >= :amount;
```

입금 예시:

```sql
UPDATE accounts
SET balance = balance + :amount
WHERE id = :accountId
  AND account_status = 'ACTIVE';
```

처리 기준:

- update row count가 `1`이면 성공
- update row count가 `0`이면 계좌 없음, 비활성 계좌, 잔액 부족 중 하나로 판단해 도메인 예외 처리
- 같은 DB transaction 안에서 처리하고, 실패 시 try-catch 보상 입금이 아니라 transaction rollback에 맡긴다.

### Not Recommended

잔액을 먼저 차감/증가한 뒤 중간 실패 시 catch 블록에서 반대 거래로 보상하는 방식은 피한다.

이유:

- 서버 장애 시 보상 로직이 실행되지 않을 수 있다.
- 보상 입금/출금 자체도 실패할 수 있다.
- 일시적으로 잘못된 잔액이 외부에 노출될 수 있다.
- 금융 거래 이력과 실제 잔액의 정합성이 깨질 수 있다.

### Target Timing

MVP 기능 완성 후 성능/동시성 개선 브랜치에서 처리한다.

우선 적용 후보:

- `AccountWithdrawUseCase`
- `LoanDisbursementUseCase`
- `LoanRepaymentUseCase`
