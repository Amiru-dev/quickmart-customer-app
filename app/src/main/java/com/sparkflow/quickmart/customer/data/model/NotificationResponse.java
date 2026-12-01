package com.sparkflow.quickmart.customer.data.model;

public class NotificationResponse {
    private long id;
    private String title;
    private String message;
    private String type;
    private Long referenceId;
    private boolean isRead;
    private String createdAt;

    // Default constructor for Gson deserialization
    public NotificationResponse() {
    }

    // Constructor for creating from local SQLite entity
    public NotificationResponse(long id, String title, String message, String type,
                                long referenceId, boolean isRead, String createdAt) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.type = type;
        this.referenceId = referenceId;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getType() {
        return type;
    }

    public Long getReferenceId() {
        return referenceId;
    }

    public boolean isRead() {
        return isRead;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}