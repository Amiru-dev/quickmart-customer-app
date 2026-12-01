package com.sparkflow.quickmart.customer.data.local.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.sparkflow.quickmart.customer.data.local.AppDatabase;
import com.sparkflow.quickmart.customer.data.local.entity.NotificationEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for notifications table using raw SQLite.
 */
public class NotificationDao {

    private final AppDatabase dbHelper;

    public NotificationDao(AppDatabase dbHelper) {
        this.dbHelper = dbHelper;
    }

    public List<NotificationEntity> getAll() {
        List<NotificationEntity> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM notifications ORDER BY createdAt DESC", null);
        try {
            while (cursor.moveToNext()) {
                list.add(cursorToEntity(cursor));
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    public void insert(NotificationEntity entity) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.insert("notifications", null, entityToValues(entity));
    }

    /**
     * Clears all existing notifications and inserts the given list.
     * Used to sync local DB with the latest data from the API.
     */
    public void replaceAll(List<NotificationEntity> entities) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("notifications", null, null);
            for (NotificationEntity entity : entities) {
                db.insert("notifications", null, entityToValues(entity));
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void markAsRead(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("isRead", 1);
        db.update("notifications", values, "id = ?", new String[]{String.valueOf(id)});
    }

    public void markAllAsRead() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("isRead", 1);
        db.update("notifications", values, null, null);
    }

    public int getUnreadCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM notifications WHERE isRead = 0", null);
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } finally {
            cursor.close();
        }
        return 0;
    }

    public void clearAll() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("notifications", null, null);
    }

    // --- Helper methods ---

    private NotificationEntity cursorToEntity(Cursor cursor) {
        NotificationEntity entity = new NotificationEntity();
        entity.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        entity.title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
        entity.message = cursor.getString(cursor.getColumnIndexOrThrow("message"));
        entity.type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
        entity.referenceId = cursor.getLong(cursor.getColumnIndexOrThrow("referenceId"));
        entity.isRead = cursor.getInt(cursor.getColumnIndexOrThrow("isRead")) == 1;
        entity.createdAt = cursor.getString(cursor.getColumnIndexOrThrow("createdAt"));
        return entity;
    }

    private ContentValues entityToValues(NotificationEntity entity) {
        ContentValues values = new ContentValues();
        values.put("title", entity.title);
        values.put("message", entity.message);
        values.put("type", entity.type);
        values.put("referenceId", entity.referenceId);
        values.put("isRead", entity.isRead ? 1 : 0);
        values.put("createdAt", entity.createdAt);
        return values;
    }
}