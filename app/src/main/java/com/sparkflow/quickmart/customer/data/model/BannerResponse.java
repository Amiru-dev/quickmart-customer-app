package com.sparkflow.quickmart.customer.data.model;

public class BannerResponse {
    private long id;
    private String title;
    private String imageUrl;
    private String linkType;
    private Long linkId;

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getLinkType() {
        return linkType;
    }

    public Long getLinkId() {
        return linkId;
    }
}