package com.sparkflow.quickmart.customer.data.model;

public class RatingResponse {
    private long id;
    private long userId;
    private String userName;
    private String userProfileImage;
    private int rating;
    private String review;
    private String createdAt;

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserProfileImage() {
        return userProfileImage;
    }

    public int getRating() {
        return rating;
    }

    public String getReview() {
        return review;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}