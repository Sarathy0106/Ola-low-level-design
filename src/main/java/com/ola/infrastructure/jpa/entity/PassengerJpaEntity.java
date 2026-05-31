package com.ola.infrastructure.jpa.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "passengers", indexes = {
        @Index(name = "idx_passenger_phone", columnList = "phone", unique = true)
})
public class PassengerJpaEntity {

    @Id
    @Column(length = 36)
    private String passengerId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 20, unique = true)
    private String phone;

    @Column(length = 100)
    private String email;

    private double rating;
    private int totalTrips;
    private int totalRatings;

    public PassengerJpaEntity() {}

    public String getPassengerId() { return passengerId; }
    public void setPassengerId(String passengerId) { this.passengerId = passengerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getTotalTrips() { return totalTrips; }
    public void setTotalTrips(int totalTrips) { this.totalTrips = totalTrips; }

    public int getTotalRatings() { return totalRatings; }
    public void setTotalRatings(int totalRatings) { this.totalRatings = totalRatings; }
}
