package com.ecommerce.customer.messaging;

import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "orders.messaging", havingValue = "kafka", matchIfMissing = true)
public class OrderEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    @Bean
    public Consumer<String> orderCreated() {
        return orderId -> log.info("[KAFKA CONSUMER] ORDER_CREATED: {}", orderId);
    }
}
