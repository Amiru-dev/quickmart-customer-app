package com.sparkflow.quickmart.customer.ui.orders;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.BounceInterpolator;
import android.view.animation.TranslateAnimation;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.FragmentOrdersBinding;
import com.sparkflow.quickmart.customer.ui.search.SearchActivity;
import com.sparkflow.quickmart.customer.ui.tracking.TrackingActivity;
import com.sparkflow.quickmart.customer.util.Constants;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrdersFragment extends Fragment {

    private FragmentOrdersBinding binding;
    private OrderAdapter adapter;
    private final List<OrderResponse> orders = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new OrderAdapter(orders, new OrderAdapter.OnOrderClickListener() {
            @Override
            public void onOrderClick(OrderResponse order) {
                Intent intent = new Intent(getContext(), OrderDetailActivity.class);
                intent.putExtra(Constants.EXTRA_ORDER_ID, order.getId());
                startActivity(intent);
                requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }

            @Override
            public void onTrackClick(OrderResponse order) {
                Intent intent = new Intent(getContext(), TrackingActivity.class);
                intent.putExtra(Constants.EXTRA_ORDER_ID, order.getId());
                startActivity(intent);
            }
        });

        binding.rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvOrders.setAdapter(adapter);

        // Empty state buttons
        binding.btnExplore.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), SearchActivity.class);
            intent.putExtra("showAll", true);
            startActivity(intent);
        });

        binding.tvBrowse.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), SearchActivity.class);
            intent.putExtra("showAll", true);
            startActivity(intent);
        });

        loadOrders();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        if (binding == null) return;

        binding.progressBar.setVisibility(View.VISIBLE);
        long userId = PreferenceManager.getInstance().getUserId();
        if (userId == -1) return;

        ApiClient.getApiService().getCustomerOrders(userId).enqueue(new Callback<ApiResponse<List<OrderResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<OrderResponse>>> call, Response<ApiResponse<List<OrderResponse>>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    orders.clear();
                    orders.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                    updateUI();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<OrderResponse>>> call, Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void updateUI() {
        if (binding == null) return;

        if (orders.isEmpty()) {
            binding.rvOrders.setVisibility(View.GONE);
            binding.emptyLayout.setVisibility(View.VISIBLE);
            binding.tvOrderCount.setVisibility(View.GONE);
            animateEmptyState();
        } else {
            binding.rvOrders.setVisibility(View.VISIBLE);
            binding.emptyLayout.setVisibility(View.GONE);
            binding.tvOrderCount.setVisibility(View.VISIBLE);
            binding.tvOrderCount.setText(orders.size() + " order" + (orders.size() != 1 ? "s" : ""));
        }
    }

    private void animateEmptyState() {
        if (binding == null || getContext() == null) return;

        // Fade in the whole layout
        Animation fadeIn = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in);
        fadeIn.setDuration(800);
        binding.emptyLayout.startAnimation(fadeIn);

        // Float animation for illustration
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
        binding.ivEmptyOrders.startAnimation(floatAnim);

        // Scale animation for button
        Animation scaleUp = AnimationUtils.loadAnimation(getContext(), R.anim.scale_up);
        scaleUp.setStartOffset(500);
        binding.btnExplore.startAnimation(scaleUp);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}