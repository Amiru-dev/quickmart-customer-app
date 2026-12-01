package com.sparkflow.quickmart.customer.ui.auth;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.ApiResponse;
import com.sparkflow.quickmart.customer.databinding.ActivityRegisterBinding;
import com.sparkflow.quickmart.customer.util.ImagePickerHelper;

import java.io.File;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private FirebaseAuth firebaseAuth;
    private ImagePickerHelper imagePickerHelper;
    private File selectedImageFile;

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    imagePickerHelper.handleCameraResult();
                }
            });

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    imagePickerHelper.handleGalleryResult(result.getData());
                }
            });

    private final ActivityResultLauncher<String> cameraPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    imagePickerHelper.launchCamera();
                } else {
                    Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();

        setupImagePicker();

        binding.ivBack.setOnClickListener(v -> onBackPressed());
        binding.tvLogin.setOnClickListener(v -> finish());
        binding.btnRegister.setOnClickListener(v -> handleRegister());
    }

    private void setupImagePicker() {
        imagePickerHelper = new ImagePickerHelper(
                this, cameraLauncher, galleryLauncher, cameraPermissionLauncher
        );

        imagePickerHelper.setOnImagePickedListener((imageUri, imageFile) -> {
            selectedImageFile = imageFile;
            Glide.with(this)
                    .load(imageUri)
                    .placeholder(R.drawable.ic_profile)
                    .circleCrop()
                    .into(binding.ivProfile);
        });

        binding.ivProfile.setOnClickListener(v -> imagePickerHelper.showImagePickerDialog());
        binding.tvUploadPhoto.setOnClickListener(v -> imagePickerHelper.showImagePickerDialog());
    }

    private void handleRegister() {
        String firstName = binding.etFirstName.getText().toString().trim();
        String lastName = binding.etLastName.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();

        boolean valid = true;

        if (firstName.isEmpty()) {
            binding.tilFirstName.setError("First name is required");
            valid = false;
        } else {
            binding.tilFirstName.setError(null);
        }

        if (lastName.isEmpty()) {
            binding.tilLastName.setError("Last name is required");
            valid = false;
        } else {
            binding.tilLastName.setError(null);
        }

        if (phone.isEmpty() || phone.length() < 10) {
            binding.tilPhone.setError("Enter a valid phone number");
            valid = false;
        } else {
            binding.tilPhone.setError(null);
        }

        if (!valid) return;

        showLoading(true);

        // Check if phone already exists
        ApiClient.getApiService().checkPhone(phone).enqueue(new Callback<ApiResponse<Map<String, Boolean>>>() {
            @Override
            public void onResponse(Call<ApiResponse<Map<String, Boolean>>> call,
                                   Response<ApiResponse<Map<String, Boolean>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Boolean exists = response.body().getData().get("exists");
                    if (Boolean.TRUE.equals(exists)) {
                        showLoading(false);
                        Toast.makeText(RegisterActivity.this,
                                "Phone number already registered! Please login.", Toast.LENGTH_LONG).show();
                    } else {
                        sendFirebaseOtp(phone, firstName, lastName);
                    }
                } else {
                    showLoading(false);
                    Toast.makeText(RegisterActivity.this, "Error checking phone", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Map<String, Boolean>>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(RegisterActivity.this,
                        "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendFirebaseOtp(String phone, String firstName, String lastName) {
        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(PhoneAuthCredential credential) {
                        showLoading(false);
                    }

                    @Override
                    public void onVerificationFailed(FirebaseException e) {
                        showLoading(false);
                        Toast.makeText(RegisterActivity.this,
                                "Verification failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onCodeSent(String verificationId,
                                           PhoneAuthProvider.ForceResendingToken token) {
                        showLoading(false);
                        Intent intent = new Intent(RegisterActivity.this, OtpVerificationActivity.class);
                        intent.putExtra("phone", phone);
                        intent.putExtra("firstName", firstName);
                        intent.putExtra("lastName", lastName);
                        intent.putExtra("verificationId", verificationId);
                        intent.putExtra("isLogin", false);

                        // Pass image file path if selected
                        if (selectedImageFile != null) {
                            intent.putExtra("profileImagePath", selectedImageFile.getAbsolutePath());
                        }

                        startActivity(intent);
                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    }
                })
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? android.view.View.VISIBLE : android.view.View.GONE);
        binding.btnRegister.setEnabled(!show);
    }
}