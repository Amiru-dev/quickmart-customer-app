package com.sparkflow.quickmart.customer.ui.profile;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.ActivityEditProfileBinding;
import com.sparkflow.quickmart.customer.util.ImagePickerHelper;
import com.sparkflow.quickmart.customer.util.ProfileImageUploader;

import java.io.File;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private ActivityEditProfileBinding binding;
    private ImagePickerHelper imagePickerHelper;
    private File selectedImageFile;
    private Uri selectedImageUri;
    private boolean imageChanged = false;

    // Camera launcher
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    imagePickerHelper.handleCameraResult();
                }
            });

    // Gallery launcher
    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    imagePickerHelper.handleGalleryResult(result.getData());
                }
            });

    // Camera permission launcher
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
        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ivBack.setOnClickListener(v -> onBackPressed());

        setupImagePicker();
        loadCurrentProfile();

        binding.btnSave.setOnClickListener(v -> saveProfile());
    }

    private void setupImagePicker() {
        imagePickerHelper = new ImagePickerHelper(
                this, cameraLauncher, galleryLauncher, cameraPermissionLauncher
        );

        imagePickerHelper.setOnImagePickedListener((imageUri, imageFile) -> {
            selectedImageUri = imageUri;
            selectedImageFile = imageFile;
            imageChanged = true;

            // Show selected image preview
            Glide.with(this)
                    .load(imageUri)
                    .placeholder(R.drawable.ic_profile)
                    .circleCrop()
                    .into(binding.ivProfileImage);
        });

        // Click on profile image to change
        binding.ivProfileImage.setOnClickListener(v -> imagePickerHelper.showImagePickerDialog());
        binding.tvChangePhoto.setOnClickListener(v -> imagePickerHelper.showImagePickerDialog());
    }

    private void loadCurrentProfile() {
        PreferenceManager pref = PreferenceManager.getInstance();
        binding.etFirstName.setText(pref.getFirstName());
        binding.etLastName.setText(pref.getLastName());
        binding.tvPhone.setText(pref.getPhone());

        String imageUrl = pref.getProfileImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_profile)
                    .circleCrop()
                    .into(binding.ivProfileImage);
        }
    }

    private void saveProfile() {
        String firstName = binding.etFirstName.getText().toString().trim();
        String lastName = binding.etLastName.getText().toString().trim();

        if (firstName.isEmpty()) {
            binding.tilFirstName.setError("First name is required");
            return;
        }
        if (lastName.isEmpty()) {
            binding.tilLastName.setError("Last name is required");
            return;
        }

        binding.tilFirstName.setError(null);
        binding.tilLastName.setError(null);

        showLoading(true);

        if (imageChanged && selectedImageFile != null) {
            // Upload image first, then update profile
            uploadImageThenSave(firstName, lastName);
        } else {
            // Just update name
            updateProfile(firstName, lastName, null);
        }
    }

    private void uploadImageThenSave(String firstName, String lastName) {
        binding.tvSaving.setVisibility(View.VISIBLE);
        binding.tvSaving.setText("Uploading photo...");

        ProfileImageUploader.uploadProfileImage(selectedImageFile, new ProfileImageUploader.UploadCallback() {
            @Override
            public void onUploadSuccess(String imageUrl) {
                runOnUiThread(() -> {
                    binding.tvSaving.setText("Saving profile...");
                    updateProfile(firstName, lastName, imageUrl);
                });
            }

            @Override
            public void onUploadFailure(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    binding.tvSaving.setVisibility(View.GONE);
                    Toast.makeText(EditProfileActivity.this,
                            "Failed to upload photo: " + error, Toast.LENGTH_SHORT).show();
                    // Still save name without image
                    updateProfile(firstName, lastName, null);
                });
            }
        });
    }

    private void updateProfile(String firstName, String lastName, String imageUrl) {
        long userId = PreferenceManager.getInstance().getUserId();

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFirstName(firstName);
        request.setLastName(lastName);
        if (imageUrl != null) {
            request.setProfileImageUrl(imageUrl);
        }

        ApiClient.getApiService().updateProfile(userId, request)
                .enqueue(new Callback<ApiResponse<UserResponse>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<UserResponse>> call,
                                           Response<ApiResponse<UserResponse>> response) {
                        showLoading(false);
                        binding.tvSaving.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null
                                && response.body().isSuccess()) {
                            // Save to preferences
                            PreferenceManager.getInstance().setUserName(firstName, lastName);
                            if (imageUrl != null) {
                                PreferenceManager.getInstance().setProfileImageUrl(imageUrl);
                            }

                            Toast.makeText(EditProfileActivity.this,
                                    "Profile updated! ✅", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(EditProfileActivity.this,
                                    "Failed to update profile", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<UserResponse>> call, Throwable t) {
                        showLoading(false);
                        binding.tvSaving.setVisibility(View.GONE);
                        Toast.makeText(EditProfileActivity.this,
                                "Network error", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnSave.setEnabled(!show);
    }
}