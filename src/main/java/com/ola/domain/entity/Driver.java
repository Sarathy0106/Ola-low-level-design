package com.ola.domain.entity;

import com.ola.domain.valueobject.Location;

public class Driver {
    private final String driverId;
    private String name;
    private String phone;
    private String email;
    private String vehicleNumber;
    private String vehicleModel;
    private VehicleType vehicleType;
    private Location currentLocation;
    private DriverStatus status;
    private double rating;
    private int totalTrips;
    private int totalRatings;

    public Driver(String driverId, String name, String phone, String email,
                  String vehicleNumber, String vehicleModel, VehicleType vehicleType) {
        this.driverId = driverId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.vehicleNumber = vehicleNumber;
        this.vehicleModel = vehicleModel;
        this.vehicleType = vehicleType;
        this.status = DriverStatus.OFFLINE;
        this.rating = 5.0;
        this.totalTrips = 0;
        this.totalRatings = 0;
    }

    public void goOnline(Location location) {
        this.currentLocation = location;
        this.status = DriverStatus.AVAILABLE;
    }

    public void goOffline() {
        this.status = DriverStatus.OFFLINE;
    }

    public void startTrip() {
        if (this.status != DriverStatus.AVAILABLE) {
            throw new IllegalStateException("Driver must be AVAILABLE to start a trip");
        }
        this.status = DriverStatus.ON_TRIP;
        this.totalTrips++;
    }

    public void endTrip() {
        this.status = DriverStatus.AVAILABLE;
    }

    public void updateLocation(Location location) {
        this.currentLocation = location;
    }

    public void addRating(double newRating) {
        this.totalRatings++;
        this.rating = ((this.rating * (this.totalRatings - 1)) + newRating) / this.totalRatings;
    }

    public boolean isAvailable() {
        return this.status == DriverStatus.AVAILABLE;
    }

    public String getDriverId() { return driverId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getVehicleNumber() { return vehicleNumber; }
    public String getVehicleModel() { return vehicleModel; }
    public VehicleType getVehicleType() { return vehicleType; }
    public Location getCurrentLocation() { return currentLocation; }
    public DriverStatus getStatus() { return status; }
    public double getRating() { return rating; }
    public int getTotalTrips() { return totalTrips; }
    public int getTotalRatings() { return totalRatings; }

    /** Called only by persistence mapper. */
    public void restoreState(DriverStatus status, Location location,
                             double rating, int totalTrips, int totalRatings) {
        this.status = status;
        this.currentLocation = location;
        this.rating = rating;
        this.totalTrips = totalTrips;
        this.totalRatings = totalRatings;
    }
}
