package com.ola.infrastructure.kafka.publisher;

import com.ola.infrastructure.kafka.event.RideEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class RideEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RideEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public RideEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                              @Value("${ola.kafka.topic.ride-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(RideEvent event) {
        kafkaTemplate.send(topic, event.rideId, event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish ride event {} for rideId={}", event.eventType, event.rideId, ex);
                    } else {
                        log.debug("Published {} for rideId={}", event.eventType, event.rideId);
                    }
                });
    }
}
