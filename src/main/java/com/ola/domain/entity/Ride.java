package com.ola.domain.entity;

import com.ola.domain.valueobject.Fare;
import com.ola.domain.valueobject.Location;

import java.time.Instant;

public class Ride {
    private final String rideId;
    private final String passengerId;
    private String driverId;
    private final Location pickupLocation;
    private final Location dropoffLocation;
    private final VehicleType vehicleType;
    private RideStatus status;
    private Fare fare;
    private double distanceKm;
    private final Instant requestedAt;
    private Instant acceptedAt;
    private Instant startedAt;
    private Instant completedAt;
    private String cancellationReason;
    private double driverRating;
    private double passengerRating;

    public Ride(String rideId, String passengerId, Location pickupLocation,
                Location dropoffLocation, VehicleType vehicleType) {
        this.rideId = rideId;
        this.passengerId = passengerId;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.vehicleType = vehicleType;
        this.status = RideStatus.REQUESTED;
        this.requestedAt = Instant.now();
        this.distanceKm = pickupLocation.distanceTo(dropoffLocation);
    }

    public void assignDriver(String driverId) {
        if (this.status != RideStatus.REQUESTED) {
            throw new IllegalStateException("Cannot assign driver to a ride that is not in REQUESTED state");
        }
        this.driverId = driverId;
        this.status = RideStatus.ACCEPTED;
        this.acceptedAt = Instant.now();
    }

    public void markDriverArriving() {
        if (this.status != RideStatus.ACCEPTED) {
            throw new IllegalStateException("Ride must be ACCEPTED before driver can be marked arriving");
        }
        this.status = RideStatus.DRIVER_ARRIVING;
    }

    public void startRide() {
        if (this.status != RideStatus.ACCEPTED && this.status != RideStatus.DRIVER_ARRIVING) {
            throw new IllegalStateException("Ride must be ACCEPTED or DRIVER_ARRIVING to start");
        }
        this.status = RideStatus.IN_PROGRESS;
        this.startedAt = Instant.now();
    }

    public void completeRide(Fare fare) {
        if (this.status != RideStatus.IN_PROGRESS) {
            throw new IllegalStateException("Cannot complete a ride that is not IN_PROGRESS");
        }
        this.fare = fare;
        this.status = RideStatus.COMPLETED;
        this.completedAt = Instant.now();
    }

    public void cancel(String reason) {
        if (this.status == RideStatus.COMPLETED || this.status == RideStatus.CANCELLED) {
            throw new IllegalStateException("Cannot cancel a ride that is already COMPLETED or CANCELLED");
        }
        this.cancellationReason = reason;
        this.status = RideStatus.CANCELLED;
    }

    public void rateDriver(double rating) {
        if (this.status != RideStatus.COMPLETED) {
            throw new IllegalStateException("Can only rate driver after ride is COMPLETED");
        }
        if (rating < 1.0 || rating > 5.0) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        this.driverRating = rating;
    }

    public void ratePassenger(double rating) {
        if (this.status != RideStatus.COMPLETED) {
            throw new IllegalStateException("Can only rate passenger after ride is COMPLETED");
        }
        if (rating < 1.0 || rating > 5.0) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        this.passengerRating = rating;
    }

    /** Called only by persistence mapper — bypasses constructor to rebuild full state from DB. */
    public void restoreState(String driverId, RideStatus status, double distanceKm, Fare fare,
                             java.time.Instant requestedAt, java.time.Instant acceptedAt,
                             java.time.Instant startedAt, java.time.Instant completedAt,
                             String cancellationReason, double driverRating, double passengerRating) {
        this.driverId = driverId;
        this.status = status;
        this.distanceKm = distanceKm;
        this.fare = fare;
        this.acceptedAt = acceptedAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.cancellationReason = cancellationReason;
        this.driverRating = driverRating;
        this.passengerRating = passengerRating;
    }

    public String getRideId() { return rideId; }
    public String getPassengerId() { return passengerId; }
    public String getDriverId() { return driverId; }
    public Location getPickupLocation() { return pickupLocation; }
    public Location getDropoffLocation() { return dropoffLocation; }
    public VehicleType getVehicleType() { return vehicleType; }
    public RideStatus getStatus() { return status; }
    public Fare getFare() { return fare; }
    public double getDistanceKm() { return distanceKm; }
    public Instant getRequestedAt() { return requestedAt; }
    public Instant getAcceptedAt() { return acceptedAt; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public String getCancellationReason() { return cancellationReason; }
    public double getDriverRating() { return driverRating; }
    public double getPassengerRating() { return passengerRating; }
}
