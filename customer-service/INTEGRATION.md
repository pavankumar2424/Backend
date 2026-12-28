# Customer Service: OpenFeign, LoadBalancer and Resilience4j

## What changed
- `@EnableFeignClients` on CustomerApplication.
- `client/KycClient.java` and `client/AccountClient.java` call Eureka service names (`kyc-service`, `account-service`), not fixed URLs.
- `KycFallbackFactory` and `AccountFallbackFactory` provide safe typed fallbacks, logging only the exception class (no PII or tokens).
- `CustomerOverviewService` composes local Customer profile with remote KYC status and Account summary.
- `GET /api/customers/me/overview` accepts the user's bearer token and relays it explicitly on synchronous Feign calls.
- `application.properties` enables Spring Cloud OpenFeign CircuitBreaker and configures timeouts and Resilience4j defaults.

## Required downstream contracts (NOT implemented in the existing KYC/Account services)
KYC Service must expose: `GET /api/kyc/internal/customers/{customerId}/status` returning JSON `{"customerId":1,"status":"APPROVED","available":true,"reason":null}`.
Account Service must expose: `GET /api/accounts/internal/customers/{customerId}/summary` returning JSON `{"customerId":1,"accountCount":2,"available":true,"reason":null}`.
These internal endpoints MUST authenticate and authorize the caller. A user bearer token must only access their own customer ID, and an internal service identity should be used for privileged operations. Do not blindly trust the path ID. These are proposed contracts, not working endpoints in the previously supplied projects.

## Failure behavior
If the KYC or Account Service is unavailable, times out, or the circuit is open, the respective fallback returns `available=false`. The overview's `complete` flag becomes false. **Never interpret `UNKNOWN` KYC or `accountCount=0` as verified business facts.** In particular, never authorize account opening or transfers based on fallback data.

## Local tests
Run Eureka, KYC and Account service with the required contracts. Start Customer Service, then use `GET http://localhost:8080/api/customers/me/overview` with a valid bearer token. Stop KYC and repeat; expect `kyc.available=false`. Restart and verify recovery after the open-state wait. Test 401/403 separately: a fallback must not turn unauthorized access into a successful eligibility decision.

## Verification
Source generated and POM XML parsed. Maven compilation and running integration tests were not possible in the current environment. Review Spring Cloud 2025.1.x/OpenFeign behavior against your exact deployed versions before release.
