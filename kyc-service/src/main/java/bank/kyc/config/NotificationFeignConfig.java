package bank.kyc.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

import feign.RequestInterceptor;

public class NotificationFeignConfig {

    @Bean
    public RequestInterceptor notificationRequestInterceptor(
            @Value("${app.notification.internal-secret}") String secret) {

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "Notification internal secret is not configured");
        }

        return requestTemplate -> {

            requestTemplate.removeHeader("Authorization");

            requestTemplate.header(
                    "X-Internal-Secret",
                    secret
            );
        };
    }
}