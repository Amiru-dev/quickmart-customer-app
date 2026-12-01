package com.sparkflow.quickmart.customer.ui.home;

import android.graphics.Paint;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FeaturedProductAdapter extends RecyclerView.Adapter<FeaturedProductAdapter.ViewHolder> {

    private final List<ProductResponse> products;
    private final OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(ProductResponse product);
    }

    public FeaturedProductAdapter(List<ProductResponse> products, OnProductClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductResponse product = products.get(position);

        holder.tvName.setText(product.getName());
        holder.tvPrice.setText(String.format(Locale.getDefault(), "LKR %.2f", product.getEffectivePrice()));
        holder.tvRating.setText(String.format(Locale.getDefault(), "%.1f (%d)", product.getAverageRating(), product.getTotalRatings()));

        // Discount
        if (product.hasDiscount()) {
            holder.tvDiscount.setVisibility(View.VISIBLE);
            holder.tvDiscount.setText(product.getDiscountPercentage() + "% OFF");
            holder.tvOriginalPrice.setVisibility(View.VISIBLE);
            holder.tvOriginalPrice.setText(String.format(Locale.getDefault(), "LKR %.2f", product.getPrice()));
            holder.tvOriginalPrice.setPaintFlags(holder.tvOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvDiscount.setVisibility(View.GONE);
            holder.tvOriginalPrice.setVisibility(View.GONE);
        }

        // Image
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(product.getImageUrl())
                    .placeholder(R.color.background)
                    .into(holder.ivProduct);
        }

        // Out of stock
        if (product.getStockQuantity() <= 0) {
            holder.btnAddToCart.setEnabled(false);
            holder.btnAddToCart.setText("Out of Stock");
            holder.btnAddToCart.setAlpha(0.5f);
        } else {
            holder.btnAddToCart.setEnabled(true);
            holder.btnAddToCart.setText(holder.itemView.getContext().getString(R.string.add_to_cart));
            holder.btnAddToCart.setAlpha(1.0f);
        }

        // Double-tap to wishlist gesture detector
        GestureDetector gestureDetector = new GestureDetector(
                holder.itemView.getContext(),
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onSingleTapConfirmed(MotionEvent e) {
                        listener.onProductClick(product);
                        return true;
                    }

                    @Override
                    public boolean onDoubleTap(MotionEvent e) {
                        showHeartAnimation(holder);
                        toggleWishlist(holder.itemView, product, holder);
                        return true;
                    }

                    @Override
                    public boolean onDown(MotionEvent e) {
                        return true;
                    }
                }
        );

        holder.itemView.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return true;
        });

        holder.btnAddToCart.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(v.getContext(), R.anim.bounce));
            addToCart(v, product);
        });

        holder.ivWishlist.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(v.getContext(), R.anim.scale_up));
            toggleWishlist(v, product, holder);
        });

        // Entry animation
        holder.itemView.startAnimation(AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.fade_in));
    }

    private void addToCart(View v, ProductResponse product) {
        // Disable button temporarily
        v.setEnabled(false);

        long userId = PreferenceManager.getInstance().getUserId();
        if (userId == -1) {
            Toast.makeText(v.getContext(), "Please login first", Toast.LENGTH_SHORT).show();
            v.setEnabled(true);
            return;
        }

        AddCartItemRequest request = new AddCartItemRequest(product.getId(), 1);

        ApiClient.getApiService().addToCart(userId, request).enqueue(new Callback<ApiResponse<CartResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<CartResponse>> call,
                                   Response<ApiResponse<CartResponse>> response) {
                v.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(v.getContext(), product.getName() + " added to cart! 🛒",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(v.getContext(), "Failed to add to cart", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CartResponse>> call, Throwable t) {
                v.setEnabled(true);
                Toast.makeText(v.getContext(), "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleWishlist(View v, ProductResponse product, ViewHolder holder) {
        long userId = PreferenceManager.getInstance().getUserId();

        ApiClient.getApiService().addToWishlist(userId, product.getId()).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    holder.ivWishlist.setColorFilter(v.getContext().getResources().getColor(R.color.error, null));
                    Toast.makeText(v.getContext(), "Added to wishlist ❤️", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
            }
        });
    }

    private void showHeartAnimation(ViewHolder holder) {
        holder.ivHeartOverlay.setVisibility(View.VISIBLE);
        Animation heartPop = AnimationUtils.loadAnimation(
                holder.itemView.getContext(), R.anim.heart_pop
        );
        heartPop.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {}

            @Override
            public void onAnimationEnd(Animation animation) {
                holder.ivHeartOverlay.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });
        holder.ivHeartOverlay.startAnimation(heartPop);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct, ivWishlist, ivHeartOverlay;
        TextView tvName, tvPrice, tvOriginalPrice, tvRating, tvDiscount;
        MaterialButton btnAddToCart;

        ViewHolder(View view) {
            super(view);
            ivProduct = view.findViewById(R.id.ivProduct);
            ivWishlist = view.findViewById(R.id.ivWishlist);
            tvName = view.findViewById(R.id.tvProductName);
            tvPrice = view.findViewById(R.id.tvPrice);
            tvOriginalPrice = view.findViewById(R.id.tvOriginalPrice);
            tvRating = view.findViewById(R.id.tvRating);
            tvDiscount = view.findViewById(R.id.tvDiscount);
            btnAddToCart = view.findViewById(R.id.btnAddToCart);
            ivHeartOverlay = view.findViewById(R.id.ivHeartOverlay);
        }
    }
}