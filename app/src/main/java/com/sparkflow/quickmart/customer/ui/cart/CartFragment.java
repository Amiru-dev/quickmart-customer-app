package com.sparkflow.quickmart.customer.ui.cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.BounceInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.FragmentCartBinding;
import com.sparkflow.quickmart.customer.ui.checkout.CheckoutActivity;
import com.sparkflow.quickmart.customer.ui.search.SearchActivity;

import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartFragment extends Fragment implements CartAdapter.CartActionListener {

    private FragmentCartBinding binding;
    private CartAdapter adapter;
    private final List<CartResponse.CartItemResponse> cartItems = new ArrayList<>();
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        userId = PreferenceManager.getInstance().getUserId();

        adapter = new CartAdapter(cartItems, this);
        binding.rvCart.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvCart.setAdapter(adapter);

        binding.btnCheckout.setOnClickListener(v -> {
            if (!cartItems.isEmpty()) {
                startActivity(new Intent(getContext(), CheckoutActivity.class));
                requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }
        });

        // Empty state buttons
        binding.btnStartShopping.setOnClickListener(v -> {
            // Navigate to home tab
            if (getActivity() != null) {
                Intent intent = new Intent(getContext(), SearchActivity.class);
                intent.putExtra("showAll", true);
                startActivity(intent);
            }
        });

        binding.tvBrowseCategories.setOnClickListener(v -> {
            // Switch to categories tab in bottom nav
            if (getActivity() != null) {
                // Navigate to categories
                Intent intent = new Intent(getContext(), SearchActivity.class);
                intent.putExtra("showAll", true);
                startActivity(intent);
            }
        });

        loadCart();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCart();
    }

    private void loadCart() {
        if (userId == -1) return;

        ApiClient.getApiService().getCart(userId).enqueue(new Callback<ApiResponse<CartResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<CartResponse>> call, Response<ApiResponse<CartResponse>> response) {
                if (binding == null) return;

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    CartResponse cart = response.body().getData();
                    cartItems.clear();
                    if (cart.getItems() != null) {
                        cartItems.addAll(cart.getItems());
                    }
                    adapter.notifyDataSetChanged();
                    updateUI(cart);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CartResponse>> call, Throwable t) {
                if (binding == null || getContext() == null) return;
                Toast.makeText(getContext(), "Failed to load cart", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(CartResponse cart) {
        if (binding == null) return;

        if (cartItems.isEmpty()) {
            // Show empty state with animation
            binding.rvCart.setVisibility(View.GONE);
            binding.bottomCard.setVisibility(View.GONE);
            binding.tvCartCount.setVisibility(View.GONE);
            binding.emptyCartLayout.setVisibility(View.VISIBLE);

            // Animate empty cart illustration
            animateEmptyCart();
        } else {
            // Show cart items
            binding.rvCart.setVisibility(View.VISIBLE);
            binding.bottomCard.setVisibility(View.VISIBLE);
            binding.emptyCartLayout.setVisibility(View.GONE);

            // Update totals
            binding.tvTotal.setText(String.format(Locale.getDefault(), "LKR %.2f", cart.getTotalAmount()));
            binding.tvItemCount.setText(cartItems.size() + " item" + (cartItems.size() != 1 ? "s" : "") + " in cart");
            binding.tvCartCount.setVisibility(View.VISIBLE);
            binding.tvCartCount.setText(cartItems.size() + " items");

            // Animate bottom card entrance
            Animation slideUp = AnimationUtils.loadAnimation(getContext(), R.anim.slide_up);
            binding.bottomCard.startAnimation(slideUp);
        }
    }

    private void animateEmptyCart() {
        if (binding == null || getContext() == null) return;

        // Bounce animation for cart image
        Animation fadeIn = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in);
        fadeIn.setDuration(800);
        binding.emptyCartLayout.startAnimation(fadeIn);

        // Floating animation for cart icon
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
        binding.ivEmptyCart.startAnimation(floatAnim);

        // Scale animation for the button
        Animation scaleUp = AnimationUtils.loadAnimation(getContext(), R.anim.scale_up);
        scaleUp.setStartOffset(500);
        binding.btnStartShopping.startAnimation(scaleUp);
    }

    @Override
    public void onQuantityChanged(long productId, int newQuantity) {
        if (binding == null) return;

        Map<String, Integer> body = new HashMap<>();
        body.put("quantity", newQuantity);

        ApiClient.getApiService().updateCartQuantity(userId, productId, body).enqueue(new Callback<ApiResponse<CartResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<CartResponse>> call, Response<ApiResponse<CartResponse>> response) {
                if (binding == null) return;

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    CartResponse cart = response.body().getData();
                    cartItems.clear();
                    if (cart.getItems() != null) {
                        cartItems.addAll(cart.getItems());
                    }
                    adapter.notifyDataSetChanged();
                    updateUI(cart);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CartResponse>> call, Throwable t) {
            }
        });
    }

    @Override
    public void onItemRemoved(long productId) {
        if (binding == null) return;

        binding.rvCart.setEnabled(false);

        ApiClient.getApiService().removeFromCart(userId, productId).enqueue(new Callback<ApiResponse<CartResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<CartResponse>> call, Response<ApiResponse<CartResponse>> response) {
                if (binding == null) return;
                binding.rvCart.setEnabled(true);

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    CartResponse cart = response.body().getData();
                    cartItems.clear();
                    if (cart.getItems() != null) {
                        cartItems.addAll(cart.getItems());
                    }
                    adapter.notifyDataSetChanged();
                    updateUI(cart);
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Item removed", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CartResponse>> call, Throwable t) {
                if (binding != null) binding.rvCart.setEnabled(true);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}