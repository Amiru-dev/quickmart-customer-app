package com.sparkflow.quickmart.customer.data.local;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.sparkflow.quickmart.customer.data.local.dao.*;

public class AppDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "quickmart_customer_db";
    private static final int DATABASE_VERSION = 1;

    private static volatile AppDatabase INSTANCE;

    // Table: cart_items
    private static final String CREATE_CART_ITEMS =
            "CREATE TABLE IF NOT EXISTS cart_items (" +
                    "productId INTEGER PRIMARY KEY, " +
                    "productName TEXT, " +
                    "price REAL, " +
                    "imageUrl TEXT, " +
                    "quantity INTEGER, " +
                    "addedAt INTEGER)";

    // Table: search_history
    private static final String CREATE_SEARCH_HISTORY =
            "CREATE TABLE IF NOT EXISTS search_history (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "query TEXT, " +
                    "searchedAt INTEGER)";

    // Table: notifications
    private static final String CREATE_NOTIFICATIONS =
            "CREATE TABLE IF NOT EXISTS notifications (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "title TEXT, " +
                    "message TEXT, " +
                    "type TEXT, " +
                    "referenceId INTEGER DEFAULT 0, " +
                    "isRead INTEGER DEFAULT 0, " +
                    "createdAt TEXT)";

    private AppDatabase(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = new AppDatabase(context);
                }
            }
        }
        return INSTANCE;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_CART_ITEMS);
        db.execSQL(CREATE_SEARCH_HISTORY);
        db.execSQL(CREATE_NOTIFICATIONS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS cart_items");
        db.execSQL("DROP TABLE IF EXISTS search_history");
        db.execSQL("DROP TABLE IF EXISTS notifications");
        onCreate(db);
    }

    // DAO accessors - return concrete SQLite-based DAO implementations
    public CartDao cartDao() {
        return new CartDao(this);
    }

    public SearchHistoryDao searchHistoryDao() {
        return new SearchHistoryDao(this);
    }

    public NotificationDao notificationDao() {
        return new NotificationDao(this);
    }
}