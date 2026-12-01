package com.sparkflow.quickmart.customer.util;

import android.util.Log;

import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.api.ApiService;
import com.sparkflow.quickmart.customer.data.model.FcmTokenRequest;
import com.sparkflow.quickmart.customer.data.model.GenericResponse;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FcmTokenManager {

    private static final String TAG = "FcmTokenManager";

    /**
     * Send FCM token to backend
     * Call this after login and when token refreshes
     */
    public static void sendTokenToServer(long userId, String fcmToken) {

        if (fcmToken == null || fcmToken.isEmpty()) {
            Log.w(TAG, "FCM token is null or empty, skipping");
            return;
        }

        if (userId <= 0) {
            Log.w(TAG, "Invalid userId, skipping");
            return;
        }

        // ✅ Use YOUR ApiClient pattern
        ApiService apiService = ApiClient.getApiService();

        FcmTokenRequest request = new FcmTokenRequest(userId, fcmToken);

        apiService.updateFcmToken(request).enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call,
                                   Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        Log.d(TAG, "✅ FCM token sent to server successfully");
                        PreferenceManager.getInstance().setTokenSentToServer(true);
                    } else {
                        Log.e(TAG, "❌ Server rejected token: "
                                + response.body().getMessage());
                    }
                } else {
                    Log.e(TAG, "❌ Failed to send token. Code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Log.e(TAG, "❌ Network error sending token: " + t.getMessage());
            }
        });
    }

    /**
     * Remove token from server on logout
     */
    public static void removeTokenFromServer(long userId) {

        if (userId <= 0) {
            Log.w(TAG, "Invalid userId for token removal");
            return;
        }

        // ✅ Use YOUR ApiClient pattern
        ApiService apiService = ApiClient.getApiService();

        apiService.removeFcmToken(userId).enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call,
                                   Response<GenericResponse> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "✅ Token removed from server");
                } else {
                    Log.e(TAG, "❌ Failed to remove token. Code: " + response.code());
                }
                // Reset flag
                PreferenceManager.getInstance().setTokenSentToServer(false);
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Log.e(TAG, "❌ Network error removing token: " + t.getMessage());
                PreferenceManager.getInstance().setTokenSentToServer(false);
            }
        });
    }
}