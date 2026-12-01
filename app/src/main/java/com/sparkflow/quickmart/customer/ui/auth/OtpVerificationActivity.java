package com.sparkflow.quickmart.customer.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.messaging.FirebaseMessaging;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.ActivityOtpVerificationBinding;
import com.sparkflow.quickmart.customer.receiver.SmsReceiver;
import com.sparkflow.quickmart.customer.ui.main.MainActivity;
import com.sparkflow.quickmart.customer.util.FcmTokenManager;
import com.sparkflow.quickmart.customer.util.ProfileImageUploader;

import java.io.File;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OtpVerificationActivity extends AppCompatActivity {

    private ActivityOtpVerificationBinding binding;
    private String phone, firstName, lastName, verificationId;
    private boolean isLogin;
    private FirebaseAuth firebaseAuth;
    private EditText[] otpFields;
    private CountDownTimer resendTimer;
    private boolean isVerifying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOtpVerificationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();

        phone = getIntent().getStringExtra("phone");
        firstName = getIntent().getStringExtra("firstName");
        lastName = getIntent().getStringExtra("lastName");
        verificationId = getIntent().getStringExtra("verificationId");
        isLogin = getIntent().getBooleanExtra("isLogin", true);

        binding.tvSubtitle.setText("We've sent a verification code to\n" + phone);
        binding.ivBack.setOnClickListener(v -> onBackPressed());

        otpFields = new EditText[]{
                binding.etOtp1, binding.etOtp2, binding.etOtp3,
                binding.etOtp4, binding.etOtp5, binding.etOtp6
        };

        setupOtpInputs();
        setupSmsAutoFill();
        startResendTimer();

        binding.btnVerify.setOnClickListener(v -> verifyOtp());

        binding.tvResend.setOnClickListener(v -> {
            if (binding.tvResend.isEnabled()) {
                Toast.makeText(this, "Please go back and try again", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupOtpInputs() {
        for (int i = 0; i < otpFields.length; i++) {
            final int index = i;

            otpFields[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1 && index < otpFields.length - 1) {
                        otpFields[index + 1].requestFocus();
                    }

                    // Auto-verify when all 6 digits entered
                    if (index == otpFields.length - 1 && s.length() == 1) {
                        verifyOtp();
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {
                    // Handle paste of full OTP
                    if (s.length() > 1) {
                        String pasted = s.toString();
                        if (index == 0 && pasted.length() >= 6) {
                            // User pasted full 6-digit OTP
                            for (int j = 0; j < 6 && j < pasted.length(); j++) {
                                otpFields[j].setText(String.valueOf(pasted.charAt(j)));
                            }
                            otpFields[5].requestFocus();
                            verifyOtp();
                        } else {
                            // Keep only last character
                            otpFields[index].removeTextChangedListener(this);
                            otpFields[index].setText(String.valueOf(s.charAt(s.length() - 1)));
                            otpFields[index].setSelection(1);
                            otpFields[index].addTextChangedListener(this);

                            if (index < otpFields.length - 1) {
                                otpFields[index + 1].requestFocus();
                            }
                        }
                    }
                }
            });

            // Handle backspace on empty field
            otpFields[i].setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_DEL
                        && event.getAction() == KeyEvent.ACTION_DOWN
                        && otpFields[index].getText().toString().isEmpty()
                        && index > 0) {
                    otpFields[index - 1].setText("");
                    otpFields[index - 1].requestFocus();
                    return true;
                }
                return false;
            });
        }
    }

    private void setupSmsAutoFill() {
        SmsReceiver.setOtpListener(otp -> runOnUiThread(() -> {
            if (otp.length() == 6) {
                for (int i = 0; i < 6; i++) {
                    otpFields[i].setText(String.valueOf(otp.charAt(i)));
                }
                verifyOtp();
            }
        }));
    }

    private void startResendTimer() {
        binding.tvResend.setEnabled(false);
        binding.tvResend.setAlpha(0.5f);

        resendTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                binding.tvResend.setText("Resend OTP in " + (millisUntilFinished / 1000) + "s");
            }

            @Override
            public void onFinish() {
                binding.tvResend.setText("Resend OTP");
                binding.tvResend.setEnabled(true);
                binding.tvResend.setAlpha(1.0f);
            }
        }.start();
    }

    private void verifyOtp() {
        // Prevent double verification
        if (isVerifying) return;

        StringBuilder otpBuilder = new StringBuilder();
        for (EditText field : otpFields) {
            String digit = field.getText().toString().trim();
            if (digit.isEmpty()) {
                Toast.makeText(this, "Please enter complete OTP", Toast.LENGTH_SHORT).show();
                return;
            }
            otpBuilder.append(digit);
        }

        String otp = otpBuilder.toString();
        isVerifying = true;
        showLoading(true);

        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, otp);
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = task.getResult().getUser();
                        String uid = firebaseUser != null ? firebaseUser.getUid() : "";

                        if (isLogin) {
                            loginToBackend(uid);
                        } else {
                            registerToBackend(uid);
                        }
                    } else {
                        isVerifying = false;
                        showLoading(false);
                        Toast.makeText(this, "Invalid OTP. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loginToBackend(String firebaseUid) {
        String fcmToken = PreferenceManager.getInstance().getFcmToken();
        VerifyOtpRequest request = new VerifyOtpRequest(phone, firebaseUid, fcmToken);

        ApiClient.getApiService().verifyOtp(request).enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
                isVerifying = false;
                showLoading(false);

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    saveUserData(response.body().getData());
                    Toast.makeText(OtpVerificationActivity.this, "Welcome back! 👋", Toast.LENGTH_SHORT).show();
                    navigateToMain();
                } else {
                    String msg = "Login failed";
                    if (response.body() != null && response.body().getMessage() != null) {
                        msg = response.body().getMessage();
                    }
                    Toast.makeText(OtpVerificationActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
                isVerifying = false;
                showLoading(false);
                Toast.makeText(OtpVerificationActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void registerToBackend(String firebaseUid) {
        String fcmToken = PreferenceManager.getInstance().getFcmToken();
        RegisterRequest request = new RegisterRequest(firstName, lastName, phone, firebaseUid, fcmToken);

        ApiClient.getApiService().registerCustomer(request).enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    AuthResponse auth = response.body().getData();
                    saveUserData(auth);

                    // Check if profile image was selected during registration
                    String imagePath = getIntent().getStringExtra("profileImagePath");
                    if (imagePath != null && !imagePath.isEmpty()) {
                        File imageFile = new File(imagePath);
                        if (imageFile.exists()) {
                            uploadProfileImageAfterRegistration(imageFile);
                            return;
                        }
                    }

                    isVerifying = false;
                    showLoading(false);
                    Toast.makeText(OtpVerificationActivity.this,
                            "Registration successful! 🎉", Toast.LENGTH_SHORT).show();
                    navigateToMain();
                } else {
                    isVerifying = false;
                    showLoading(false);
                    String msg = "Registration failed";
                    if (response.body() != null && response.body().getMessage() != null) {
                        msg = response.body().getMessage();
                    }
                    Toast.makeText(OtpVerificationActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
                isVerifying = false;
                showLoading(false);
                Toast.makeText(OtpVerificationActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void uploadProfileImageAfterRegistration(File imageFile) {
        ProfileImageUploader.uploadProfileImage(imageFile, new ProfileImageUploader.UploadCallback() {
            @Override
            public void onUploadSuccess(String imageUrl) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    isVerifying = false;
                    showLoading(false);
                    Toast.makeText(OtpVerificationActivity.this,
                            "Registration successful! 🎉", Toast.LENGTH_SHORT).show();
                    navigateToMain();
                });
            }

            @Override
            public void onUploadFailure(String error) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    isVerifying = false;
                    showLoading(false);
                    Toast.makeText(OtpVerificationActivity.this,
                            "Registered! Photo upload failed, you can upload later.",
                            Toast.LENGTH_SHORT).show();
                    navigateToMain();
                });
            }
        });
    }

    private void saveUserData(AuthResponse auth) {
        PreferenceManager pref = PreferenceManager.getInstance();
        pref.setLoggedIn(true);
        pref.setAuthToken(auth.getToken());
        pref.setUserId(auth.getUserId());
        pref.setUserName(auth.getFirstName(), auth.getLastName());
        pref.setPhone(auth.getPhone());
        pref.setUserRole(auth.getRole());
        pref.setUserStatus(auth.getStatus());
        if (auth.getProfileImageUrl() != null) {
            pref.setProfileImageUrl(auth.getProfileImageUrl());
        }

        String fcmToken = pref.getFcmToken();
        if (fcmToken != null && !fcmToken.isEmpty()) {
            FcmTokenManager.sendTokenToServer(auth.getUserId(), fcmToken);
        } else {
            // Token not generated yet, get it now
            FirebaseMessaging.getInstance().getToken()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            String token = task.getResult();
                            pref.setFcmToken(token);
                            FcmTokenManager.sendTokenToServer(auth.getUserId(), token);
                        }
                    });
        }
    }

    private void navigateToMain() {
        if (isFinishing() || isDestroyed()) return;

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }

    private void showLoading(boolean show) {
        if (binding == null) return;
        binding.progressBar.setVisibility(show ? android.view.View.VISIBLE : android.view.View.GONE);
        binding.btnVerify.setEnabled(!show);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        SmsReceiver.setOtpListener(null);
        if (resendTimer != null) resendTimer.cancel();
    }
}