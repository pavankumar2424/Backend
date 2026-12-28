package com.nova.banking.account.client;
import org.springframework.cloud.openfeign.FallbackFactory;import org.springframework.stereotype.Component;import org.slf4j.*;
@Component public class CustomerFallbackFactory implements FallbackFactory<CustomerClient> {
private static final Logger log=LoggerFactory.getLogger(CustomerFallbackFactory.class);
@Override public CustomerClient create(Throwable cause){log.warn("Customer verification failed: {}",cause.getClass().getSimpleName());return bearer->null;}
}
