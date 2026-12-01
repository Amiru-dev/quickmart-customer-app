package com.sparkflow.quickmart.customer.data.model;

public class AddCartItemRequest {
    private long productId;
    private int quantity;

    public AddCartItemRequest(long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
}