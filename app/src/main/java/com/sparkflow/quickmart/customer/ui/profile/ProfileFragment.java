package com.sparkflow.quickmart.customer.ui.profile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.ApiResponse;
import com.sparkflow.quickmart.customer.data.model.UserResponse;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.FragmentProfileBinding;
import com.sparkflow.quickmart.customer.ui.analytics.AnalyticsActivity;
import com.sparkflow.quickmart.customer.ui.auth.LoginActivity;
import com.sparkflow.quickmart.customer.ui.notifications.NotificationsActivity;
import com.sparkflow.quickmart.customer.ui.wishlist.WishlistActivity;
import com.sparkflow.quickmart.customer.util.FcmTokenManager;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupProfileInfo();
        setupMenuItems();
        setupLogout();
        loadProfileFromServer(); // Refresh profile from server
    }

    @Override
    public void onResume() {
        super.onResume();
        // Reload profile every time fragment is visible
        loadProfileFromServer();
    }

    private void setupProfileInfo() {
        PreferenceManager pref = PreferenceManager.getInstance();
        binding.tvName.setText(pref.getFirstName() + " " + pref.getLastName());
        binding.tvPhone.setText(pref.getPhone());

        loadProfileImage(pref.getProfileImageUrl());
    }

    private void loadProfileFromServer() {
        long userId = PreferenceManager.getInstance().getUserId();
        if (userId == -1) return;
        if (!isAdded() || getContext() == null) return; // Fragment not attached

        ApiClient.getApiService().getUser(userId).enqueue(new Callback<ApiResponse<UserResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<UserResponse>> call,
                                   Response<ApiResponse<UserResponse>> response) {
                // Check fragment is still alive
                if (!isAdded() || binding == null || getContext() == null) return;

                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    UserResponse user = response.body().getData();
                    PreferenceManager pref = PreferenceManager.getInstance();
                    pref.setUserName(user.getFirstName(), user.getLastName());
                    if (user.getProfileImageUrl() != null) {
                        pref.setProfileImageUrl(user.getProfileImageUrl());
                    }
                    binding.tvName.setText(user.getFirstName() + " " + user.getLastName());
                    loadProfileImage(user.getProfileImageUrl());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<UserResponse>> call, Throwable t) {
            }
        });
    }

    private void loadProfileImage(String imageUrl) {
        if (binding == null || getContext() == null) return;

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_profile)
                    .error(R.drawable.ic_profile)
                    .circleCrop()
                    .into(binding.ivProfileImage);
        } else {
            binding.ivProfileImage.setImageResource(R.drawable.ic_profile);
        }
    }

    private void setupMenuItems() {
        setupMenuItem(binding.menuEditProfile.getRoot(), R.drawable.ic_profile, "Edit Profile", v -> {
            startActivity(new Intent(getContext(), EditProfileActivity.class));
        });

        setupMenuItem(binding.menuAddresses.getRoot(), R.drawable.ic_location, "My Addresses", v -> {
            startActivity(new Intent(getContext(), AddressActivity.class));
        });

        setupMenuItem(binding.menuWishlist.getRoot(), R.drawable.ic_wishlist, "My Wishlist", v -> {
            startActivity(new Intent(getContext(), WishlistActivity.class));
        });

        setupMenuItem(binding.menuNotifications.getRoot(), R.drawable.ic_notification, "Notifications", v -> {
            startActivity(new Intent(getContext(), NotificationsActivity.class));
        });

        setupMenuItem(binding.menuContactSupport.getRoot(), R.drawable.ic_phone, "Contact Support", v -> {
            contactSupport();
        });

        setupMenuItem(binding.menuEmailSupport.getRoot(), R.drawable.ic_email, "Email Support", v -> {
            emailSupport();
        });

        setupMenuItem(binding.menuSettings.getRoot(), R.drawable.ic_settings, "Settings", v -> {
            startActivity(new Intent(getContext(), SettingsActivity.class));
        });

        setupMenuItem(binding.menuAbout.getRoot(), R.drawable.ic_about, "About & Analytics", v -> {
            String[] options = {"My Analytics", "About QuickMart", "Cancel"};
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("QuickMart")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            startActivity(new Intent(getContext(), AnalyticsActivity.class));
                        } else if (which == 1) {
                            new MaterialAlertDialogBuilder(requireContext())
                                    .setTitle("About QuickMart")
                                    .setMessage("QuickMart v1.0\nDeveloped by SparkFlow Pvt Ltd")
                                    .setPositiveButton("OK", null)
                                    .show();
                        }
                    })
                    .show();
        });
    }

    private void setupMenuItem(View menuView, int iconRes, String title, View.OnClickListener listener) {
        ImageView icon = menuView.findViewById(R.id.ivIcon);
        TextView tvTitle = menuView.findViewById(R.id.tvTitle);
        icon.setImageResource(iconRes);
        tvTitle.setText(title);
        menuView.setOnClickListener(listener);
    }

    private void contactSupport() {
        ApiClient.getApiService().getSettings().enqueue(new Callback<ApiResponse<Map<String, String>>>() {
            @Override
            public void onResponse(Call<ApiResponse<Map<String, String>>> call, Response<ApiResponse<Map<String, String>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    String adminPhone = response.body().getData().get("admin_phone");
                    if (adminPhone != null) {
                        Intent callIntent = new Intent(Intent.ACTION_DIAL);
                        callIntent.setData(Uri.parse("tel:" + adminPhone));
                        startActivity(callIntent);
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Map<String, String>>> call, Throwable t) {
            }
        });
    }

    private void emailSupport() {
        ApiClient.getApiService().getSettings().enqueue(new Callback<ApiResponse<Map<String, String>>>() {
            @Override
            public void onResponse(Call<ApiResponse<Map<String, String>>> call, Response<ApiResponse<Map<String, String>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    String adminEmail = response.body().getData().get("admin_email");
                    if (adminEmail == null || adminEmail.isEmpty()) {
                        adminEmail = "support@quickmart.com"; // Fallback email
                    }
                    
                    Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                    emailIntent.setData(Uri.parse("mailto:")); // only email apps should handle this
                    emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{adminEmail});
                    emailIntent.putExtra(Intent.EXTRA_SUBJECT, "QuickMart Customer Support");
                    
                    if (emailIntent.resolveActivity(requireContext().getPackageManager()) != null) {
                        startActivity(emailIntent);
                    } else {
                        // Fallback if no email client is installed
                        startActivity(Intent.createChooser(emailIntent, "Send Email..."));
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Map<String, String>>> call, Throwable t) {
                // Fallback email action if API fails
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                emailIntent.setData(Uri.parse("mailto:"));
                emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"support@quickmart.com"});
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "QuickMart Customer Support");
                startActivity(Intent.createChooser(emailIntent, "Send Email..."));
            }
        });
    }

    private void setupLogout() {
        binding.btnLogout.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Logout", (dialog, which) -> {

                        PreferenceManager prefs = PreferenceManager.getInstance();
                        long userId = prefs.getUserId();

                        if (userId > 0) {
                            FcmTokenManager.removeTokenFromServer(userId);
                        }
                        com.google.firebase.auth.FirebaseAuth.getInstance().signOut();

                        prefs.setLoggedIn(false);
                        prefs.setAuthToken(null);
                        prefs.setTokenSentToServer(false);

                        Intent intent = new Intent(getContext(), LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        requireActivity().finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}