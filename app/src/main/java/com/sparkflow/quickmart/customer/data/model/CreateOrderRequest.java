package com.sparkflow.quickmart.customer.data.model;

import java.util.List;

public class CreateOrderRequest {
    private long customerId;
    private String deliveryAddress;
    private double deliveryLatitude;
    private double deliveryLongitude;
    private String paymentMethod;
    private String deliverySlot;
    private String promoCode;
    private String customerNotes;
    private List<OrderItemRequest> items;

    // Setters
    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public void setDeliveryLatitude(double deliveryLatitude) {
        this.deliveryLatitude = deliveryLatitude;
    }

    public void setDeliveryLongitude(double deliveryLongitude) {
        this.deliveryLongitude = deliveryLongitude;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setDeliverySlot(String deliverySlot) {
        this.deliverySlot = deliverySlot;
    }

    public void setPromoCode(String promoCode) {
        this.promoCode = promoCode;
    }

    public void setCustomerNotes(String customerNotes) {
        this.customerNotes = customerNotes;
    }

    public void setItems(List<OrderItemRequest> items) {
        this.items = items;
    }

    public static class OrderItemRequest {
        private long productId;
        private int quantity;

        public OrderItemRequest(long productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }
}