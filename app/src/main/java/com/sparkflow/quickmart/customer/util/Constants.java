package com.sparkflow.quickmart.customer.util;

import com.sparkflow.quickmart.customer.BuildConfig;

public class Constants {
    // Configure BASE_URL in secrets.properties (defaults to 10.0.2.2 for emulator)
    public static final String BASE_URL = BuildConfig.BASE_URL;
    public static final String CURRENCY = "LKR";

    // Shop location
    public static final double SHOP_LAT = 6.9271;
    public static final double SHOP_LNG = 79.8612;

    // SharedPreferences keys
    public static final String KEY_ADMIN_PHONE = "admin_phone";

    // Intent extras
    public static final String EXTRA_PRODUCT_ID = "product_id";
    public static final String EXTRA_CATEGORY_ID = "category_id";
    public static final String EXTRA_CATEGORY_NAME = "category_name";
    public static final String EXTRA_ORDER_ID = "order_id";
    public static final String EXTRA_ORDER_NUMBER = "order_number";

    // Notification channels
    public static final String CHANNEL_ORDERS = "orders_channel";
    public static final String CHANNEL_PROMOTIONS = "promotions_channel";
    public static final String CHANNEL_DELIVERY = "delivery_channel";

    // Request codes
    public static final int RC_CAMERA = 100;
    public static final int RC_GALLERY = 101;
    public static final int RC_LOCATION = 102;
    public static final int RC_PHONE = 103;
    public static final int RC_VOICE = 104;
}