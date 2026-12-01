package com.sparkflow.quickmart.customer.ui.product;

import android.content.Intent;
import android.graphics.Paint;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Toast;
import android.net.Uri;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.ActivityProductDetailBinding;
import com.sparkflow.quickmart.customer.sensor.GyroscopeManager;
import com.sparkflow.quickmart.customer.util.Constants;
import com.sparkflow.quickmart.customer.util.DebounceClickListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {

    private ActivityProductDetailBinding binding;
    private long productId;
    private ProductResponse currentProduct;
    private SensorManager sensorManager;
    private GyroscopeManager gyroscopeManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        productId = getIntent().getLongExtra(Constants.EXTRA_PRODUCT_ID, -1);
        if (productId == -1) {
            finish();
            return;
        }

        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());
        setupGyroscope();
        loadProduct();
    }

    private void loadProduct() {
        binding.progressBar.setVisibility(View.VISIBLE);
        long userId = PreferenceManager.getInstance().getUserId();

        ApiClient.getApiService().getProduct(productId, userId).enqueue(new Callback<ApiResponse<ProductResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<ProductResponse>> call, Response<ApiResponse<ProductResponse>> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    currentProduct = response.body().getData();
                    displayProduct(currentProduct);
                    loadReviews();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ProductResponse>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(ProductDetailActivity.this, "Failed to load product", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayProduct(ProductResponse product) {
        binding.tvProductName.setText(product.getName());
        binding.tvPrice.setText(String.format(Locale.getDefault(), "LKR %.2f", product.getEffectivePrice()));
        binding.tvRating.setText(String.format(Locale.getDefault(), "%.1f", product.getAverageRating()));
        binding.tvReviewCount.setText("(" + product.getTotalRatings() + " reviews)");
        binding.tvDescription.setText(product.getDescription() != null ? product.getDescription() : "No description available");
        binding.tvUnit.setText("Unit: " + product.getUnit());
        binding.tvCategory.setText("Category: " + product.getCategoryName());

        // Discount
        if (product.hasDiscount()) {
            binding.tvOriginalPrice.setVisibility(View.VISIBLE);
            binding.tvOriginalPrice.setText(String.format(Locale.getDefault(), "LKR %.2f", product.getPrice()));
            binding.tvOriginalPrice.setPaintFlags(binding.tvOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            binding.tvDiscount.setVisibility(View.VISIBLE);
            binding.tvDiscount.setText(product.getDiscountPercentage() + "% OFF");
        }

        // Stock
        if (product.getStockQuantity() > 0) {
            binding.tvStock.setText("In Stock (" + product.getStockQuantity() + ")");
            binding.tvStock.setTextColor(getResources().getColor(R.color.success, null));
            binding.btnAddToCart.setEnabled(true);
        } else {
            binding.tvStock.setText("Out of Stock");
            binding.tvStock.setTextColor(getResources().getColor(R.color.error, null));
            binding.btnAddToCart.setEnabled(false);
            binding.btnAddToCart.setText("Out of Stock");
        }

        // Image
        if (product.getImageUrl() != null) {
            Glide.with(this).load(product.getImageUrl()).placeholder(R.color.background).into(binding.ivProductImage);
        }

        // Wishlist
        if (Boolean.TRUE.equals(product.getInWishlist())) {
            binding.btnWishlist.setColorFilter(getResources().getColor(R.color.error, null));
        }

        // Buttons
        binding.btnAddToCart.setOnClickListener(new DebounceClickListener() {
            @Override
            public void onDebouncedClick(View v) {
                v.startAnimation(AnimationUtils.loadAnimation(ProductDetailActivity.this, R.anim.bounce));
                addToCart();
            }
        });

        binding.btnWishlist.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.scale_up));
            toggleWishlist();
        });

        // Video
        if (product.getVideoUrl() != null && !product.getVideoUrl().isEmpty()) {
            binding.btnWatchVideo.setVisibility(View.VISIBLE);
            binding.btnWatchVideo.setOnClickListener(v -> {
                Intent videoIntent = new Intent(Intent.ACTION_VIEW);
                videoIntent.setDataAndType(Uri.parse(product.getVideoUrl()), "video/*");
                try {
                    startActivity(videoIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "No video player found", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void setupVideo(String videoUrl) {
        if (videoUrl == null || videoUrl.isEmpty()) return;

        // Show video section
        // Add a PlayerView in the layout and initialize ExoPlayer
        // For now, add a "Watch Video" button that opens video in fullscreen

        // You can add this button in activity_product_detail.xml
        // after the description section
    }

    private void addToCart() {
        long userId = PreferenceManager.getInstance().getUserId();
        AddCartItemRequest request = new AddCartItemRequest(productId, 1);

        ApiClient.getApiService().addToCart(userId, request).enqueue(new Callback<ApiResponse<CartResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<CartResponse>> call, Response<ApiResponse<CartResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(ProductDetailActivity.this, "Added to cart!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProductDetailActivity.this, "Failed to add", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CartResponse>> call, Throwable t) {
                Toast.makeText(ProductDetailActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleWishlist() {
        long userId = PreferenceManager.getInstance().getUserId();
        ApiClient.getApiService().addToWishlist(userId, productId).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    binding.btnWishlist.setColorFilter(getResources().getColor(R.color.error, null));
                    Toast.makeText(ProductDetailActivity.this, "Added to wishlist", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
            }
        });
    }

    private void loadReviews() {
        ApiClient.getApiService().getProductRatings(productId).enqueue(new Callback<ApiResponse<List<RatingResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<RatingResponse>>> call, Response<ApiResponse<List<RatingResponse>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<RatingResponse> reviews = response.body().getData();
                    if (reviews != null && !reviews.isEmpty()) {
                        ReviewAdapter reviewAdapter = new ReviewAdapter(reviews);
                        binding.rvReviews.setLayoutManager(new LinearLayoutManager(ProductDetailActivity.this));
                        binding.rvReviews.setAdapter(reviewAdapter);
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<RatingResponse>>> call, Throwable t) {
            }
        });
    }

    private void setupGyroscope() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        Sensor gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        if (gyroscope != null) {
            gyroscopeManager = new GyroscopeManager(binding.ivProductImage);
            sensorManager.registerListener(gyroscopeManager, gyroscope, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null && gyroscopeManager != null) {
            sensorManager.unregisterListener(gyroscopeManager);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && gyroscopeManager != null) {
            Sensor gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
            if (gyro != null)
                sensorManager.registerListener(gyroscopeManager, gyro, SensorManager.SENSOR_DELAY_GAME);
        }
    }
}