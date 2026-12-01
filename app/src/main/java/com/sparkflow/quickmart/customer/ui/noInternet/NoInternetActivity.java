package com.sparkflow.quickmart.customer.ui.noInternet;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.BounceInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.NetworkMonitor;
import com.sparkflow.quickmart.customer.databinding.ActivityNoInternetBinding;

public class NoInternetActivity extends AppCompatActivity {

    private ActivityNoInternetBinding binding;
    private boolean isFinishing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNoInternetBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        animateScreen();

        binding.btnRetry.setOnClickListener(v -> {
            if (NetworkMonitor.getInstance(this).isNetworkAvailable()) {
                safeFinish();
            } else {
                Toast.makeText(this, "Still no internet. Please check your connection.", Toast.LENGTH_SHORT).show();

                // Shake the no internet image
                Animation shake = AnimationUtils.loadAnimation(this, R.anim.bounce);
                binding.ivNoInternet.startAnimation(shake);
            }
        });

        NetworkMonitor.getInstance(this).getIsConnected().observe(this, isConnected -> {
            if (isConnected && !isFinishing) {
                safeFinish();
            }
        });
    }

    private void animateScreen() {
        // Fade in
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        fadeIn.setDuration(800);
        binding.getRoot().startAnimation(fadeIn);

        // Float animation for wifi icon
        TranslateAnimation floatAnim = new TranslateAnimation(
                TranslateAnimation.RELATIVE_TO_SELF, 0f,
                TranslateAnimation.RELATIVE_TO_SELF, 0f,
                TranslateAnimation.RELATIVE_TO_SELF, 0f,
                TranslateAnimation.RELATIVE_TO_SELF, -0.05f
        );
        floatAnim.setDuration(1500);
        floatAnim.setRepeatCount(Animation.INFINITE);
        floatAnim.setRepeatMode(Animation.REVERSE);
        floatAnim.setInterpolator(new BounceInterpolator());
        binding.ivNoInternet.startAnimation(floatAnim);
    }

    private void safeFinish() {
        if (isFinishing) return;
        isFinishing = true;

        binding.btnRetry.setEnabled(false);
        binding.btnRetry.setText("Reconnecting...");
        binding.tvStatus.setVisibility(android.view.View.VISIBLE);
        binding.tvStatus.setText("Connection detected, please wait...");

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (NetworkMonitor.getInstance(this).isNetworkAvailable()) {
                finish();
            } else {
                isFinishing = false;
                binding.btnRetry.setEnabled(true);
                binding.btnRetry.setText("Retry");
                binding.tvStatus.setText("Connection unstable. Please try again.");
                Toast.makeText(this, "Connection unstable. Please try again.", Toast.LENGTH_SHORT).show();
            }
        }, 3000);
    }

    @Override
    public void onBackPressed() {
        if (NetworkMonitor.getInstance(this).isNetworkAvailable()) {
            super.onBackPressed();
        } else {
            Toast.makeText(this, "Please connect to internet first", Toast.LENGTH_SHORT).show();
        }
    }
}