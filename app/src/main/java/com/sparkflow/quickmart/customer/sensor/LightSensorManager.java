package com.sparkflow.quickmart.customer.sensor;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;

import androidx.appcompat.app.AppCompatDelegate;

import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;

public class LightSensorManager implements SensorEventListener {

    private static final float DARK_THRESHOLD = 50f;
    private static final float BRIGHT_THRESHOLD = 200f;
    private boolean isDark = false;

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_LIGHT) return;

        float lux = event.values[0];

        if (lux < DARK_THRESHOLD && !isDark) {
            isDark = true;
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            PreferenceManager.getInstance().setDarkMode(true);
        } else if (lux > BRIGHT_THRESHOLD && isDark) {
            isDark = false;
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            PreferenceManager.getInstance().setDarkMode(false);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}