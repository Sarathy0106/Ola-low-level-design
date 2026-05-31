package com.ola.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

@Configuration
public class KafkaConfig {

    @Value("${ola.kafka.topic.ride-events}")
    private String rideEventsTopic;

    @Value("${ola.kafka.topic.payment-events}")
    private String paymentEventsTopic;

    /** Auto-create topics on startup (Kafka must be running) */
    @Bean
    public NewTopic rideEventsTopic() {
        return TopicBuilder.name(rideEventsTopic).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic paymentEventsTopic() {
        return TopicBuilder.name(paymentEventsTopic).partitions(3).replicas(1).build();
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> pf) {
        return new KafkaTemplate<>(pf);
    }
}
