package com.sparkflow.quickmart.customer.data.model;

import java.util.List;

public class OrderResponse {
    private long id;
    private String orderNumber;
    private long customerId;
    private String customerName;
    private String customerPhone;
    private Long riderId;
    private String riderName;
    private String riderPhone;
    private String deliveryAddress;
    private double deliveryLatitude;
    private double deliveryLongitude;
    private double subtotal;
    private double deliveryCharge;
    private double discountAmount;
    private double totalAmount;
    private double deliveryDistanceKm;
    private String orderStatus;
    private String paymentMethod;
    private String paymentStatus;
    private String deliverySlot;
    private String promoCode;
    private String customerNotes;
    private List<OrderItemResponse> items;
    private String orderedAt;
    private String confirmedAt;
    private String deliveredAt;

    // Getters
    public long getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public Long getRiderId() {
        return riderId;
    }

    public String getRiderName() {
        return riderName;
    }

    public String getRiderPhone() {
        return riderPhone;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public double getDeliveryLatitude() {
        return deliveryLatitude;
    }

    public double getDeliveryLongitude() {
        return deliveryLongitude;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDeliveryCharge() {
        return deliveryCharge;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public double getDeliveryDistanceKm() {
        return deliveryDistanceKm;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getDeliverySlot() {
        return deliverySlot;
    }

    public String getPromoCode() {
        return promoCode;
    }

    public String getCustomerNotes() {
        return customerNotes;
    }

    public List<OrderItemResponse> getItems() {
        return items;
    }

    public String getOrderedAt() {
        return orderedAt;
    }

    public String getConfirmedAt() {
        return confirmedAt;
    }

    public String getDeliveredAt() {
        return deliveredAt;
    }

    public static class OrderItemResponse {
        private long id;
        private long productId;
        private String productName;
        private double productPrice;
        private String productImageUrl;
        private int quantity;
        private double subtotal;

        public long getId() {
            return id;
        }

        public long getProductId() {
            return productId;
        }

        public String getProductName() {
            return productName;
        }

        public double getProductPrice() {
            return productPrice;
        }

        public String getProductImageUrl() {
            return productImageUrl;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getSubtotal() {
            return subtotal;
        }
    }
}