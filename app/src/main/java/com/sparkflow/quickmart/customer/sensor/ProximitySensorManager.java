package com.sparkflow.quickmart.customer.sensor;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.view.Window;
import android.view.WindowManager;

public class ProximitySensorManager implements SensorEventListener {

    private final Window window;

    public ProximitySensorManager(Window window) {
        this.window = window;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_PROXIMITY) return;

        float distance = event.values[0];

        if (distance < event.sensor.getMaximumRange()) {
            // Object is near - dim screen
            WindowManager.LayoutParams params = window.getAttributes();
            params.screenBrightness = 0.01f;
            window.setAttributes(params);
        } else {
            // Object is far - restore brightness
            WindowManager.LayoutParams params = window.getAttributes();
            params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            window.setAttributes(params);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}