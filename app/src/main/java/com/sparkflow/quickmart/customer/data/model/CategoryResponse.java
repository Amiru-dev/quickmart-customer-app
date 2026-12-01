package com.sparkflow.quickmart.customer.data.model;

public class CategoryResponse {
    private long id;
    private String name;
    private String description;
    private String imageUrl;
    private int displayOrder;
    private boolean isActive;
    private long productCount;

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public boolean isActive() {
        return isActive;
    }

    public long getProductCount() {
        return productCount;
    }
}