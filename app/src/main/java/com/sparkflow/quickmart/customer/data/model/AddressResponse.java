package com.sparkflow.quickmart.customer.data.model;

public class AddressResponse {
    private long id;
    private String label;
    private String addressLine;
    private String city;
    private String postalCode;
    private double latitude;
    private double longitude;
    private boolean isDefault;

    public long getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public String getCity() {
        return city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public boolean isDefault() {
        return isDefault;
    }
}