package com.sparkflow.quickmart.customer.ui.checkout;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.ActivityCheckoutBinding;
import com.sparkflow.quickmart.customer.ui.orders.OrderDetailActivity;
import com.sparkflow.quickmart.customer.ui.payment.PaymentActivity;
import com.sparkflow.quickmart.customer.ui.profile.AddressActivity;
import com.sparkflow.quickmart.customer.util.Constants;
import com.sparkflow.quickmart.customer.util.DebounceClickListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutActivity extends AppCompatActivity {

    private ActivityCheckoutBinding binding;
    private CartResponse cartData;
    private AddressResponse selectedAddress;
    private double subtotal = 0;
    private double deliveryCharge = 0;
    private double discount = 0;
    private String promoCode = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCheckoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ivBack.setOnClickListener(v -> onBackPressed());

        // Change address button
        binding.btnChangeAddress.setOnClickListener(v -> {
            startActivity(new Intent(this, AddressActivity.class));
        });

        // Apply promo button
        binding.btnApplyPromo.setOnClickListener(v -> applyPromo());

        // Place order button
        binding.btnPlaceOrder.setOnClickListener(new DebounceClickListener() {
            @Override
            public void onDebouncedClick(View v) {
                placeOrder();
            }
        });

        loadCart();
        loadDefaultAddress();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDefaultAddress();
        loadCart();
    }

    private void loadCart() {
        long userId = PreferenceManager.getInstance().getUserId();
        if (userId == -1) return;

        ApiClient.getApiService().getCart(userId).enqueue(new Callback<ApiResponse<CartResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<CartResponse>> call, Response<ApiResponse<CartResponse>> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    cartData = response.body().getData();
                    subtotal = cartData.getTotalAmount();
                    updatePriceSummary();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CartResponse>> call, Throwable t) {
            }
        });
    }

    private void loadDefaultAddress() {
        long userId = PreferenceManager.getInstance().getUserId();
        if (userId == -1) return;

        ApiClient.getApiService().getAddresses(userId).enqueue(new Callback<ApiResponse<List<AddressResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<AddressResponse>>> call,
                                   Response<ApiResponse<List<AddressResponse>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<AddressResponse> addresses = response.body().getData();
                    if (addresses != null && !addresses.isEmpty()) {
                        selectedAddress = addresses.stream()
                                .filter(AddressResponse::isDefault)
                                .findFirst()
                                .orElse(addresses.get(0));

                        binding.tvAddress.setText(selectedAddress.getAddressLine() +
                                (selectedAddress.getCity() != null ? ", " + selectedAddress.getCity() : ""));
                        binding.tvAddress.setTextColor(getResources().getColor(R.color.text_secondary, null));
                        binding.btnPlaceOrder.setEnabled(true);
                        binding.btnPlaceOrder.setAlpha(1.0f);

                        calculateDeliveryCharge();
                    } else {
                        selectedAddress = null;
                        binding.tvAddress.setText("No address found. Please add one first.");
                        binding.tvAddress.setTextColor(getResources().getColor(R.color.error, null));
                        binding.btnPlaceOrder.setEnabled(false);
                        binding.btnPlaceOrder.setAlpha(0.5f);
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<AddressResponse>>> call, Throwable t) {
                binding.tvAddress.setText("Failed to load address");
                binding.tvAddress.setTextColor(getResources().getColor(R.color.error, null));
            }
        });
    }

    private void calculateDeliveryCharge() {
        if (selectedAddress == null) return;

        ApiClient.getApiService().calculateDeliveryCharge(
                selectedAddress.getLatitude(), selectedAddress.getLongitude()
        ).enqueue(new Callback<ApiResponse<DeliveryChargeResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<DeliveryChargeResponse>> call,
                                   Response<ApiResponse<DeliveryChargeResponse>> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    deliveryCharge = response.body().getData().getDeliveryCharge();
                    updatePriceSummary();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<DeliveryChargeResponse>> call, Throwable t) {
            }
        });
    }

    private void applyPromo() {
        String code = binding.etPromoCode.getText().toString().trim();
        if (code.isEmpty()) {
            Toast.makeText(this, "Enter a promo code", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnApplyPromo.setEnabled(false);

        ApplyPromoRequest request = new ApplyPromoRequest(code, subtotal);
        ApiClient.getApiService().validatePromo(request).enqueue(new Callback<ApiResponse<PromoValidationResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<PromoValidationResponse>> call,
                                   Response<ApiResponse<PromoValidationResponse>> response) {
                binding.btnApplyPromo.setEnabled(true);

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    PromoValidationResponse promo = response.body().getData();
                    binding.tvPromoMessage.setVisibility(View.VISIBLE);
                    binding.tvPromoMessage.setText(promo.getMessage());

                    if (promo.isValid()) {
                        discount = promo.getDiscountAmount();
                        promoCode = code;
                        binding.tvPromoMessage.setTextColor(
                                getResources().getColor(R.color.success, null));
                        binding.discountRow.setVisibility(View.VISIBLE);
                    } else {
                        discount = 0;
                        promoCode = null;
                        binding.tvPromoMessage.setTextColor(
                                getResources().getColor(R.color.error, null));
                        binding.discountRow.setVisibility(View.GONE);
                    }
                    updatePriceSummary();
                } else {
                    binding.tvPromoMessage.setVisibility(View.VISIBLE);
                    binding.tvPromoMessage.setText("Invalid promo code");
                    binding.tvPromoMessage.setTextColor(
                            getResources().getColor(R.color.error, null));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<PromoValidationResponse>> call, Throwable t) {
                binding.btnApplyPromo.setEnabled(true);
                Toast.makeText(CheckoutActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updatePriceSummary() {
        double total = subtotal + deliveryCharge - discount;
        binding.tvSubtotal.setText(String.format(Locale.getDefault(), "LKR %.2f", subtotal));
        binding.tvDeliveryCharge.setText(String.format(Locale.getDefault(), "LKR %.2f", deliveryCharge));
        binding.tvDiscountAmount.setText(String.format(Locale.getDefault(), "-LKR %.2f", discount));
        binding.tvTotal.setText(String.format(Locale.getDefault(), "LKR %.2f", total));
    }

    private void placeOrder() {
        if (selectedAddress == null) {
            Toast.makeText(this, "Please add a delivery address first", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, AddressActivity.class));
            return;
        }
        if (cartData == null || cartData.getItems() == null || cartData.getItems().isEmpty()) {
            Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnPlaceOrder.setEnabled(false);

        String paymentMethod = binding.rbPayHere.isChecked() ? "PAYHERE" : "COD";

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(PreferenceManager.getInstance().getUserId());
        request.setDeliveryAddress(selectedAddress.getAddressLine());
        request.setDeliveryLatitude(selectedAddress.getLatitude());
        request.setDeliveryLongitude(selectedAddress.getLongitude());
        request.setPaymentMethod(paymentMethod);
        request.setPromoCode(promoCode);
        request.setCustomerNotes(binding.etNotes.getText().toString().trim());

        List<CreateOrderRequest.OrderItemRequest> items = new ArrayList<>();
        for (CartResponse.CartItemResponse cartItem : cartData.getItems()) {
            items.add(new CreateOrderRequest.OrderItemRequest(
                    cartItem.getProductId(), cartItem.getQuantity()));
        }
        request.setItems(items);

        ApiClient.getApiService().createOrder(request).enqueue(new Callback<ApiResponse<OrderResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<OrderResponse>> call,
                                   Response<ApiResponse<OrderResponse>> response) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnPlaceOrder.setEnabled(true);

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    OrderResponse order = response.body().getData();

                    if ("PAYHERE".equals(paymentMethod)) {
                        // Navigate to PayHere payment screen
                        Toast.makeText(CheckoutActivity.this,
                                "Order created! Proceeding to payment...", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(CheckoutActivity.this, PaymentActivity.class);
                        intent.putExtra(Constants.EXTRA_ORDER_ID, order.getId());
                        intent.putExtra("amount", order.getTotalAmount());
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();
                    } else {
                        // COD - go directly to order detail
                        Toast.makeText(CheckoutActivity.this,
                                "Order placed successfully! 🎉", Toast.LENGTH_LONG).show();

                        Intent intent = new Intent(CheckoutActivity.this, OrderDetailActivity.class);
                        intent.putExtra(Constants.EXTRA_ORDER_ID, order.getId());
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();
                    }
                } else {
                    String msg = "Failed to place order";
                    if (response.body() != null && response.body().getMessage() != null) {
                        msg = response.body().getMessage();
                    }
                    Toast.makeText(CheckoutActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<OrderResponse>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnPlaceOrder.setEnabled(true);
                Toast.makeText(CheckoutActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

}