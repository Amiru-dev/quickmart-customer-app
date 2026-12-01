package com.sparkflow.quickmart.customer.data.model;

public class AddAddressRequest {
    private String label;
    private String addressLine;
    private String city;
    private String postalCode;
    private double latitude;
    private double longitude;
    private boolean isDefault;

    public AddAddressRequest(String label, String addressLine, String city, String postalCode, double latitude, double longitude, boolean isDefault) {
        this.label = label;
        this.addressLine = addressLine;
        this.city = city;
        this.postalCode = postalCode;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isDefault = isDefault;
    }
}