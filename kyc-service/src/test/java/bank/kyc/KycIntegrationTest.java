package bank.kyc;

import static org.junit.jupiter.api.Assertions.*;

import bank.kyc.dto.KycDtos.ApplicationRequest;
import bank.kyc.dto.KycDtos.Decision;
import bank.kyc.dto.KycDtos.DecisionRequest;
import bank.kyc.service.KycService;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.dao.DataIntegrityViolationException;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:kyctest;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "app.jwt.secret=integration-test-only-jwt-secret-not-for-deployment",
    "app.internal-secret=integration-test-only-internal-secret-not-for-deployment",
    "eureka.client.enabled=false",
    "spring.cloud.discovery.enabled=false"
})
class KycIntegrationTest {
    @Autowired KycService service;
    @LocalServerPort int port;

    @Test
    void submissionDecisionAndEligibilityPersist() {
        String customer = UUID.randomUUID().toString();
        var application = service.create(customer, new ApplicationRequest("ID", "training.txt", true, true));
        assertFalse(service.eligibility(customer).approved());
        service.claim("reviewer", application.applicationId());
        service.decide("reviewer", application.applicationId(), new DecisionRequest(Decision.APPROVED, null));
        assertTrue(service.eligibility(customer).approved());
        assertEquals(1, service.mine(customer).size());
        assertThrows(DataIntegrityViolationException.class,
            () -> service.create(customer, new ApplicationRequest("ID", "another.txt", true, true)));
    }

    @Test
    void unauthenticatedRequestsCannotAccessCustomerOrInternalEndpoints() throws Exception {
        var client = HttpClient.newHttpClient();
        for (String path : new String[]{"/api/kyc/applications/me", "/internal/kyc/customers/customer/eligibility"}) {
            var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build();
            assertEquals(401, client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode());
        }
    }
}