package com.sparkflow.quickmart.customer.ui.home;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognizerIntent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewpager2.widget.ViewPager2;

import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.FragmentHomeBinding;
import com.sparkflow.quickmart.customer.sensor.ShakeDetector;
import com.sparkflow.quickmart.customer.ui.notifications.NotificationsActivity;
import com.sparkflow.quickmart.customer.ui.product.ProductDetailActivity;
import com.sparkflow.quickmart.customer.ui.scanner.BarcodeScannerActivity;
import com.sparkflow.quickmart.customer.ui.search.SearchActivity;
import com.sparkflow.quickmart.customer.util.Constants;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private BannerAdapter bannerAdapter;
    private CategoryAdapter categoryAdapter;
    private FeaturedProductAdapter productAdapter;
    private final List<BannerResponse> banners = new ArrayList<>();
    private final List<CategoryResponse> categories = new ArrayList<>();
    private final List<ProductResponse> featuredProducts = new ArrayList<>();
    private Handler bannerHandler;
    private Runnable bannerRunnable;
    private SensorManager sensorManager;
    private ShakeDetector shakeDetector;

    private final ActivityResultLauncher<Intent> voiceSearchLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                    ArrayList<String> results = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (results != null && !results.isEmpty()) {
                        Intent intent = new Intent(getContext(), SearchActivity.class);
                        intent.putExtra("query", results.get(0));
                        startActivity(intent);
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupGreeting();
        setupRecyclerViews();
        setupClickListeners();
        setupShakeDetector();
        setupSwipeRefresh();
        loadData();
    }

    private void setupGreeting() {
        String firstName = PreferenceManager.getInstance().getFirstName();
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour < 12) greeting = "Good Morning ☀️";
        else if (hour < 17) greeting = "Good Afternoon 🌤️";
        else greeting = "Good Evening 🌙";

        binding.tvGreeting.setText(greeting);
        binding.tvUserName.setText(firstName.isEmpty() ? "Welcome!" : "Hi, " + firstName + "!");

        // Load profile image in header
        loadHeaderProfileImage();
    }

    private void loadHeaderProfileImage() {
        long userId = PreferenceManager.getInstance().getUserId();
        if (userId == -1) return;

        ApiClient.getApiService().getUser(userId).enqueue(new Callback<ApiResponse<UserResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<UserResponse>> call, Response<ApiResponse<UserResponse>> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && binding != null && getContext() != null) {
                    UserResponse user = response.body().getData();
                    if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
                        PreferenceManager.getInstance().setProfileImageUrl(user.getProfileImageUrl());
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<UserResponse>> call, Throwable t) {
            }
        });
    }

    private void setupRecyclerViews() {
        // Banner
        bannerAdapter = new BannerAdapter(banners);
        binding.vpBanners.setAdapter(bannerAdapter);
        setupBannerAutoScroll();

        // Categories - 2 rows horizontal grid
        categoryAdapter = new CategoryAdapter(categories, category -> {
            Intent intent = new Intent(getContext(), SearchActivity.class);
            intent.putExtra(Constants.EXTRA_CATEGORY_ID, category.getId());
            intent.putExtra(Constants.EXTRA_CATEGORY_NAME, category.getName());
            startActivity(intent);
        });
        binding.rvCategories.setLayoutManager(new GridLayoutManager(getContext(), 2, GridLayoutManager.HORIZONTAL, false));
        binding.rvCategories.setAdapter(categoryAdapter);

        // Featured Products
        productAdapter = new FeaturedProductAdapter(featuredProducts, product -> {
            Intent intent = new Intent(getContext(), ProductDetailActivity.class);
            intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.getId());
            startActivity(intent);
            requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        binding.rvFeaturedProducts.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvFeaturedProducts.setAdapter(productAdapter);
    }

    private void setupClickListeners() {
        // Search bar
        binding.searchBar.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), SearchActivity.class));
            requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        // Voice search
        binding.ivVoiceSearch.setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a product name...");
            try {
                voiceSearchLauncher.launch(intent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Voice search not supported", Toast.LENGTH_SHORT).show();
            }
        });

        // Barcode scanner
        binding.ivBarcode.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), BarcodeScannerActivity.class));
        });

        // Notifications
        binding.ivNotification.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), NotificationsActivity.class));
            requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        binding.tvSeeAllCategories.setOnClickListener(v -> {
            if (getActivity() != null) {
                com.google.android.material.bottomnavigation.BottomNavigationView bottomNav =
                        getActivity().findViewById(R.id.bottomNav);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(R.id.nav_categories);
                }
            }
        });

        binding.tvSeeAllProducts.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), SearchActivity.class);
            intent.putExtra("showAll", true);
            startActivity(intent);
            requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    private void setupShakeDetector() {
        if (getActivity() == null) return;
        sensorManager = (SensorManager) requireActivity().getSystemService(getContext().SENSOR_SERVICE);
        shakeDetector = new ShakeDetector();
        shakeDetector.setOnShakeListener(() -> {
            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Refreshing...", Toast.LENGTH_SHORT).show();
                    loadData();
                });
            }
        });

        Sensor accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (accelerometer != null) {
            sensorManager.registerListener(shakeDetector, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primary, R.color.accent);
        binding.swipeRefresh.setOnRefreshListener(this::loadData);
    }

    private void setupBannerAutoScroll() {
        bannerHandler = new Handler(Looper.getMainLooper());
        bannerRunnable = () -> {
            if (banners.size() > 0) {
                int current = binding.vpBanners.getCurrentItem();
                int next = (current + 1) % banners.size();
                binding.vpBanners.setCurrentItem(next, true);
            }
            bannerHandler.postDelayed(bannerRunnable, 4000);
        };

        binding.vpBanners.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateBannerIndicator(position);
            }
        });
    }

    private void updateBannerIndicator(int position) {
        binding.bannerIndicator.removeAllViews();
        for (int i = 0; i < banners.size(); i++) {
            View dot = new View(getContext());
            int size = (i == position) ? 10 : 8;
            android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                    dpToPx(size), dpToPx(size));
            params.setMargins(dpToPx(3), 0, dpToPx(3), 0);
            dot.setLayoutParams(params);
            dot.setBackgroundResource(R.drawable.circle_background);
            if (i == position) {
                dot.getBackground().setTint(getResources().getColor(R.color.primary, null));
            } else {
                dot.getBackground().setTint(getResources().getColor(R.color.divider, null));
            }
            binding.bannerIndicator.addView(dot);
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void loadData() {
        loadBanners();
        loadCategories();
        loadFeaturedProducts();
    }

    private void loadBanners() {
        ApiClient.getApiService().getBanners().enqueue(new Callback<ApiResponse<List<BannerResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<BannerResponse>>> call, Response<ApiResponse<List<BannerResponse>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    banners.clear();
                    banners.addAll(response.body().getData());
                    bannerAdapter.notifyDataSetChanged();
                    updateBannerIndicator(0);
                    bannerHandler.removeCallbacks(bannerRunnable);
                    bannerHandler.postDelayed(bannerRunnable, 4000);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<BannerResponse>>> call, Throwable t) {
            }
        });
    }

    private void loadCategories() {
        ApiClient.getApiService().getCategories().enqueue(new Callback<ApiResponse<List<CategoryResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<CategoryResponse>>> call, Response<ApiResponse<List<CategoryResponse>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    categories.clear();
                    categories.addAll(response.body().getData());
                    categoryAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<CategoryResponse>>> call, Throwable t) {
            }
        });
    }

    private void loadFeaturedProducts() {
        ApiClient.getApiService().getFeaturedProducts().enqueue(new Callback<ApiResponse<List<ProductResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ProductResponse>>> call, Response<ApiResponse<List<ProductResponse>>> response) {
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    featuredProducts.clear();
                    featuredProducts.addAll(response.body().getData());
                    productAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ProductResponse>>> call, Throwable t) {
                binding.swipeRefresh.setRefreshing(false);
            }
        });
    }

    @Override
    public void onPause() {
        super.onPause();
        if (bannerHandler != null) bannerHandler.removeCallbacks(bannerRunnable);
        if (sensorManager != null && shakeDetector != null)
            sensorManager.unregisterListener(shakeDetector);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (bannerHandler != null) bannerHandler.postDelayed(bannerRunnable, 4000);
        if (sensorManager != null && shakeDetector != null) {
            Sensor accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel != null)
                sensorManager.registerListener(shakeDetector, accel, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Stop all handlers and listeners
        if (bannerHandler != null && bannerRunnable != null) {
            bannerHandler.removeCallbacks(bannerRunnable);
            bannerHandler.removeCallbacksAndMessages(null);
        }
        if (sensorManager != null && shakeDetector != null) {
            sensorManager.unregisterListener(shakeDetector);
        }
        binding = null;
    }
}