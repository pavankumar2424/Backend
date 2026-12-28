# Customer Service (independent Spring Boot Maven project)

Source for a customer profile domain, not a certified core banking customer master. Java 21, Spring Boot 4.1.1, MySQL 8, Spring Data JPA, JJWT 0.12.6, Eureka. Run `mvn clean verify` and `mvn spring-boot:run` after setting DB_USER, DB_PASSWORD, JWT_SECRET_BASE64.

## Gateway API routes
POST /api/customers (customer onboarding, JWT subject -> userId)
GET /api/customers/me
PUT /api/customers/me
GET /api/customers/{id} (self or staff)
POST /api/customers/me/addresses
DELETE /api/customers/me/addresses/{id}
POST /api/customers/me/nominees
DELETE /api/customers/me/nominees/{id}
GET /api/customers?page=0&size=20 (staff)
PATCH /api/customers/{id}/status (staff, activation blocked pending trusted KYC integration)

## Data ownership
customer -> addresses, nominees, audit rows are local FKs. userId is an Auth Service reference, not a cross-schema FK. Account numbers, balances, ledger, KYC documents, PAN/Aadhaar evidence, and account-level nominations belong to other bounded contexts. Store sensitive identity evidence in a separate encrypted restricted KYC vault, not in customer profile JSON.

## Important limitations
This code has not been compiled or tested here. JWT signature validation does not check session revocation; integrate central Auth session validation before claiming immediate logout. No trusted KYC approval consumer, fraud screening, consent records, data retention controls, PII encryption or customer deduplication service is implemented. Avoid using it with real banking data.
