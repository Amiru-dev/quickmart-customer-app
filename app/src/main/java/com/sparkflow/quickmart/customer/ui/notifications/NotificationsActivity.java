package com.sparkflow.quickmart.customer.ui.notifications;

import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.BounceInterpolator;
import android.view.animation.TranslateAnimation;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.local.AppDatabase;
import com.sparkflow.quickmart.customer.data.local.dao.NotificationDao;
import com.sparkflow.quickmart.customer.data.local.entity.NotificationEntity;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.ActivityNotificationsBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationsActivity extends AppCompatActivity {

    private ActivityNotificationsBinding binding;
    private final List<NotificationResponse> notifications = new ArrayList<>();
    private NotificationAdapter adapter;
    private NotificationDao notificationDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotificationsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        notificationDao = AppDatabase.getInstance(this).notificationDao();

        binding.ivBack.setOnClickListener(v -> onBackPressed());

        adapter = new NotificationAdapter(notifications);
        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        binding.rvNotifications.setAdapter(adapter);

        // Load cached notifications from SQLite first (instant, offline-capable)
        loadFromLocalDb();

        // Then refresh from API
        loadNotifications();
    }

    /**
     * Loads notifications from the local SQLite database for instant display.
     * This runs on a background thread to avoid blocking the UI.
     */
    private void loadFromLocalDb() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<NotificationEntity> cached = notificationDao.getAll();
            if (!cached.isEmpty()) {
                List<NotificationResponse> localList = new ArrayList<>();
                for (NotificationEntity entity : cached) {
                    localList.add(entityToResponse(entity));
                }
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    notifications.clear();
                    notifications.addAll(localList);
                    adapter.notifyDataSetChanged();
                    updateUI();
                });
            }
        });
    }

    private void loadNotifications() {
        long userId = PreferenceManager.getInstance().getUserId();
        if (userId == -1) return;

        ApiClient.getApiService().getNotifications(userId).enqueue(new Callback<ApiResponse<List<NotificationResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<NotificationResponse>>> call, Response<ApiResponse<List<NotificationResponse>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    notifications.clear();
                    notifications.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                    updateUI();

                    // Save to local SQLite database for offline access
                    saveToLocalDb(response.body().getData());

                    // Mark all as read
                    ApiClient.getApiService().markAllRead(userId).enqueue(new Callback<ApiResponse<Void>>() {
                        @Override
                        public void onResponse(Call<ApiResponse<Void>> c, Response<ApiResponse<Void>> r) {
                        }

                        @Override
                        public void onFailure(Call<ApiResponse<Void>> c, Throwable t) {
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<NotificationResponse>>> call, Throwable t) {
            }
        });
    }

    /**
     * Syncs the API response to the local SQLite database on a background thread.
     */
    private void saveToLocalDb(List<NotificationResponse> apiNotifications) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<NotificationEntity> entities = new ArrayList<>();
            for (NotificationResponse n : apiNotifications) {
                entities.add(responseToEntity(n));
            }
            notificationDao.replaceAll(entities);
        });
    }

    // --- Mapping helpers ---

    private NotificationEntity responseToEntity(NotificationResponse response) {
        NotificationEntity entity = new NotificationEntity();
        entity.title = response.getTitle();
        entity.message = response.getMessage();
        entity.type = response.getType();
        entity.referenceId = response.getReferenceId() != null ? response.getReferenceId() : 0;
        entity.isRead = response.isRead();
        entity.createdAt = response.getCreatedAt();
        return entity;
    }

    private NotificationResponse entityToResponse(NotificationEntity entity) {
        return new NotificationResponse(
                entity.id,
                entity.title,
                entity.message,
                entity.type,
                entity.referenceId,
                entity.isRead,
                entity.createdAt
        );
    }

    private void updateUI() {
        if (notifications.isEmpty()) {
            binding.rvNotifications.setVisibility(View.GONE);
            binding.emptyLayout.setVisibility(View.VISIBLE);
            binding.tvNotifCount.setVisibility(View.GONE);
            animateEmptyState();
        } else {
            binding.rvNotifications.setVisibility(View.VISIBLE);
            binding.emptyLayout.setVisibility(View.GONE);
            binding.tvNotifCount.setVisibility(View.VISIBLE);
            binding.tvNotifCount.setText(notifications.size() + " notification" + (notifications.size() != 1 ? "s" : ""));
        }
    }

    private void animateEmptyState() {
        // Fade in
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        fadeIn.setDuration(800);
        binding.emptyLayout.startAnimation(fadeIn);

        // Float animation for bell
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
        binding.ivEmptyNotif.startAnimation(floatAnim);
    }
}