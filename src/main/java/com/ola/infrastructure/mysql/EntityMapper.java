package com.ola.infrastructure.mysql;

import com.ola.domain.entity.*;
import com.ola.domain.valueobject.Fare;
import com.ola.domain.valueobject.Location;
import com.ola.infrastructure.jpa.entity.*;

/**
 * Converts between domain entities and JPA entities.
 * Domain entities carry business logic; JPA entities are pure data bags for ORM.
 */
public class EntityMapper {

    // ── Ride ──────────────────────────────────────────────────────────────────

    public static Ride toDomain(RideJpaEntity e) {
        Location pickup  = new Location(e.getPickupLocation().getLatitude(),
                                        e.getPickupLocation().getLongitude(),
                                        e.getPickupLocation().getAddress());
        Location dropoff = new Location(e.getDropoffLocation().getLatitude(),
                                        e.getDropoffLocation().getLongitude(),
                                        e.getDropoffLocation().getAddress());

        Ride ride = new Ride(e.getRideId(), e.getPassengerId(), pickup, dropoff, e.getVehicleType());
        ride.restoreState(
                e.getDriverId(), e.getStatus(),
                e.getDistanceKm(),
                e.getBaseFare() != null
                        ? new Fare(e.getBaseFare(), e.getDistanceFare(), e.getSurgeFare(), e.getCurrency())
                        : null,
                e.getRequestedAt(), e.getAcceptedAt(), e.getStartedAt(), e.getCompletedAt(),
                e.getCancellationReason(), e.getDriverRating(), e.getPassengerRating()
        );
        return ride;
    }

    public static RideJpaEntity toJpa(Ride r) {
        RideJpaEntity e = new RideJpaEntity();
        e.setRideId(r.getRideId());
        e.setPassengerId(r.getPassengerId());
        e.setDriverId(r.getDriverId());
        e.setPickupLocation(new LocationEmbeddable(
                r.getPickupLocation().getLatitude(),
                r.getPickupLocation().getLongitude(),
                r.getPickupLocation().getAddress()));
        e.setDropoffLocation(new LocationEmbeddable(
                r.getDropoffLocation().getLatitude(),
                r.getDropoffLocation().getLongitude(),
                r.getDropoffLocation().getAddress()));
        e.setVehicleType(r.getVehicleType());
        e.setStatus(r.getStatus());
        e.setDistanceKm(r.getDistanceKm());
        if (r.getFare() != null) {
            e.setBaseFare(r.getFare().getBaseFare());
            e.setDistanceFare(r.getFare().getDistanceFare());
            e.setSurgeFare(r.getFare().getSurgeFare());
            e.setTotalFare(r.getFare().getTotalFare());
            e.setCurrency(r.getFare().getCurrency());
        }
        e.setDriverRating(r.getDriverRating());
        e.setPassengerRating(r.getPassengerRating());
        e.setCancellationReason(r.getCancellationReason());
        e.setRequestedAt(r.getRequestedAt());
        e.setAcceptedAt(r.getAcceptedAt());
        e.setStartedAt(r.getStartedAt());
        e.setCompletedAt(r.getCompletedAt());
        return e;
    }

    // ── Driver ────────────────────────────────────────────────────────────────

    public static Driver toDomain(DriverJpaEntity e) {
        Driver d = new Driver(e.getDriverId(), e.getName(), e.getPhone(), e.getEmail(),
                              e.getVehicleNumber(), e.getVehicleModel(), e.getVehicleType());
        Location loc = (e.getCurrentLatitude() != null)
                ? new Location(e.getCurrentLatitude(), e.getCurrentLongitude(), e.getCurrentAddress())
                : null;
        d.restoreState(e.getStatus(), loc, e.getRating(), e.getTotalTrips(), e.getTotalRatings());
        return d;
    }

    public static DriverJpaEntity toJpa(Driver d) {
        DriverJpaEntity e = new DriverJpaEntity();
        e.setDriverId(d.getDriverId());
        e.setName(d.getName());
        e.setPhone(d.getPhone());
        e.setEmail(d.getEmail());
        e.setVehicleNumber(d.getVehicleNumber());
        e.setVehicleModel(d.getVehicleModel());
        e.setVehicleType(d.getVehicleType());
        e.setStatus(d.getStatus());
        e.setRating(d.getRating());
        e.setTotalTrips(d.getTotalTrips());
        e.setTotalRatings(d.getTotalRatings());
        if (d.getCurrentLocation() != null) {
            e.setCurrentLatitude(d.getCurrentLocation().getLatitude());
            e.setCurrentLongitude(d.getCurrentLocation().getLongitude());
            e.setCurrentAddress(d.getCurrentLocation().getAddress());
        }
        return e;
    }

    // ── Passenger ─────────────────────────────────────────────────────────────

    public static Passenger toDomain(PassengerJpaEntity e) {
        Passenger p = new Passenger(e.getPassengerId(), e.getName(), e.getPhone(), e.getEmail());
        p.restoreState(e.getRating(), e.getTotalTrips(), e.getTotalRatings());
        return p;
    }

    public static PassengerJpaEntity toJpa(Passenger p) {
        PassengerJpaEntity e = new PassengerJpaEntity();
        e.setPassengerId(p.getPassengerId());
        e.setName(p.getName());
        e.setPhone(p.getPhone());
        e.setEmail(p.getEmail());
        e.setRating(p.getRating());
        e.setTotalTrips(p.getTotalTrips());
        e.setTotalRatings(p.getTotalRatings());
        return e;
    }

    // ── Payment ───────────────────────────────────────────────────────────────

    public static Payment toDomain(PaymentJpaEntity e) {
        Payment p = new Payment(e.getPaymentId(), e.getRideId(), e.getPassengerId(),
                                e.getAmount(), e.getCurrency(), e.getPaymentMethod());
        p.restoreState(e.getStatus(), e.getGatewayTransactionId(),
                       e.getFailureReason(), e.getInitiatedAt(), e.getProcessedAt(), e.getRefundedAt());
        return p;
    }

    public static PaymentJpaEntity toJpa(Payment p) {
        PaymentJpaEntity e = new PaymentJpaEntity();
        e.setPaymentId(p.getPaymentId());
        e.setRideId(p.getRideId());
        e.setPassengerId(p.getPassengerId());
        e.setAmount(p.getAmount());
        e.setCurrency(p.getCurrency());
        e.setPaymentMethod(p.getPaymentMethod());
        e.setStatus(p.getStatus());
        e.setGatewayTransactionId(p.getGatewayTransactionId());
        e.setFailureReason(p.getFailureReason());
        e.setInitiatedAt(p.getInitiatedAt());
        e.setProcessedAt(p.getProcessedAt());
        e.setRefundedAt(p.getRefundedAt());
        return e;
    }
}
