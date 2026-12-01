package com.sparkflow.quickmart.customer.data.model;

public class RegisterRequest {
    private String firstName;
    private String lastName;
    private String phone;
    private String firebaseUid;
    private String deviceToken;

    public RegisterRequest(String firstName, String lastName, String phone, String firebaseUid, String deviceToken) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.firebaseUid = firebaseUid;
        this.deviceToken = deviceToken;
    }
}