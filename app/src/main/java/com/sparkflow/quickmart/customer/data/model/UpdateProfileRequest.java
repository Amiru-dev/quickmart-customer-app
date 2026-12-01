package com.sparkflow.quickmart.customer.data.model;

public class UpdateProfileRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String profileImageUrl;
    private String deviceToken;

    public UpdateProfileRequest() {
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public void setDeviceToken(String deviceToken) {
        this.deviceToken = deviceToken;
    }
}