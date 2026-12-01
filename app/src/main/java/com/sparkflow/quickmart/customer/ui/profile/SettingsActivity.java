package com.sparkflow.quickmart.customer.ui.profile;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.ActivitySettingsBinding;

public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ivBack.setOnClickListener(v -> onBackPressed());

        PreferenceManager pref = PreferenceManager.getInstance();

        // Dark mode
        binding.switchDarkMode.setChecked(pref.isDarkMode());
        binding.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            pref.setDarkMode(isChecked);
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        // Notifications toggle (save preference, actual FCM subscribe/unsubscribe would go here)
        binding.switchNotifications.setChecked(true);

        // Shake toggle
        binding.switchShake.setChecked(true);
    }
}