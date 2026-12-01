package com.sparkflow.quickmart.customer.data.model;

public class ApplyPromoRequest {
    private String code;
    private double orderAmount;

    public ApplyPromoRequest(String code, double orderAmount) {
        this.code = code;
        this.orderAmount = orderAmount;
    }
}