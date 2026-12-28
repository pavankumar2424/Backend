# Account service: runnable training implementation

Independent Maven project. Java 17, Spring Boot 3.3.5, Spring Cloud 2023.0.3, MySQL 8, Eureka, OpenFeign, Resilience4j and JJWT 0.12.6. The older banking scaffold used Java 21 / Spring Boot 4; this version deliberately targets Java 17 for broader local compatibility. Do not mix dependencies without checking the compatibility matrix.

## Minimal data model
- `bank_accounts`: id, customer_id (external reference), account_number (unique), type (SAVINGS/CURRENT), status (ACTIVE/FROZEN/CLOSED), currency, branch_code, opened_at, version.
- `account_status_history`: id, account_id (local FK), previous_status, new_status, changed_at, changed_by_user_id, reason.
- No copied Customer, Address, Nominee or KYC JPA entities. Those are owned by other services.
- No balance column: the transaction ledger must own monetary balances.

## Integration contract you MUST align
`GET /api/customers/me` must return `{ "id": 10, "userId": 7, "status": "ACTIVE" }` for the authenticated caller. Update `CustomerDto` if your revised customer-service uses different names. Never assume `userId == customerId`.

`GET /api/kyc/eligibility/me` must return `{ "customerId": 10, "approved": true }`. This is a **required adapter endpoint** to add in kyc-service; it is NOT confirmed to exist in your original archive. Implement it using the authenticated user-to-customer mapping and latest valid KYC decision. No account will open without it.

The account service forwards the original Bearer token on these two Feign calls. Both downstream services must independently validate JWT and ownership. For a production deployment, replace this with a well-defined internal service authentication mechanism and least-privilege delegated identity.

## API via gateway (http://localhost:8080)
All require `Authorization: Bearer <JWT>` with `role=CUSTOMER`.
- `POST /api/accounts` JSON: `{ "type":"SAVINGS", "branchCode":"BLR001" }` -> 201, masked account DTO.
- `GET /api/accounts?page=0&size=20` -> owner-scoped page (size capped at 100).
- `GET /api/accounts/{id}` -> owner-scoped account.
- `PATCH /api/accounts/{id}/freeze` -> freezes active account and saves status history.
- `GET /api/accounts/{id}/balance` -> 501 until authoritative ledger integration is implemented.

## Run
Set DB_PASSWORD and JWT_SECRET_BASE64 (at least 32 decoded bytes), and optionally DB_HOST, DB_PORT, DB_USER, EUREKA_URL. Start Eureka, MySQL, customer-service and kyc-service first; run `mvn clean test` and `mvn spring-boot:run` from this directory. The gateway must route `/api/accounts/**` to `lb://account-service`.

## Safety and limits
- Customer and KYC circuit-breaker fallbacks return 503, never a fake approved customer or KYC.
- An account is created only after both checks pass; local account and history writes are transactional.
- Account number is a training random identifier with DB uniqueness; collision returns 409. Production requires bank-controlled issuance and retry/idempotency design.
- This does not implement deposit posting, balance reconciliation, interest, overdrafts, account closure settlement, joint accounts, nomination rules, real branch validation, or production-grade account opening approvals.
- No automatic retry for account creation. A production POST should add durable idempotency keys and operational review for uncertain outcomes.
- `ddl-auto=update` is for local development only. Use Flyway migrations and audited changes in production.
- Compilation and integration tests were not run in this environment (Maven unavailable). Validate the exact customer and KYC DTO contracts before running.
