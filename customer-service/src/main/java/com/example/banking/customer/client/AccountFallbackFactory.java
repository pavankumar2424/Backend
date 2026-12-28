package com.example.banking.customer.client;
import org.springframework.cloud.openfeign.FallbackFactory;import org.springframework.stereotype.Component;import org.slf4j.*;
@Component public class AccountFallbackFactory implements FallbackFactory<AccountClient> {
 private static final Logger log=LoggerFactory.getLogger(AccountFallbackFactory.class);
 @Override public AccountClient create(Throwable cause){log.warn("Account summary lookup failed: {}",cause.getClass().getSimpleName());return (id,bearer)->AccountSummary.unavailable(id);}
}
