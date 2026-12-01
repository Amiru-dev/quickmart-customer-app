package com.sparkflow.quickmart.customer.data.local.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.sparkflow.quickmart.customer.data.local.AppDatabase;
import com.sparkflow.quickmart.customer.data.local.entity.CartItemEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for cart_items table using raw SQLite.
 */
public class CartDao {

    private final AppDatabase dbHelper;

    public CartDao(AppDatabase dbHelper) {
        this.dbHelper = dbHelper;
    }

    public List<CartItemEntity> getAllItems() {
        List<CartItemEntity> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM cart_items ORDER BY addedAt DESC", null);
        try {
            while (cursor.moveToNext()) {
                CartItemEntity item = new CartItemEntity();
                item.productId = cursor.getLong(cursor.getColumnIndexOrThrow("productId"));
                item.productName = cursor.getString(cursor.getColumnIndexOrThrow("productName"));
                item.price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
                item.imageUrl = cursor.getString(cursor.getColumnIndexOrThrow("imageUrl"));
                item.quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
                item.addedAt = cursor.getLong(cursor.getColumnIndexOrThrow("addedAt"));
                items.add(item);
            }
        } finally {
            cursor.close();
        }
        return items;
    }

    public void insert(CartItemEntity item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("productId", item.productId);
        values.put("productName", item.productName);
        values.put("price", item.price);
        values.put("imageUrl", item.imageUrl);
        values.put("quantity", item.quantity);
        values.put("addedAt", item.addedAt);
        db.insertWithOnConflict("cart_items", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void delete(CartItemEntity item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("cart_items", "productId = ?", new String[]{String.valueOf(item.productId)});
    }

    public void clearAll() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("cart_items", null, null);
    }

    public int getItemCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM cart_items", null);
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } finally {
            cursor.close();
        }
        return 0;
    }
}