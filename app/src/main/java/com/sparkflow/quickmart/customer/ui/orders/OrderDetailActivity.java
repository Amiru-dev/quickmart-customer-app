package com.sparkflow.quickmart.customer.ui.orders;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.ui.invoice.InvoiceActivity;
import com.sparkflow.quickmart.customer.ui.rating.RatingActivity;
import com.sparkflow.quickmart.customer.ui.tracking.TrackingActivity;
import com.sparkflow.quickmart.customer.util.Constants;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderDetailActivity extends AppCompatActivity {

    private long orderId;
    private OrderResponse currentOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        orderId = getIntent().getLongExtra(Constants.EXTRA_ORDER_ID, -1);
        if (orderId == -1) {
            finish();
            return;
        }

        findViewById(R.id.ivBack).setOnClickListener(v -> onBackPressed());
        loadOrder();
    }

    private void loadOrder() {
        ApiClient.getApiService().getOrder(orderId).enqueue(new Callback<ApiResponse<OrderResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<OrderResponse>> call, Response<ApiResponse<OrderResponse>> response) {
                if (isFinishing() || isDestroyed()) return;

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    currentOrder = response.body().getData();
                    displayOrder();
                } else {
                    Toast.makeText(OrderDetailActivity.this, "Failed to load order", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<OrderResponse>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(OrderDetailActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayOrder() {
        if (currentOrder == null) return;

        ((TextView) findViewById(R.id.tvOrderNumber)).setText("Order #" + currentOrder.getOrderNumber());
        ((TextView) findViewById(R.id.tvStatus)).setText(currentOrder.getOrderStatus().replace("_", " "));
        ((TextView) findViewById(R.id.tvAddress)).setText(currentOrder.getDeliveryAddress());
        ((TextView) findViewById(R.id.tvPaymentMethod)).setText(
                "COD".equals(currentOrder.getPaymentMethod()) ? "Cash on Delivery" : "Paid Online");
        ((TextView) findViewById(R.id.tvPaymentStatus)).setText(currentOrder.getPaymentStatus());
        ((TextView) findViewById(R.id.tvSubtotal)).setText(String.format(Locale.getDefault(), "LKR %.2f", currentOrder.getSubtotal()));
        ((TextView) findViewById(R.id.tvDeliveryCharge)).setText(String.format(Locale.getDefault(), "LKR %.2f", currentOrder.getDeliveryCharge()));
        ((TextView) findViewById(R.id.tvTotal)).setText(String.format(Locale.getDefault(), "LKR %.2f", currentOrder.getTotalAmount()));

        // Status color
        TextView tvStatus = findViewById(R.id.tvStatus);
        String status = currentOrder.getOrderStatus();
        int statusColor;
        switch (status) {
            case "DELIVERED":
                statusColor = R.color.status_delivered;
                break;
            case "CANCELLED":
                statusColor = R.color.status_cancelled;
                break;
            case "PENDING":
                statusColor = R.color.status_pending;
                break;
            default:
                statusColor = R.color.status_confirmed;
                break;
        }
        tvStatus.setTextColor(getResources().getColor(statusColor, null));

        // Items
        LinearLayout itemsContainer = findViewById(R.id.itemsContainer);
        itemsContainer.removeAllViews();

        if (currentOrder.getItems() != null) {
            for (OrderResponse.OrderItemResponse item : currentOrder.getItems()) {
                View itemView = getLayoutInflater().inflate(R.layout.item_order_product, itemsContainer, false);
                ((TextView) itemView.findViewById(R.id.tvName)).setText(item.getProductName());
                ((TextView) itemView.findViewById(R.id.tvQty)).setText("x" + item.getQuantity());
                ((TextView) itemView.findViewById(R.id.tvPrice)).setText(
                        String.format(Locale.getDefault(), "LKR %.2f", item.getSubtotal()));
                itemsContainer.addView(itemView);
            }
        }

        // Track button
        boolean isActive = !"DELIVERED".equals(status) && !"CANCELLED".equals(status);
        findViewById(R.id.btnTrack).setVisibility(isActive ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnTrack).setOnClickListener(v -> {
            Intent intent = new Intent(this, TrackingActivity.class);
            intent.putExtra(Constants.EXTRA_ORDER_ID, orderId);
            startActivity(intent);
        });

        // Call rider button
        if (currentOrder.getRiderPhone() != null && !currentOrder.getRiderPhone().isEmpty()) {
            findViewById(R.id.btnCallRider).setVisibility(View.VISIBLE);
            findViewById(R.id.btnCallRider).setOnClickListener(v -> {
                Intent callIntent = new Intent(Intent.ACTION_DIAL);
                callIntent.setData(Uri.parse("tel:" + currentOrder.getRiderPhone()));
                startActivity(callIntent);
            });
        } else {
            findViewById(R.id.btnCallRider).setVisibility(View.GONE);
        }

        // Invoice button
        findViewById(R.id.btnInvoice).setVisibility(View.VISIBLE);
        findViewById(R.id.btnInvoice).setOnClickListener(v -> {
            Intent intent = new Intent(this, InvoiceActivity.class);
            intent.putExtra(Constants.EXTRA_ORDER_ID, orderId);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        // Rate product button
        if ("DELIVERED".equals(status)) {
            findViewById(R.id.btnRate).setVisibility(View.VISIBLE);
            findViewById(R.id.btnRate).setOnClickListener(v -> {
                if (currentOrder.getItems() != null && !currentOrder.getItems().isEmpty()) {
                    Intent intent = new Intent(this, RatingActivity.class);
                    intent.putExtra("targetId", currentOrder.getItems().get(0).getProductId());
                    intent.putExtra("orderId", orderId);
                    intent.putExtra("type", "product");
                    intent.putExtra("itemName", currentOrder.getItems().get(0).getProductName());
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }
            });

            // Rate rider button
            if (currentOrder.getRiderId() != null && currentOrder.getRiderName() != null) {
                findViewById(R.id.btnRateRider).setVisibility(View.VISIBLE);
                findViewById(R.id.btnRateRider).setOnClickListener(v -> {
                    Intent intent = new Intent(this, RatingActivity.class);
                    intent.putExtra("targetId", currentOrder.getRiderId().longValue());
                    intent.putExtra("orderId", orderId);
                    intent.putExtra("type", "rider");
                    intent.putExtra("itemName", "Rider: " + currentOrder.getRiderName());
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                });
            } else {
                findViewById(R.id.btnRateRider).setVisibility(View.GONE);
            }
        } else {
            findViewById(R.id.btnRate).setVisibility(View.GONE);
            findViewById(R.id.btnRateRider).setVisibility(View.GONE);
        }

        // Reorder button
        if ("DELIVERED".equals(status) || "CANCELLED".equals(status)) {
            findViewById(R.id.btnReorder).setVisibility(View.VISIBLE);
            findViewById(R.id.btnReorder).setOnClickListener(v -> reorder());
        } else {
            findViewById(R.id.btnReorder).setVisibility(View.GONE);
        }

        // Cancel button
        boolean canCancel = "PENDING".equals(status) || "CONFIRMED".equals(status);
        findViewById(R.id.btnCancel).setVisibility(canCancel ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnCancel).setOnClickListener(v -> cancelOrder());
    }

    private void reorder() {
        if (currentOrder == null || currentOrder.getItems() == null
                || currentOrder.getItems().isEmpty()) {
            Toast.makeText(this, "No items to reorder", Toast.LENGTH_SHORT).show();
            return;
        }

        long userId = PreferenceManager.getInstance().getUserId();
        if (userId == -1) return;

        final int[] addedCount = {0};
        int totalItems = currentOrder.getItems().size();

        Toast.makeText(this, "Adding items to cart...", Toast.LENGTH_SHORT).show();

        for (OrderResponse.OrderItemResponse item : currentOrder.getItems()) {
            AddCartItemRequest request = new AddCartItemRequest(item.getProductId(), item.getQuantity());
            ApiClient.getApiService().addToCart(userId, request).enqueue(new Callback<ApiResponse<CartResponse>>() {
                @Override
                public void onResponse(Call<ApiResponse<CartResponse>> call, Response<ApiResponse<CartResponse>> response) {
                    addedCount[0]++;
                    if (addedCount[0] == totalItems) {
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(OrderDetailActivity.this,
                                    "All items added to cart! 🛒", Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<CartResponse>> call, Throwable t) {
                    addedCount[0]++;
                }
            });
        }
    }

    private void cancelOrder() {
        if (currentOrder == null) return;

        new MaterialAlertDialogBuilder(this)
                .setTitle("Cancel Order")
                .setMessage("Are you sure you want to cancel this order?\n\nOrder #" + currentOrder.getOrderNumber())
                .setPositiveButton("Yes, Cancel", (dialog, which) -> performCancelOrder())
                .setNegativeButton("No, Keep it", null)
                .show();
    }

    private void performCancelOrder() {
        Map<String, String> body = new HashMap<>();
        body.put("status", "CANCELLED");

        ApiClient.getApiService().updateOrderStatus(orderId, body).enqueue(new Callback<ApiResponse<OrderResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<OrderResponse>> call,
                                   Response<ApiResponse<OrderResponse>> response) {
                if (isFinishing() || isDestroyed()) return;

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(OrderDetailActivity.this,
                            "Order cancelled successfully", Toast.LENGTH_SHORT).show();
                    loadOrder();
                } else {
                    String msg = "Failed to cancel order";
                    if (response.body() != null && response.body().getMessage() != null) {
                        msg = response.body().getMessage();
                    }
                    Toast.makeText(OrderDetailActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<OrderResponse>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(OrderDetailActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}