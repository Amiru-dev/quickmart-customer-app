package com.sparkflow.quickmart.customer.data.model;

public class AuthResponse {
    private long userId;
    private String token;
    private String phone;
    private String firstName;
    private String lastName;
    private String role;
    private String status;
    private String profileImageUrl;

    public long getUserId() {
        return userId;
    }

    public String getToken() {
        return token;
    }

    public String getPhone() {
        return phone;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }
}