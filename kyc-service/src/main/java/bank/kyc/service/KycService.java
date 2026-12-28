package bank.kyc.service;

import bank.kyc.dto.KycDtos.*;
import bank.kyc.entity.KycHistory;
import bank.kyc.entity.KycRecord;
import bank.kyc.entity.KycRecord.Status;
import bank.kyc.repository.KycHistoryRepository;
import bank.kyc.repository.KycRepository;
import bank.kyc.support.Support;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import bank.kyc.entity.KycOutboxEvent;
import bank.kyc.repository.KycOutboxRepository;

@Service
public class KycService {
	private final KycRepository records;
	private final KycHistoryRepository history;
	private final Support.Audit audit;
	private final KycOutboxRepository outboxRepository;

	public KycService(
	        KycRepository records,
	        KycHistoryRepository history,
	        Support.Audit audit,
	        KycOutboxRepository outboxRepository) {

	    this.records = records;
	    this.history = history;
	    this.audit = audit;
	    this.outboxRepository = outboxRepository;
	}

    @Transactional
    public ApplicationResponse create(String customerId, ApplicationRequest request) {
        validateSubmission(request);
        var record = KycRecord.create(Support.id(), customerId, request.documentCategory().trim(),
            request.trainingFilename().trim(), request.attested());
        if (request.submit()) record.status = Status.SUBMITTED;
        records.saveAndFlush(record);
        audit.record(customerId, request.submit() ? "KYC_SUBMITTED" : "KYC_DRAFT_CREATED", record.id);
        return ApplicationResponse.from(record);
    }

    @Transactional
    public ApplicationResponse updateDraft(String customerId, String id, ApplicationRequest request) {
        validateSubmission(request);
        var record = locked(id);
        requireOwner(record, customerId);
        Support.require(record.status == Status.DRAFT, 409, "INVALID_KYC_STATE", "Only a draft can be updated.");
        record.documentCategory = request.documentCategory().trim();
        record.trainingFilename = request.trainingFilename().trim();
        record.attested = request.attested();
        if (request.submit()) record.status = Status.SUBMITTED;
        record.updatedAt = Instant.now();
        audit.record(customerId, request.submit() ? "KYC_SUBMITTED" : "KYC_DRAFT_UPDATED", id);
        return ApplicationResponse.from(record);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> mine(String customerId) {
        return records.findByCustomerIdOrderByCreatedAtDesc(customerId).stream().map(ApplicationResponse::from).toList();
    }

    @Transactional
    public ApplicationResponse get(String actor, boolean reviewer, String id) {
        var record = records.findById(id).orElseThrow(KycService::notFound);
        Support.require((!reviewer && record.customerId.equals(actor)) ||
            (reviewer && actor.equals(record.reviewerId)), 404, "KYC_NOT_FOUND", "Application not found.");
        audit.record(actor, "KYC_VIEWED", id);
        return ApplicationResponse.from(record);
    }

    @Transactional(readOnly = true)
    public Page<QueueItem> queue(int page, int size) {
        return records.findByStatusAndReviewerIdIsNull(Status.SUBMITTED, PageRequest.of(Math.max(0, page), Support.pageSize(size)))
            .map(r -> new QueueItem(r.id, r.updatedAt));
    }

    @Transactional(readOnly = true)
    public Page<QueueItem> assigned(String reviewer, int page, int size) {
        return records.findByStatusAndReviewerId(Status.SUBMITTED, reviewer, PageRequest.of(Math.max(0, page), Support.pageSize(size)))
            .map(r -> new QueueItem(r.id, r.updatedAt));
    }

    @Transactional
    public ApplicationResponse claim(String reviewer, String id) {
        var record = locked(id);
        Support.require(record.status == Status.SUBMITTED && record.reviewerId == null, 409,
            "KYC_NOT_AVAILABLE", "Application is not available for review.");
        record.reviewerId = reviewer;
        record.updatedAt = Instant.now();
        history.save(new KycHistory(Support.id(), id, reviewer, "CLAIMED", null));
        audit.record(reviewer, "KYC_CLAIMED", id);
        return ApplicationResponse.from(record);
    }

    @Transactional
    public ApplicationResponse decide(String reviewer, String id, DecisionRequest request) {
        var record = locked(id);
        Support.require(record.status == Status.SUBMITTED && reviewer.equals(record.reviewerId), 409,
            "KYC_NOT_ASSIGNED", "Application is not assigned to you or is no longer pending.");
        String reason = request.reason() == null ? null : request.reason().trim();
        Support.require(request.decision() != Decision.REJECTED || (reason != null && !reason.isBlank()),
            422, "REJECTION_REASON_REQUIRED", "A rejection reason is required.");
        record.status = request.decision() == Decision.APPROVED ? Status.APPROVED : Status.REJECTED;
        record.decisionReason = reason;
        record.updatedAt = Instant.now();
        if (record.status == Status.REJECTED) record.activeCustomerId = null;
        history.save(new KycHistory(
                Support.id(),
                id,
                reviewer,
                record.status.name(),
                reason));

        audit.record(
                reviewer,
                "KYC_" + record.status.name(),
                id);

        // Save notification event in the same transaction
        createNotificationEvent(record);

        return ApplicationResponse.from(record);
    }
    private void createNotificationEvent(KycRecord record) {

        KycOutboxEvent event = new KycOutboxEvent();

        event.setCustomerId(record.customerId);
        event.setEventType("KYC_" + record.status.name());

        if (record.status == Status.APPROVED) {

            event.setTitle("KYC Approved");
            event.setMessage(
                    "Your KYC verification has been approved.");

        } else if (record.status == Status.REJECTED) {

            event.setTitle("KYC Rejected");
            event.setMessage(
                    "Your KYC verification has been rejected. "
                    + "Please review your details and resubmit.");

        } else {
            return;
        }

        outboxRepository.save(event);
    }

    @Transactional(readOnly = true)
    public EligibilityResponse eligibility(String customerId) {
        return new EligibilityResponse(customerId, records.existsByCustomerIdAndStatus(customerId, Status.APPROVED));
    }

    private KycRecord locked(String id) { return records.lockById(id).orElseThrow(KycService::notFound); }
    private static Support.Failure notFound() { return new Support.Failure(404, "KYC_NOT_FOUND", "Application not found."); }
    private static void requireOwner(KycRecord record, String customerId) {
        Support.require(record.customerId.equals(customerId), 404, "KYC_NOT_FOUND", "Application not found.");
    }
    private static void validateSubmission(ApplicationRequest request) {
        Support.require(!request.submit() || request.attested(), 422, "ATTESTATION_REQUIRED", "Attestation is required to submit.");
    }
}