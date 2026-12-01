package com.sparkflow.quickmart.customer.ui.payment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.sparkflow.quickmart.customer.BuildConfig;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.databinding.ActivityPaymentBinding;
import com.sparkflow.quickmart.customer.ui.orders.OrderDetailActivity;
import com.sparkflow.quickmart.customer.util.Constants;

import java.util.Locale;

import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentActivity extends AppCompatActivity {

    private static final String TAG = "PaymentActivity";
    private ActivityPaymentBinding binding;
    private long orderId;
    private static final int PAYHERE_REQUEST = 11010;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPaymentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderId = getIntent().getLongExtra(Constants.EXTRA_ORDER_ID, -1);
        double amount = getIntent().getDoubleExtra("amount", 0);

        binding.tvAmount.setText(String.format(Locale.getDefault(), "LKR %.2f", amount));

        if (orderId == -1) {
            showError("Invalid order");
            return;
        }

        binding.ivBack.setOnClickListener(v -> onBackPressed());
        binding.btnRetry.setOnClickListener(v -> initiatePayment());

        initiatePayment();
    }

    private void initiatePayment() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvStatus.setText("Getting payment details...");
        binding.tvStatus.setTextColor(getResources().getColor(R.color.text_secondary, null));
        binding.btnRetry.setVisibility(View.GONE);

        ApiClient.getApiService().getPayHereHash(orderId)
                .enqueue(new Callback<ApiResponse<PayHereHashResponse>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<PayHereHashResponse>> call,
                                           Response<ApiResponse<PayHereHashResponse>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().isSuccess()
                                && response.body().getData() != null) {
                            PayHereHashResponse hash = response.body().getData();
                            startPayHerePayment(hash);
                        } else {
                            showError("Failed to get payment details");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<PayHereHashResponse>> call,
                                          Throwable t) {
                        showError("Network error: " + t.getMessage());
                    }
                });
    }

    private void startPayHerePayment(PayHereHashResponse hash) {
        binding.tvStatus.setText("Launching PayHere...");

        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);
        Log.d(TAG, "PayHere Base URL set to: " + PHConfigs.getBaseUrl());

        InitRequest req = new InitRequest();

        req.setMerchantId(hash.getMerchantId());
        req.setMerchantSecret(BuildConfig.PAYHERE_MERCHANT_SECRET);
        req.setCurrency("LKR");
        req.setAmount(Double.parseDouble(hash.getAmount()));
        req.setOrderId(hash.getOrderId());
        req.setItemsDescription(hash.getItems() != null ? hash.getItems() : "QuickMart Order");
        req.setNotifyUrl("");

        // Customer
        req.getCustomer().setFirstName(safe(hash.getFirstName(), "Customer"));
        req.getCustomer().setLastName(safe(hash.getLastName(), "User"));
        req.getCustomer().setEmail(safe(hash.getEmail(), "customer@quickmart.lk"));
        req.getCustomer().setPhone(safe(hash.getPhone(), "+94771234567"));

        // Address
        req.getCustomer().getAddress().setAddress(safe(hash.getAddress(), "No 1, Main Street"));
        req.getCustomer().getAddress().setCity(safe(hash.getCity(), "Colombo"));
        req.getCustomer().getAddress().setCountry("Sri Lanka");

        req.setCustom1(String.valueOf(orderId));
        req.setCustom2("");

        Intent intent = new Intent(this, PHMainActivity.class);
        intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
        startActivityForResult(intent, PAYHERE_REQUEST);
    }

    private String safe(String value, String fallback) {
        return (value != null && !value.trim().isEmpty()) ? value : fallback;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PAYHERE_REQUEST) {
            binding.progressBar.setVisibility(View.GONE);

            Log.d(TAG, "RESULT_OK=" + RESULT_OK
                    + ", RESULT_CANCELED=" + RESULT_CANCELED);

            if (data != null && data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
                PHResponse<StatusResponse> response =
                        (PHResponse<StatusResponse>) data
                                .getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);

                if (response != null && response.isSuccess()) {
                    binding.tvStatus.setText("Payment Successful!");
                    binding.tvStatus.setTextColor(getResources().getColor(R.color.success, null));
                    Toast.makeText(this, "Payment successful!", Toast.LENGTH_LONG).show();

                    binding.getRoot().postDelayed(() -> {
                        Intent intent = new Intent(this, OrderDetailActivity.class);
                        intent.putExtra(Constants.EXTRA_ORDER_ID, orderId);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();
                    }, 1500);

                } else {
                    String errorMsg = "Payment failed";
                    if (response != null) {
                        errorMsg = "Payment failed: " + response.toString();
                    }
                    showError(errorMsg);
                }

            } else if (resultCode == RESULT_CANCELED) {
                showError("Payment could not be initiated. "
                        + "Please check your connection and try again.");
            } else {
                showError("Payment was not completed");
            }
        }
    }

    private void showError(String message) {
        binding.progressBar.setVisibility(View.GONE);
        binding.tvStatus.setText(message);
        binding.tvStatus.setTextColor(getResources().getColor(R.color.error, null));
        binding.btnRetry.setVisibility(View.VISIBLE);
    }
}