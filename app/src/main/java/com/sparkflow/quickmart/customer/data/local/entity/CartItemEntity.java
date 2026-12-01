package com.sparkflow.quickmart.customer.data.local.entity;

/**
 * Plain POJO representing a cart item stored in the local SQLite database.
 * Table: cart_items
 */
public class CartItemEntity {
    public long productId;
    public String productName;
    public double price;
    public String imageUrl;
    public int quantity;
    public long addedAt;
}