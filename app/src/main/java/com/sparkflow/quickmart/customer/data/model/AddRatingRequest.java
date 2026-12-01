package com.sparkflow.quickmart.customer.data.model;

public class AddRatingRequest {
    private long orderId;
    private int rating;
    private String review;

    public AddRatingRequest(long orderId, int rating, String review) {
        this.orderId = orderId;
        this.rating = rating;
        this.review = review;
    }
}