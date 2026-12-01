package com.sparkflow.quickmart.customer.data.model;

import java.util.List;

public class ProductResponse {
    private long id;
    private long categoryId;
    private String categoryName;
    private String name;
    private String description;
    private double price;
    private double discountPrice;
    private double effectivePrice;
    private int stockQuantity;
    private String unit;
    private String barcode;
    private String imageUrl;
    private String videoUrl;
    private boolean isActive;
    private boolean isFeatured;
    private double averageRating;
    private int totalRatings;
    private List<String> imageUrls;
    private Boolean inWishlist;

    public long getId() {
        return id;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public double getDiscountPrice() {
        return discountPrice;
    }

    public double getEffectivePrice() {
        return effectivePrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public String getBarcode() {
        return barcode;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean isFeatured() {
        return isFeatured;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public int getTotalRatings() {
        return totalRatings;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public Boolean getInWishlist() {
        return inWishlist;
    }

    public boolean hasDiscount() {
        return discountPrice > 0 && discountPrice < price;
    }

    public int getDiscountPercentage() {
        if (!hasDiscount()) return 0;
        return (int) (((price - discountPrice) / price) * 100);
    }
}