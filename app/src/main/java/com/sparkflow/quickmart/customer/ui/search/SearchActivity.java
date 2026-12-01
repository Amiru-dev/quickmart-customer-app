package com.sparkflow.quickmart.customer.ui.search;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.BounceInterpolator;
import android.view.animation.TranslateAnimation;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.databinding.ActivitySearchBinding;
import com.sparkflow.quickmart.customer.ui.home.FeaturedProductAdapter;
import com.sparkflow.quickmart.customer.ui.product.ProductDetailActivity;
import com.sparkflow.quickmart.customer.util.Constants;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {

    private ActivitySearchBinding binding;
    private FeaturedProductAdapter adapter;
    private final List<ProductResponse> products = new ArrayList<>();
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;
    private String lastSearchQuery = "";
    private boolean skipTextWatcher = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new FeaturedProductAdapter(products, product -> {
            Intent intent = new Intent(this, ProductDetailActivity.class);
            intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.getId());
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        binding.rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvProducts.setAdapter(adapter);

        binding.ivBack.setOnClickListener(v -> onBackPressed());

        // Browse all button in empty state
        binding.btnBrowseAll.setOnClickListener(v -> {
            // Set flag to skip TextWatcher
            skipTextWatcher = true;
            binding.etSearch.setText("");
            skipTextWatcher = false;

            // Hide keyboard
            hideKeyboard();

            // Load all products
            loadAllProducts();
        });

        // Check intent extras
        long categoryId = getIntent().getLongExtra(Constants.EXTRA_CATEGORY_ID, -1);
        String query = getIntent().getStringExtra("query");
        boolean showAll = getIntent().getBooleanExtra("showAll", false);

        if (categoryId != -1) {
            String categoryName = getIntent().getStringExtra(Constants.EXTRA_CATEGORY_NAME);
            skipTextWatcher = true;
            binding.etSearch.setText(categoryName);
            skipTextWatcher = false;
            loadByCategory(categoryId);
        } else if (query != null && !query.isEmpty()) {
            skipTextWatcher = true;
            binding.etSearch.setText(query);
            skipTextWatcher = false;
            lastSearchQuery = query;
            searchProducts(query);
        } else if (showAll) {
            loadAllProducts();
        }

        // Live search with TextWatcher
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Skip if programmatically changing text
                if (skipTextWatcher) return;

                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);

                searchRunnable = () -> {
                    String text = s.toString().trim();
                    if (text.length() >= 2) {
                        lastSearchQuery = text;
                        searchProducts(text);
                    } else if (text.isEmpty()) {
                        products.clear();
                        adapter.notifyDataSetChanged();
                        showInitialState();
                    }
                };
                searchHandler.postDelayed(searchRunnable, 500);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Search action on keyboard
        binding.etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String text = binding.etSearch.getText().toString().trim();
                if (!text.isEmpty()) {
                    lastSearchQuery = text;
                    searchProducts(text);
                    hideKeyboard();
                }
                return true;
            }
            return false;
        });

        binding.etSearch.requestFocus();
    }

    private void searchProducts(String query) {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyLayout.setVisibility(View.GONE);
        binding.rvProducts.setVisibility(View.GONE);

        ApiClient.getApiService().searchProducts(query).enqueue(new Callback<ApiResponse<List<ProductResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ProductResponse>>> call, Response<ApiResponse<List<ProductResponse>>> response) {
                if (isFinishing() || isDestroyed()) return;
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    products.clear();
                    products.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                    updateResultUI();
                } else {
                    showEmptyState();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ProductResponse>>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void loadByCategory(long categoryId) {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyLayout.setVisibility(View.GONE);
        binding.rvProducts.setVisibility(View.GONE);

        ApiClient.getApiService().getProductsByCategory(categoryId).enqueue(new Callback<ApiResponse<List<ProductResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ProductResponse>>> call, Response<ApiResponse<List<ProductResponse>>> response) {
                if (isFinishing() || isDestroyed()) return;
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    products.clear();
                    products.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                    updateResultUI();
                } else {
                    showEmptyState();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ProductResponse>>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void loadAllProducts() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyLayout.setVisibility(View.GONE);
        binding.rvProducts.setVisibility(View.GONE);
        binding.tvResultCount.setVisibility(View.GONE);

        ApiClient.getApiService().getAllProducts().enqueue(new Callback<ApiResponse<List<ProductResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ProductResponse>>> call, Response<ApiResponse<List<ProductResponse>>> response) {
                if (isFinishing() || isDestroyed()) return;
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    products.clear();
                    products.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                    updateResultUI();
                } else {
                    showEmptyState();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ProductResponse>>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void updateResultUI() {
        if (products.isEmpty()) {
            showEmptyState();
        } else {
            binding.rvProducts.setVisibility(View.VISIBLE);
            binding.emptyLayout.setVisibility(View.GONE);
            binding.tvResultCount.setVisibility(View.VISIBLE);
            binding.tvResultCount.setText(products.size() + " product" + (products.size() != 1 ? "s" : "") + " found");

            // Animate products appearing
            Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
            binding.rvProducts.startAnimation(fadeIn);
        }
    }

    private void showEmptyState() {
        binding.rvProducts.setVisibility(View.GONE);
        binding.tvResultCount.setVisibility(View.GONE);
        binding.emptyLayout.setVisibility(View.VISIBLE);

        if (!lastSearchQuery.isEmpty()) {
            binding.tvEmptyTitle.setText("No results for \"" + lastSearchQuery + "\"");
            binding.tvEmptyMessage.setText("We couldn't find any products\nmatching your search");
        } else {
            binding.tvEmptyTitle.setText("No products found");
            binding.tvEmptyMessage.setText("Try searching for something else");
        }

        animateEmptyState();
    }

    private void showInitialState() {
        binding.rvProducts.setVisibility(View.GONE);
        binding.emptyLayout.setVisibility(View.GONE);
        binding.tvResultCount.setVisibility(View.GONE);
    }

    private void animateEmptyState() {
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        fadeIn.setDuration(800);
        binding.emptyLayout.startAnimation(fadeIn);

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
        binding.ivEmptySearch.startAnimation(floatAnim);

        Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up);
        scaleUp.setStartOffset(500);
        binding.btnBrowseAll.startAnimation(scaleUp);

        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        slideUp.setStartOffset(300);
        binding.tvSearchTip.startAnimation(slideUp);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && binding.etSearch.getWindowToken() != null) {
            imm.hideSoftInputFromWindow(binding.etSearch.getWindowToken(), 0);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (searchRunnable != null) {
            searchHandler.removeCallbacks(searchRunnable);
        }
        searchHandler.removeCallbacksAndMessages(null);
    }
}