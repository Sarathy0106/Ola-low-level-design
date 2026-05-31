package com.ola.infrastructure.kafka.event;


import java.time.Instant;

/**
 * All ride lifecycle events published to ola.ride.events topic.
 * eventType is the Kafka message discriminator — consumers can filter by it.
 */
public class RideEvent {
    public String eventType;
    public String rideId;
    public String passengerId;
    public String driverId;
    public String status;
    public String vehicleType;
    public String pickupAddress;
    public String dropoffAddress;
    public Double totalFare;
    public String currency;
    public String reason;       // for CANCELLED events
    public Instant occurredAt;

    public RideEvent() {}

    public static RideEvent requested(String rideId, String passengerId,
                                      String vehicleType, String pickup, String dropoff) {
        RideEvent e = new RideEvent();
        e.eventType = "RIDE_REQUESTED";
        e.rideId = rideId;
        e.passengerId = passengerId;
        e.vehicleType = vehicleType;
        e.pickupAddress = pickup;
        e.dropoffAddress = dropoff;
        e.status = "REQUESTED";
        e.occurredAt = Instant.now();
        return e;
    }

    public static RideEvent assigned(String rideId, String passengerId, String driverId) {
        RideEvent e = new RideEvent();
        e.eventType = "DRIVER_ASSIGNED";
        e.rideId = rideId;
        e.passengerId = passengerId;
        e.driverId = driverId;
        e.status = "ACCEPTED";
        e.occurredAt = Instant.now();
        return e;
    }

    public static RideEvent started(String rideId, String driverId) {
        RideEvent e = new RideEvent();
        e.eventType = "RIDE_STARTED";
        e.rideId = rideId;
        e.driverId = driverId;
        e.status = "IN_PROGRESS";
        e.occurredAt = Instant.now();
        return e;
    }

    public static RideEvent completed(String rideId, String passengerId,
                                      String driverId, double totalFare, String currency) {
        RideEvent e = new RideEvent();
        e.eventType = "RIDE_COMPLETED";
        e.rideId = rideId;
        e.passengerId = passengerId;
        e.driverId = driverId;
        e.totalFare = totalFare;
        e.currency = currency;
        e.status = "COMPLETED";
        e.occurredAt = Instant.now();
        return e;
    }

    public static RideEvent cancelled(String rideId, String passengerId,
                                      String driverId, String reason) {
        RideEvent e = new RideEvent();
        e.eventType = "RIDE_CANCELLED";
        e.rideId = rideId;
        e.passengerId = passengerId;
        e.driverId = driverId;
        e.reason = reason;
        e.status = "CANCELLED";
        e.occurredAt = Instant.now();
        return e;
    }
}
