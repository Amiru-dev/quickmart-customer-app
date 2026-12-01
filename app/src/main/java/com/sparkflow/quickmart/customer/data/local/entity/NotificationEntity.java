package com.sparkflow.quickmart.customer.data.local.entity;

/**
 * Plain POJO representing a notification stored in the local SQLite database.
 * Table: notifications
 */
public class NotificationEntity {
    public long id;
    public String title;
    public String message;
    public String type;
    public long referenceId;
    public boolean isRead;
    public String createdAt;
}