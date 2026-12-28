package bank.kyc.dto;

import bank.kyc.entity.KycRecord;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class KycDtos {
    private KycDtos() {}

    public record ApplicationRequest(
        @NotBlank @Size(max = 40) @Pattern(regexp = "[A-Za-z0-9 _-]+") String documentCategory,
        @NotBlank @Size(max = 120) @Pattern(regexp = "[A-Za-z0-9._ -]+") String trainingFilename,
        boolean attested,
        boolean submit) {}

    public record DecisionRequest(@NotNull Decision decision, @Size(max = 500) String reason) {}
    public enum Decision { APPROVED, REJECTED }

    public record ApplicationResponse(String applicationId, String customerId, KycRecord.Status status,
        String documentCategory, String trainingFilename, boolean attested, String reviewerId,
        String decisionReason, Instant createdAt, Instant updatedAt) {
        public static ApplicationResponse from(KycRecord r) {
            return new ApplicationResponse(r.id, r.customerId, r.status, r.documentCategory,
                r.trainingFilename, r.attested, r.reviewerId, r.decisionReason, r.createdAt, r.updatedAt);
        }
    }
    public record QueueItem(String applicationId, Instant submittedAt) {}
    public record EligibilityResponse(String customerId, boolean approved) {}
}