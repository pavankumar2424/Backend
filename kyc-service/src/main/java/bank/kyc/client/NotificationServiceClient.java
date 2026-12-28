package bank.kyc.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import bank.kyc.config.NotificationFeignConfig;
import bank.kyc.dto.NotificationEventRequest;

@FeignClient(
	    name = "notification-service",
	    url = "${notification.service.url}",
	    configuration = NotificationFeignConfig.class
	)
public interface NotificationServiceClient {

    @PostMapping("/internal/notifications/events")
    void sendEvent(
            @RequestBody NotificationEventRequest event);
}