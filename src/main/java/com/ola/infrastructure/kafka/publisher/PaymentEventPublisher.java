package com.ola.infrastructure.kafka.publisher;

import com.ola.infrastructure.kafka.event.PaymentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public PaymentEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                                 @Value("${ola.kafka.topic.payment-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(PaymentEvent event) {
        kafkaTemplate.send(topic, event.paymentId, event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish payment event {} id={}", event.eventType, event.paymentId, ex);
                    } else {
                        log.debug("Published {} for paymentId={}", event.eventType, event.paymentId);
                    }
                });
    }
}
