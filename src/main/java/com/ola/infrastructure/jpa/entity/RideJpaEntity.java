package com.ola.infrastructure.jpa.entity;

import com.ola.domain.entity.RideStatus;
import com.ola.domain.entity.VehicleType;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "rides", indexes = {
        @Index(name = "idx_rides_passenger", columnList = "passengerId"),
        @Index(name = "idx_rides_driver",    columnList = "driverId"),
        @Index(name = "idx_rides_status",    columnList = "status")
})
public class RideJpaEntity {

    @Id
    @Column(length = 36)
    private String rideId;

    @Column(nullable = false, length = 36)
    private String passengerId;

    @Column(length = 36)
    private String driverId;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude",  column = @Column(name = "pickup_lat")),
            @AttributeOverride(name = "longitude", column = @Column(name = "pickup_lon")),
            @AttributeOverride(name = "address",   column = @Column(name = "pickup_address", length = 500))
    })
    private LocationEmbeddable pickupLocation;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "latitude",  column = @Column(name = "dropoff_lat")),
            @AttributeOverride(name = "longitude", column = @Column(name = "dropoff_lon")),
            @AttributeOverride(name = "address",   column = @Column(name = "dropoff_address", length = 500))
    })
    private LocationEmbeddable dropoffLocation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VehicleType vehicleType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RideStatus status;

    private double distanceKm;

    // Fare columns (embedded flat)
    private Double baseFare;
    private Double distanceFare;
    private Double surgeFare;
    private Double totalFare;
    private String currency;

    private double driverRating;
    private double passengerRating;
    private String cancellationReason;

    private Instant requestedAt;
    private Instant acceptedAt;
    private Instant startedAt;
    private Instant completedAt;

    public RideJpaEntity() {}

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public String getRideId() { return rideId; }
    public void setRideId(String rideId) { this.rideId = rideId; }

    public String getPassengerId() { return passengerId; }
    public void setPassengerId(String passengerId) { this.passengerId = passengerId; }

    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public LocationEmbeddable getPickupLocation() { return pickupLocation; }
    public void setPickupLocation(LocationEmbeddable pickupLocation) { this.pickupLocation = pickupLocation; }

    public LocationEmbeddable getDropoffLocation() { return dropoffLocation; }
    public void setDropoffLocation(LocationEmbeddable dropoffLocation) { this.dropoffLocation = dropoffLocation; }

    public VehicleType getVehicleType() { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; }

    public RideStatus getStatus() { return status; }
    public void setStatus(RideStatus status) { this.status = status; }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    public Double getBaseFare() { return baseFare; }
    public void setBaseFare(Double baseFare) { this.baseFare = baseFare; }

    public Double getDistanceFare() { return distanceFare; }
    public void setDistanceFare(Double distanceFare) { this.distanceFare = distanceFare; }

    public Double getSurgeFare() { return surgeFare; }
    public void setSurgeFare(Double surgeFare) { this.surgeFare = surgeFare; }

    public Double getTotalFare() { return totalFare; }
    public void setTotalFare(Double totalFare) { this.totalFare = totalFare; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public double getDriverRating() { return driverRating; }
    public void setDriverRating(double driverRating) { this.driverRating = driverRating; }

    public double getPassengerRating() { return passengerRating; }
    public void setPassengerRating(double passengerRating) { this.passengerRating = passengerRating; }

    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }

    public Instant getRequestedAt() { return requestedAt; }
    public void setRequestedAt(Instant requestedAt) { this.requestedAt = requestedAt; }

    public Instant getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(Instant acceptedAt) { this.acceptedAt = acceptedAt; }

    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }

    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}
