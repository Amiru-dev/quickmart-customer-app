package com.sparkflow.quickmart.customer.data.local.entity;

/**
 * Plain POJO representing a search history entry stored in the local SQLite database.
 * Table: search_history
 */
public class SearchHistoryEntity {
    public long id;
    public String query;
    public long searchedAt;
}