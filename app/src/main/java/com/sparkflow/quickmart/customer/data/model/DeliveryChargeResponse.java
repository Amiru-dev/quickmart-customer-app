package com.sparkflow.quickmart.customer.data.model;

public class DeliveryChargeResponse {
    private double deliveryCharge;
    private double distanceKm;
    private String currency;

    public double getDeliveryCharge() {
        return deliveryCharge;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public String getCurrency() {
        return currency;
    }
}