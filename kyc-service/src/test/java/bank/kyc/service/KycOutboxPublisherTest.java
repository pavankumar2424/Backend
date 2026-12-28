package bank.kyc.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import bank.kyc.client.NotificationServiceClient;
import bank.kyc.entity.KycOutboxEvent;
import bank.kyc.entity.KycOutboxEvent.OutboxStatus;
import bank.kyc.repository.KycOutboxRepository;

class KycOutboxPublisherTest {

    private KycOutboxRepository repository;
    private NotificationServiceClient client;
    private KycOutboxStatusService statusService;
    private KycOutboxPublisher publisher;

    @BeforeEach
    void setup() {
        repository = mock(KycOutboxRepository.class);
        client = mock(NotificationServiceClient.class);
        statusService = mock(KycOutboxStatusService.class);

        publisher = new KycOutboxPublisher(
                repository, client, statusService);
    }

    private KycOutboxEvent createEvent() {
        KycOutboxEvent event = new KycOutboxEvent();

        event.setEventId("event-1001");
        event.setEventType("KYC_REJECTED");
        event.setCustomerId("kyc-outbox-test@example.com");
        event.setTitle("KYC Rejected");
        event.setMessage("Your KYC was rejected.");
        event.setStatus(OutboxStatus.PENDING);

        return event;
    }

    @Test
    void shouldPublishPendingEvent() {
        when(repository.findById("event-1001"))
                .thenReturn(Optional.of(createEvent()));

        publisher.publishEvent("event-1001");

        verify(client).sendEvent(any());
        verify(statusService).markPublished("event-1001");
    }

    @Test
    void shouldSkipAlreadyPublishedEvent() {
        KycOutboxEvent event = createEvent();
        event.setStatus(OutboxStatus.PUBLISHED);

        when(repository.findById("event-1001"))
                .thenReturn(Optional.of(event));

        publisher.publishEvent("event-1001");

        verifyNoInteractions(client, statusService);
    }

    @Test
    void shouldNotMarkPublishedWhenSendingFails() {
        when(repository.findById("event-1001"))
                .thenReturn(Optional.of(createEvent()));

        doThrow(new RuntimeException("Notification unavailable"))
                .when(client).sendEvent(any());

        assertThrows(RuntimeException.class,
                () -> publisher.publishEvent("event-1001"));

        verify(statusService, never())
                .markPublished(anyString());
    }
}