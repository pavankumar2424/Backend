package bank.kyc.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import bank.kyc.client.NotificationServiceClient;
import bank.kyc.dto.NotificationEventRequest;
import bank.kyc.entity.KycOutboxEvent;
import bank.kyc.entity.KycOutboxEvent.OutboxStatus;
import bank.kyc.repository.KycOutboxRepository;

@Service
public class KycOutboxPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(KycOutboxPublisher.class);

    private final KycOutboxRepository outboxRepository;
    private final NotificationServiceClient notificationClient;
    private final KycOutboxStatusService outboxStatusService;

    public KycOutboxPublisher(
            KycOutboxRepository outboxRepository,
            NotificationServiceClient notificationClient,
            KycOutboxStatusService outboxStatusService) {

        this.outboxRepository = outboxRepository;
        this.notificationClient = notificationClient;
        this.outboxStatusService = outboxStatusService;
    }

    public void publishPendingEvents() {

        List<KycOutboxEvent> events =
                outboxRepository.findTop20ByStatusOrderByCreatedAtAsc(
                        OutboxStatus.PENDING);

        for (KycOutboxEvent event : events) {

            try {
                publishEvent(event.getEventId());

            } catch (RuntimeException ex) {

                log.error(
                        "Unable to publish KYC event {}",
                        event.getEventId(),
                        ex);
            }
        }
    }

    public void publishEvent(String eventId) {

        KycOutboxEvent event =
                outboxRepository.findById(eventId)
                        .orElseThrow();

        if (event.getStatus() == OutboxStatus.PUBLISHED) {
            return;
        }

        NotificationEventRequest request =
                new NotificationEventRequest(
                        event.getEventId(),
                        event.getEventType(),
                        event.getCustomerId(),
                        event.getTitle(),
                        event.getMessage()
                );

        // Send event to Notification Service
        notificationClient.sendEvent(request);

        // Mark published only after successful acknowledgment
        outboxStatusService.markPublished(eventId);
    }
}