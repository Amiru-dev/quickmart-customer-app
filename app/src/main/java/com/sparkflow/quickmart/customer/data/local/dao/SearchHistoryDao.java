package com.sparkflow.quickmart.customer.data.local.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.sparkflow.quickmart.customer.data.local.AppDatabase;
import com.sparkflow.quickmart.customer.data.local.entity.SearchHistoryEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for search_history table using raw SQLite.
 */
public class SearchHistoryDao {

    private final AppDatabase dbHelper;

    public SearchHistoryDao(AppDatabase dbHelper) {
        this.dbHelper = dbHelper;
    }

    public List<SearchHistoryEntity> getRecentSearches() {
        List<SearchHistoryEntity> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 10", null);
        try {
            while (cursor.moveToNext()) {
                SearchHistoryEntity entity = new SearchHistoryEntity();
                entity.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                entity.query = cursor.getString(cursor.getColumnIndexOrThrow("query"));
                entity.searchedAt = cursor.getLong(cursor.getColumnIndexOrThrow("searchedAt"));
                list.add(entity);
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    public void insert(SearchHistoryEntity entity) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("query", entity.query);
        values.put("searchedAt", entity.searchedAt);
        db.insert("search_history", null, values);
    }

    public void clearAll() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("search_history", null, null);
    }

    public List<SearchHistoryEntity> searchSuggestions(String query) {
        List<SearchHistoryEntity> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM search_history WHERE query LIKE ? ORDER BY searchedAt DESC LIMIT 5",
                new String[]{query + "%"});
        try {
            while (cursor.moveToNext()) {
                SearchHistoryEntity entity = new SearchHistoryEntity();
                entity.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                entity.query = cursor.getString(cursor.getColumnIndexOrThrow("query"));
                entity.searchedAt = cursor.getLong(cursor.getColumnIndexOrThrow("searchedAt"));
                list.add(entity);
            }
        } finally {
            cursor.close();
        }
        return list;
    }
}