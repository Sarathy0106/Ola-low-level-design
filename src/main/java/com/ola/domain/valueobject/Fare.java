package com.ola.domain.valueobject;

public class Fare {
    private final double baseFare;
    private final double distanceFare;
    private final double surgeFare;
    private final double totalFare;
    private final String currency;

    public Fare(double baseFare, double distanceFare, double surgeFare, String currency) {
        this.baseFare = baseFare;
        this.distanceFare = distanceFare;
        this.surgeFare = surgeFare;
        this.totalFare = baseFare + distanceFare + surgeFare;
        this.currency = currency;
    }

    public double getBaseFare() { return baseFare; }
    public double getDistanceFare() { return distanceFare; }
    public double getSurgeFare() { return surgeFare; }
    public double getTotalFare() { return totalFare; }
    public String getCurrency() { return currency; }
}
