package com.ola.domain.entity;

public class Passenger {
    private final String passengerId;
    private String name;
    private String phone;
    private String email;
    private double rating;
    private int totalTrips;
    private int totalRatings;

    public Passenger(String passengerId, String name, String phone, String email) {
        this.passengerId = passengerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.rating = 5.0;
        this.totalTrips = 0;
        this.totalRatings = 0;
    }

    public void completedTrip() {
        this.totalTrips++;
    }

    public void addRating(double newRating) {
        this.totalRatings++;
        this.rating = ((this.rating * (this.totalRatings - 1)) + newRating) / this.totalRatings;
    }

    public void updateProfile(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getPassengerId() { return passengerId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public double getRating() { return rating; }
    public int getTotalTrips() { return totalTrips; }
    public int getTotalRatings() { return totalRatings; }

    /** Called only by persistence mapper. */
    public void restoreState(double rating, int totalTrips, int totalRatings) {
        this.rating = rating;
        this.totalTrips = totalTrips;
        this.totalRatings = totalRatings;
    }
}
