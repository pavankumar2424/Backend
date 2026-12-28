package bank.kyc.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "kyc_applications")
public class KycRecord {
    public enum Status { DRAFT, SUBMITTED, APPROVED, REJECTED }

    @Id @Column(length = 36) public String id;
    @Column(name = "customer_id", nullable = false, length = 64) public String customerId;
    // Kept for drafts, submissions and approvals; freed only after rejection.
    @Column(name = "active_customer_id", unique = true, length = 64) public String activeCustomerId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) public Status status;
    @Column(name = "document_category", nullable = false, length = 40) public String documentCategory;
    @Column(name = "training_filename", nullable = false, length = 120) public String trainingFilename;
    @Column(nullable = false) public boolean attested;
    @Column(name = "reviewer_id", length = 64) public String reviewerId;
    @Column(name = "decision_reason", length = 500) public String decisionReason;
    @Column(name = "created_at", nullable = false) public Instant createdAt;
    @Column(name = "updated_at", nullable = false) public Instant updatedAt;
    @Version @Column(nullable = false) public long version;

    protected KycRecord() {}
    public static KycRecord create(String id, String customerId, String category, String filename, boolean attested) {
        KycRecord record = new KycRecord();
        record.id = id;
        record.customerId = customerId;
        record.activeCustomerId = customerId;
        record.status = Status.DRAFT;
        record.documentCategory = category;
        record.trainingFilename = filename;
        record.attested = attested;
        record.createdAt = record.updatedAt = Instant.now();
        return record;
    }
}