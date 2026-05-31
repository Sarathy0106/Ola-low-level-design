package com.ola.infrastructure.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ola.infrastructure.kafka.event.RideEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes ride events from Kafka.
 *
 * In this app it logs and can be extended for:
 *   - Push notifications (Firebase/APNs) to passenger/driver
 *   - Fraud detection triggers
 *   - Analytics pipeline (write to data warehouse)
 *   - Driver matching auto-assignment
 */
@Component
public class RideEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(RideEventConsumer.class);

    private final ObjectMapper objectMapper;

    public RideEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${ola.kafka.topic.ride-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void onRideEvent(Object payload) {
        try {
            RideEvent event = objectMapper.convertValue(payload, RideEvent.class);
            log.info("[RIDE-EVENT] type={} rideId={} status={} passengerId={} driverId={}",
                    event.eventType, event.rideId, event.status, event.passengerId, event.driverId);

            switch (event.eventType) {
                case "RIDE_REQUESTED"  -> handleRideRequested(event);
                case "DRIVER_ASSIGNED" -> handleDriverAssigned(event);
                case "RIDE_STARTED"    -> handleRideStarted(event);
                case "RIDE_COMPLETED"  -> handleRideCompleted(event);
                case "RIDE_CANCELLED"  -> handleRideCancelled(event);
                default -> log.warn("Unknown ride event type: {}", event.eventType);
            }
        } catch (Exception e) {
            log.error("Failed to process ride event", e);
        }
    }

    private void handleRideRequested(RideEvent event) {
        // TODO: trigger push notification to nearby drivers
        log.info("  → Notifying nearby {} drivers about ride {}", event.vehicleType, event.rideId);
    }

    private void handleDriverAssigned(RideEvent event) {
        // TODO: send push to passenger "Driver is on the way"
        log.info("  → Notifying passenger {} that driver {} accepted ride {}",
                 event.passengerId, event.driverId, event.rideId);
    }

    private void handleRideStarted(RideEvent event) {
        // TODO: start trip timer, notify passenger
        log.info("  → Ride {} started by driver {}", event.rideId, event.driverId);
    }

    private void handleRideCompleted(RideEvent event) {
        // TODO: trigger receipt generation, prompt rating
        log.info("  → Ride {} completed. Fare: {} {}", event.rideId, event.totalFare, event.currency);
    }

    private void handleRideCancelled(RideEvent event) {
        // TODO: notify other party, apply cancellation fee if applicable
        log.info("  → Ride {} cancelled. Reason: {}", event.rideId, event.reason);
    }
}
