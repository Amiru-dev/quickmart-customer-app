package com.sparkflow.quickmart.customer.sensor;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.widget.ImageView;

public class GyroscopeManager implements SensorEventListener {

    private ImageView targetView;

    public GyroscopeManager(ImageView targetView) {
        this.targetView = targetView;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_GYROSCOPE || targetView == null) return;

        float x = event.values[0];
        float y = event.values[1];

        // Apply subtle rotation effect for 3D feel
        targetView.setRotationX(y * 3);
        targetView.setRotationY(-x * 3);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}