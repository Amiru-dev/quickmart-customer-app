package com.sparkflow.quickmart.customer;

import android.app.Application;

import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;

public class QuickMartApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        PreferenceManager.init(this);
    }
}