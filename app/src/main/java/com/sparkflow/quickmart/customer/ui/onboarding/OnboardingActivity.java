package com.sparkflow.quickmart.customer.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.ActivityOnboardingBinding;
import com.sparkflow.quickmart.customer.ui.auth.LoginActivity;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ActivityOnboardingBinding binding;
    private OnboardingAdapter adapter;
    private final List<OnboardingItem> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupOnboardingItems();
        setupViewPager();
        setupIndicators();
        setCurrentIndicator(0);

        binding.tvSkip.setOnClickListener(v -> showTermsDialog());

        binding.btnNext.setOnClickListener(v -> {
            int current = binding.viewPager.getCurrentItem();
            if (current < items.size() - 1) {
                binding.viewPager.setCurrentItem(current + 1);
            } else {
                showTermsDialog();
            }
        });
    }

    private void setupOnboardingItems() {
        items.add(new OnboardingItem(R.drawable.ic_onboarding_browse,
                getString(R.string.onboarding_title_1),
                getString(R.string.onboarding_desc_1)));

        items.add(new OnboardingItem(R.drawable.ic_onboarding_order,
                getString(R.string.onboarding_title_2),
                getString(R.string.onboarding_desc_2)));

        items.add(new OnboardingItem(R.drawable.ic_onboarding_track,
                getString(R.string.onboarding_title_3),
                getString(R.string.onboarding_desc_3)));

        items.add(new OnboardingItem(R.drawable.ic_onboarding_delivery,
                getString(R.string.onboarding_title_4),
                getString(R.string.onboarding_desc_4)));
    }

    private void setupViewPager() {
        adapter = new OnboardingAdapter(items);
        binding.viewPager.setAdapter(adapter);

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                setCurrentIndicator(position);
                binding.btnNext.setText(position == items.size() - 1 ? getString(R.string.get_started) : getString(R.string.next));
            }
        });
    }

    private void setupIndicators() {
        ImageView[] indicators = new ImageView[items.size()];
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 0, 8, 0);

        for (int i = 0; i < indicators.length; i++) {
            indicators[i] = new ImageView(this);
            indicators[i].setImageDrawable(ContextCompat.getDrawable(this, R.drawable.circle_background));
            indicators[i].setLayoutParams(params);
            indicators[i].setScaleX(0.6f);
            indicators[i].setScaleY(0.6f);
            binding.indicatorLayout.addView(indicators[i]);
        }
    }

    private void setCurrentIndicator(int position) {
        int count = binding.indicatorLayout.getChildCount();
        for (int i = 0; i < count; i++) {
            ImageView indicator = (ImageView) binding.indicatorLayout.getChildAt(i);
            if (i == position) {
                indicator.setColorFilter(ContextCompat.getColor(this, R.color.primary));
                indicator.setScaleX(1.0f);
                indicator.setScaleY(1.0f);
            } else {
                indicator.setColorFilter(ContextCompat.getColor(this, R.color.divider));
                indicator.setScaleX(0.6f);
                indicator.setScaleY(0.6f);
            }
        }
    }

    private void showTermsDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.terms_title))
                .setMessage(getString(R.string.terms_text))
                .setPositiveButton(getString(R.string.i_agree), (dialog, which) -> {
                    PreferenceManager.getInstance().setFirstLaunch(false);
                    PreferenceManager.getInstance().setTermsAccepted(true);
                    startActivity(new Intent(OnboardingActivity.this, LoginActivity.class));
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                    finish();
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .setCancelable(false)
                .show();
    }
}