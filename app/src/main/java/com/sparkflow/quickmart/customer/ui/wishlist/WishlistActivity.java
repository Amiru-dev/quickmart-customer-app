package com.sparkflow.quickmart.customer.ui.wishlist;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.BounceInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.FragmentWishlistBinding;
import com.sparkflow.quickmart.customer.ui.product.ProductDetailActivity;
import com.sparkflow.quickmart.customer.ui.search.SearchActivity;
import com.sparkflow.quickmart.customer.util.Constants;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WishlistActivity extends AppCompatActivity {

    private FragmentWishlistBinding binding;
    private WishlistAdapter adapter;
    private final List<ProductResponse> wishlistItems = new ArrayList<>();
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = FragmentWishlistBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userId = PreferenceManager.getInstance().getUserId();
        binding.ivBack.setOnClickListener(v -> onBackPressed());

        adapter = new WishlistAdapter(wishlistItems, new WishlistAdapter.WishlistListener() {
            @Override
            public void onProductClick(ProductResponse product) {
                Intent intent = new Intent(WishlistActivity.this, ProductDetailActivity.class);
                intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.getId());
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }

            @Override
            public void onRemoveClick(ProductResponse product, int position) {
                removeFromWishlist(product, position);
            }

            @Override
            public void onAddToCartClick(ProductResponse product) {
                addToCart(product);
            }
        });

        binding.rvWishlist.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvWishlist.setAdapter(adapter);

        // Empty state buttons
        binding.btnDiscover.setOnClickListener(v -> {
            Intent intent = new Intent(this, SearchActivity.class);
            intent.putExtra("showAll", true);
            startActivity(intent);
        });

        binding.tvBrowseProducts.setOnClickListener(v -> {
            Intent intent = new Intent(this, SearchActivity.class);
            intent.putExtra("showAll", true);
            startActivity(intent);
        });

        loadWishlist();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadWishlist();
    }

    private void loadWishlist() {
        if (userId == -1) return;

        binding.progressBar.setVisibility(View.VISIBLE);

        ApiClient.getApiService().getWishlist(userId).enqueue(new Callback<ApiResponse<List<ProductResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ProductResponse>>> call, Response<ApiResponse<List<ProductResponse>>> response) {
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    wishlistItems.clear();
                    wishlistItems.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                    updateUI();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ProductResponse>>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void updateUI() {
        if (wishlistItems.isEmpty()) {
            binding.rvWishlist.setVisibility(View.GONE);
            binding.emptyLayout.setVisibility(View.VISIBLE);
            binding.tvCount.setVisibility(View.GONE);
            animateEmptyState();
        } else {
            binding.rvWishlist.setVisibility(View.VISIBLE);
            binding.emptyLayout.setVisibility(View.GONE);
            binding.tvCount.setVisibility(View.VISIBLE);
            binding.tvCount.setText(wishlistItems.size() + " item" + (wishlistItems.size() != 1 ? "s" : ""));
        }
    }

    private void animateEmptyState() {
        // Fade in
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        fadeIn.setDuration(800);
        binding.emptyLayout.startAnimation(fadeIn);

        // Float animation for heart illustration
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
        binding.ivEmptyWishlist.startAnimation(floatAnim);

        // Pulse animation for button
        Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up);
        scaleUp.setStartOffset(500);
        binding.btnDiscover.startAnimation(scaleUp);
    }

    private void removeFromWishlist(ProductResponse product, int position) {
        ApiClient.getApiService().removeFromWishlist(userId, product.getId()).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    wishlistItems.remove(position);
                    adapter.notifyItemRemoved(position);
                    adapter.notifyItemRangeChanged(position, wishlistItems.size());
                    updateUI();
                    Toast.makeText(WishlistActivity.this, "Removed from wishlist", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
            }
        });
    }

    private void addToCart(ProductResponse product) {
        AddCartItemRequest request = new AddCartItemRequest(product.getId(), 1);
        ApiClient.getApiService().addToCart(userId, request).enqueue(new Callback<ApiResponse<CartResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<CartResponse>> call, Response<ApiResponse<CartResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(WishlistActivity.this, product.getName() + " added to cart!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CartResponse>> call, Throwable t) {
            }
        });
    }
}