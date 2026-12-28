package bank.kyc.dto;

public record NotificationEventRequest(
        String eventId,
        String eventType,
        String customerId,
        String title,
        String message
) {
}