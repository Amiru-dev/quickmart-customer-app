package com.sparkflow.quickmart.customer.data.model;

public class UserResponse {
    private long id;
    private String phone;
    private String firstName;
    private String lastName;
    private String email;
    private String profileImageUrl;
    private String role;
    private String status;
    private String createdAt;

    public long getId() {
        return id;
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

    public String getEmail() {
        return email;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}