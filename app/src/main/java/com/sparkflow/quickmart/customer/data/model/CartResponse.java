package com.sparkflow.quickmart.customer.data.model;

import java.util.List;

public class CartResponse {
    private List<CartItemResponse> items;
    private double totalAmount;
    private int totalItems;

    public List<CartItemResponse> getItems() {
        return items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public static class CartItemResponse {
        private long id;
        private long productId;
        private String productName;
        private double productPrice;
        private double discountPrice;
        private double effectivePrice;
        private String productImageUrl;
        private int quantity;
        private double subtotal;
        private int stockQuantity;
        private String unit;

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

        public double getDiscountPrice() {
            return discountPrice;
        }

        public double getEffectivePrice() {
            return effectivePrice;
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

        public int getStockQuantity() {
            return stockQuantity;
        }

        public String getUnit() {
            return unit;
        }
    }
}