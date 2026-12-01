package com.sparkflow.quickmart.customer.util;

import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.ApiResponse;
import com.sparkflow.quickmart.customer.data.model.UpdateProfileRequest;
import com.sparkflow.quickmart.customer.data.model.UserResponse;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;

import java.io.File;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileImageUploader {

    public interface UploadCallback {
        void onUploadSuccess(String imageUrl);

        void onUploadFailure(String error);
    }

    public static void uploadProfileImage(File imageFile, UploadCallback callback) {
        // Create multipart request
        RequestBody requestBody = RequestBody.create(
                MediaType.parse("image/*"),
                imageFile
        );

        MultipartBody.Part filePart = MultipartBody.Part.createFormData(
                "file",
                imageFile.getName(),
                requestBody
        );

        // Upload to server
        ApiClient.getApiService().uploadProfileImage(filePart)
                .enqueue(new Callback<ApiResponse<Map<String, String>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Map<String, String>>> call,
                                           Response<ApiResponse<Map<String, String>>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().isSuccess()) {
                            String imageUrl = response.body().getData().get("imageUrl");
                            if (imageUrl != null) {
                                // Update user profile on backend
                                updateProfileWithImage(imageUrl, callback);
                            } else {
                                callback.onUploadFailure("Image URL is null");
                            }
                        } else {
                            callback.onUploadFailure("Upload failed");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Map<String, String>>> call, Throwable t) {
                        callback.onUploadFailure("Network error: " + t.getMessage());
                    }
                });
    }

    private static void updateProfileWithImage(String imageUrl, UploadCallback callback) {
        long userId = PreferenceManager.getInstance().getUserId();

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setProfileImageUrl(imageUrl);

        ApiClient.getApiService().updateProfile(userId, request)
                .enqueue(new Callback<ApiResponse<UserResponse>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<UserResponse>> call,
                                           Response<ApiResponse<UserResponse>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().isSuccess()) {
                            // Save to preferences
                            PreferenceManager.getInstance().setProfileImageUrl(imageUrl);
                            callback.onUploadSuccess(imageUrl);
                        } else {
                            // Image uploaded but profile update failed
                            // Still save the URL
                            PreferenceManager.getInstance().setProfileImageUrl(imageUrl);
                            callback.onUploadSuccess(imageUrl);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<UserResponse>> call, Throwable t) {
                        // Image uploaded but profile update failed
                        PreferenceManager.getInstance().setProfileImageUrl(imageUrl);
                        callback.onUploadSuccess(imageUrl);
                    }
                });
    }
}