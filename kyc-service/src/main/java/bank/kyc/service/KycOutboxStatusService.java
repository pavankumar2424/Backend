package bank.kyc.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bank.kyc.entity.KycOutboxEvent;
import bank.kyc.entity.KycOutboxEvent.OutboxStatus;
import bank.kyc.repository.KycOutboxRepository;

@Service
public class KycOutboxStatusService {

    private final KycOutboxRepository outboxRepository;

    public KycOutboxStatusService(
            KycOutboxRepository outboxRepository) {

        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public void markPublished(String eventId) {

        KycOutboxEvent event =
                outboxRepository.findById(eventId)
                        .orElseThrow();

        if (event.getStatus() == OutboxStatus.PUBLISHED) {
            return;
        }

        event.setStatus(OutboxStatus.PUBLISHED);
        event.setPublishedAt(Instant.now());

        outboxRepository.save(event);
    }
}