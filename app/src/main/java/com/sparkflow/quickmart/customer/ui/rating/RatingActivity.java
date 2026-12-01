package com.sparkflow.quickmart.customer.ui.rating;

import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.ActivityRatingBinding;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RatingActivity extends AppCompatActivity {

    private ActivityRatingBinding binding;
    private int selectedRating = 0;
    private ImageView[] stars;
    private long targetId; // productId or riderId
    private long orderId;
    private String ratingType; // "product" or "rider"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRatingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        targetId = getIntent().getLongExtra("targetId", -1);
        orderId = getIntent().getLongExtra("orderId", -1);
        ratingType = getIntent().getStringExtra("type"); // "product" or "rider"
        String itemName = getIntent().getStringExtra("itemName");

        if (targetId == -1 || orderId == -1) {
            finish();
            return;
        }

        binding.tvItemName.setText(itemName != null ? itemName : "");
        binding.ivBack.setOnClickListener(v -> onBackPressed());

        stars = new ImageView[]{
                binding.star1, binding.star2, binding.star3,
                binding.star4, binding.star5
        };

        setupStarListeners();

        binding.btnSubmit.setOnClickListener(v -> submitRating());
    }

    private void setupStarListeners() {
        for (int i = 0; i < stars.length; i++) {
            final int rating = i + 1;
            stars[i].setOnClickListener(v -> {
                selectedRating = rating;
                updateStars(rating);
                v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            });
        }
    }

    private void updateStars(int rating) {
        String[] labels = {"", "Poor 😞", "Fair 😐", "Good 🙂", "Very Good 😊", "Excellent 🤩"};
        binding.tvRatingText.setText(labels[rating]);

        for (int i = 0; i < stars.length; i++) {
            if (i < rating) {
                stars[i].setColorFilter(getResources().getColor(R.color.star_filled, null));
            } else {
                stars[i].setColorFilter(getResources().getColor(R.color.star_empty, null));
            }
        }
    }

    private void submitRating() {
        if (selectedRating == 0) {
            Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSubmit.setEnabled(false);

        String review = binding.etReview.getText() != null ? binding.etReview.getText().toString().trim() : "";
        long userId = PreferenceManager.getInstance().getUserId();
        AddRatingRequest request = new AddRatingRequest(orderId, selectedRating, review);

        Callback<ApiResponse<Void>> callback = new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnSubmit.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(RatingActivity.this, "Thank you for your rating! ⭐", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    String msg = (response.body() != null) ? response.body().getMessage() : "Failed to submit rating";
                    Toast.makeText(RatingActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnSubmit.setEnabled(true);
                Toast.makeText(RatingActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        };

        if ("rider".equals(ratingType)) {
            ApiClient.getApiService().rateRider(targetId, userId, request).enqueue(callback);
        } else {
            ApiClient.getApiService().rateProduct(targetId, userId, request).enqueue(callback);
        }
    }
}