package bank.kyc.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class KycOutboxScheduler {

    private final KycOutboxPublisher publisher;
    private final boolean enabled;

    public KycOutboxScheduler(
            KycOutboxPublisher publisher,
            @Value("${kyc.outbox.scheduler-enabled:false}")
            boolean enabled) {

        this.publisher = publisher;
        this.enabled = enabled;
    }

    @Scheduled(
        fixedDelayString =
            "${kyc.outbox.scheduler-delay-ms:30000}"
    )
    public void publishPendingEvents() {

        if (!enabled) {
            return;
        }

        publisher.publishPendingEvents();
    }
}