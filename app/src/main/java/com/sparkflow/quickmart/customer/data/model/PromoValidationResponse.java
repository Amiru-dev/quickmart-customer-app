package com.sparkflow.quickmart.customer.data.model;

public class PromoValidationResponse {
    private boolean valid;
    private String code;
    private String description;
    private String discountType;
    private double discountValue;
    private double discountAmount;
    private String message;

    public boolean isValid() {
        return valid;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public String getDiscountType() {
        return discountType;
    }

    public double getDiscountValue() {
        return discountValue;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public String getMessage() {
        return message;
    }
}