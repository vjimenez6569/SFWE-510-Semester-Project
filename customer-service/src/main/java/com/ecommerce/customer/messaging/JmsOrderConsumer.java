package com.ecommerce.customer.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "orders.messaging", havingValue = "jms")
public class JmsOrderConsumer {
    private static final Logger log = LoggerFactory.getLogger(JmsOrderConsumer.class);

    @JmsListener(destination = "order-created")
    public void receive(String orderId) {
        log.info("[JMS CONSUMER] ORDER_CREATED: {}", orderId);
    }
}
