package com.ecommerce.order.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OrderEventProducer {
    private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);
    private final StreamBridge streamBridge;
    private final JmsTemplate jmsTemplate;

    @Value("${orders.messaging}")
    private String messaging;

    public OrderEventProducer(StreamBridge streamBridge, JmsTemplate jmsTemplate) {
        this.streamBridge = streamBridge;
        this.jmsTemplate = jmsTemplate;
    }

    // Send only after the order has been committed.
    @TransactionalEventListener
    public void send(OrderCreated event) {
        try {
            if ("jms".equals(messaging)) {
                jmsTemplate.convertAndSend("order-created", event.orderId());
            } else if (!streamBridge.send("orderCreated-out-0", event.orderId())) {
                log.warn("Order event was not accepted: {}", event.orderId());
                return;
            }
            log.info("[{} PRODUCER] ORDER_CREATED: {}", messaging, event.orderId());
        } catch (RuntimeException ex) {
            log.warn("Could not publish order event: " + event.orderId(), ex);
        }
    }
}
