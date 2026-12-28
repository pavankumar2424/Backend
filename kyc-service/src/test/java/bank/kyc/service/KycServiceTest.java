package bank.kyc.service;

import static org.junit.jupiter.api.Assertions.*;
import bank.kyc.repository.KycOutboxRepository;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import bank.kyc.dto.KycDtos.*;
import bank.kyc.entity.KycOutboxEvent;
import bank.kyc.entity.KycRecord;
import bank.kyc.repository.KycHistoryRepository;
import bank.kyc.repository.KycRepository;
import bank.kyc.support.Support;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class KycServiceTest {
	KycRepository records;
	KycHistoryRepository history;
	KycOutboxRepository outboxRepository;
	Support.Audit audit;
	KycService service;

	@BeforeEach
	void setup() {

	    records = mock(KycRepository.class);
	    history = mock(KycHistoryRepository.class);
	    outboxRepository = mock(KycOutboxRepository.class);
	    audit = mock(Support.Audit.class);

	    service = new KycService(
	            records,
	            history,
	            audit,
	            outboxRepository
	    );
	}

    @Test void cannotSubmitWithoutAttestation() {
        var error = assertThrows(Support.Failure.class, () -> service.create("customer", new ApplicationRequest("ID", "sample.txt", false, true)));
        assertEquals("ATTESTATION_REQUIRED", error.code);
        verifyNoInteractions(records, audit);
    }

    @Test void customerCannotEditAnotherCustomersDraft() {
        var draft = KycRecord.create("id", "owner", "ID", "sample.txt", false);
        when(records.lockById("id")).thenReturn(Optional.of(draft));
        var error = assertThrows(Support.Failure.class, () -> service.updateDraft("other", "id", new ApplicationRequest("ID", "sample.txt", true, true)));
        assertEquals(404, error.status);
        assertEquals(KycRecord.Status.DRAFT, draft.status);
    }

    @Test void reviewerMustClaimBeforeDecision() {
        var record = submitted();
        when(records.lockById("id")).thenReturn(Optional.of(record));
        assertThrows(Support.Failure.class, () -> service.decide("reviewer", "id", new DecisionRequest(Decision.APPROVED, null)));
        verifyNoInteractions(history, audit);
        verifyNoInteractions(outboxRepository);
    }

    @Test void rejectionRequiresReasonAndPermitsResubmission() {
        var record = submitted(); record.reviewerId = "reviewer";
        when(records.lockById("id")).thenReturn(Optional.of(record));
        assertThrows(Support.Failure.class, () -> service.decide("reviewer", "id", new DecisionRequest(Decision.REJECTED, "  ")));
        service.decide("reviewer", "id", new DecisionRequest(Decision.REJECTED, "Needs correction"));
        assertEquals(KycRecord.Status.REJECTED, record.status);
        assertNull(record.activeCustomerId);
        verify(history).save(any());
        verify(audit).record("reviewer", "KYC_REJECTED", "id");
        verify(outboxRepository, times(1))
        .save(any(KycOutboxEvent.class));
    }

    @Test void claimAndApproveAreRecorded() {
        var record = submitted();
        when(records.lockById("id")).thenReturn(Optional.of(record));
        service.claim("reviewer", "id");
        assertThrows(Support.Failure.class, () -> service.claim("another", "id"));
        service.decide("reviewer", "id", new DecisionRequest(Decision.APPROVED, null));
        assertEquals(KycRecord.Status.APPROVED, record.status);
        assertEquals("owner", record.activeCustomerId);
        verify(history, times(2)).save(any());
        verify(outboxRepository, times(1))
        .save(any(KycOutboxEvent.class));
    }

    @Test void unassignedReviewerCannotViewApplication() {
        var record = submitted();
        when(records.findById("id")).thenReturn(Optional.of(record));
        assertThrows(Support.Failure.class, () -> service.get("reviewer", true, "id"));
        verifyNoInteractions(audit);
    }

    private static KycRecord submitted() {
        var record = KycRecord.create("id", "owner", "ID", "sample.txt", true);
        record.status = KycRecord.Status.SUBMITTED;
        return record;
    }
}