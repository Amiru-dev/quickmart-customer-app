package com.sparkflow.quickmart.customer.util;

import android.os.SystemClock;
import android.view.View;

public abstract class DebounceClickListener implements View.OnClickListener {

    private static final long MIN_CLICK_INTERVAL = 1000; // 1 second
    private long lastClickTime = 0;

    @Override
    public void onClick(View v) {
        long currentTime = SystemClock.elapsedRealtime();
        if (currentTime - lastClickTime < MIN_CLICK_INTERVAL) {
            return; // Too fast, ignore
        }
        lastClickTime = currentTime;
        onDebouncedClick(v);
    }

    public abstract void onDebouncedClick(View v);
}