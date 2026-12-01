package com.sparkflow.quickmart.customer.ui.main;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.firebase.messaging.FirebaseMessaging;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.NetworkMonitor;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.ActivityMainBinding;
import com.sparkflow.quickmart.customer.sensor.LightSensorManager;
import com.sparkflow.quickmart.customer.sensor.ProximitySensorManager;
import com.sparkflow.quickmart.customer.ui.cart.CartFragment;
import com.sparkflow.quickmart.customer.ui.category.CategoryFragment;
import com.sparkflow.quickmart.customer.ui.home.HomeFragment;
import com.sparkflow.quickmart.customer.ui.noInternet.NoInternetActivity;
import com.sparkflow.quickmart.customer.ui.orders.OrdersFragment;
import com.sparkflow.quickmart.customer.ui.profile.ProfileFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private SensorManager sensorManager;
    private ProximitySensorManager proximitySensorManager;
    private LightSensorManager lightSensorManager;
    private boolean noInternetShowing = false;

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    this::handlePermissionResults
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        requestAllRuntimePermissions();

        setupBottomNavigation();
        setupSensors();
        setupNetworkMonitor();
        setupFCMToken();

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }
    }

    private void requestAllRuntimePermissions() {
        List<String> permissionsNeeded = new ArrayList<>();

        // ── Location ──
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }

        // ── Camera ──
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.CAMERA);
        }

        // ── Phone ──
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.CALL_PHONE);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.READ_PHONE_STATE);
        }

        // ── SMS ──
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.RECEIVE_SMS);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.READ_SMS);
        }

        // ── Microphone ──
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.RECORD_AUDIO);
        }

        // ── Notifications (API 33+) ──
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS);
            }
        }

        // ── Media Images (API 33+) ──
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.READ_MEDIA_IMAGES);
            }
        }

        // ── Launch the request if any permissions are missing ──
        if (!permissionsNeeded.isEmpty()) {
            permissionLauncher.launch(
                    permissionsNeeded.toArray(new String[0])
            );
        }
    }

    private void handlePermissionResults(Map<String, Boolean> results) {
        List<String> denied = new ArrayList<>();
        List<String> permanentlyDenied = new ArrayList<>();

        for (Map.Entry<String, Boolean> entry : results.entrySet()) {
            if (!entry.getValue()) {
                if (!ActivityCompat.shouldShowRequestPermissionRationale(this, entry.getKey())) {
                    permanentlyDenied.add(entry.getKey());
                } else {
                    denied.add(entry.getKey());
                }
            }
        }

        if (!denied.isEmpty()) {
            Toast.makeText(this,
                    "Some permissions were denied. Certain features may not work.", Toast.LENGTH_LONG).show();
        }

        if (!permanentlyDenied.isEmpty()) {
            Toast.makeText(this,
                    "Some permissions were permanently denied. Please enable them in Settings.", Toast.LENGTH_LONG).show();
        }
    }

    private void setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (id == R.id.nav_categories) {
                fragment = new CategoryFragment();
            } else if (id == R.id.nav_cart) {
                fragment = new CartFragment();
            } else if (id == R.id.nav_orders) {
                fragment = new OrdersFragment();
            } else if (id == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
            }
            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    private void setupSensors() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        Sensor proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        if (proximitySensor != null) {
            proximitySensorManager = new ProximitySensorManager(getWindow());
            sensorManager.registerListener(proximitySensorManager, proximitySensor,
                    SensorManager.SENSOR_DELAY_NORMAL);
        }

        Sensor lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        if (lightSensor != null) {
            lightSensorManager = new LightSensorManager();
            sensorManager.registerListener(lightSensorManager, lightSensor,
                    SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    private void setupNetworkMonitor() {
        NetworkMonitor.getInstance(this).getIsConnected().observe(this, isConnected -> {
            if (!isConnected && !noInternetShowing) {
                noInternetShowing = true;
                startActivity(new Intent(this, NoInternetActivity.class));
            } else if (isConnected) {
                noInternetShowing = false;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        noInternetShowing = false;

        if (sensorManager != null) {
            Sensor proximity = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
            Sensor light = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
            if (proximity != null && proximitySensorManager != null)
                sensorManager.registerListener(proximitySensorManager, proximity,
                        SensorManager.SENSOR_DELAY_NORMAL);
            if (light != null && lightSensorManager != null)
                sensorManager.registerListener(lightSensorManager, light,
                        SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            if (proximitySensorManager != null)
                sensorManager.unregisterListener(proximitySensorManager);
            if (lightSensorManager != null)
                sensorManager.unregisterListener(lightSensorManager);
        }
    }

    private void setupFCMToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String token = task.getResult();
                        PreferenceManager.getInstance().setFcmToken(token);
                    }
                });
    }
}